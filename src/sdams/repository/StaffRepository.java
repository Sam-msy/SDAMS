package sdams.repository;

import java.util.List;
import java.util.Optional;
import sdams.model.Instructor;
import sdams.model.Staff;
import sdams.model.enums.Discipline;
import sdams.model.enums.Gender;
import sdams.model.enums.Role;
import sdams.util.Constants;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * PLACEHOLDER of the shared framework's repository for staff.txt. Replace at
 * integration. This placeholder only builds {@link Instructor} objects; staff
 * of other roles belong to other modules and are skipped.
 *
 * @author Su Simin (TP095292) - placeholder for the shared framework
 */
public class StaffRepository extends FileRepository<Staff> {

    /** Column names written on the first line of staff.txt. */
    public static final String HEADER =
            "StaffID|Name|Password|Role|ContactNumber|Gender|Shift|DateHired|Specialization|YearofExperience";

    public StaffRepository() {
        super(Constants.STAFF_FILE, "", HEADER);
    }

    /**
     * This placeholder is read-only: it skips staff of other roles, so saving
     * would delete them from staff.txt. Writing staff is the Admin's job.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public void saveAll(List<Staff> items) {
        throw new UnsupportedOperationException("staff.txt is read-only in the Instructor module.");
    }

    /**
     * @param instructorId a staff ID
     * @return the instructor with that ID, or empty
     */
    public Optional<Instructor> findInstructor(String instructorId) {
        return findById(instructorId).filter(Instructor.class::isInstance).map(Instructor.class::cast);
    }

    @Override
    protected Staff parseLine(String[] f) {
        DataFormat.requireFields(f, 10);
        Role role = DataFormat.parseEnum(Role.class, f[3]);
        if (role != Role.INSTRUCTOR) {
            return null; // other roles belong to other modules
        }
        return new Instructor(f[0], f[1], f[2], f[4], DataFormat.parseEnum(Gender.class, f[5]),
                DateUtil.parseDate(f[7]), DataFormat.parseEnum(Discipline.class, f[8]), Integer.parseInt(f[9]));
    }
}
