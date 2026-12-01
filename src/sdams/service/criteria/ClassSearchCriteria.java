package sdams.service.criteria;

import sdams.model.ClassSession;
import sdams.model.enums.Discipline;
import sdams.model.enums.SessionPhase;

/**
 * Filters for the class schedule search.
 *
 * @author Su Simin (TP095292)
 */
public class ClassSearchCriteria extends DateRangeCriteria<ClassSession> {

    private Discipline title;
    private SessionPhase phase;
    private Integer classroom;

    /** @param title required class title, or null for any */
    public void setTitle(Discipline title) {
        this.title = title;
    }

    /** @param phase required phase, or null for any */
    public void setPhase(SessionPhase phase) {
        this.phase = phase;
    }

    /** @param classroom required classroom number, or null for any */
    public void setClassroom(Integer classroom) {
        this.classroom = classroom;
    }

    @Override
    public boolean matches(ClassSession item) {
        return item.matches(keyword)
                && inRange(item.getDate())
                && (title == null || item.getTitle() == title)
                && (phase == null || item.getPhase() == phase)
                && (classroom == null || item.getClassroomNumber() == classroom);
    }
}
