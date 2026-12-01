package sdams.exception;

/**
 * Base class of every business error in SDAMS.
 * <p>
 * It is a checked exception, so the compiler forces the GUI to handle each
 * error and show the user a clear message instead of crashing.
 *
 * @author Su Simin (TP095292)
 */
public class SdamsException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * @param message a full sentence the GUI can show as it is
     */
    public SdamsException(String message) {
        super(message);
    }

    /**
     * @param message a full sentence the GUI can show as it is
     * @param cause   the low-level error, kept for debugging
     */
    public SdamsException(String message, Throwable cause) {
        super(message, cause);
    }
}
