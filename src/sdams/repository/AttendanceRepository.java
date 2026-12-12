package sdams.repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import sdams.model.Attendance;
import sdams.model.enums.AttendanceStatus;
import sdams.util.Constants;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * Stores attendance records in attendance.txt. The Attendance Officer module is the only one that writes it.
 *
 * @author Attendance Officer module
 */
public class AttendanceRepository extends FileRepository<Attendance> {

    /** Column names written on the first line of attendance.txt. */
    public static final String HEADER =
            "AttendanceID|BookingID|StudentID|ClassID|Status|Date|MarkedBy|MarkedTime|Remark";

    public AttendanceRepository() {
        super(Constants.ATTENDANCE_FILE, "AT", HEADER);
    }

    /**
     * @param bookingId a booking ID
     * @return the record for that booking, or empty if it has not been marked
     */
    public Optional<Attendance> findByBooking(String bookingId) {
        return findAll().stream().filter(a -> a.getBookingId().equals(bookingId)).findFirst();
    }

    /** @return every record of one class */
    public List<Attendance> findByClass(String classId) {
        return findAll().stream().filter(a -> a.getClassId().equals(classId)).collect(Collectors.toList());
    }

    /** @return every record of one student */
    public List<Attendance> findByStudent(String studentId) {
        return findAll().stream().filter(a -> a.getStudentId().equals(studentId)).collect(Collectors.toList());
    }

    @Override
    protected Attendance parseLine(String[] f) {
        DataFormat.requireFields(f, 9);
        return new Attendance(f[0], f[1], f[2], f[3], DataFormat.parseEnum(AttendanceStatus.class, f[4]),
                DateUtil.parseDate(f[5]), f[6], DateUtil.parseTime(f[7]), DataFormat.nullable(f[8]));
    }
}
