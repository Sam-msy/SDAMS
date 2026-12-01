package sdams.model.enums;

/**
 * An enum whose value is written to a text file with a fixed spelling,
 * e.g. {@code Muay Thai} or {@code M}. Lets one helper read and write every
 * enum in the format agreed by the team.
 *
 * @author Su Simin (TP095292) - shared interface, proposed for the common framework
 */
public interface FileValue {

    /**
     * @return the exact text stored in the file
     */
    String getFileValue();

    /**
     * @return the readable name shown in the GUI
     */
    String getDisplayName();
}
