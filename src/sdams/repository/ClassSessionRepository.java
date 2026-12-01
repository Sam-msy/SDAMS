package sdams.repository;

import java.time.LocalDate;
import java.util.List;
import sdams.model.ClassSession;
import sdams.model.enums.ClassStatus;
import sdams.model.enums.Discipline;
import sdams.util.Constants;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * Stores class sessions in schedule.txt. The Instructor module adds, edits and
 * cancels classes; the Student module updates BookedSeat.
 *
 * @author Su Simin (TP095292)
 */
public class ClassSessionRepository extends FileRepository<ClassSession> {

    /** Column names written on the first line of schedule.txt. */
    public static final String HEADER =
            "ClassID|Title|InstructorID|Date|Time|Price|Capacity|BookedSeat|ClassroomNumber|Status";

    public ClassSessionRepository() {
        super(Constants.SCHEDULE_FILE, "CL", HEADER);
    }

    @Override
    protected ClassSession parseLine(String[] f) {
        DataFormat.requireFields(f, 10);
        return new ClassSession(f[0], DataFormat.parseEnum(Discipline.class, f[1]), f[2],
                DateUtil.parseDate(f[3]), DateUtil.parseTime(f[4]), DataFormat.parseMoney(f[5]),
                Integer.parseInt(f[6]), Integer.parseInt(f[7]), Integer.parseInt(f[8]),
                DataFormat.parseEnum(ClassStatus.class, f[9]));
    }

    /**
     * @param instructorId the instructor
     * @return the instructor's classes in date and time order
     */
    public List<ClassSession> findByInstructor(String instructorId) {
        return findAll().stream().filter(c -> c.getInstructorId().equals(instructorId)).sorted().toList();
    }

    /**
     * @param date a date
     * @return all classes on that date, in time order
     */
    public List<ClassSession> findByDate(LocalDate date) {
        return findAll().stream().filter(c -> c.getDate().equals(date)).sorted().toList();
    }
}
