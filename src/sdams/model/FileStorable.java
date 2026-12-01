package sdams.model;

/**
 * Anything that is saved as one line of a text file.
 * <p>
 * The generic {@code FileRepository} only needs these two methods to store
 * any kind of record, so every entity stays independent of file handling.
 *
 * @author Su Simin (TP095292) - shared interface, proposed for the common framework
 */
public interface FileStorable {

    /** Temporary ID of a record that has not been saved yet. */
    String NEW_ID = "NEW";

    /**
     * @return the unique ID, e.g. CL0001
     */
    String getId();

    /**
     * @return the record as one pipe-separated line, without a line break
     */
    String toFileLine();
}
