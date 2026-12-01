package sdams.model.enums;

/**
 * Status column of payment.txt (owned by the Student module).
 *
 * @author Su Simin (TP095292) - shared enum, proposed for the common framework
 */
public enum PaymentStatus implements FileValue {
    PAID("Paid", "Paid"),
    PENDING("Pending", "Pending"),
    REFUNDED("Refunded", "Refunded");

    private final String fileValue;
    private final String displayName;

    PaymentStatus(String fileValue, String displayName) {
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
