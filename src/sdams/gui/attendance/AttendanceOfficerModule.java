package sdams.gui.attendance;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import sdams.core.MenuEntry;
import sdams.core.Navigator;
import sdams.core.RoleModule;
import sdams.core.Session;
import sdams.model.Staff;
import sdams.model.User;
import sdams.model.enums.Role;
import sdams.repository.AttendanceRepository;
import sdams.repository.BookingRepository;
import sdams.repository.ClassSessionRepository;
import sdams.repository.StudentRepository;
import sdams.service.AttendanceReportService;
import sdams.service.AttendanceService;

/**
 * The Attendance Officer's plug-in for the application shell: Dashboard, Manage Attendance, Attendance
 * Records and Reports.
 *
 * <p>The module only <em>reads</em> bookings, classes and students (through their getters) and is the only
 * one that <em>writes</em> attendance.txt.
 *
 * @author Attendance Officer module
 */
public class AttendanceOfficerModule implements RoleModule {

    /** Screen ids. The dashboard's button navigates by these ids. */
    public static final String DASHBOARD = "dashboard";
    public static final String MARK = "manage-attendance";
    public static final String RECORDS = "attendance-records";
    public static final String REPORTS = "reports";

    private final transient Staff officer;

    /** Used by the shell: the logged-in user is taken from the session. */
    public AttendanceOfficerModule() {
        this(currentOfficer());
    }

    /** @param officer the logged-in attendance officer */
    public AttendanceOfficerModule(Staff officer) {
        this.officer = Objects.requireNonNull(officer, "officer");
    }

    private static Staff currentOfficer() {
        User user = Session.getUser();
        if (user instanceof Staff && user.getRole() == Role.ATTENDANCE_OFFICER) {
            return (Staff) user;
        }
        throw new IllegalStateException("The Attendance Officer module needs a logged-in attendance officer.");
    }

    /**
     * Creates the repositories and services once and shares them with every screen.
     *
     * @param navigator opens another entry of this module (used by the dashboard button)
     */
    @Override
    public List<MenuEntry> getMenuEntries(Navigator navigator) {
        AttendanceRepository attendanceRepo = new AttendanceRepository();
        BookingRepository bookingRepo = new BookingRepository();
        ClassSessionRepository classRepo = new ClassSessionRepository();
        StudentRepository studentRepo = new StudentRepository();
        AttendanceService service = new AttendanceService(attendanceRepo, bookingRepo, classRepo, studentRepo);
        AttendanceReportService reports = new AttendanceReportService(attendanceRepo, bookingRepo, classRepo, studentRepo);

        return Arrays.asList(
                new MenuEntry(DASHBOARD, "Dashboard", () -> new AttendanceDashboardPage(reports, classRepo, navigator)),
                new MenuEntry(MARK, "Manage Attendance", () -> new MarkAttendancePage(service, officer)),
                new MenuEntry(RECORDS, "Attendance Records", () -> new AttendanceRecordsPage(service, officer)),
                new MenuEntry(REPORTS, "Reports", () -> new AttendanceReportPage(reports, officer)));
    }
}
