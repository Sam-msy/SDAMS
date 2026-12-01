package sdams.exception;

import java.util.List;
import sdams.model.ClassSession;
import sdams.util.DateUtil;

/**
 * Thrown when a class would overlap another class taught by the same
 * instructor or held in the same classroom.
 *
 * @author Su Simin (TP095292)
 */
public class ScheduleConflictException extends SdamsException {

    private static final long serialVersionUID = 1L;

    private final List<ClassSession> conflicts;

    /**
     * @param conflicts the existing classes that overlap
     */
    public ScheduleConflictException(List<ClassSession> conflicts) {
        super(buildMessage(conflicts));
        this.conflicts = List.copyOf(conflicts);
    }

    /**
     * @return the existing classes that overlap, read-only
     */
    public List<ClassSession> getConflicts() {
        return conflicts;
    }

    private static String buildMessage(List<ClassSession> conflicts) {
        StringBuilder message = new StringBuilder(
                "This time clashes with " + conflicts.size() + " existing class(es) "
                + "with the same instructor or classroom:\n");
        int shown = 0;
        for (ClassSession c : conflicts) {
            if (shown++ == 8) {
                message.append("  ... and ").append(conflicts.size() - 8).append(" more\n");
                break;
            }
            message.append("  - ").append(c.getId()).append(' ').append(c.getTitle())
                    .append(", ").append(DateUtil.format(c.getDate())).append(' ').append(c.getTimeRange())
                    .append(", Room ").append(c.getClassroomNumber())
                    .append(" (instructor ").append(c.getInstructorId()).append(")\n");
        }
        return message.append("Please choose another time or classroom.").toString();
    }
}
