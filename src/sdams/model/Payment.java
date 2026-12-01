package sdams.model;

import java.time.LocalDate;
import java.util.Objects;
import sdams.model.enums.PaymentStatus;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * PLACEHOLDER of the Student module's payment class (one line of payment.txt),
 * used only to refund paid bookings when a class is cancelled. Replace with
 * the Student module's class at integration.
 * <p>
 * File format:
 * {@code PaymentID|StudentID|ClassID|BookingID|Amount|BillingDate|PaymentDate|Status|PaymentMethod}
 *
 * @author Su Simin (TP095292) - placeholder for the Student module
 */
public class Payment implements FileStorable {

    private final String paymentId;
    private final String studentId;
    private final String classId;
    private final String bookingId;
    private final double amount;
    private final LocalDate billingDate;
    private final LocalDate paymentDate;
    private PaymentStatus status;
    private final String paymentMethod;

    /**
     * @param paymentDate null while the payment is pending
     */
    public Payment(String paymentId, String studentId, String classId, String bookingId, double amount,
            LocalDate billingDate, LocalDate paymentDate, PaymentStatus status, String paymentMethod) {
        this.paymentId = Objects.requireNonNull(paymentId);
        this.studentId = Objects.requireNonNull(studentId);
        this.classId = Objects.requireNonNull(classId);
        this.bookingId = Objects.requireNonNull(bookingId);
        this.amount = amount;
        this.billingDate = billingDate;
        this.paymentDate = paymentDate;
        this.status = Objects.requireNonNull(status);
        this.paymentMethod = paymentMethod;
    }

    @Override
    public String getId() {
        return paymentId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    /**
     * Marks a paid payment as refunded. A pending payment is left unchanged
     * because no money was taken.
     *
     * @return true if the payment was refunded
     */
    public boolean refund() {
        if (status != PaymentStatus.PAID) {
            return false;
        }
        status = PaymentStatus.REFUNDED;
        return true;
    }

    @Override
    public String toFileLine() {
        return DataFormat.join(paymentId, studentId, classId, bookingId, DataFormat.formatMoney(amount),
                DateUtil.format(billingDate), DateUtil.format(paymentDate), status, paymentMethod);
    }
}
