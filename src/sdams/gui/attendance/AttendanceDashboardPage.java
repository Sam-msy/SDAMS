package sdams.gui.attendance;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import sdams.core.Navigator;
import sdams.gui.common.DashboardPage;
import sdams.gui.common.StatCard;
import sdams.gui.common.StyledButton;
import sdams.gui.common.TableStyler;
import sdams.gui.common.Theme;
import sdams.model.enums.ClassStatus;
import sdams.repository.ClassSessionRepository;
import sdams.service.AttendanceReportService;
import sdams.service.AttendanceReportService.ClassRow;
import sdams.service.AttendanceReportService.Summary;
import sdams.util.DateUtil;

/**
 * The Attendance Officer's landing screen: what is scheduled today, which classes are still waiting for
 * attendance, and how attendance has been over the last 30 days.
 *
 * @author Attendance Officer module
 */
final class AttendanceDashboardPage extends DashboardPage {

    private static final long serialVersionUID = 1L;

    private final transient AttendanceReportService reports;
    private final transient ClassSessionRepository classRepository;
    private final StatCard todayCard;
    private final StatCard waitingCard;
    private final StatCard rateCard;
    private final StatCard absentCard;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"Class", "Title", "Date", "Time", "Booked", "Marked", "Not marked"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column >= 4 ? Integer.class : String.class;
        }
    };

    AttendanceDashboardPage(AttendanceReportService reports, ClassSessionRepository classRepository,
            Navigator navigator) {
        super("Classes waiting for attendance");
        this.reports = reports;
        this.classRepository = classRepository;
        todayCard = addStatCard("Classes today", "-");
        waitingCard = addStatCard("Waiting for attendance", "-");
        rateCard = addStatCard("Attendance rate", "-");
        absentCard = addStatCard("Absences", "-");

        JTable table = new JTable(model);
        Theme.styleTable(table);
        Theme.setColumnWidths(table, 70, 120, 100, 130, 70, 70, 100);
        table.setRowSelectionAllowed(false);

        JLabel note = new JLabel("Classes of the last " + AttendanceReportService.RECENT_DAYS
                + " days that still have students without a record.");
        note.setFont(Theme.FONT_CAPTION);
        note.setForeground(Theme.TEXT_MUTED);
        StyledButton open = StyledButton.primary("Mark attendance");
        open.addActionListener(e -> navigator.navigateTo(AttendanceOfficerModule.MARK));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttons.setOpaque(false);
        buttons.add(open);

        JPanel content = new JPanel(new BorderLayout(0, Theme.SM));
        content.setOpaque(false);
        content.add(note, BorderLayout.NORTH);
        content.add(TableStyler.scrollPane(table), BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setMainContent(content);
    }

    @Override
    public void onShow() {
        LocalDate today = LocalDate.now();
        long classesToday = classRepository.findByDate(today).stream()
                .filter(c -> c.getStatus() == ClassStatus.ACTIVE).count();
        todayCard.setValue(String.valueOf(classesToday));
        todayCard.setHint("Scheduled for " + DateUtil.format(today));

        List<ClassRow> waiting = reports.awaitingAttendance();
        int students = waiting.stream().mapToInt(ClassRow::getUnmarked).sum();
        waitingCard.setValue(String.valueOf(waiting.size()));
        waitingCard.setHint(students + " student(s) not marked");

        Summary month = reports.summary(today.minusDays(29), today);
        rateCard.setValue(month.getRate() == null ? "-" : String.format(Locale.ROOT, "%.0f%%", month.getRate()));
        rateCard.setHint("Last 30 days, " + month.getTotal() + " records");
        absentCard.setValue(String.valueOf(month.getAbsent()));
        absentCard.setHint(month.getLate() + " late, last 30 days");

        model.setRowCount(0);
        for (ClassRow row : waiting) {
            model.addRow(new Object[] {row.getSession().getId(), row.getSession().getTitle().toString(),
                DateUtil.format(row.getSession().getDate()), row.getSession().getTimeRange(), row.getBooked(),
                row.getTotal(), row.getUnmarked()});
        }
    }
}
