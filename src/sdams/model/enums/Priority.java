package sdams.model.enums;

/**
 * Priority column of problem.txt (stored in lower case).
 *
 * @author Su Simin (TP095292)
 */
public enum Priority implements FileValue {
    LOW("low", "Low"),
    MEDIUM("medium", "Medium"),
    HIGH("high", "High");

    private final String fileValue;
    private final String displayName;

    Priority(String fileValue, String displayName) {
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
