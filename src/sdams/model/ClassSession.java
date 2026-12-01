package sdams.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.Objects;
import sdams.model.enums.ClassStatus;
import sdams.model.enums.Discipline;
import sdams.model.enums.SessionPhase;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * One scheduled class on one date (one line of schedule.txt).
 * <p>
 * File format:
 * {@code ClassID|Title|InstructorID|Date|Time|Price|Capacity|BookedSeat|ClassroomNumber|Status}
 * <br>The file stores only the start time, so every class is assumed to last
 * {@link #DURATION_MINUTES} minutes (used for clash checks and the calendar).
 * BookedSeat is kept up to date by the Student module when students book.
 *
 * @author Su Simin (TP095292)
 */
public class ClassSession implements FileStorable, Searchable, Comparable<ClassSession> {

    /** Length of every class in minutes (assumption: the file has no end time). */
    public static final int DURATION_MINUTES = 60;

    /** Natural order: date, then start time, then ID. */
    private static final Comparator<ClassSession> ORDER = Comparator
            .comparing(ClassSession::getDate)
            .thenComparing(ClassSession::getTime)
            .thenComparing(ClassSession::getId);

    private String classId;
    private final Discipline title;
    private final String instructorId;
    private final LocalDate date;
    private final LocalTime time;
    private final double price;
    private final int capacity;
    private int bookedSeat;
    private final int classroomNumber;
    private ClassStatus status;

    /**
     * Creates a new, active class with no bookings. Use
     * {@link FileStorable#NEW_ID} as the ID until the service assigns the real one.
     *
     * @throws IllegalArgumentException if capacity, price or classroom is invalid
     */
    public ClassSession(String classId, Discipline title, String instructorId, LocalDate date, LocalTime time,
            double price, int capacity, int classroomNumber) {
        this(classId, title, instructorId, date, time, price, capacity, 0, classroomNumber, ClassStatus.ACTIVE);
    }

    /**
     * Creates a class with every field. Used when a class is read from the file.
     */
    public ClassSession(String classId, Discipline title, String instructorId, LocalDate date, LocalTime time,
            double price, int capacity, int bookedSeat, int classroomNumber, ClassStatus status) {
        this.classId = Objects.requireNonNull(classId, "classId");
        this.title = Objects.requireNonNull(title, "title");
        this.instructorId = Objects.requireNonNull(instructorId, "instructorId");
        this.date = Objects.requireNonNull(date, "date");
        this.time = Objects.requireNonNull(time, "time");
        this.status = Objects.requireNonNull(status, "status");
        if (capacity < 1) {
            throw new IllegalArgumentException("Capacity must be at least 1.");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        if (classroomNumber < 1) {
            throw new IllegalArgumentException("Classroom number must be at least 1.");
        }
        this.price = price;
        this.capacity = capacity;
        this.classroomNumber = classroomNumber;
        setBookedSeat(bookedSeat);
    }

    @Override
    public String getId() {
        return classId;
    }

    public Discipline getTitle() {
        return title;
    }

    public String getInstructorId() {
        return instructorId;
    }

    public LocalDate getDate() {
        return date;
    }

    /** @return the start time */
    public LocalTime getTime() {
        return time;
    }

    public double getPrice() {
        return price;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getBookedSeat() {
        return bookedSeat;
    }

    public int getClassroomNumber() {
        return classroomNumber;
    }

    public ClassStatus getStatus() {
        return status;
    }

    /**
     * Sets the number of seats taken. Called by the booking module, and by the
     * service to keep the number when a class is edited or cancelled.
     *
     * @param bookedSeat 0 or more
     * @throws IllegalArgumentException if negative
     */
    public final void setBookedSeat(int bookedSeat) {
        if (bookedSeat < 0) {
            throw new IllegalArgumentException("Booked seats cannot be negative.");
        }
        this.bookedSeat = bookedSeat;
    }

    /**
     * Gives a new class its real ID. Allowed only once, while the ID is still
     * {@link FileStorable#NEW_ID}.
     *
     * @param newId the ID from the repository, e.g. CL021
     * @throws IllegalStateException if the class already has an ID
     */
    public void assignId(String newId) {
        if (!NEW_ID.equals(classId)) {
            throw new IllegalStateException("Class " + classId + " already has an ID.");
        }
        this.classId = Objects.requireNonNull(newId, "newId");
    }

    /** @return the end time: start time plus {@link #DURATION_MINUTES} */
    public LocalTime getEndTime() {
        return time.plusMinutes(DURATION_MINUTES);
    }

    /** @return the start as date and time */
    public LocalDateTime getStartDateTime() {
        return LocalDateTime.of(date, time);
    }

    /** @return the end as date and time */
    public LocalDateTime getEndDateTime() {
        return getStartDateTime().plusMinutes(DURATION_MINUTES);
    }

    /** @return the time range for display, e.g. "18:00 - 19:00" */
    public String getTimeRange() {
        return DateUtil.format(time) + " - " + DateUtil.format(getEndTime());
    }

    /** @return free seats, never below 0 */
    public int getAvailableSeats() {
        return Math.max(0, capacity - bookedSeat);
    }

    /**
     * Works out the phase from the current date and time. The phase is never
     * stored, so a class becomes "Completed" automatically when it ends.
     *
     * @return UPCOMING, ONGOING, COMPLETED or CANCELLED
     */
    public SessionPhase getPhase() {
        if (status == ClassStatus.CANCELLED) {
            return SessionPhase.CANCELLED;
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(getStartDateTime())) {
            return SessionPhase.UPCOMING;
        }
        return now.isBefore(getEndDateTime()) ? SessionPhase.ONGOING : SessionPhase.COMPLETED;
    }

    /**
     * @return true if the class has not started and is not cancelled
     */
    public boolean isEditable() {
        return getPhase() == SessionPhase.UPCOMING;
    }

    /**
     * Checks whether two classes overlap in time on the same date. Cancelled
     * classes never overlap, and a saved class does not overlap itself.
     * Whether the overlap matters (same instructor or same classroom) is
     * decided by the service.
     *
     * @param other another class
     * @return true if the time ranges overlap
     */
    public boolean overlapsWith(ClassSession other) {
        if (other == null || other == this) {
            return false;
        }
        boolean sameSavedClass = classId.equals(other.classId) && !NEW_ID.equals(classId);
        if (sameSavedClass || status == ClassStatus.CANCELLED || other.status == ClassStatus.CANCELLED
                || !date.equals(other.date)) {
            return false;
        }
        return time.isBefore(other.getEndTime()) && other.time.isBefore(getEndTime());
    }

    /**
     * Marks the class as cancelled.
     *
     * @throws IllegalStateException if it is already cancelled
     */
    public void cancel() {
        if (status == ClassStatus.CANCELLED) {
            throw new IllegalStateException("Class " + classId + " is already cancelled.");
        }
        status = ClassStatus.CANCELLED;
    }

    /**
     * Copies this class to another date as a new, active class without
     * bookings. Used to duplicate a class and to build weekly classes.
     *
     * @param newId   the ID of the copy (or {@link FileStorable#NEW_ID})
     * @param newDate the date of the copy
     * @return the copy
     */
    public ClassSession copyForDate(String newId, LocalDate newDate) {
        return new ClassSession(newId, title, instructorId, newDate, time, price, capacity, classroomNumber);
    }

    @Override
    public String toFileLine() {
        return DataFormat.join(classId, title, instructorId, DateUtil.format(date), DateUtil.format(time),
                DataFormat.formatMoney(price), capacity, bookedSeat, classroomNumber, status);
    }

    @Override
    public boolean matches(String keyword) {
        return Searchable.containsAny(keyword, classId, title.getDisplayName(), "room " + classroomNumber,
                DateUtil.format(date), DateUtil.format(time));
    }

    @Override
    public int compareTo(ClassSession other) {
        return ORDER.compare(this, other);
    }

    @Override
    public boolean equals(Object other) {
        return this == other || (other instanceof ClassSession c && classId.equals(c.classId));
    }

    @Override
    public int hashCode() {
        return classId.hashCode();
    }

    /** Text shown in combo boxes, e.g. "CL004 - Karate (13/06/2026 18:00)". */
    @Override
    public String toString() {
        return classId + " - " + title + " (" + DateUtil.format(date) + " " + DateUtil.format(time) + ")";
    }
}
