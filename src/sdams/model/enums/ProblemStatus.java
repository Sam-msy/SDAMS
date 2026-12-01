package sdams.model.enums;

/**
 * Status column of problem.txt. Instructors create Open problems; the Facilities Officer moves them on.
 *
 * @author Su Simin (TP095292)
 */
public enum ProblemStatus implements FileValue {
    OPEN("Open", "Open"),
    IN_PROGRESS("In Progress", "In Progress"),
    RESOLVED("Resolved", "Resolved");

    private final String fileValue;
    private final String displayName;

    ProblemStatus(String fileValue, String displayName) {
        this.fileValue = fileValue;
        this.displayName = displayName;
    }

    @Override
    public String getFileValue() {
        return fileValue;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the display name so that combo boxes and tables show readable text.
     */
    @Override
    public String toString() {
        return displayName;
    }
}
