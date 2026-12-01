package sdams.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.model.ClassSession;
import sdams.model.Instructor;
import sdams.model.Rating;
import sdams.model.enums.ClassStatus;
import sdams.model.enums.SessionPhase;
import sdams.model.report.ClassPerformance;
import sdams.model.report.DashboardSummary;
import sdams.model.report.RatingSummary;
import sdams.util.Constants;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * Builds the Instructor's dashboard figures, the class performance report and
 * the text reports that can be exported to a file.
 *
 * @author Su Simin (TP095292)
 */
public class InstructorReportService {

    private static final String LINE = "-".repeat(86);

    private final ClassScheduleService classService;
    private final InstructorRatingService ratingService;
    private final FacilityProblemService problemService;

    public InstructorReportService(ClassScheduleService classService, InstructorRatingService ratingService,
            FacilityProblemService problemService) {
        this.classService = classService;
        this.ratingService = ratingService;
        this.problemService = problemService;
    }

    /**
     * @param instructorId the instructor
     * @return the figures for the home screen
     */
    public DashboardSummary getDashboardSummary(String instructorId) {
        LocalDate today = LocalDate.now();
        List<ClassSession> sessions = classService.getSessions(instructorId);
        List<ClassSession> todaySessions = sessions.stream()
                .filter(s -> s.getDate().equals(today) && s.getStatus() != ClassStatus.CANCELLED)
                .toList();
        int upcomingWeek = (int) sessions.stream()
                .filter(s -> s.getPhase() == SessionPhase.UPCOMING)
                .filter(s -> !s.getDate().isAfter(today.plusDays(7)))
                .count();
        YearMonth thisMonth = YearMonth.from(today);
        Set<String> students = new HashSet<>();
        for (ClassSession session : sessions) {
            if (YearMonth.from(session.getDate()).equals(thisMonth) && session.getStatus() != ClassStatus.CANCELLED) {
                classService.getActiveBookings(session.getId()).forEach(b -> students.add(b.getStudentId()));
            }
        }
        RatingSummary ratings = ratingService.getSummary(instructorId);
        return new DashboardSummary(todaySessions, upcomingWeek, problemService.countOpenProblems(instructorId),
                ratings.getAverageScore(), ratings.getTotalRatings(), students.size());
    }

    /**
     * Calculates the fill rate and rating of every class (not cancelled)
     * within a date range.
     *
     * @param instructorId the instructor
     * @param from         first date included
     * @param to           last date included
     * @return one entry per class in date order
     * @throws ValidationException if a date is missing or the range is reversed
     */
    public List<ClassPerformance> getClassPerformance(String instructorId, LocalDate from, LocalDate to)
            throws ValidationException {
        if (from == null || to == null) {
            throw new ValidationException("from", "Please choose both a From and a To date.");
        }
        if (from.isAfter(to)) {
            throw new ValidationException("from", "The From date cannot be after the To date.");
        }
        Map<String, List<Rating>> ratingsByClass = ratingService.getRatings(instructorId).stream()
                .collect(Collectors.groupingBy(Rating::getClassId));
        List<ClassPerformance> result = new ArrayList<>();
        for (ClassSession session : classService.getSessions(instructorId)) {
            if (session.getStatus() != ClassStatus.CANCELLED
                    && !session.getDate().isBefore(from) && !session.getDate().isAfter(to)) {
                result.add(new ClassPerformance(session, ratingsByClass.getOrDefault(session.getId(), List.of())));
            }
        }
        return result;
    }

    /**
     * Writes the instructor's full schedule to a text file.
     *
     * @param instructor the instructor
     * @param target     the file to create or overwrite
     */
    public void exportSchedule(Instructor instructor, Path target) throws SdamsException {
        List<String> lines = header("Class Schedule", instructor);
        lines.add(String.format("%-6s %-10s %-10s %-13s %-5s %8s %10s  %s",
                "ID", "Class", "Date", "Time", "Room", "Booked", "Price", "Status"));
        lines.add(LINE);
        List<ClassSession> sessions = classService.getSessions(instructor.getId());
        for (ClassSession s : sessions) {
            lines.add(String.format(Locale.ROOT, "%-6s %-10s %-10s %-13s %-5d %4d/%-3d %10s  %s",
                    s.getId(), s.getTitle(), DateUtil.format(s.getDate()), s.getTimeRange(),
                    s.getClassroomNumber(), s.getBookedSeat(), s.getCapacity(),
                    DataFormat.formatPrice(s.getPrice()), s.getPhase().getDisplayName()));
        }
        lines.add(LINE);
        lines.add("Total classes: " + sessions.size());
        write(target, lines);
    }

    /**
     * Writes the instructor's rating statistics and every rating to a text file.
     *
     * @param instructor the instructor
     * @param target     the file to create or overwrite
     */
    public void exportRatingReport(Instructor instructor, Path target) throws SdamsException {
        RatingSummary summary = ratingService.getSummary(instructor.getId());
        List<String> lines = header("Instructor Rating Report", instructor);
        lines.add(String.format(Locale.ROOT, "Average rating: %.2f / 5   (%d ratings)",
                summary.getAverageScore(), summary.getTotalRatings()));
        for (int score = 5; score >= 1; score--) {
            lines.add(String.format(Locale.ROOT, "  %d star%s %-20s %3d  (%.0f%%)", score,
                    score == 1 ? " " : "s", "#".repeat((int) Math.round(summary.getPercentage(score) / 5)),
                    summary.getCount(score), summary.getPercentage(score)));
        }
        lines.add("");
        lines.add(String.format("%-10s %-6s %-6s %s", "Date", "Class", "Rating", "Comment"));
        lines.add(LINE);
        for (Rating r : ratingService.getRatings(instructor.getId())) {
            lines.add(String.format("%-10s %-6s %-6d %s", DateUtil.format(r.getRatingDate()), r.getClassId(),
                    r.getScore(), r.getComment()));
        }
        write(target, lines);
    }

    /**
     * Writes the class performance report of a date range to a text file.
     *
     * @param instructor the instructor
     * @param from       first date included
     * @param to         last date included
     * @param target     the file to create or overwrite
     */
    public void exportPerformanceReport(Instructor instructor, LocalDate from, LocalDate to, Path target)
            throws SdamsException {
        List<ClassPerformance> rows = getClassPerformance(instructor.getId(), from, to);
        List<String> lines = header("Class Performance Report", instructor);
        lines.add("Period: " + DateUtil.format(from) + " to " + DateUtil.format(to));
        lines.add("");
        lines.add(String.format("%-6s %-10s %-10s %-6s %8s %6s %8s %7s",
                "ID", "Class", "Date", "Time", "Booked", "Fill", "Ratings", "Average"));
        lines.add(LINE);
        for (ClassPerformance p : rows) {
            ClassSession s = p.getSession();
            lines.add(String.format(Locale.ROOT, "%-6s %-10s %-10s %-6s %4d/%-3d %5.0f%% %8d %7s",
                    s.getId(), s.getTitle(), DateUtil.format(s.getDate()), DateUtil.format(s.getTime()),
                    s.getBookedSeat(), s.getCapacity(), p.getFillRate(), p.getRatingCount(),
                    p.getRatingCount() > 0 ? String.format(Locale.ROOT, "%.1f", p.getAverageRating()) : "-"));
        }
        lines.add(LINE);
        lines.add("Classes in period: " + rows.size());
        write(target, lines);
    }

    private List<String> header(String title, Instructor instructor) {
        List<String> lines = new ArrayList<>();
        lines.add(Constants.APP_NAME);
        lines.add(title);
        lines.add("Instructor: " + instructor.getName() + " (" + instructor.getId() + "), "
                + instructor.getSpecialization());
        lines.add("Generated: " + DateUtil.format(LocalDate.now()));
        lines.add("");
        return lines;
    }

    private void write(Path target, List<String> lines) throws SdamsException {
        try {
            Files.write(target, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new SdamsException("The report could not be saved to " + target + ": " + e.getMessage(), e);
        }
    }
}
