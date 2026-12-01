package sdams.repository;

import java.util.Comparator;
import java.util.List;
import sdams.model.FacilityProblem;
import sdams.model.enums.Priority;
import sdams.model.enums.ProblemStatus;
import sdams.util.Constants;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * Stores facility problems in problem.txt. The Instructor module creates
 * records; the Facilities Officer module should reuse this class to update
 * their status.
 *
 * @author Su Simin (TP095292)
 */
public class FacilityProblemRepository extends FileRepository<FacilityProblem> {

    /** Column names written on the first line of problem.txt. */
    public static final String HEADER =
            "ProblemID|Description|ReportedBy|Status|RecordedDate|UpdateDate|Priority|Location";

    /** Newest first. */
    private static final Comparator<FacilityProblem> NEWEST_FIRST =
            Comparator.comparing(FacilityProblem::getRecordedDate).reversed()
                    .thenComparing(FacilityProblem::getId, Comparator.reverseOrder());

    public FacilityProblemRepository() {
        super(Constants.PROBLEM_FILE, "PB", HEADER);
    }

    @Override
    protected FacilityProblem parseLine(String[] f) {
        DataFormat.requireFields(f, 8);
        return new FacilityProblem(f[0], f[1], f[2], DataFormat.parseEnum(ProblemStatus.class, f[3]),
                DateUtil.parseDate(f[4]), DateUtil.parseDate(f[5]), DataFormat.parseEnum(Priority.class, f[6]),
                Integer.parseInt(f[7]));
    }

    /**
     * @param instructorId the reporter
     * @return problems reported by the instructor, newest first
     */
    public List<FacilityProblem> findByReporter(String instructorId) {
        return findAll().stream().filter(p -> p.getReportedBy().equals(instructorId))
                .sorted(NEWEST_FIRST).toList();
    }

    /**
     * @param classroom a classroom number
     * @return unresolved problems in that classroom from any reporter, newest first
     */
    public List<FacilityProblem> findOpenByLocation(int classroom) {
        return findAll().stream().filter(p -> p.getLocation() == classroom && p.isOpen())
                .sorted(NEWEST_FIRST).toList();
    }
}
