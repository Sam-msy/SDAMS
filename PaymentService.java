
package sdams.service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.model.Payment;
import sdams.model.enums.BookingStatus;
import sdams.model.enums.PaymentStatus;
import sdams.model.enums.SessionPhase;
import sdams.repository.BookingRepository;
import sdams.repository.ClassSessionRepository;
import sdams.repository.PaymentRepository;

/**
 * Handles student payment operations.
 *
 * Allows students to make payments for registered classes,
 * view payment history and search payment records.
 *
 * @author Shin Thant Naing (TP095262)
 */
public class PaymentService {

    private final PaymentRepository paymentRepo;
    private final BookingRepository bookingRepo;
    private final ClassSessionRepository classRepo;

    public PaymentService(BookingRepository bookingRepo,
            PaymentRepository paymentRepo) {

        this.bookingRepo = bookingRepo;
        this.paymentRepo = paymentRepo;
        this.classRepo = new ClassSessionRepository();
    }

    /**
     * Creates a payment for an existing student booking.
     */
    public Payment makePayment(String studentId, String bookingId,
            String paymentMethod) {

        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new IllegalArgumentException(
                    "Please select a payment method.");
        }

        Booking booking = bookingRepo.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Booking not found."));

        if (!booking.getStudentId().equals(studentId)) {
            throw new IllegalArgumentException(
                    "This booking does not belong to you.");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "You cannot pay for a cancelled booking.");
        }

        if (booking.getStatus() == BookingStatus.COMPLETED) {
            throw new IllegalArgumentException(
                    "You cannot pay for a completed booking.");
        }

        if (booking.getPaymentId() != null) {
            throw new IllegalArgumentException(
                    "This booking has already been paid.");
        }

        ClassSession classSession = classRepo.findById(
                booking.getClassId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Class not found."));

        if (classSession.getPhase() != SessionPhase.UPCOMING) {
            throw new IllegalArgumentException(
                "Payment is only allowed for upcoming classes.");
        }

        if (classSession.getPrice() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid class payment amount.");
        }

        LocalDate today = LocalDate.now();

        Payment payment = new Payment(
                paymentRepo.nextId(),
                studentId,
                booking.getClassId(),
                bookingId,
                classSession.getPrice(),
                today,
                today,
                PaymentStatus.PAID,
                paymentMethod
        );

        // Save the payment record.
        paymentRepo.add(payment);

        // Link the payment to the booking.
        booking.setPaymentId(payment.getId());

        try {
            bookingRepo.update(booking);
        } catch (sdams.exception.RecordNotFoundException ex) {

            // Remove the payment if the booking cannot be updated.
            try {
                paymentRepo.delete(payment.getId());
            } catch (sdams.exception.RecordNotFoundException deleteEx) {
                ex.addSuppressed(deleteEx);
            }

            throw new IllegalStateException(
                    "Could not update the booking payment information.", ex);
        }

        return payment;
    }

        /**
         * Completes an existing pending payment.
         */
    public Payment completePendingPayment(String studentId, String paymentId) {

        Payment payment = paymentRepo.findById(paymentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Payment record not found."));

        if (!payment.getStudentId().equals(studentId)) {
            throw new IllegalArgumentException(
                    "This payment does not belong to you.");
        }

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new IllegalArgumentException(
                "This payment is not pending.");
        }

        Booking booking = bookingRepo.findById(payment.getBookingId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Booking not found."));

        if (!booking.getStudentId().equals(studentId)) {
            throw new IllegalArgumentException(
                    "This booking does not belong to you.");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "You cannot complete payment for a cancelled booking.");
        }

        ClassSession classSession = classRepo.findById(payment.getClassId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Class not found."));

        if (classSession.getPhase() == SessionPhase.CANCELLED) {
            throw new IllegalArgumentException(
                    "You cannot complete payment for a cancelled class.");
        }

        if (!payment.getId().equals(booking.getPaymentId())) {
            throw new IllegalArgumentException(
                    "Payment and booking records do not match.");
        }
    

        if (!payment.completePayment(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Unable to complete this payment.");
        }

        try {
            paymentRepo.update(payment);
        } catch (sdams.exception.RecordNotFoundException ex) {
            throw new IllegalStateException(
                    "Could not update the payment record.", ex);
        }

        return payment;
    }

    /**
     * Returns all payment records belonging to a student.
     */

    public List<Payment> getPaymentsByStudent(String studentId) {

        return paymentRepo.findAll().stream()
                .filter(payment ->
                        payment.getStudentId().equals(studentId))
                .collect(Collectors.toList());
    }

    /**
     * Searches a student's payment records using a keyword.
     */
    public List<Payment> searchPayments(String studentId, String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return getPaymentsByStudent(studentId);
        }

        String searchText = keyword.trim().toLowerCase();

        return getPaymentsByStudent(studentId).stream()
                .filter(payment ->
                        payment.getId().toLowerCase().contains(searchText)
                        || payment.getClassId().toLowerCase().contains(searchText)
                        || payment.getBookingId().toLowerCase().contains(searchText)
                        || payment.getStatus().getDisplayName()
                                .toLowerCase().contains(searchText)
                        || (payment.getPaymentMethod() != null
                                && payment.getPaymentMethod().toLowerCase()
                                        .contains(searchText)))
                .collect(Collectors.toList());
    }
}
