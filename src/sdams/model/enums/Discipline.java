package sdams.model.enums;

/**
 * Martial art of a class (the Title column of schedule.txt) and an instructor's specialization.
 *
 * @author Su Simin (TP095292) - shared enum, proposed for the common framework
 */
public enum Discipline implements FileValue {
    KARATE("Karate", "Karate"),
    TAEKWONDO("Taekwondo", "Taekwondo"),
    MUAY_THAI("Muay Thai", "Muay Thai"),
    JUDO("Judo", "Judo");

    private final String fileValue;
    private final String displayName;

    Discipline(String fileValue, String displayName) {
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
