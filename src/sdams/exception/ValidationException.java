package sdams.exception;

/**
 * Thrown when user input breaks a rule, e.g. an empty title or a fee of RM 0.
 * It remembers which field was wrong so the GUI can put the cursor there.
 *
 * @author Su Simin (TP095292)
 */
public class ValidationException extends SdamsException {

    private static final long serialVersionUID = 1L;

    private final String fieldName;

    /**
     * @param fieldName name of the wrong field, e.g. "capacity"
     * @param message   a full sentence naming the field and the rule
     */
    public ValidationException(String fieldName, String message) {
        super(message);
        this.fieldName = fieldName;
    }

    /**
     * @return the name of the field that failed validation
     */
    public String getFieldName() {
        return fieldName;
    }
}
