package sdams.service.criteria;

import sdams.model.FacilityProblem;
import sdams.model.enums.Priority;
import sdams.model.enums.ProblemStatus;

/**
 * Filters for the facility problem search. The date range applies to the
 * date the problem was recorded.
 *
 * @author Su Simin (TP095292)
 */
public class ProblemSearchCriteria extends DateRangeCriteria<FacilityProblem> {

    private ProblemStatus status;
    private Priority priority;
    private Integer location;

    /** @param status required status, or null for any */
    public void setStatus(ProblemStatus status) {
        this.status = status;
    }

    /** @param priority required priority, or null for any */
    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    /** @param location required classroom number, or null for any */
    public void setLocation(Integer location) {
        this.location = location;
    }

    @Override
    public boolean matches(FacilityProblem item) {
        return item.matches(keyword)
                && inRange(item.getRecordedDate())
                && (status == null || item.getStatus() == status)
                && (priority == null || item.getPriority() == priority)
                && (location == null || item.getLocation() == location);
    }
}
