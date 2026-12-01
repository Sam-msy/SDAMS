package sdams.model.report;

import java.util.List;
import sdams.model.ClassSession;
import sdams.model.Rating;

/**
 * Performance figures of one class: how full it was and how it was rated.
 * Calculated on demand and never stored.
 *
 * @author Su Simin (TP095292)
 */
public class ClassPerformance {

    private final ClassSession session;
    private final int ratingCount;
    private final double averageRating;

    /**
     * @param session the class
     * @param ratings ratings of this class
     */
    public ClassPerformance(ClassSession session, List<Rating> ratings) {
        this.session = session;
        this.ratingCount = ratings.size();
        this.averageRating = ratings.stream().mapToInt(Rating::getScore).average().orElse(0);
    }

    public ClassSession getSession() {
        return session;
    }

    public int getRatingCount() {
        return ratingCount;
    }

    /** @return booked seats as a share of capacity, 0 to 100 */
    public double getFillRate() {
        return session.getBookedSeat() * 100.0 / session.getCapacity();
    }

    /** @return the mean rating, or 0 when nobody rated the class */
    public double getAverageRating() {
        return averageRating;
    }
}
