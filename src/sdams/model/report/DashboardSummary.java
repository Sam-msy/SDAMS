package sdams.model.report;

import java.util.List;
import sdams.model.ClassSession;

/**
 * Figures shown on the Instructor home screen. Calculated on demand.
 *
 * @author Su Simin (TP095292)
 */
public class DashboardSummary {

    private final List<ClassSession> todaySessions;
    private final int upcomingWeekCount;
    private final int openProblemCount;
    private final double averageRating;
    private final int ratingCount;
    private final int studentsThisMonth;

    /**
     * @param todaySessions     today's classes, not cancelled
     * @param upcomingWeekCount upcoming classes in the next 7 days
     * @param openProblemCount  unresolved problems reported by the instructor
     * @param averageRating     overall average rating (0 if none)
     * @param ratingCount       number of ratings received
     * @param studentsThisMonth different students booked into this month's classes
     */
    public DashboardSummary(List<ClassSession> todaySessions, int upcomingWeekCount, int openProblemCount,
            double averageRating, int ratingCount, int studentsThisMonth) {
        this.todaySessions = List.copyOf(todaySessions);
        this.upcomingWeekCount = upcomingWeekCount;
        this.openProblemCount = openProblemCount;
        this.averageRating = averageRating;
        this.ratingCount = ratingCount;
        this.studentsThisMonth = studentsThisMonth;
    }

    public List<ClassSession> getTodaySessions() {
        return todaySessions;
    }

    public int getUpcomingWeekCount() {
        return upcomingWeekCount;
    }

    public int getOpenProblemCount() {
        return openProblemCount;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public int getRatingCount() {
        return ratingCount;
    }

    public int getStudentsThisMonth() {
        return studentsThisMonth;
    }
}
