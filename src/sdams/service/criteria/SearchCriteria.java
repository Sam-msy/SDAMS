package sdams.service.criteria;

/**
 * A filter that decides whether one record should appear in search results
 * (Strategy pattern). Services keep a single search loop and ask the
 * criteria object about each record.
 *
 * @param <T> the record type
 * @author Su Simin (TP095292)
 */
public interface SearchCriteria<T> {

    /**
     * @param item a record
     * @return true if the record passes every filter
     */
    boolean matches(T item);
}
