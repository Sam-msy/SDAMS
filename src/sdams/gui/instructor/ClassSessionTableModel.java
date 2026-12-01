package sdams.gui.instructor;

import java.time.LocalDate;
import sdams.model.ClassSession;
import sdams.model.enums.Discipline;
import sdams.model.enums.SessionPhase;

/**
 * Table rows for class sessions.
 *
 * @author Su Simin (TP095292)
 */
public class ClassSessionTableModel extends EntityTableModel<ClassSession> {

    private static final long serialVersionUID = 1L;

    /** Preferred column widths, shared by every table that shows classes. */
    public static final int[] COLUMN_WIDTHS = {70, 110, 100, 120, 70, 90, 100, 100};

    public ClassSessionTableModel() {
        super(new String[] {"ID", "Class", "Date", "Time", "Room", "Booked", "Price", "Status"},
                new Class<?>[] {String.class, Discipline.class, LocalDate.class, String.class, Integer.class,
                    String.class, Double.class, SessionPhase.class});
    }

    @Override
    protected Object getColumnValue(ClassSession s, int column) {
        return switch (column) {
            case 0 -> s.getId();
            case 1 -> s.getTitle();
            case 2 -> s.getDate();
            case 3 -> s.getTimeRange();
            case 4 -> s.getClassroomNumber();
            case 5 -> s.getBookedSeat() + " / " + s.getCapacity();
            case 6 -> s.getPrice();
            case 7 -> s.getPhase();
            default -> "";
        };
    }
}
