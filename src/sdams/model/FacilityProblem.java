package sdams.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import sdams.model.enums.Priority;
import sdams.model.enums.ProblemStatus;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * A facility problem reported by an instructor (one line of problem.txt).
 * The Instructor creates it; the Facilities Officer updates its status.
 * <p>
 * File format:
 * {@code ProblemID|Description|ReportedBy|Status|RecordedDate|UpdateDate|Priority|Location}
 * <br>Location is the classroom number.
 *
 * @author Su Simin (TP095292)
 */
public class FacilityProblem implements FileStorable, Searchable {

    private String problemId;
    private String description;
    private final String reportedBy;
    private final ProblemStatus status;
    private final LocalDate recordedDate;
    private LocalDate updateDate;
    private Priority priority;
    private int location;

    /**
     * Creates a new Open problem recorded today. Use
     * {@link FileStorable#NEW_ID} until the service assigns the real ID.
     *
     * @param location classroom number
     */
    public FacilityProblem(String problemId, String description, String reportedBy, Priority priority,
            int location) {
        this(problemId, description, reportedBy, ProblemStatus.OPEN, LocalDate.now(), LocalDate.now(),
                priority, location);
    }

    /**
     * Creates a problem with every field. Used when it is read from the file.
     */
    public FacilityProblem(String problemId, String description, String reportedBy, ProblemStatus status,
            LocalDate recordedDate, LocalDate updateDate, Priority priority, int location) {
        this.problemId = Objects.requireNonNull(problemId, "problemId");
        this.description = description == null ? "" : description;
        this.reportedBy = Objects.requireNonNull(reportedBy, "reportedBy");
        this.status = Objects.requireNonNull(status, "status");
        this.recordedDate = Objects.requireNonNull(recordedDate, "recordedDate");
        this.updateDate = updateDate == null ? recordedDate : updateDate;
        this.priority = Objects.requireNonNull(priority, "priority");
        this.location = location;
    }

    @Override
    public String getId() {
        return problemId;
    }

    public String getDescription() {
        return description;
    }

    public String getReportedBy() {
        return reportedBy;
    }

    public ProblemStatus getStatus() {
        return status;
    }

    public LocalDate getRecordedDate() {
        return recordedDate;
    }

    public LocalDate getUpdateDate() {
        return updateDate;
    }

    public Priority getPriority() {
        return priority;
    }

    /** @return the classroom number */
    public int getLocation() {
        return location;
    }

    /**
     * Gives a new problem its real ID. Allowed only once.
     *
     * @param newId the ID from the repository, e.g. PB016
     * @throws IllegalStateException if the problem already has an ID
     */
    public void assignId(String newId) {
        if (!NEW_ID.equals(problemId)) {
            throw new IllegalStateException("Problem " + problemId + " already has an ID.");
        }
        this.problemId = Objects.requireNonNull(newId, "newId");
    }

    /**
     * @return true until the Facilities Officer marks the problem Resolved
     */
    public boolean isOpen() {
        return status != ProblemStatus.RESOLVED;
    }

    /**
     * An instructor may change a problem only while it is Open and only if
     * they reported it.
     *
     * @param instructorId the instructor asking
     * @return true if edit and delete are allowed
     */
    public boolean isEditableBy(String instructorId) {
        return status == ProblemStatus.OPEN && reportedBy.equals(instructorId);
    }

    /**
     * Changes the details typed by the instructor and sets the update date to today.
     *
     * @throws IllegalStateException if the problem is no longer Open
     */
    public void updateDetails(String description, Priority priority, int location) {
        if (status != ProblemStatus.OPEN) {
            throw new IllegalStateException("Only Open problems can be changed.");
        }
        this.description = description == null ? "" : description;
        this.priority = Objects.requireNonNull(priority, "priority");
        this.location = location;
        this.updateDate = LocalDate.now();
    }

    /**
     * @return days since the problem was recorded
     */
    public long getAgeInDays() {
        return ChronoUnit.DAYS.between(recordedDate, LocalDate.now());
    }

    /**
     * @return days from recording to resolution, or null if not resolved yet
     */
    public Long getDaysToResolve() {
        return isOpen() ? null : ChronoUnit.DAYS.between(recordedDate, updateDate);
    }

    @Override
    public String toFileLine() {
        return DataFormat.join(problemId, description, reportedBy, status, DateUtil.format(recordedDate),
                DateUtil.format(updateDate), priority, location);
    }

    @Override
    public boolean matches(String keyword) {
        return Searchable.containsAny(keyword, problemId, description, status.getDisplayName(),
                priority.getDisplayName(), "room " + location, DateUtil.format(recordedDate));
    }

    @Override
    public boolean equals(Object other) {
        return this == other || (other instanceof FacilityProblem p && problemId.equals(p.problemId));
    }

    @Override
    public int hashCode() {
        return problemId.hashCode();
    }

    @Override
    public String toString() {
        return problemId + " - Room " + location + ": " + description;
    }
}
