
package sdams.model;

import java.time.LocalDate;
import java.util.Objects;
import sdams.model.enums.BookingStatus;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * Represents a student's class booking.
 *
 * Stores the booking details, linked payment information and booking status.
 * Supports cancellation, rescheduling and payment linking.
 *
 * File format:
 * BookingID|StudentID|ClassID|BookingDate|Status|PaymentID
 *
 * @author Shin Thant Naing (TP095262)
 */
public class Booking implements FileStorable {

    private final String bookingId;
    private final String studentId;
    private String classId;
    private final LocalDate bookingDate;
    private BookingStatus status;
    private String paymentId;

    /**
     * Creates a booking with the specified details.
     *
     * @param bookingId unique booking ID
     * @param studentId ID of the student making the booking
     * @param classId ID of the booked class
     * @param bookingDate date the booking was created
     * @param status current booking status
     * @param paymentId linked payment ID, or null if none
     */
    public Booking(String bookingId, String studentId, String classId,
            LocalDate bookingDate, BookingStatus status, String paymentId) {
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

    /**
     * Returns the linked payment ID.
     *
     * @return payment ID, or null if no payment is linked
     */
    public String getPaymentId() {
        return paymentId;
    }

    /**
     * Links a payment to this booking.
     *
     * @param paymentId ID of the payment to link
     */
    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    /**
     * Booked, Rescheduled and Completed bookings hold (or held) a seat.
     *
     * @return false only for a cancelled booking
     */
    public boolean isActive() {
        return status != BookingStatus.CANCELLED;
    }

    /**
     * Marks this booking as cancelled.
     */
    public void cancel() {
        status = BookingStatus.CANCELLED;
    }

    /**
     * Changes the class associated with this booking and updates its status.
     *
     * @param newClassId ID of the new class
     */
    public void reschedule(String newClassId) {
        this.classId = Objects.requireNonNull(newClassId);
        this.status = BookingStatus.RESCHEDULED;
    }

    @Override
    public String toFileLine() {
        return DataFormat.join(
                bookingId,
                studentId,
                classId,
                DateUtil.format(bookingDate),
                status,
                paymentId
        );
    }
}
