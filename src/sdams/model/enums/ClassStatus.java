package sdams.model.enums;

/**
 * Status column of schedule.txt. A finished class stays Active; see {@link SessionPhase}.
 *
 * @author Su Simin (TP095292)
 */
public enum ClassStatus implements FileValue {
    ACTIVE("Active", "Active"),
    CANCELLED("Cancelled", "Cancelled");

    private final String fileValue;
    private final String displayName;

    ClassStatus(String fileValue, String displayName) {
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
