package sdams.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.Date;
import java.util.Locale;

/**
 * Date and time formats agreed by the team (dd/MM/yyyy and 24-hour HH:mm),
 * plus conversions needed by Swing spinners, which use {@link java.util.Date}.
 *
 * @author Su Simin (TP095292) - shared helper, proposed for the common framework
 */
public final class DateUtil {

    /** Date pattern used in files, tables and date spinners. */
    public static final String DATE_PATTERN = "dd/MM/yyyy";

    /** Date format in files and tables: 21/03/2026. */
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern(DATE_PATTERN);

    /** Time format in files and tables, 24-hour: 18:30. */
    public static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    /** Friendly date for labels: Tue, 3 Nov 2026. */
    public static final DateTimeFormatter DISPLAY_DATE =
            DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.ENGLISH);

    /** Short friendly date: 3 Nov. */
    public static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);

    private DateUtil() {
        // static helpers only
    }

    /** @return the date, or null for a blank or "null" field */
    public static LocalDate parseDate(String text) {
        String value = DataFormat.nullable(text);
        return value == null ? null : LocalDate.parse(value, DATE);
    }

    /** @return the time, or null for a blank or "null" field */
    public static LocalTime parseTime(String text) {
        String value = DataFormat.nullable(text);
        return value == null ? null : LocalTime.parse(value, TIME);
    }

    /** @return the date as dd/MM/yyyy, or "null" for no date */
    public static String format(LocalDate date) {
        return date == null ? DataFormat.NULL : date.format(DATE);
    }

    /** @return the time as HH:mm, or "null" for no time */
    public static String format(LocalTime time) {
        return time == null ? DataFormat.NULL : time.format(TIME);
    }

    /** @return the Monday of the week that contains the date */
    public static LocalDate startOfWeek(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /** Converts a LocalDate to a Date for a date spinner. */
    public static Date toDate(LocalDate date) {
        return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    /** Converts a LocalTime to a Date (today at that time) for a time spinner. */
    public static Date toDate(LocalTime time) {
        return Date.from(LocalDate.now().atTime(time).atZone(ZoneId.systemDefault()).toInstant());
    }

    /** Converts a spinner Date to a LocalDate. */
    public static LocalDate toLocalDate(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    /** Converts a spinner Date to a LocalTime rounded down to the minute. */
    public static LocalTime toLocalTime(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalTime().truncatedTo(ChronoUnit.MINUTES);
    }

    /**
     * @param days a number of days, may be null
     * @return e.g. "1 day", "5 days", or "-" for null
     */
    public static String formatDays(Long days) {
        if (days == null) {
            return "-";
        }
        return days == 1 ? "1 day" : days + " days";
    }
}
