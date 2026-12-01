package sdams.model.enums;

/**
 * Status column of booking.txt (owned by the Student module).
 *
 * @author Su Simin (TP095292) - shared enum, proposed for the common framework
 */
public enum BookingStatus implements FileValue {
    BOOKED("Booked", "Booked"),
    RESCHEDULED("Rescheduled", "Rescheduled"),
    CANCELLED("Cancelled", "Cancelled"),
    COMPLETED("Completed", "Completed");

    private final String fileValue;
    private final String displayName;

    BookingStatus(String fileValue, String displayName) {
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
