package sdams.model.report;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import sdams.model.Rating;

/**
 * Statistics calculated from a list of ratings: average, count and how many
 * ratings gave each score. Calculated on demand and never stored.
 *
 * @author Su Simin (TP095292)
 */
public class RatingSummary {

    private final int totalRatings;
    private final double averageScore;
    private final int[] distribution = new int[5];
    private final Map<String, Double> averageByClass;

    /**
     * @param ratings the ratings to summarise (may be empty)
     */
    public RatingSummary(List<Rating> ratings) {
        totalRatings = ratings.size();
        Map<String, List<Integer>> scoresByClass = new LinkedHashMap<>();
        int sum = 0;
        for (Rating rating : ratings) {
            sum += rating.getScore();
            distribution[rating.getScore() - 1]++;
            scoresByClass.computeIfAbsent(rating.getClassId(), id -> new ArrayList<>())
                    .add(rating.getScore());
        }
        averageScore = totalRatings == 0 ? 0 : (double) sum / totalRatings;
        Map<String, Double> averages = new LinkedHashMap<>();
        scoresByClass.forEach((classId, scores) -> averages.put(classId,
                scores.stream().mapToInt(Integer::intValue).average().orElse(0)));
        averageByClass = Collections.unmodifiableMap(averages);
    }

    /** @return the number of ratings */
    public int getTotalRatings() {
        return totalRatings;
    }

    /** @return the mean score, or 0 when there are no ratings */
    public double getAverageScore() {
        return averageScore;
    }

    /**
     * @param score 1 to 5
     * @return how many ratings gave this score (0 for an invalid score)
     */
    public int getCount(int score) {
        return score >= 1 && score <= 5 ? distribution[score - 1] : 0;
    }

    /**
     * @param score 1 to 5
     * @return the share of ratings with this score, 0 to 100
     */
    public double getPercentage(int score) {
        return totalRatings == 0 ? 0 : getCount(score) * 100.0 / totalRatings;
    }

    /** @return average score per class ID (read-only) */
    public Map<String, Double> getAverageByClass() {
        return averageByClass;
    }
}
