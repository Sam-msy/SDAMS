package sdams.util;

import java.util.Locale;
import java.util.StringJoiner;
import sdams.model.enums.FileValue;

/**
 * Converts values to and from one line of a pipe-separated text file, in the
 * format agreed by the team: fields separated by {@code |}, a missing value
 * written as {@code null}, enums written with their agreed spelling.
 *
 * @author Su Simin (TP095292) - shared helper, proposed for the common framework
 */
public final class DataFormat {

    /** Field separator used in every data file. */
    public static final String DELIMITER = "|";

    /** Text stored for a missing value. */
    public static final String NULL = "null";

    private DataFormat() {
        // static helpers only
    }

    /**
     * Joins values into one file line.
     *
     * @param values the fields in file order
     * @return the line without a line break
     */
    public static String join(Object... values) {
        StringJoiner joiner = new StringJoiner(DELIMITER);
        for (Object value : values) {
            joiner.add(clean(value));
        }
        return joiner.toString();
    }

    /**
     * Makes one field safe to store: a missing or blank value becomes "null",
     * an enum becomes its agreed spelling, and the delimiter and line breaks
     * are removed so that one record can never break the file layout.
     *
     * @param value any value
     * @return the text to write
     */
    public static String clean(Object value) {
        if (value == null) {
            return NULL;
        }
        String text = (value instanceof FileValue f) ? f.getFileValue() : value.toString();
        text = text.replace(DELIMITER, "/").replace("\r", " ").replace("\n", " ").trim();
        return text.isEmpty() ? NULL : text;
    }

    /**
     * Splits a file line into fields, keeping empty trailing fields.
     *
     * @param line one line of a data file
     * @return the trimmed fields
     */
    public static String[] split(String line) {
        String[] fields = line.split("\\|", -1);
        for (int i = 0; i < fields.length; i++) {
            fields[i] = fields[i].trim();
        }
        return fields;
    }

    /**
     * Checks that a line has at least the expected number of fields.
     *
     * @throws IllegalArgumentException if fields are missing
     */
    public static void requireFields(String[] fields, int minimum) {
        if (fields.length < minimum) {
            throw new IllegalArgumentException(
                    "expected at least " + minimum + " fields but found " + fields.length);
        }
    }

    /**
     * @param text a field from a file
     * @return the text, or null if the field is "null" or blank
     */
    public static String nullable(String text) {
        return text == null || text.isBlank() || NULL.equalsIgnoreCase(text.trim()) ? null : text.trim();
    }

    /**
     * Reads an enum written with {@link FileValue#getFileValue()}; the match
     * ignores upper and lower case, so "Low" and "low" are both accepted.
     *
     * @param type the enum class
     * @param text the field from the file
     * @return the matching constant
     * @throws IllegalArgumentException if no constant matches
     */
    public static <E extends Enum<E> & FileValue> E parseEnum(Class<E> type, String text) {
        for (E constant : type.getEnumConstants()) {
            if (constant.getFileValue().equalsIgnoreCase(text.trim())) {
                return constant;
            }
        }
        throw new IllegalArgumentException("unknown " + type.getSimpleName() + ": " + text);
    }

    /**
     * Formats an amount as stored in the files, e.g. {@code 100.00}.
     *
     * @param amount the amount in RM
     * @return the amount with two decimals and no currency symbol
     */
    public static String formatMoney(double amount) {
        return String.format(Locale.ROOT, "%.2f", amount);
    }

    /**
     * Reads an amount from a file. Accepts both {@code 100.00} and
     * {@code RM100.00}, because the team README shows prices with "RM".
     *
     * @param text the stored amount
     * @return the amount in RM
     * @throws NumberFormatException if the text is not a number
     */
    public static double parseMoney(String text) {
        String value = text.trim();
        if (value.regionMatches(true, 0, "RM", 0, 2)) {
            value = value.substring(2).trim();
        }
        return Double.parseDouble(value);
    }

    /**
     * Formats an amount for the screen, e.g. {@code RM100.00}.
     *
     * @param amount the amount in RM
     * @return the amount with the currency symbol
     */
    public static String formatPrice(double amount) {
        return "RM" + formatMoney(amount);
    }
}
