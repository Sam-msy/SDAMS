package sdams.service.criteria;

import sdams.model.Rating;

/**
 * Filters for the rating search. The keyword is searched in the comment and
 * the date range applies to the rating date.
 *
 * @author Su Simin (TP095292)
 */
public class RatingSearchCriteria extends DateRangeCriteria<Rating> {

    private String classId;
    private int minScore = 1;
    private int maxScore = 5;

    /** @param classId required class, or null for any */
    public void setClassId(String classId) {
        this.classId = classId;
    }

    /**
     * @param min lowest score included (1 to 5)
     * @param max highest score included (1 to 5)
     */
    public void setScoreRange(int min, int max) {
        this.minScore = min;
        this.maxScore = max;
    }

    /**
     * @return false if the minimum score is above the maximum
     */
    public boolean isValidScoreRange() {
        return minScore >= 1 && maxScore <= 5 && minScore <= maxScore;
    }

    @Override
    public boolean matches(Rating item) {
        return containsKeyword(item.getComment())
                && inRange(item.getRatingDate())
                && (classId == null || classId.equals(item.getClassId()))
                && item.getScore() >= minScore && item.getScore() <= maxScore;
    }
}
