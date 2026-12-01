package sdams.gui.instructor;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import sdams.gui.common.Theme;
import sdams.model.Instructor;
import sdams.model.enums.SessionPhase;
import sdams.model.report.DashboardSummary;
import sdams.service.InstructorReportService;
import sdams.util.DateUtil;

/**
 * Home screen: today's classes and key figures at a glance, with shortcuts
 * to the other screens.
 *
 * @author Su Simin (TP095292)
 */
public class InstructorHomePanel extends BasePanel {

    private static final long serialVersionUID = 1L;

    private final transient InstructorReportService reportService;
    private final transient Consumer<String> navigator;
    private final ClassSessionTableModel todayModel;
    private final JLabel lblGreeting = new JLabel();
    private final JLabel lblTodayCount = statLabel();
    private final JLabel lblWeekCount = statLabel();
    private final JLabel lblOpenProblems = statLabel();
    private final JLabel lblAverageRating = statLabel();
    private final JLabel lblStudents = statLabel();
    private final JLabel lblTodayEmpty = Theme.hint("No classes today.");
    private final JTable tblToday;

    /**
     * @param navigator opens another screen by name when a shortcut is clicked
     */
    public InstructorHomePanel(Instructor instructor, InstructorReportService reportService,
            Consumer<String> navigator) {
        super("Home", instructor);
        this.reportService = reportService;
        this.navigator = navigator;
        this.todayModel = new ClassSessionTableModel();
        tblToday = new JTable(todayModel);
        Theme.styleTable(tblToday);
        tblToday.setDefaultRenderer(SessionPhase.class, new StatusCellRenderer());
        Theme.setColumnWidths(tblToday, ClassSessionTableModel.COLUMN_WIDTHS);

        JPanel body = Theme.transparent(new JPanel(new BorderLayout(0, 16)));

        JPanel top = Theme.transparent(new JPanel(new BorderLayout(0, 14)));
        lblGreeting.setFont(Theme.HEADING.deriveFont(16f));
        lblGreeting.setForeground(Theme.TEXT);
        top.add(lblGreeting, BorderLayout.NORTH);

        JPanel cards = Theme.transparent(new JPanel(new GridLayout(1, 5, 12, 0)));
        cards.add(statCard(lblTodayCount, "Classes today", InstructorDashboardFrame.SCHEDULE));
        cards.add(statCard(lblWeekCount, "Upcoming in 7 days", InstructorDashboardFrame.SCHEDULE));
        cards.add(statCard(lblStudents, "Students this month", InstructorDashboardFrame.PERFORMANCE));
        cards.add(statCard(lblAverageRating, "Average rating", InstructorDashboardFrame.RATINGS));
        cards.add(statCard(lblOpenProblems, "Unresolved problems", InstructorDashboardFrame.PROBLEMS));
        top.add(cards, BorderLayout.CENTER);
        body.add(top, BorderLayout.NORTH);

        JPanel today = Theme.card();
        today.setLayout(new BorderLayout(0, 10));
        JPanel todayHeader = Theme.transparent(new JPanel(new BorderLayout()));
        todayHeader.add(Theme.heading("Today's classes"), BorderLayout.WEST);
        todayHeader.add(lblTodayEmpty, BorderLayout.EAST);
        today.add(todayHeader, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(tblToday);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        today.add(scroll, BorderLayout.CENTER);
        body.add(today, BorderLayout.CENTER);

        JPanel shortcuts = Theme.transparent(new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)));
        JButton btnSchedule = Theme.primaryButton("Manage Class Schedule");
        JButton btnIssue = Theme.secondaryButton("Report a Facility Problem");
        JButton btnRatings = Theme.secondaryButton("View My Ratings");
        btnSchedule.addActionListener(e -> navigator.accept(InstructorDashboardFrame.SCHEDULE));
        btnIssue.addActionListener(e -> navigator.accept(InstructorDashboardFrame.PROBLEMS));
        btnRatings.addActionListener(e -> navigator.accept(InstructorDashboardFrame.RATINGS));
        shortcuts.add(btnSchedule);
        shortcuts.add(javax.swing.Box.createHorizontalStrut(10));
        shortcuts.add(btnIssue);
        shortcuts.add(javax.swing.Box.createHorizontalStrut(10));
        shortcuts.add(btnRatings);
        body.add(shortcuts, BorderLayout.SOUTH);

        add(body, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        perform(() -> {
            DashboardSummary summary = reportService.getDashboardSummary(instructor.getId());
            lblGreeting.setText(greeting() + ", " + instructor.getName() + ".   Today is "
                    + LocalDate.now().format(DateUtil.DISPLAY_DATE) + ".");
            lblTodayCount.setText(String.valueOf(summary.getTodaySessions().size()));
            lblWeekCount.setText(String.valueOf(summary.getUpcomingWeekCount()));
            lblStudents.setText(String.valueOf(summary.getStudentsThisMonth()));
            lblOpenProblems.setText(String.valueOf(summary.getOpenProblemCount()));
            lblOpenProblems.setForeground(summary.getOpenProblemCount() > 0 ? Theme.WARNING : Theme.PRIMARY);
            lblAverageRating.setText(summary.getRatingCount() == 0 ? "-"
                    : String.format(Locale.ROOT, "%.1f / 5", summary.getAverageRating()));
            todayModel.setRows(summary.getTodaySessions());
            lblTodayEmpty.setVisible(summary.getTodaySessions().isEmpty());
        });
    }

    private JPanel statCard(JLabel value, String caption, String target) {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 4));
        card.add(value, BorderLayout.CENTER);
        JLabel lblCaption = Theme.hint(caption);
        card.add(lblCaption, BorderLayout.SOUTH);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setToolTipText("Open " + target);
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                navigator.accept(target);
            }
        });
        return card;
    }

    private static JLabel statLabel() {
        JLabel label = new JLabel("-");
        label.setFont(Theme.STAT);
        label.setForeground(Theme.PRIMARY);
        return label;
    }

    private static String greeting() {
        int hour = LocalTime.now().getHour();
        return hour < 12 ? "Good morning" : hour < 18 ? "Good afternoon" : "Good evening";
    }
}
