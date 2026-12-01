package sdams.model.enums;

/**
 * Phase of a class worked out from its date, time and status. Never stored in a file.
 *
 * @author Su Simin (TP095292)
 */
public enum SessionPhase implements FileValue {
    UPCOMING("Upcoming", "Upcoming"),
    ONGOING("Ongoing", "Ongoing"),
    COMPLETED("Completed", "Completed"),
    CANCELLED("Cancelled", "Cancelled");

    private final String fileValue;
    private final String displayName;

    SessionPhase(String fileValue, String displayName) {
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
