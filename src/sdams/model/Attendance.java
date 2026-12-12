package sdams.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;
import sdams.model.enums.AttendanceStatus;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * One line of attendance.txt: whether one booked student attended one class.
 *
 * <p>File format:
 * {@code AttendanceID|BookingID|StudentID|ClassID|Status|Date|MarkedBy|MarkedTime|Remark}.
 * {@code Date} is the date of the class; {@code MarkedBy} is the attendance officer's staff ID and
 * {@code MarkedTime} the time of day the record was last saved.
 *
 * <p>Everything except the status, the remark and who marked it is fixed once the record exists:
 * a record always describes the same booking.
 *
 * @author Attendance Officer module
 */
public class Attendance implements FileStorable, Searchable, Comparable<Attendance> {

    /** Longest remark that is accepted. */
    public static final int MAX_REMARK_LENGTH = 100;

    private final String id;
    private final String bookingId;
    private final String studentId;
    private final String classId;
    private final LocalDate date;
    private AttendanceStatus status;
    private String markedBy;
    private LocalTime markedTime;
    private String remark;

    /**
     * @param remark an optional note, or null
     */
    public Attendance(String id, String bookingId, String studentId, String classId, AttendanceStatus status,
            LocalDate date, String markedBy, LocalTime markedTime, String remark) {
        this.id = Objects.requireNonNull(id, "id");
        this.bookingId = Objects.requireNonNull(bookingId, "bookingId");
        this.studentId = Objects.requireNonNull(studentId, "studentId");
        this.classId = Objects.requireNonNull(classId, "classId");
        this.status = Objects.requireNonNull(status, "status");
        this.date = Objects.requireNonNull(date, "date");
        this.markedBy = Objects.requireNonNull(markedBy, "markedBy");
        this.markedTime = Objects.requireNonNull(markedTime, "markedTime");
        this.remark = remark;
    }

    @Override
    public String getId() {
        return id;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getClassId() {
        return classId;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    /** @return the date of the class */
    public LocalDate getDate() {
        return date;
    }

    public String getMarkedBy() {
        return markedBy;
    }

    public LocalTime getMarkedTime() {
        return markedTime;
    }

    /** @return the note, or null if there is none */
    public String getRemark() {
        return remark;
    }

    /**
     * Changes the outcome and remembers who changed it and when.
     *
     * @param remark an optional note, or null
     */
    public void change(AttendanceStatus newStatus, String remark, String officerId, LocalTime time) {
        this.status = Objects.requireNonNull(newStatus, "status");
        this.remark = remark;
        this.markedBy = Objects.requireNonNull(officerId, "officerId");
        this.markedTime = Objects.requireNonNull(time, "time");
    }

    @Override
    public String toFileLine() {
        return DataFormat.join(id, bookingId, studentId, classId, status, DateUtil.format(date),
                markedBy, DateUtil.format(markedTime), remark);
    }

    @Override
    public boolean matches(String keyword) {
        return Searchable.containsAny(keyword, id, bookingId, studentId, classId, status, markedBy, remark);
    }

    /** Oldest class first; the same day is ordered by the time it was marked, then by ID. */
    @Override
    public int compareTo(Attendance other) {
        int byDate = date.compareTo(other.date);
        if (byDate != 0) {
            return byDate;
        }
        int byTime = markedTime.compareTo(other.markedTime);
        return byTime != 0 ? byTime : id.compareTo(other.id);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Attendance && id.equals(((Attendance) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return id + " " + studentId + " " + classId + " " + status;
    }
}
