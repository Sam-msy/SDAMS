package sdams.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import sdams.model.Booking;
import sdams.model.Payment;
import sdams.repository.BookingRepository;
import sdams.repository.PaymentRepository;

/**
 * PLACEHOLDER of the Student module's booking service. It shows how the Student
 * module reacts when the Instructor cancels a class: every active booking is
 * cancelled and its paid payment is marked Refunded. Replace with the Student
 * module's class at integration (it must implement
 * {@link ClassCancellationListener}).
 *
 * @author Su Simin (TP095292) - placeholder for the Student module
 */
public class BookingService implements ClassCancellationListener {

    private final BookingRepository bookingRepo;
    private final PaymentRepository paymentRepo;

    public BookingService(BookingRepository bookingRepo, PaymentRepository paymentRepo) {
        this.bookingRepo = bookingRepo;
        this.paymentRepo = paymentRepo;
    }

    @Override
    public int onClassCancelled(String classId) {
        List<Booking> bookings = bookingRepo.findAll();
        Set<String> paymentIds = new HashSet<>();
        int cancelled = 0;
        for (Booking booking : bookings) {
            if (booking.getClassId().equals(classId) && booking.isActive()) {
                booking.cancel();
                if (booking.getPaymentId() != null) {
                    paymentIds.add(booking.getPaymentId());
                }
                cancelled++;
            }
        }
        if (cancelled > 0) {
            bookingRepo.saveAll(bookings);
            List<Payment> payments = paymentRepo.findAll();
            payments.stream().filter(p -> paymentIds.contains(p.getId())).forEach(Payment::refund);
            paymentRepo.saveAll(payments);
        }
        return cancelled;
    }
}
