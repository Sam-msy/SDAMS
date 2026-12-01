package sdams.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import sdams.exception.ActionNotAllowedException;
import sdams.exception.RecordNotFoundException;
import sdams.exception.ScheduleConflictException;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.model.FacilityProblem;
import sdams.model.FileStorable;
import sdams.model.Instructor;
import sdams.model.Student;
import sdams.model.enums.SessionPhase;
import sdams.repository.BookingRepository;
import sdams.repository.ClassSessionRepository;
import sdams.repository.FacilityProblemRepository;
import sdams.repository.StudentRepository;
import sdams.service.criteria.ClassSearchCriteria;
import sdams.util.DataFormat;
import sdams.util.DateUtil;
import sdams.util.Validator;

/**
 * Business rules of the "Manage Class Schedule" function: add, view, search,
 * update and cancel classes, plus weekly classes, duplicates, clash checks and
 * class rosters.
 *
 * @author Su Simin (TP095292)
 */
public class ClassScheduleService {

    /** Earliest start time of a class. */
    public static final LocalTime EARLIEST_START = LocalTime.of(7, 0);
    /** Latest start time of a class (it then ends at 23:00). */
    public static final LocalTime LATEST_START = LocalTime.of(22, 0);
    public static final int MIN_CAPACITY = 1;
    public static final int MAX_CAPACITY = 50;
    public static final double MIN_PRICE = 1.00;
    public static final double MAX_PRICE = 1000.00;
    public static final int MIN_CLASSROOM = 1;
    public static final int MAX_CLASSROOM = 15;
    /** Classes can be scheduled at most this many days ahead. */
    public static final int MAX_DAYS_AHEAD = 365;
    public static final int MIN_RECURRING_WEEKS = 2;
    public static final int MAX_RECURRING_WEEKS = 12;

    private final ClassSessionRepository classRepo;
    private final BookingRepository bookingRepo;
    private final StudentRepository studentRepo;
    private final FacilityProblemRepository problemRepo;
    private ClassCancellationListener cancellationListener;

    public ClassScheduleService(ClassSessionRepository classRepo, BookingRepository bookingRepo,
            StudentRepository studentRepo, FacilityProblemRepository problemRepo) {
        this.classRepo = classRepo;
        this.bookingRepo = bookingRepo;
        this.studentRepo = studentRepo;
        this.problemRepo = problemRepo;
    }

    /**
     * Registers the module that cancels and refunds bookings of a cancelled class.
     *
     * @param listener the Student module's booking service
     */
    public void setCancellationListener(ClassCancellationListener listener) {
        this.cancellationListener = listener;
    }

    /**
     * Adds a new class after checking every rule and the schedule for clashes.
     *
     * @param instructor the logged-in instructor
     * @param session    the new class with ID {@link FileStorable#NEW_ID}
     * @return the saved class with its real ID
     * @throws ValidationException       if a field breaks a rule
     * @throws ScheduleConflictException if the instructor or classroom is already busy
     * @throws ActionNotAllowedException if the class belongs to someone else
     */
    public ClassSession createSession(Instructor instructor, ClassSession session) throws SdamsException {
        validate(instructor, session);
        requireNoConflicts(session);
        session.assignId(classRepo.nextId());
        classRepo.add(session);
        return session;
    }

    /**
     * Creates the same class every week: the template on its date and the
     * same weekday and time in each following week. Either every class is
     * created or none.
     *
     * @param instructor the logged-in instructor
     * @param template   the first class (ID NEW)
     * @param weeks      number of classes, 2 to 12
     * @return the created classes in date order
     * @throws ScheduleConflictException listing every clash in all the weeks
     */
    public List<ClassSession> createRecurringSessions(Instructor instructor, ClassSession template,
            int weeks) throws SdamsException {
        Validator.requireRange("weeks", "Number of weeks", weeks, MIN_RECURRING_WEEKS, MAX_RECURRING_WEEKS);
        List<ClassSession> planned = new ArrayList<>();
        Set<ClassSession> conflicts = new LinkedHashSet<>();
        for (int week = 0; week < weeks; week++) {
            ClassSession copy = template.copyForDate(FileStorable.NEW_ID, template.getDate().plusWeeks(week));
            validate(instructor, copy);
            conflicts.addAll(findConflicts(copy));
            planned.add(copy);
        }
        if (!conflicts.isEmpty()) {
            throw new ScheduleConflictException(conflicts.stream().sorted().toList());
        }
        for (ClassSession copy : planned) {
            copy.assignId(classRepo.nextId());
            classRepo.add(copy);
        }
        return planned;
    }

    /**
     * Copies an existing class (any phase) to a new date, without its bookings.
     *
     * @param instructor the logged-in instructor
     * @param classId    the class to copy
     * @param newDate    the date of the copy
     * @return the new class
     */
    public ClassSession duplicateSession(Instructor instructor, String classId, LocalDate newDate)
            throws SdamsException {
        Validator.requireSelection("date", "date", newDate);
        ClassSession original = findOwned(instructor, classId);
        return createSession(instructor, original.copyForDate(FileStorable.NEW_ID, newDate));
    }

    /**
     * Saves changes to an upcoming class. The booked seats and status are kept.
     *
     * @param instructor the logged-in instructor
     * @param session    the class with the same ID and the new values
     * @throws ActionNotAllowedException if the class has started, ended or was cancelled
     * @throws ValidationException       if the capacity falls below the booked seats
     */
    public void updateSession(Instructor instructor, ClassSession session) throws SdamsException {
        ClassSession existing = checkChange(instructor, session);
        session.setBookedSeat(existing.getBookedSeat());
        classRepo.update(session);
    }

    /**
     * Checks an edited class against the saved one and every rule.
     *
     * @return the saved version of the class
     */
    private ClassSession checkChange(Instructor instructor, ClassSession session) throws SdamsException {
        ClassSession existing = findOwned(instructor, session.getId());
        if (!existing.isEditable()) {
            throw new ActionNotAllowedException("Only upcoming classes can be edited. This class is "
                    + existing.getPhase().getDisplayName().toLowerCase() + ".");
        }
        validate(instructor, session);
        if (session.getCapacity() < existing.getBookedSeat()) {
            throw new ValidationException("capacity", "Capacity cannot be lower than the "
                    + existing.getBookedSeat() + " seat(s) already booked.");
        }
        requireNoConflicts(session);
        return existing;
    }

    /**
     * Cancels an upcoming class and asks the booking module to cancel and
     * refund its bookings. The booked seats become 0.
     *
     * @param instructor the logged-in instructor
     * @param classId    the class
     * @return the number of bookings cancelled
     */
    public int cancelSession(Instructor instructor, String classId) throws SdamsException {
        ClassSession session = findOwned(instructor, classId);
        if (session.getPhase() != SessionPhase.UPCOMING) {
            throw new ActionNotAllowedException("Only upcoming classes can be cancelled. This class is "
                    + session.getPhase().getDisplayName().toLowerCase() + ".");
        }
        session.cancel();
        session.setBookedSeat(0);
        classRepo.update(session);
        return cancellationListener == null ? 0 : cancellationListener.onClassCancelled(session.getId());
    }

    /**
     * @param instructorId the instructor
     * @return all of the instructor's classes in date order
     */
    public List<ClassSession> getSessions(String instructorId) {
        return classRepo.findByInstructor(instructorId);
    }

    /**
     * Quick search by keyword.
     *
     * @param instructorId the instructor
     * @param keyword      text to look for; blank returns everything
     * @return matching classes in date order
     */
    public List<ClassSession> search(String instructorId, String keyword) {
        return getSessions(instructorId).stream().filter(s -> s.matches(keyword)).toList();
    }

    /**
     * Search with several filters.
     *
     * @param instructorId the instructor
     * @param criteria     the filters
     * @return matching classes in date order
     * @throws ValidationException if the date range is reversed
     */
    public List<ClassSession> search(String instructorId, ClassSearchCriteria criteria)
            throws ValidationException {
        if (!criteria.isValidRange()) {
            throw new ValidationException("dateRange", "The From date cannot be after the To date.");
        }
        return getSessions(instructorId).stream().filter(criteria::matches).toList();
    }

    /**
     * Groups the instructor's classes of one week by day for the calendar view.
     *
     * @param instructorId the instructor
     * @param weekStart    the Monday of the week
     * @return seven entries, Monday to Sunday, each with that day's classes
     */
    public Map<LocalDate, List<ClassSession>> getWeekSchedule(String instructorId, LocalDate weekStart) {
        Map<LocalDate, List<ClassSession>> week = new LinkedHashMap<>();
        for (int day = 0; day < 7; day++) {
            week.put(weekStart.plusDays(day), new ArrayList<>());
        }
        for (ClassSession session : getSessions(instructorId)) {
            List<ClassSession> day = week.get(session.getDate());
            if (day != null) {
                day.add(session);
            }
        }
        return week;
    }

    /**
     * @param classId a class
     * @return the bookings that are not cancelled
     */
    public List<Booking> getActiveBookings(String classId) {
        return bookingRepo.findByClass(classId).stream().filter(Booking::isActive).toList();
    }

    /**
     * @param classId a class
     * @return the students with an active booking, sorted by name
     */
    public List<Student> getRoster(String classId) {
        Map<String, Student> students = studentRepo.findAll().stream()
                .collect(Collectors.toMap(Student::getId, s -> s, (a, b) -> a));
        return getActiveBookings(classId).stream()
                .map(b -> students.get(b.getStudentId()))
                .filter(s -> s != null)
                .distinct()
                .sorted(Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    /**
     * Finds existing classes that would clash: same date, overlapping time,
     * and the same instructor or the same classroom.
     *
     * @param session the new or changed class
     * @return the clashing classes in date order (empty if none)
     */
    public List<ClassSession> findConflicts(ClassSession session) {
        return classRepo.findAll().stream()
                .filter(other -> other.getInstructorId().equals(session.getInstructorId())
                        || other.getClassroomNumber() == session.getClassroomNumber())
                .filter(session::overlapsWith)
                .sorted()
                .toList();
    }

    /**
     * Used to warn the instructor before using a classroom with known problems.
     *
     * @param classroom a classroom number
     * @return unresolved facility problems in that classroom
     */
    public List<FacilityProblem> getOpenProblemsInClassroom(int classroom) {
        return problemRepo.findOpenByLocation(classroom);
    }

    /**
     * Checks the fields and the timetable of a class without saving it, so the
     * screen can report mistakes before asking any extra questions.
     *
     * @param instructor the logged-in instructor
     * @param session    the class typed into the form (new, or an edited saved class)
     * @throws ValidationException       if a field breaks a rule
     * @throws ScheduleConflictException if the instructor or classroom is already busy
     * @throws ActionNotAllowedException if the class belongs to someone else or can no longer be edited
     */
    public void checkSession(Instructor instructor, ClassSession session) throws SdamsException {
        if (FileStorable.NEW_ID.equals(session.getId())) {
            validate(instructor, session);
            requireNoConflicts(session);
        } else {
            checkChange(instructor, session);
        }
    }

    /**
     * Checks every rule of a new or changed class.
     */
    private void validate(Instructor instructor, ClassSession session) throws SdamsException {
        if (instructor == null || !instructor.getId().equals(session.getInstructorId())) {
            throw new ActionNotAllowedException("You can only manage your own classes.");
        }
        if (!instructor.canTeach(session.getTitle())) {
            throw new ValidationException("title", "You can only schedule " + instructor.getSpecialization()
                    + " classes, your specialization.");
        }
        LocalDateTime now = LocalDateTime.now();
        if (!session.getStartDateTime().isAfter(now)) {
            throw new ValidationException("date", "A class must start in the future ("
                    + DateUtil.format(session.getDate()) + " " + DateUtil.format(session.getTime())
                    + " has already passed).");
        }
        if (session.getDate().isAfter(now.toLocalDate().plusDays(MAX_DAYS_AHEAD))) {
            throw new ValidationException("date", "Classes can be scheduled at most 12 months ahead.");
        }
        if (session.getTime().isBefore(EARLIEST_START) || session.getTime().isAfter(LATEST_START)) {
            throw new ValidationException("time", "A class must start between " + DateUtil.format(EARLIEST_START)
                    + " and " + DateUtil.format(LATEST_START) + ".");
        }
        Validator.requireRange("classroom", "Classroom number", session.getClassroomNumber(),
                MIN_CLASSROOM, MAX_CLASSROOM);
        Validator.requireRange("capacity", "Capacity", session.getCapacity(), MIN_CAPACITY, MAX_CAPACITY);
        if (session.getPrice() < MIN_PRICE || session.getPrice() > MAX_PRICE) {
            throw new ValidationException("price", "Price must be between " + DataFormat.formatPrice(MIN_PRICE)
                    + " and " + DataFormat.formatPrice(MAX_PRICE) + ".");
        }
    }

    private void requireNoConflicts(ClassSession session) throws ScheduleConflictException {
        List<ClassSession> conflicts = findConflicts(session);
        if (!conflicts.isEmpty()) {
            throw new ScheduleConflictException(conflicts);
        }
    }

    private ClassSession findOwned(Instructor instructor, String classId) throws SdamsException {
        ClassSession session = classRepo.findById(classId)
                .orElseThrow(() -> new RecordNotFoundException(classId));
        if (!session.getInstructorId().equals(instructor.getId())) {
            throw new ActionNotAllowedException("You can only manage your own classes.");
        }
        return session;
    }
}
