package sdams.exception;

/**
 * Thrown when an action is blocked by a business rule, e.g. editing a class
 * that has already finished or deleting a problem that is being repaired.
 *
 * @author Su Simin (TP095292)
 */
public class ActionNotAllowedException extends SdamsException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message why the action is not allowed
     */
    public ActionNotAllowedException(String message) {
        super(message);
    }
}
