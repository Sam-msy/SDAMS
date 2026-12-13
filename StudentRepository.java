package sdams.repository;

import sdams.model.Student;
import sdams.model.enums.Gender;
import sdams.util.Constants;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * Repository for managing student records stored in student.txt.
 *
 * Handles the conversion of student records between text-file data
 * and Student objects.
 *
 * Reuses the common file-storage operations provided by FileRepository.
 *
 * @author Su Simin (TP095292)
 * @author Shin Thant Naing (TP095262)
 */

public class StudentRepository extends FileRepository<Student> {

    /** Column names written on the first line of student.txt. */
    public static final String HEADER =
            "StudentID|Name|Password|ContactNumber|EnrollmentDate|EmergencyContact|DOB|Gender";

    public StudentRepository() {
        super(Constants.STUDENT_FILE, "S", HEADER);
    }

    @Override
    protected Student parseLine(String[] f) {
        DataFormat.requireFields(f, 8);
        return new Student(f[0], f[1], f[2], f[3], DateUtil.parseDate(f[4]), DataFormat.nullable(f[5]),
                DateUtil.parseDate(f[6]), DataFormat.parseEnum(Gender.class, f[7]));
    }
}
