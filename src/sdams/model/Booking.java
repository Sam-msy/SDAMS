package sdams.model;

import java.time.LocalDate;
import java.util.Objects;
import sdams.model.enums.BookingStatus;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * PLACEHOLDER of the Student module's booking class (one line of booking.txt).
 * Replace with the Student module's class at integration; the Instructor
 * module only calls getStudentId(), getClassId() and isActive().
 * <p>
 * File format: {@code BookingID|StudentID|ClassID|BookingDate|Status|PaymentID}
 *
 * @author Su Simin (TP095292) - placeholder for the Student module
 */
public class Booking implements FileStorable {

    private final String bookingId;
    private final String studentId;
    private final String classId;
    private final LocalDate bookingDate;
    private BookingStatus status;
    private final String paymentId;

    /**
     * @param paymentId the linked payment, or null if none
     */
    public Booking(String bookingId, String studentId, String classId, LocalDate bookingDate,
            BookingStatus status, String paymentId) {
        this.bookingId = Objects.requireNonNull(bookingId);
        this.studentId = Objects.requireNonNull(studentId);
        this.classId = Objects.requireNonNull(classId);
        this.bookingDate = Objects.requireNonNull(bookingDate);
        this.status = Objects.requireNonNull(status);
        this.paymentId = paymentId;
    }

    @Override
    public String getId() {
        return bookingId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getClassId() {
        return classId;
    }

    public BookingStatus getStatus() {
        return status;
    }

    /** @return the linked payment ID, or null */
    public String getPaymentId() {
        return paymentId;
    }

    /**
     * Booked, Rescheduled and Completed bookings hold (or held) a seat.
     *
     * @return false only for a cancelled booking
     */
    public boolean isActive() {
        return status != BookingStatus.CANCELLED;
    }

    /** Marks the booking as cancelled. */
    public void cancel() {
        status = BookingStatus.CANCELLED;
    }

    @Override
    public String toFileLine() {
        return DataFormat.join(bookingId, studentId, classId, DateUtil.format(bookingDate), status, paymentId);
    }
}
