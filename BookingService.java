
package sdams.service;

/**
 * This service handles the business logic for student class bookings.
 *
 * It allows students to book, cancel and reschedule classes while
 * checking class availability, duplicate bookings and schedule conflicts.
 * It also handles booking cancellations when a class is cancelled.
 *
 * Student module contributions:
 * @author Shin Thant Naing(TP095262)
 */

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.model.Payment;
import sdams.model.enums.BookingStatus;
import sdams.model.enums.SessionPhase;
import sdams.repository.BookingRepository;
import sdams.repository.ClassSessionRepository;
import sdams.repository.PaymentRepository;

public class BookingService implements ClassCancellationListener {

    private final BookingRepository bookingRepo;
    private final PaymentRepository paymentRepo;
    private final ClassSessionRepository classRepo;

    public BookingService(BookingRepository bookingRepo, PaymentRepository paymentRepo) {
        this.bookingRepo = bookingRepo;
        this.paymentRepo = paymentRepo;
        this.classRepo = new ClassSessionRepository();
    }

    public Booking bookClass(String studentId, String classId) {

        ClassSession selectedClass = classRepo.findById(classId)
                .orElseThrow(() -> new IllegalArgumentException("Class not found."));

        if (selectedClass.getPhase() != SessionPhase.UPCOMING) {
            throw new IllegalArgumentException("This class is no longer available.");
        }

        if (selectedClass.getAvailableSeats() <= 0) {
            throw new IllegalArgumentException("Sorry, this class is full.");
        }

        List<Booking> bookings = bookingRepo.findAll();

        for (Booking booking : bookings) {

            if (!booking.getStudentId().equals(studentId) || !booking.isActive()) {
                continue;
            }

            if (booking.getClassId().equals(classId)) {
                throw new IllegalArgumentException("You have already booked this class.");
            }

            ClassSession existingClass = classRepo.findById(booking.getClassId()).orElse(null);

            if (existingClass != null && selectedClass.overlapsWith(existingClass)) {
                throw new IllegalArgumentException(
                        "You already have another class at the same time.");
            }
        }

        Booking newBooking = new Booking(
                bookingRepo.nextId(),
                studentId,
                classId,
                LocalDate.now(),
                BookingStatus.BOOKED,
                null
        );

        bookingRepo.add(newBooking);

        selectedClass.setBookedSeat(selectedClass.getBookedSeat() + 1);
        try {
    classRepo.update(selectedClass);
            } catch (sdams.exception.RecordNotFoundException ex) {
            throw new IllegalStateException("Could not update class seats.", ex);
}

        return newBooking;
    }


    public void cancelBooking(String studentId, String bookingId) {

        List<Booking> bookings = bookingRepo.findAll();
        Booking selectedBooking = null;

        for (Booking booking : bookings) {

            if (booking.getId().equals(bookingId)
                    && booking.getStudentId().equals(studentId)) {

                selectedBooking = booking;
                break;
            }
        }

        if (selectedBooking == null) {
            throw new IllegalArgumentException("Booking not found.");
        }

        if (!selectedBooking.isActive()) {
            throw new IllegalArgumentException("This booking is already cancelled.");
        }

        ClassSession classSession = classRepo.findById(
                selectedBooking.getClassId()).orElse(null);

        if (classSession == null) {
            throw new IllegalArgumentException("Class information not found.");
        }

        if (classSession.getPhase() != SessionPhase.UPCOMING) {
            throw new IllegalArgumentException(
                    "You can only cancel a booking before the class starts.");
        }

        if (classSession.getBookedSeat() <= 0) {
            throw new IllegalStateException("Invalid booked-seat count.");
        }

        selectedBooking.cancel();
        bookingRepo.saveAll(bookings);

        classSession.setBookedSeat(classSession.getBookedSeat() - 1);

        try {
            classRepo.update(classSession);
        } catch (sdams.exception.RecordNotFoundException ex) {
            throw new IllegalStateException("Could not update class seats.", ex);
        }
    }

    public void rescheduleBooking(String studentId, String bookingId,
        String newClassId) {

    List<Booking> bookings = bookingRepo.findAll();
    Booking selectedBooking = null;

    // Find the student's booking
    for (Booking booking : bookings) {

        if (booking.getId().equals(bookingId)
                && booking.getStudentId().equals(studentId)) {

            selectedBooking = booking;
            break;
        }
    }

    if (selectedBooking == null) {
        throw new IllegalArgumentException("Booking not found.");
    }

    if (!selectedBooking.isActive()) {
        throw new IllegalArgumentException(
                "You cannot reschedule a cancelled booking.");
    }

    if (selectedBooking.getStatus() == BookingStatus.COMPLETED) {
    throw new IllegalArgumentException(
            "You cannot reschedule a completed booking.");
}

    if (selectedBooking.getClassId().equals(newClassId)) {
        throw new IllegalArgumentException(
                "You are already booked for this class.");
    }

    // Get the old and new classes
    ClassSession oldClass = classRepo.findById(
            selectedBooking.getClassId()).orElse(null);

    ClassSession newClass = classRepo.findById(newClassId).orElse(null);

    if (oldClass == null || newClass == null) {
        throw new IllegalArgumentException("Class information not found.");
    }

    if (oldClass.getPhase() != SessionPhase.UPCOMING
            || newClass.getPhase() != SessionPhase.UPCOMING) {

        throw new IllegalArgumentException(
                "Both classes must be upcoming.");
    }

    if (newClass.getAvailableSeats() <= 0) {
        throw new IllegalArgumentException(
                "The selected class is full.");
    }

    if (oldClass.getBookedSeat() <= 0) {
        throw new IllegalStateException("Invalid booked-seat count.");
    }

    // Check for duplicate bookings and overlapping classes
    for (Booking booking : bookings) {

        if (!booking.getStudentId().equals(studentId)
                || !booking.isActive()
                || booking.getId().equals(bookingId)) {
            continue;
        }

        if (booking.getClassId().equals(newClassId)) {
            throw new IllegalArgumentException(
                    "You have already booked this class.");
        }

        ClassSession existingClass = classRepo.findById(
                booking.getClassId()).orElse(null);

        if (existingClass != null
                && newClass.overlapsWith(existingClass)) {

            throw new IllegalArgumentException(
                    "You already have another class at the same time.");
        }
    }

    // Update the seat counts
    oldClass.setBookedSeat(oldClass.getBookedSeat() - 1);
    newClass.setBookedSeat(newClass.getBookedSeat() + 1);

    try {
        classRepo.update(oldClass);
        classRepo.update(newClass);

    } catch (sdams.exception.RecordNotFoundException ex) {
        throw new IllegalStateException(
                "Could not update class seat availability.", ex);
    }

    // Update the booking
    selectedBooking.reschedule(newClassId);
    bookingRepo.saveAll(bookings);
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

            payments.stream()
                    .filter(p -> paymentIds.contains(p.getId()))
                    .forEach(Payment::refund);

            paymentRepo.saveAll(payments);
        }

        return cancelled;
    }
}
