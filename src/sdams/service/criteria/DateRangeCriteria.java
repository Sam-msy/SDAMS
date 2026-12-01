package sdams.service.criteria;

import java.time.LocalDate;

/**
 * Filters shared by every search screen: a keyword and an optional date range.
 * Subclasses add their own filters and implement {@link #matches(Object)}.
 * A filter left empty (null) does not restrict the results.
 *
 * @param <T> the record type
 * @author Su Simin (TP095292)
 */
public abstract class DateRangeCriteria<T> implements SearchCriteria<T> {

    protected String keyword = "";
    protected LocalDate fromDate;
    protected LocalDate toDate;

    /**
     * @param keyword text to look for; null or blank means any
     */
    public void setKeyword(String keyword) {
        this.keyword = keyword == null ? "" : keyword.trim();
    }

    /**
     * @param from first date included, or null for no lower limit
     * @param to   last date included, or null for no upper limit
     */
    public void setDateRange(LocalDate from, LocalDate to) {
        this.fromDate = from;
        this.toDate = to;
    }

    /**
     * @return false if the From date is after the To date
     */
    public boolean isValidRange() {
        return fromDate == null || toDate == null || !fromDate.isAfter(toDate);
    }

    /**
     * @param date the record's date
     * @return true if the date lies within the range (limits included)
     */
    protected boolean inRange(LocalDate date) {
        return (fromDate == null || !date.isBefore(fromDate)) && (toDate == null || !date.isAfter(toDate));
    }

    /**
     * @param text the record's searchable text
     * @return true if the keyword is blank or contained (case-insensitive)
     */
    protected boolean containsKeyword(String text) {
        return keyword.isEmpty() || (text != null && text.toLowerCase().contains(keyword.toLowerCase()));
    }
}
