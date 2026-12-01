package sdams.gui.instructor;

import java.time.LocalDate;
import sdams.model.ClassSession;
import sdams.model.enums.Discipline;
import sdams.model.enums.SessionPhase;
import sdams.model.report.ClassPerformance;

/**
 * Table rows for the class performance report. The average rating is null
 * when nobody rated the class, so the table can show "-".
 *
 * @author Su Simin (TP095292)
 */
public class ClassPerformanceTableModel extends EntityTableModel<ClassPerformance> {

    private static final long serialVersionUID = 1L;

    public ClassPerformanceTableModel() {
        super(new String[] {"ID", "Class", "Date", "Time", "Status", "Booked", "Fill", "Ratings", "Avg Rating"},
                new Class<?>[] {String.class, Discipline.class, LocalDate.class, String.class, SessionPhase.class,
                    String.class, Double.class, Integer.class, Double.class});
    }

    @Override
    protected Object getColumnValue(ClassPerformance p, int column) {
        ClassSession s = p.getSession();
        return switch (column) {
            case 0 -> s.getId();
            case 1 -> s.getTitle();
            case 2 -> s.getDate();
            case 3 -> s.getTimeRange();
            case 4 -> s.getPhase();
            case 5 -> s.getBookedSeat() + " / " + s.getCapacity();
            case 6 -> p.getFillRate();
            case 7 -> p.getRatingCount();
            case 8 -> p.getRatingCount() > 0 ? p.getAverageRating() : null;
            default -> "";
        };
    }
}
