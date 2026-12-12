
package sdams.service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.model.Rating;
import sdams.model.enums.BookingStatus;
import sdams.model.enums.SessionPhase;
import sdams.repository.BookingRepository;
import sdams.repository.ClassSessionRepository;
import sdams.repository.RatingRepository;

/**
 * Handles student instructor rating operations.
 *
 * Allows students to submit ratings for completed classes
 * and view their previously submitted ratings.
 *
 * @author Shin Thant Naing (TP095262)
 */
public class StudentRatingService {

    private final RatingRepository ratingRepo;
    private final BookingRepository bookingRepo;
    private final ClassSessionRepository classRepo;

    public StudentRatingService(
            RatingRepository ratingRepo,
            BookingRepository bookingRepo,
            ClassSessionRepository classRepo) {

        this.ratingRepo = ratingRepo;
        this.bookingRepo = bookingRepo;
        this.classRepo = classRepo;
    }

    /**
     * Adds a rating for a completed class.
     */
    public Rating addRating(
            String studentId,
            String bookingId,
            int score,
            String comment) {

        if (score < 1 || score > 5) {
            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5.");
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
                    "You cannot rate a cancelled booking.");
        }

        ClassSession classSession = classRepo.findById(
                booking.getClassId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Class not found."));

        if (classSession.getPhase() != SessionPhase.COMPLETED) {
            throw new IllegalArgumentException(
                    "You can only rate classes that have been completed.");
        }

        boolean alreadyRated = ratingRepo.findAll().stream()
                .anyMatch(rating ->
                        rating.getStudentId().equals(studentId)
                        && rating.getClassId().equals(classSession.getId()));

        if (alreadyRated) {
            throw new IllegalArgumentException(
                    "You have already rated this class.");
        }

        Rating rating = new Rating(
                ratingRepo.nextId(),
                studentId,
                classSession.getInstructorId(),
                classSession.getId(),
                score,
                comment,
                LocalDate.now()
        );

        ratingRepo.add(rating);

        return rating;
    }

    /**
     * Returns all ratings submitted by a student,
     * with the newest ratings displayed first.
     */
    public List<Rating> getRatingsByStudent(String studentId) {

        return ratingRepo.findAll().stream()
                .filter(rating ->
                        rating.getStudentId().equals(studentId))
                .sorted(Comparator.comparing(Rating::getRatingDate)
                        .reversed())
                .collect(Collectors.toList());
    }
}
