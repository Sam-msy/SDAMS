package sdams.model;

import java.time.LocalDate;
import java.util.Objects;
import sdams.model.enums.PaymentStatus;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * Represents a payment record for a student's class booking.
 *
 * Stores payment details including student, class, booking,
 * amount, billing date, payment date, status and payment method.
 *
 * Supports payment completion and refund operations.
 *
 * Payment records are stored in payment.txt.
 *
 * File format:
 * PaymentID|StudentID|ClassID|BookingID|Amount|BillingDate|PaymentDate|Status|PaymentMethod
 *
 * @author Shin Thant Naing (TP095262)
 * @author Su Simin (TP095292) - placeholder for the Student module
 */
public class Payment implements FileStorable {

    private final String paymentId;
    private final String studentId;
    private final String classId;
    private final String bookingId;
    private final double amount;
    private final LocalDate billingDate;
    private LocalDate paymentDate;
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

    public String getStudentId() {
        return studentId;
    }

    public String getClassId() {
        return classId;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDate getBillingDate() {
        return billingDate;
    }

    /** @return null while the payment is pending */
    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public String getPaymentMethod() {
        return paymentMethod;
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

    /**
    * Marks a pending payment as paid.
    *
    * @param date the date the payment is completed
    * @return true if the payment was completed
    */
    public boolean completePayment(LocalDate date) {
        if (status != PaymentStatus.PENDING) {
            return false;
        }

        this.paymentDate = Objects.requireNonNull(date);
        this.status = PaymentStatus.PAID;

        return true;
    }

    @Override
    public String toFileLine() {
        return DataFormat.join(paymentId, studentId, classId, bookingId, DataFormat.formatMoney(amount),
                DateUtil.format(billingDate), DateUtil.format(paymentDate), status, paymentMethod);
    }
}
