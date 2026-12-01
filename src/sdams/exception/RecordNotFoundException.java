package sdams.exception;

/**
 * Thrown when a record with the given ID no longer exists in its data file.
 *
 * @author Su Simin (TP095292)
 */
public class RecordNotFoundException extends SdamsException {

    private static final long serialVersionUID = 1L;

    /**
     * @param id the ID that was not found
     */
    public RecordNotFoundException(String id) {
        super("Record " + id + " was not found. It may have been removed by another user.");
    }
}
