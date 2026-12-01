package sdams.model;

/**
 * Anything that can be found with a free-text search box.
 *
 * @author Su Simin (TP095292) - shared interface, proposed for the common framework
 */
public interface Searchable {

    /**
     * Checks whether the record contains the keyword (case-insensitive,
     * partial match). A blank keyword matches every record.
     *
     * @param keyword the text typed in the search box
     * @return true if the record should be shown
     */
    boolean matches(String keyword);

    /**
     * Shared helper: true if any of the texts contains the keyword.
     *
     * @param keyword the search text
     * @param texts   the values to look in
     * @return true for a blank keyword or a match
     */
    static boolean containsAny(String keyword, Object... texts) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }
        String needle = keyword.trim().toLowerCase();
        for (Object text : texts) {
            if (text != null && text.toString().toLowerCase().contains(needle)) {
                return true;
            }
        }
        return false;
    }
}
