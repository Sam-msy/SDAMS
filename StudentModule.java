package sdams.gui.student;

import java.util.Arrays;
import java.util.List;
import javax.swing.JLabel;
import sdams.core.MenuEntry;
import sdams.core.Navigator;
import sdams.core.RoleModule;
import sdams.core.Session;
import sdams.gui.common.DashboardPage;
import sdams.gui.common.Theme;
import sdams.gui.common.Html;
import sdams.model.Student;

/**
 * Provides the main navigation and dashboard for student users.
 *
 * Allows students to access class bookings, payment management
 * and instructor rating features.
 *
 * @author Shin Thant Naing (TP095262)
 */

public class StudentModule implements RoleModule {

    @Override
    public List<MenuEntry> getMenuEntries(Navigator navigator) {
        return Arrays.asList(
                new MenuEntry("dashboard", "Dashboard", () -> createDashboard()),
                new MenuEntry("book-classes", "Book Classes", () -> new BookClassesPage()), 
                new MenuEntry("my-bookings", "My Bookings", () -> new MyBookingsPage()),
                new MenuEntry("payments", "Payments", () -> new PaymentsPage()),
                new MenuEntry("instructor-ratings", "Instructor Ratings", () -> new InstructorRatingsPage())
        );
    }

    private DashboardPage createDashboard() {
        DashboardPage page = new DashboardPage("Welcome");

        Student student = (Student) Session.getUser();

        page.addStatCard("Student Name", student.getName());
        page.addStatCard("Student ID", student.getId());
        page.addStatCard("Account Type", "Student");

        JLabel message = new JLabel(Html.paragraph(
                "Welcome to the Student Dashboard, " + student.getName()
                + ". You can use the menu to book classes, manage payments and rate instructors.",
                500
        ));

        message.setFont(Theme.FONT_BODY);
        message.setForeground(Theme.TEXT_MUTED);

        page.setMainContent(message);

        return page;
    }
}
