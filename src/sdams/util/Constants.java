package sdams.util;

/**
 * Application-wide constants: names and data file locations, as agreed by the
 * team. Data files live in the {@code data} folder, resolved relative to the
 * folder the program is started from (the project root in NetBeans/IntelliJ).
 *
 * @author Su Simin (TP095292) - shared constants, proposed for the common framework
 */
public final class Constants {

    /** Full application name. */
    public static final String APP_NAME = "Self Defence Academy Management System";

    /** Short application name used in window titles. */
    public static final String APP_SHORT_NAME = "SDAMS";

    /** Folder that holds every data file. */
    public static final String DATA_DIR = "data";

    public static final String STAFF_FILE = "staff.txt";
    public static final String STUDENT_FILE = "student.txt";
    public static final String SCHEDULE_FILE = "schedule.txt";
    public static final String BOOKING_FILE = "booking.txt";
    public static final String PAYMENT_FILE = "payment.txt";
    public static final String RATING_FILE = "rating.txt";
    public static final String PROBLEM_FILE = "problem.txt";
    public static final String ATTENDANCE_FILE = "attendance.txt";

    private Constants() {
        // constants only
    }
}
