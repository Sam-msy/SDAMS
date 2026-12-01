package sdams.repository;

import java.util.List;
import sdams.model.Student;
import sdams.model.enums.Gender;
import sdams.util.Constants;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * PLACEHOLDER of the Student/Admin module's repository for student.txt.
 * Replace at integration; the Instructor module only reads students to show
 * class rosters.
 *
 * @author Su Simin (TP095292) - placeholder for the Student module
 */
public class StudentRepository extends FileRepository<Student> {

    /** Column names written on the first line of student.txt. */
    public static final String HEADER =
            "StudentID|Name|Password|ContactNumber|EnrollmentDate|EmergencyContact|DOB|Gender";

    public StudentRepository() {
        super(Constants.STUDENT_FILE, "S", HEADER);
    }

    /**
     * Read-only in the Instructor module.
     *
     * @throws UnsupportedOperationException always
     */
    @Override
    public void saveAll(List<Student> items) {
        throw new UnsupportedOperationException("student.txt is read-only in the Instructor module.");
    }

    @Override
    protected Student parseLine(String[] f) {
        DataFormat.requireFields(f, 8);
        return new Student(f[0], f[1], f[2], f[3], DateUtil.parseDate(f[4]), DataFormat.nullable(f[5]),
                DateUtil.parseDate(f[6]), DataFormat.parseEnum(Gender.class, f[7]));
    }
}
