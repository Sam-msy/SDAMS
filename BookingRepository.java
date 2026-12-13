package sdams.repository;

import java.util.List;
import sdams.model.Booking;
import sdams.model.enums.BookingStatus;
import sdams.util.Constants;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * Manages the storage and retrieval of student booking records.
 *
 * It reads booking information from booking.txt, converts file records
 * into Booking objects and provides a method to find bookings by Class ID.
 *
 * File format: BookingID|StudentID|ClassID|BookingDate|Status|PaymentID
 *
 * @author Shin Thant Naing(TP095262)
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
     * Finds all bookings associated with the specified class.
     *
     * @param classId the ID of the class to search for
     * @return a list of bookings for that class, including active and cancelled bookings
     */
    public List<Booking> findByClass(String classId) {
        return findAll().stream().filter(b -> b.getClassId().equals(classId)).toList();
    }
}
