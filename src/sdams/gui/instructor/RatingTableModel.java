package sdams.gui.instructor;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import sdams.model.Rating;

/**
 * Table rows for ratings. Students are not named, so ratings stay anonymous
 * to the instructor.
 *
 * @author Su Simin (TP095292)
 */
public class RatingTableModel extends EntityTableModel<Rating> {

    private static final long serialVersionUID = 1L;

    private final Map<String, String> classTitles = new HashMap<>();

    public RatingTableModel() {
        super(new String[] {"Date", "Class ID", "Class", "Score", "Comment"},
                new Class<?>[] {LocalDate.class, String.class, String.class, Integer.class, String.class});
    }

    /**
     * @param titles class ID to class title, used for the "Class" column
     */
    public void setClassTitles(Map<String, String> titles) {
        classTitles.clear();
        classTitles.putAll(titles);
    }

    @Override
    protected Object getColumnValue(Rating r, int column) {
        return switch (column) {
            case 0 -> r.getRatingDate();
            case 1 -> r.getClassId();
            case 2 -> classTitles.getOrDefault(r.getClassId(), "-");
            case 3 -> r.getScore();
            case 4 -> r.getComment().isEmpty() ? "(no comment)" : r.getComment();
            default -> "";
        };
    }
}
