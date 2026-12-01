package sdams.service;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;
import sdams.exception.ValidationException;
import sdams.model.ClassSession;
import sdams.model.Rating;
import sdams.model.report.RatingSummary;
import sdams.repository.ClassSessionRepository;
import sdams.repository.RatingRepository;
import sdams.service.criteria.RatingSearchCriteria;

/**
 * Business logic of the "View Instructor Rating" function: lists, searches
 * and summarises the ratings that students gave the instructor.
 *
 * @author Su Simin (TP095292)
 */
public class InstructorRatingService {

    /** Newest rating first. */
    private static final Comparator<Rating> NEWEST_FIRST =
            Comparator.comparing(Rating::getRatingDate).reversed()
                    .thenComparing(Rating::getId, Comparator.reverseOrder());

    private final RatingRepository ratingRepo;
    private final ClassSessionRepository classRepo;

    public InstructorRatingService(RatingRepository ratingRepo, ClassSessionRepository classRepo) {
        this.ratingRepo = ratingRepo;
        this.classRepo = classRepo;
    }

    /**
     * @param instructorId the instructor
     * @return every rating received, newest first
     */
    public List<Rating> getRatings(String instructorId) {
        return ratingRepo.findByInstructor(instructorId).stream().sorted(NEWEST_FIRST).toList();
    }

    /**
     * @param instructorId the instructor
     * @param criteria     class, score range, date range and comment keyword
     * @return matching ratings, newest first
     * @throws ValidationException if a range is reversed
     */
    public List<Rating> search(String instructorId, RatingSearchCriteria criteria)
            throws ValidationException {
        if (!criteria.isValidRange()) {
            throw new ValidationException("dateRange", "The From date cannot be after the To date.");
        }
        if (!criteria.isValidScoreRange()) {
            throw new ValidationException("score", "The minimum score cannot be higher than the maximum score.");
        }
        return getRatings(instructorId).stream().filter(criteria::matches).toList();
    }

    /**
     * @param instructorId the instructor
     * @return statistics of every rating received
     */
    public RatingSummary getSummary(String instructorId) {
        return new RatingSummary(getRatings(instructorId));
    }

    /**
     * @param instructorId the instructor
     * @param criteria     the filters
     * @return statistics of the matching ratings only
     */
    public RatingSummary getSummary(String instructorId, RatingSearchCriteria criteria)
            throws ValidationException {
        return new RatingSummary(search(instructorId, criteria));
    }

    /**
     * @param instructorId the instructor
     * @param year         a calendar year
     * @return average score per month of that year, only months with ratings, in month order
     */
    public Map<YearMonth, Double> getMonthlyAverages(String instructorId, int year) {
        return getRatings(instructorId).stream()
                .filter(r -> r.getRatingDate().getYear() == year)
                .collect(Collectors.groupingBy(r -> YearMonth.from(r.getRatingDate()), TreeMap::new,
                        Collectors.averagingInt(Rating::getScore)));
    }

    /**
     * Finds classes whose average rating is below a threshold, to show the
     * instructor what to improve.
     *
     * @param instructorId the instructor
     * @param threshold    e.g. 3.0
     * @return the classes concerned, lowest average first
     */
    public List<ClassSession> getLowRatedSessions(String instructorId, double threshold) {
        Map<String, Double> averages = getSummary(instructorId).getAverageByClass();
        Map<String, ClassSession> classes = classesById();
        List<ClassSession> result = new ArrayList<>();
        averages.forEach((classId, average) -> {
            if (average < threshold && classes.containsKey(classId)) {
                result.add(classes.get(classId));
            }
        });
        result.sort(Comparator.comparing(s -> averages.get(s.getId())));
        return result;
    }

    /**
     * @param instructorId the instructor
     * @return the instructor's classes that received at least one rating, newest first
     */
    public List<ClassSession> getRatedSessions(String instructorId) {
        Map<String, ClassSession> classes = classesById();
        return getRatings(instructorId).stream().map(Rating::getClassId).distinct()
                .map(classes::get).filter(Objects::nonNull)
                .sorted(Comparator.reverseOrder()).toList();
    }

    private Map<String, ClassSession> classesById() {
        return classRepo.findAll().stream()
                .collect(Collectors.toMap(ClassSession::getId, c -> c, (a, b) -> a));
    }
}
