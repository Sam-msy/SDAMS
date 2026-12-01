package sdams.repository;

import java.util.List;
import sdams.model.Booking;
import sdams.model.enums.BookingStatus;
import sdams.util.Constants;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * PLACEHOLDER of the Student module's repository for booking.txt. Replace at
 * integration; the Instructor module only calls findByClass(classId).
 *
 * @author Su Simin (TP095292) - placeholder for the Student module
 */
public class BookingRepository extends FileRepository<Booking> {

    /** Column names written on the first line of booking.txt. */
    public static final String HEADER = "BookingID|StudentID|ClassID|BookingDate|Status|PaymentID";

    public BookingRepository() {
        super(Constants.BOOKING_FILE, "BK", HEADER);
    }

    @Override
    protected Booking parseLine(String[] f) {
        DataFormat.requireFields(f, 6);
        return new Booking(f[0], f[1], f[2], DateUtil.parseDate(f[3]),
                DataFormat.parseEnum(BookingStatus.class, f[4]), DataFormat.nullable(f[5]));
    }

    /**
     * @param classId a class
     * @return every booking of the class, active and cancelled
     */
    public List<Booking> findByClass(String classId) {
        return findAll().stream().filter(b -> b.getClassId().equals(classId)).toList();
    }
}
