package sdams.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import sdams.exception.SdamsException;
import sdams.model.Attendance;
import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.model.Staff;
import sdams.model.Student;
import sdams.model.enums.AttendanceStatus;
import sdams.model.enums.ClassStatus;
import sdams.repository.AttendanceRepository;
import sdams.repository.BookingRepository;
import sdams.repository.ClassSessionRepository;
import sdams.repository.StudentRepository;
import sdams.util.Constants;
import sdams.util.DateUtil;

/**
 * Attendance figures for a period: totals, one row per class, one row per student, and a
 * text report of all three.
 *
 * <p><b>Attendance rate</b> = (present + late) / records marked. A late student still came.
 * A class or student with no records has no rate (shown as "-"), not 0%.
 *
 * @author Attendance Officer module
 */
public class AttendanceReportService {

    /** Classes of the last this-many days count as "recent" on the dashboard. */
    public static final int RECENT_DAYS = 14;

    private static final String LINE = "-".repeat(78);

    private final AttendanceRepository attendanceRepository;
    private final BookingRepository bookingRepository;
    private final ClassSessionRepository classRepository;
    private final StudentRepository studentRepository;
    private final Clock clock;

    public AttendanceReportService(AttendanceRepository attendanceRepository, BookingRepository bookingRepository,
            ClassSessionRepository classRepository, StudentRepository studentRepository) {
        this(attendanceRepository, bookingRepository, classRepository, studentRepository, Clock.systemDefaultZone());
    }

    public AttendanceReportService(AttendanceRepository attendanceRepository, BookingRepository bookingRepository,
            ClassSessionRepository classRepository, StudentRepository studentRepository, Clock clock) {
        this.attendanceRepository = attendanceRepository;
        this.bookingRepository = bookingRepository;
        this.classRepository = classRepository;
        this.studentRepository = studentRepository;
        this.clock = clock;
    }

    /** Counts of a group of records. Shared by the totals, class rows and student rows. */
    public static class Counts {
        private int present;
        private int late;
        private int absent;

        void add(AttendanceStatus status) {
            switch (status) {
                case PRESENT:
                    present++;
                    break;
                case LATE:
                    late++;
                    break;
                default:
                    absent++;
            }
        }

        public int getPresent() {
            return present;
        }

        public int getLate() {
            return late;
        }

        public int getAbsent() {
            return absent;
        }

        /** @return records marked */
        public int getTotal() {
            return present + late + absent;
        }

        /** @return percentage that attended (present or late), or null when nothing is marked */
        public Double getRate() {
            return getTotal() == 0 ? null : 100.0 * (present + late) / getTotal();
        }
    }

    /** Totals for the whole period. */
    public static final class Summary extends Counts {
        private int unmarked;

        /** @return bookings of started classes in the period that have no record yet */
        public int getUnmarked() {
            return unmarked;
        }
    }

    /** One class of the period. */
    public static final class ClassRow extends Counts {
        private final ClassSession session;
        private final int booked;

        ClassRow(ClassSession session, int booked) {
            this.session = session;
            this.booked = booked;
        }

        public ClassSession getSession() {
            return session;
        }

        /** @return active bookings */
        public int getBooked() {
            return booked;
        }

        /** @return bookings with no record yet */
        public int getUnmarked() {
            return Math.max(0, booked - getTotal());
        }
    }

    /** One student of the period. */
    public static final class StudentRow extends Counts {
        private final String studentId;
        private final String name;

        StudentRow(String studentId, String name) {
            this.studentId = studentId;
            this.name = name;
        }

        public String getStudentId() {
            return studentId;
        }

        public String getName() {
            return name;
        }
    }

    // ------------------------------------------------------------ figures

    /** Totals for classes dated {@code from} to {@code to} (both included). */
    public Summary summary(LocalDate from, LocalDate to) {
        Summary summary = new Summary();
        for (Attendance record : attendanceRepository.findAll()) {
            if (inPeriod(record.getDate(), from, to)) {
                summary.add(record.getStatus());
            }
        }
        for (ClassRow row : byClass(from, to)) {
            summary.unmarked += row.getUnmarked();
        }
        return summary;
    }

    /**
     * One row per class in the period that has started, is not cancelled and has bookings or records.
     * Newest class first.
     */
    public List<ClassRow> byClass(LocalDate from, LocalDate to) {
        LocalDateTime now = LocalDateTime.now(clock);
        Map<String, Integer> booked = new HashMap<>();
        for (Booking booking : bookingRepository.findAll()) {
            if (booking.isActive()) {
                booked.merge(booking.getClassId(), 1, Integer::sum);
            }
        }
        Map<String, List<Attendance>> records = new HashMap<>();
        for (Attendance record : attendanceRepository.findAll()) {
            records.computeIfAbsent(record.getClassId(), k -> new ArrayList<>()).add(record);
        }
        List<ClassRow> rows = new ArrayList<>();
        for (ClassSession session : classRepository.findAll()) {
            boolean relevant = session.getStatus() == ClassStatus.ACTIVE && !session.getStartDateTime().isAfter(now)
                    && inPeriod(session.getDate(), from, to)
                    && (booked.containsKey(session.getId()) || records.containsKey(session.getId()));
            if (relevant) {
                ClassRow row = new ClassRow(session, booked.getOrDefault(session.getId(), 0));
                for (Attendance record : records.getOrDefault(session.getId(), new ArrayList<>())) {
                    row.add(record.getStatus());
                }
                rows.add(row);
            }
        }
        rows.sort(Comparator.comparing((ClassRow r) -> r.getSession().getStartDateTime()).reversed());
        return rows;
    }

    /** One row per student with records in the period, lowest attendance rate first. */
    public List<StudentRow> byStudent(LocalDate from, LocalDate to) {
        Map<String, String> names = new HashMap<>();
        for (Student student : studentRepository.findAll()) {
            names.put(student.getId(), student.getName());
        }
        Map<String, StudentRow> rows = new TreeMap<>();
        for (Attendance record : attendanceRepository.findAll()) {
            if (inPeriod(record.getDate(), from, to)) {
                rows.computeIfAbsent(record.getStudentId(),
                        id -> new StudentRow(id, names.getOrDefault(id, "Unknown student"))).add(record.getStatus());
            }
        }
        List<StudentRow> result = new ArrayList<>(rows.values());
        result.sort(Comparator.comparingDouble((StudentRow r) -> r.getRate() == null ? 101 : r.getRate())
                .thenComparing(StudentRow::getStudentId));
        return result;
    }

    /**
     * @return classes of the last {@value #RECENT_DAYS} days that still have students without a record,
     *         newest first (the dashboard's to-do list)
     */
    public List<ClassRow> awaitingAttendance() {
        LocalDate today = LocalDate.now(clock);
        List<ClassRow> waiting = new ArrayList<>();
        for (ClassRow row : byClass(today.minusDays(RECENT_DAYS - 1L), today)) {
            if (row.getUnmarked() > 0) {
                waiting.add(row);
            }
        }
        return waiting;
    }

    // ------------------------------------------------------------ export

    /**
     * Writes the summary, the class table and the student table of the period to a text file.
     *
     * @param target the file to create or overwrite
     * @throws SdamsException if the file cannot be written
     */
    public void export(Staff officer, LocalDate from, LocalDate to, Path target) throws SdamsException {
        Summary summary = summary(from, to);
        List<String> lines = new ArrayList<>();
        lines.add(Constants.APP_NAME);
        lines.add("Attendance Report");
        lines.add("Prepared by: " + officer.getName() + " (" + officer.getId() + ")");
        lines.add("Generated: " + DateUtil.format(LocalDate.now(clock)));
        lines.add("Period: " + DateUtil.format(from) + " to " + DateUtil.format(to));
        lines.add("");
        lines.add("SUMMARY");
        lines.add(LINE);
        lines.add(String.format(Locale.ROOT, "Records marked: %d   Present: %d   Late: %d   Absent: %d",
                summary.getTotal(), summary.getPresent(), summary.getLate(), summary.getAbsent()));
        lines.add("Attendance rate (present + late): " + percent(summary.getRate()));
        lines.add("Bookings not marked yet: " + summary.getUnmarked());
        lines.add("");
        lines.add("BY CLASS");
        lines.add(LINE);
        lines.add(String.format("%-6s %-12s %-10s %-5s %6s %7s %5s %6s %8s %6s",
                "ID", "Class", "Date", "Time", "Booked", "Present", "Late", "Absent", "Unmarked", "Rate"));
        List<ClassRow> classRows = byClass(from, to);
        for (ClassRow row : classRows) {
            ClassSession s = row.getSession();
            lines.add(String.format(Locale.ROOT, "%-6s %-12s %-10s %-5s %6d %7d %5d %6d %8d %6s", s.getId(),
                    s.getTitle(), DateUtil.format(s.getDate()), DateUtil.format(s.getTime()), row.getBooked(),
                    row.getPresent(), row.getLate(), row.getAbsent(), row.getUnmarked(), percent(row.getRate())));
        }
        lines.add("Classes in period: " + classRows.size());
        lines.add("");
        lines.add("BY STUDENT (lowest attendance first)");
        lines.add(LINE);
        lines.add(String.format("%-6s %-24s %7s %5s %6s %6s %6s", "ID", "Name", "Present", "Late", "Absent", "Total", "Rate"));
        List<StudentRow> studentRows = byStudent(from, to);
        for (StudentRow row : studentRows) {
            lines.add(String.format(Locale.ROOT, "%-6s %-24s %7d %5d %6d %6d %6s", row.getStudentId(),
                    shorten(row.getName(), 24), row.getPresent(), row.getLate(), row.getAbsent(), row.getTotal(),
                    percent(row.getRate())));
        }
        lines.add("Students in period: " + studentRows.size());
        try {
            Files.write(target, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new SdamsException("The report could not be saved to " + target + ": " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------------------ helpers

    private static boolean inPeriod(LocalDate date, LocalDate from, LocalDate to) {
        return !date.isBefore(from) && !date.isAfter(to);
    }

    private static String percent(Double rate) {
        return rate == null ? "-" : String.format(Locale.ROOT, "%.0f%%", rate);
    }

    private static String shorten(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 1) + ".";
    }
}
