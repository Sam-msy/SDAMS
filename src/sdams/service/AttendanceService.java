package sdams.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import sdams.exception.ActionNotAllowedException;
import sdams.exception.RecordNotFoundException;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.model.Attendance;
import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.model.Searchable;
import sdams.model.Staff;
import sdams.model.Student;
import sdams.model.enums.AttendanceStatus;
import sdams.model.enums.ClassStatus;
import sdams.repository.AttendanceRepository;
import sdams.repository.BookingRepository;
import sdams.repository.ClassSessionRepository;
import sdams.repository.StudentRepository;
import sdams.util.DateUtil;
import sdams.util.Validator;

/**
 * The attendance rules. Screens call this class and never write attendance.txt themselves.
 *
 * <p>Rules enforced here:
 * <ul>
 *   <li>attendance is recorded per <b>booking</b>, and a booking has at most one record;</li>
 *   <li>a cancelled booking and a cancelled class have no attendance;</li>
 *   <li>attendance can only be marked once the class has started;</li>
 *   <li>the remark is optional, at most {@value Attendance#MAX_REMARK_LENGTH} characters, without "|".</li>
 * </ul>
 * The booking, class and student classes are only read, through their getters.
 *
 * @author Attendance Officer module
 */
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final BookingRepository bookingRepository;
    private final ClassSessionRepository classRepository;
    private final StudentRepository studentRepository;
    private final Clock clock;

    public AttendanceService(AttendanceRepository attendanceRepository, BookingRepository bookingRepository,
            ClassSessionRepository classRepository, StudentRepository studentRepository) {
        this(attendanceRepository, bookingRepository, classRepository, studentRepository, Clock.systemDefaultZone());
    }

    /** @param clock the clock that decides "now"; tests pass a fixed one */
    public AttendanceService(AttendanceRepository attendanceRepository, BookingRepository bookingRepository,
            ClassSessionRepository classRepository, StudentRepository studentRepository, Clock clock) {
        this.attendanceRepository = attendanceRepository;
        this.bookingRepository = bookingRepository;
        this.classRepository = classRepository;
        this.studentRepository = studentRepository;
        this.clock = clock;
    }

    /** One active booking of a class together with its attendance record (null if not marked yet). */
    public static final class RosterEntry {
        private final Booking booking;
        private final String studentName;
        private final Attendance attendance;

        RosterEntry(Booking booking, String studentName, Attendance attendance) {
            this.booking = booking;
            this.studentName = studentName;
            this.attendance = attendance;
        }

        public Booking getBooking() {
            return booking;
        }

        public String getStudentName() {
            return studentName;
        }

        /** @return the record, or null if this booking has not been marked */
        public Attendance getAttendance() {
            return attendance;
        }

        public boolean isMarked() {
            return attendance != null;
        }
    }

    /** One attendance record with the names needed to show it in a table. */
    public static final class Row {
        private final Attendance attendance;
        private final String studentName;
        private final String classTitle;

        Row(Attendance attendance, String studentName, String classTitle) {
            this.attendance = attendance;
            this.studentName = studentName;
            this.classTitle = classTitle;
        }

        public Attendance getAttendance() {
            return attendance;
        }

        public String getStudentName() {
            return studentName;
        }

        public String getClassTitle() {
            return classTitle;
        }
    }

    /** How far the marking of one class has got. */
    public static final class Progress {
        private final ClassSession session;
        private final int booked;
        private final int marked;

        Progress(ClassSession session, int booked, int marked) {
            this.session = session;
            this.booked = booked;
            this.marked = marked;
        }

        public ClassSession getSession() {
            return session;
        }

        /** @return active bookings of the class */
        public int getBooked() {
            return booked;
        }

        public int getMarked() {
            return marked;
        }

        public int getUnmarked() {
            return booked - marked;
        }
    }

    // ------------------------------------------------------------ what can be marked

    /**
     * @return every class that has started, is not cancelled and has at least one active booking,
     *         newest first, with how many of its bookings are already marked
     */
    public List<Progress> classesToMark() {
        LocalDateTime now = now();
        Map<String, Integer> booked = new HashMap<>();
        Map<String, Integer> marked = new HashMap<>();
        Map<String, Attendance> byBooking = new HashMap<>();
        for (Attendance record : attendanceRepository.findAll()) {
            byBooking.put(record.getBookingId(), record);
        }
        for (Booking booking : bookingRepository.findAll()) {
            if (booking.isActive()) {
                booked.merge(booking.getClassId(), 1, Integer::sum);
                if (byBooking.containsKey(booking.getId())) {
                    marked.merge(booking.getClassId(), 1, Integer::sum);
                }
            }
        }
        List<Progress> result = new ArrayList<>();
        for (ClassSession session : classRepository.findAll()) {
            if (session.getStatus() == ClassStatus.ACTIVE && !session.getStartDateTime().isAfter(now)
                    && booked.containsKey(session.getId())) {
                result.add(new Progress(session, booked.get(session.getId()), marked.getOrDefault(session.getId(), 0)));
            }
        }
        result.sort(Comparator.comparing((Progress p) -> p.getSession().getStartDateTime()).reversed());
        return result;
    }

    /**
     * @param classId a class ID
     * @return the class's active bookings with their attendance, in student ID order
     * @throws RecordNotFoundException if the class does not exist
     */
    public List<RosterEntry> roster(String classId) throws RecordNotFoundException {
        classRepository.findById(classId).orElseThrow(() -> new RecordNotFoundException(classId));
        Map<String, Attendance> byBooking = new HashMap<>();
        for (Attendance record : attendanceRepository.findByClass(classId)) {
            byBooking.put(record.getBookingId(), record);
        }
        Map<String, String> names = studentNames();
        List<RosterEntry> roster = new ArrayList<>();
        for (Booking booking : bookingRepository.findByClass(classId)) {
            if (booking.isActive()) {
                roster.add(new RosterEntry(booking, names.getOrDefault(booking.getStudentId(), "Unknown student"),
                        byBooking.get(booking.getId())));
            }
        }
        roster.sort(Comparator.comparing((RosterEntry e) -> e.getBooking().getStudentId()));
        return roster;
    }

    // ------------------------------------------------------------ marking

    /**
     * Records the attendance of one booking.
     *
     * @param remark optional note, may be null or blank
     * @return the new record
     * @throws ValidationException        if the status is missing or the remark is not acceptable
     * @throws RecordNotFoundException    if the booking or its class does not exist
     * @throws ActionNotAllowedException  if the booking or class is cancelled, the class has not started,
     *                                    or the booking is already marked
     */
    public Attendance mark(String bookingId, AttendanceStatus status, String remark, Staff officer)
            throws SdamsException {
        Validator.requireSelection("status", "status", status);
        String note = cleanRemark(remark);
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RecordNotFoundException(bookingId));
        if (!booking.isActive()) {
            throw new ActionNotAllowedException(
                    "Booking " + bookingId + " was cancelled, so attendance cannot be marked for it.");
        }
        ClassSession session = classRepository.findById(booking.getClassId())
                .orElseThrow(() -> new RecordNotFoundException(booking.getClassId()));
        requireMarkable(session);
        if (attendanceRepository.findByBooking(bookingId).isPresent()) {
            throw new ActionNotAllowedException(
                    "Attendance for booking " + bookingId + " is already recorded. Edit that record instead.");
        }
        Attendance record = new Attendance(attendanceRepository.nextId(), bookingId, booking.getStudentId(),
                booking.getClassId(), status, session.getDate(), officer.getId(), minuteNow(), note);
        attendanceRepository.add(record);
        return record;
    }

    /**
     * Marks every booking of a class that has no record yet as present.
     *
     * @return how many students were marked
     */
    public int markAllPresent(String classId, Staff officer) throws SdamsException {
        ClassSession session = classRepository.findById(classId).orElseThrow(() -> new RecordNotFoundException(classId));
        requireMarkable(session);
        int count = 0;
        for (RosterEntry entry : roster(classId)) {
            if (!entry.isMarked()) {
                mark(entry.getBooking().getId(), AttendanceStatus.PRESENT, null, officer);
                count++;
            }
        }
        return count;
    }

    /**
     * Changes the status and remark of an existing record. The booking, student, class and date never change.
     *
     * @return the updated record
     * @throws RecordNotFoundException if there is no such record
     */
    public Attendance update(String attendanceId, AttendanceStatus status, String remark, Staff officer)
            throws SdamsException {
        Validator.requireSelection("status", "status", status);
        String note = cleanRemark(remark);
        Attendance record = attendanceRepository.findById(attendanceId)
                .orElseThrow(() -> new RecordNotFoundException(attendanceId));
        record.change(status, note, officer.getId(), minuteNow());
        attendanceRepository.update(record);
        return record;
    }

    /** Deletes a record, so the booking counts as not marked again. */
    public void delete(String attendanceId) throws RecordNotFoundException {
        attendanceRepository.delete(attendanceId);
    }

    // ------------------------------------------------------------ searching

    /**
     * Finds records for the records screen, newest first.
     *
     * @param keyword text to look for in the record, the student's name or the class title (blank = all)
     * @param status  only this status, or null for all
     * @param from    first class date included, or null
     * @param to      last class date included, or null
     */
    public List<Row> search(String keyword, AttendanceStatus status, LocalDate from, LocalDate to) {
        Map<String, String> names = studentNames();
        Map<String, ClassSession> classes = classRepository.findAll().stream()
                .collect(Collectors.toMap(ClassSession::getId, c -> c, (a, b) -> a, LinkedHashMap::new));
        List<Row> rows = new ArrayList<>();
        for (Attendance record : attendanceRepository.findAll()) {
            if (status != null && record.getStatus() != status) {
                continue;
            }
            if ((from != null && record.getDate().isBefore(from)) || (to != null && record.getDate().isAfter(to))) {
                continue;
            }
            String name = names.getOrDefault(record.getStudentId(), "Unknown student");
            ClassSession session = classes.get(record.getClassId());
            String title = session == null ? "Unknown class" : session.getTitle().toString();
            if (record.matches(keyword) || Searchable.containsAny(keyword, name, title)) {
                rows.add(new Row(record, name, title));
            }
        }
        rows.sort(Comparator.comparing(Row::getAttendance).reversed());
        return rows;
    }

    // ------------------------------------------------------------ helpers

    private void requireMarkable(ClassSession session) throws ActionNotAllowedException {
        if (session.getStatus() == ClassStatus.CANCELLED) {
            throw new ActionNotAllowedException("Class " + session.getId() + " was cancelled, so it has no attendance.");
        }
        if (session.getStartDateTime().isAfter(now())) {
            throw new ActionNotAllowedException("Attendance can be marked only after the class has started (class "
                    + session.getId() + " starts " + DateUtil.format(session.getDate()) + " "
                    + DateUtil.format(session.getTime()) + ").");
        }
    }

    /** Trims the remark; blank becomes null. */
    private static String cleanRemark(String remark) throws ValidationException {
        String text = remark == null ? "" : remark.replace("\r", " ").replace("\n", " ").trim();
        if (text.isEmpty()) {
            return null;
        }
        if (text.length() > Attendance.MAX_REMARK_LENGTH) {
            throw new ValidationException("remark", "Remark must be at most " + Attendance.MAX_REMARK_LENGTH
                    + " characters (currently " + text.length() + ").");
        }
        if (text.contains("|")) {
            throw new ValidationException("remark", "Remark cannot contain the '|' character.");
        }
        return text;
    }

    private Map<String, String> studentNames() {
        Map<String, String> names = new HashMap<>();
        for (Student student : studentRepository.findAll()) {
            names.put(student.getId(), student.getName());
        }
        return names;
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    private LocalTime minuteNow() {
        return LocalTime.now(clock).truncatedTo(ChronoUnit.MINUTES);
    }
}
