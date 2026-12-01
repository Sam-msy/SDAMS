package sdams.gui.instructor;

import java.time.LocalDate;
import sdams.model.FacilityProblem;
import sdams.model.enums.Priority;
import sdams.model.enums.ProblemStatus;

/**
 * Table rows for facility problems.
 *
 * @author Su Simin (TP095292)
 */
public class FacilityProblemTableModel extends EntityTableModel<FacilityProblem> {

    private static final long serialVersionUID = 1L;

    public FacilityProblemTableModel() {
        super(new String[] {"ID", "Room", "Description", "Priority", "Status", "Recorded", "Updated"},
                new Class<?>[] {String.class, Integer.class, String.class, Priority.class, ProblemStatus.class,
                    LocalDate.class, LocalDate.class});
    }

    @Override
    protected Object getColumnValue(FacilityProblem p, int column) {
        return switch (column) {
            case 0 -> p.getId();
            case 1 -> p.getLocation();
            case 2 -> p.getDescription();
            case 3 -> p.getPriority();
            case 4 -> p.getStatus();
            case 5 -> p.getRecordedDate();
            case 6 -> p.getUpdateDate();
            default -> "";
        };
    }
}
