package sdams.util;

import java.util.regex.Pattern;
import sdams.exception.ValidationException;

/**
 * Input checks shared by every form. Each method either returns the cleaned
 * value or throws a {@link ValidationException} that names the field, so the
 * GUI can show one consistent message and focus the wrong field.
 *
 * @author Su Simin (TP095292) - shared helper, proposed for the common framework
 */
public final class Validator {

    /** Contact number: 11 digits without spaces, e.g. 01234596879. */
    public static final Pattern CONTACT = Pattern.compile("^\\d{11}$");

    /** Money with up to two decimals, e.g. 50, 50.5, 50.50. */
    private static final Pattern MONEY = Pattern.compile("^\\d{1,6}(\\.\\d{1,2})?$");

    private Validator() {
        // static helpers only
    }

    /**
     * Checks a required text field.
     *
     * @param field     field name used to focus the component
     * @param label     name shown to the user
     * @param value     the typed text
     * @param maxLength maximum number of characters
     * @return the trimmed text, line breaks replaced by spaces
     * @throws ValidationException if empty, "null", too long or containing '|'
     */
    public static String requireText(String field, String label, String value, int maxLength)
            throws ValidationException {
        String text = value == null ? "" : value.replace("\r", " ").replace("\n", " ").trim();
        if (text.isEmpty()) {
            throw new ValidationException(field, label + " is required.");
        }
        if (text.equalsIgnoreCase(DataFormat.NULL)) {
            throw new ValidationException(field, label + " cannot be the word \"null\".");
        }
        if (text.length() > maxLength) {
            throw new ValidationException(field, label + " must be at most " + maxLength
                    + " characters (currently " + text.length() + ").");
        }
        if (text.contains(DataFormat.DELIMITER)) {
            throw new ValidationException(field, label + " cannot contain the '|' character.");
        }
        return text;
    }

    /**
     * Checks that a text has a minimum length.
     *
     * @throws ValidationException if the text is shorter than {@code minLength}
     */
    public static String requireMinLength(String field, String label, String text, int minLength)
            throws ValidationException {
        if (text.length() < minLength) {
            throw new ValidationException(field,
                    label + " must be at least " + minLength + " characters long.");
        }
        return text;
    }

    /**
     * Checks that a whole number lies within a range.
     *
     * @throws ValidationException if outside {@code min..max}
     */
    public static int requireRange(String field, String label, int value, int min, int max)
            throws ValidationException {
        if (value < min || value > max) {
            throw new ValidationException(field,
                    label + " must be a whole number between " + min + " and " + max + ".");
        }
        return value;
    }

    /**
     * Parses an amount of money typed by the user.
     *
     * @param text the typed text, e.g. "50", "49.90" or "RM49.90"
     * @param min  smallest allowed amount
     * @param max  largest allowed amount
     * @return the amount
     * @throws ValidationException if not a number with up to 2 decimals or out of range
     */
    public static double parseMoney(String field, String label, String text, double min, double max)
            throws ValidationException {
        String value = text == null ? "" : text.trim();
        if (value.regionMatches(true, 0, "RM", 0, 2)) {
            value = value.substring(2).trim();
        }
        if (value.isEmpty()) {
            throw new ValidationException(field, label + " is required.");
        }
        if (!MONEY.matcher(value).matches()) {
            throw new ValidationException(field,
                    label + " must be a number with at most 2 decimal places, e.g. 50 or 49.90.");
        }
        double amount = Double.parseDouble(value);
        if (amount < min || amount > max) {
            throw new ValidationException(field, label + " must be between "
                    + DataFormat.formatPrice(min) + " and " + DataFormat.formatPrice(max) + ".");
        }
        return amount;
    }

    /**
     * Checks that something was selected in a combo box.
     *
     * @return the selected value
     * @throws ValidationException if nothing is selected
     */
    public static <T> T requireSelection(String field, String label, T value) throws ValidationException {
        if (value == null) {
            throw new ValidationException(field, "Please select a " + label + ".");
        }
        return value;
    }
}
