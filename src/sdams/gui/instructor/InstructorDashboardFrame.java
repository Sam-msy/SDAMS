package sdams.gui.instructor;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import sdams.gui.common.LoginFrame;
import sdams.gui.common.Theme;
import sdams.model.Instructor;
import sdams.repository.BookingRepository;
import sdams.repository.ClassSessionRepository;
import sdams.repository.FacilityProblemRepository;
import sdams.repository.PaymentRepository;
import sdams.repository.RatingRepository;
import sdams.repository.StudentRepository;
import sdams.service.BookingService;
import sdams.service.ClassScheduleService;
import sdams.service.FacilityProblemService;
import sdams.service.InstructorRatingService;
import sdams.service.InstructorReportService;
import sdams.util.Constants;

/**
 * Main window of the Instructor: a header, a menu on the left and one screen
 * at a time on the right (CardLayout). Only the Instructor's functions appear
 * in the menu.
 *
 * @author Su Simin (TP095292)
 */
public class InstructorDashboardFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    public static final String HOME = "Home";
    public static final String SCHEDULE = "Class Schedule";
    public static final String PROBLEMS = "Facility Problems";
    public static final String RATINGS = "My Ratings";
    public static final String PERFORMANCE = "Class Performance";

    private final transient Instructor instructor;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, BasePanel> panels = new LinkedHashMap<>();
    private final Map<String, JButton> menuButtons = new HashMap<>();
    private JLabel lblUser;

    /**
     * Builds the services and every screen for the logged-in instructor.
     *
     * @param instructor the logged-in instructor
     */
    public InstructorDashboardFrame(Instructor instructor) {
        super(Constants.APP_SHORT_NAME + " - Instructor Dashboard");
        this.instructor = instructor;
        createScreens();

        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        add(buildSidebar(), BorderLayout.WEST);
        contentPanel.setBackground(Theme.BACKGROUND);
        add(contentPanel, BorderLayout.CENTER);

        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });
        setSize(Theme.WINDOW_WIDTH, Theme.WINDOW_HEIGHT);
        setMinimumSize(new Dimension(1100, 720));
        setLocationRelativeTo(null);
        showPanel(HOME);
    }

    /**
     * Shows a screen and reloads its data.
     *
     * @param name one of the screen names, e.g. {@link #SCHEDULE}
     */
    public void showPanel(String name) {
        BasePanel panel = panels.get(name);
        if (panel == null) {
            return;
        }
        panel.refresh();
        cardLayout.show(contentPanel, name);
        menuButtons.forEach((key, button) -> styleMenuButton(button, key.equals(name)));
    }

    /**
     * Creates the repositories and services once and shares them with every
     * screen. The Student module's booking service is registered here so that
     * cancelling a class cancels and refunds its bookings.
     */
    private void createScreens() {
        ClassSessionRepository classRepo = new ClassSessionRepository();
        BookingRepository bookingRepo = new BookingRepository();
        FacilityProblemRepository problemRepo = new FacilityProblemRepository();
        ClassScheduleService scheduleService =
                new ClassScheduleService(classRepo, bookingRepo, new StudentRepository(), problemRepo);
        scheduleService.setCancellationListener(new BookingService(bookingRepo, new PaymentRepository()));
        FacilityProblemService problemService = new FacilityProblemService(problemRepo);
        InstructorRatingService ratingService = new InstructorRatingService(new RatingRepository(), classRepo);
        InstructorReportService reportService =
                new InstructorReportService(scheduleService, ratingService, problemService);

        panels.put(HOME, new InstructorHomePanel(instructor, reportService, this::showPanel));
        panels.put(SCHEDULE, new ClassSchedulePanel(instructor, scheduleService, reportService));
        panels.put(PROBLEMS, new FacilityProblemPanel(instructor, problemService));
        panels.put(RATINGS, new RatingPanel(instructor, ratingService, reportService));
        panels.put(PERFORMANCE, new ClassPerformancePanel(instructor, reportService));
        panels.forEach((name, panel) -> contentPanel.add(panel, name));
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 16));

        JLabel lblApp = new JLabel(Constants.APP_SHORT_NAME + "  |  Instructor");
        lblApp.setFont(Theme.HEADING.deriveFont(17f));
        lblApp.setForeground(Color.WHITE);
        header.add(lblApp, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);
        lblUser = new JLabel("Logged in as " + instructor.getName() + " (" + instructor.getId() + ", "
                + instructor.getSpecialization() + ")");
        lblUser.setForeground(new Color(0xDCE6F2));
        JButton btnLogout = Theme.secondaryButton("Logout");
        btnLogout.addActionListener(e -> logout());
        right.add(lblUser);
        right.add(btnLogout);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.SURFACE);
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER),
                BorderFactory.createEmptyBorder(16, 10, 16, 10)));
        sidebar.setPreferredSize(new Dimension(210, 0));

        JLabel lblMenu = Theme.hint("MENU");
        lblMenu.setBorder(BorderFactory.createEmptyBorder(0, 10, 8, 0));
        lblMenu.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lblMenu);
        for (String name : panels.keySet()) {
            JButton button = new JButton(name);
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setFocusPainted(false);
            button.setOpaque(true);
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            button.addActionListener(e -> showPanel(name));
            menuButtons.put(name, button);
            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(4));
        }
        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private void styleMenuButton(JButton button, boolean selected) {
        button.setBackground(selected ? Theme.PRIMARY : Theme.SURFACE);
        button.setForeground(selected ? Color.WHITE : Theme.TEXT);
        button.setFont(selected ? Theme.BODY_BOLD : Theme.BODY);
        button.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
    }

    private void logout() {
        if (JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    private void confirmExit() {
        if (JOptionPane.showConfirmDialog(this, "Do you want to exit SDAMS?", "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }
}
