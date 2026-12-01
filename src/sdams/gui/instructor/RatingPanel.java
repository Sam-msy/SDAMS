package sdams.gui.instructor;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import sdams.exception.SdamsException;
import sdams.gui.common.Theme;
import sdams.model.ClassSession;
import sdams.model.Instructor;
import sdams.model.Rating;
import sdams.model.report.RatingSummary;
import sdams.service.InstructorRatingService;
import sdams.service.InstructorReportService;
import sdams.service.criteria.RatingSearchCriteria;
import sdams.util.DateUtil;

/**
 * "View Instructor Rating" screen: every rating received, filters, a summary
 * with a distribution chart, insights and export.
 *
 * @author Su Simin (TP095292)
 */
public class RatingPanel extends BasePanel {

    private static final long serialVersionUID = 1L;
    private static final double LOW_RATING_THRESHOLD = 3.0;
    private static final String[] PERIODS = {"All time", "Last 30 days", "Last 90 days", "This year"};

    private final transient InstructorRatingService service;
    private final transient InstructorReportService reportService;
    private final RatingTableModel tableModel = new RatingTableModel();
    private final RatingDistributionChart chart = new RatingDistributionChart();
    private final JTable tblRatings = new JTable(tableModel);
    private final JComboBox<ClassSession> cmbClass = new JComboBox<>();
    private final JComboBox<String> cmbPeriod = new JComboBox<>(PERIODS);
    private final JSpinner spnMinScore = new JSpinner(new SpinnerNumberModel(1, 1, 5, 1));
    private final JSpinner spnMaxScore = new JSpinner(new SpinnerNumberModel(5, 1, 5, 1));
    private final JLabel lblAverage = new JLabel("-");
    private final JLabel lblTotal = Theme.hint("");
    private final JLabel lblInsights = new JLabel();

    public RatingPanel(Instructor instructor, InstructorRatingService service,
            InstructorReportService reportService) {
        super("My Ratings", instructor);
        this.service = service;
        this.reportService = reportService;
        setUpTable();
        cmbClass.setRenderer(Theme.allOptionRenderer("All classes"));
        cmbClass.setPreferredSize(new java.awt.Dimension(280, cmbClass.getPreferredSize().height));
        registerField("score", spnMinScore);

        JPanel body = Theme.transparent(new JPanel(new BorderLayout(0, 12)));
        body.add(buildSummary(), BorderLayout.NORTH);
        JPanel list = Theme.transparent(new JPanel(new BorderLayout(0, 10)));
        list.add(buildFilterBar(), BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(tblRatings);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        list.add(scroll, BorderLayout.CENTER);
        body.add(list, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        perform(() -> {
            ClassSession chosen = (ClassSession) cmbClass.getSelectedItem();
            List<ClassSession> rated = service.getRatedSessions(instructor.getId());
            cmbClass.removeAllItems();
            cmbClass.addItem(null);
            rated.forEach(cmbClass::addItem);
            cmbClass.setSelectedItem(chosen != null && rated.contains(chosen) ? chosen : null);
            tableModel.setClassTitles(rated.stream().collect(Collectors.toMap(ClassSession::getId,
                    s -> s.getTitle() + ", " + DateUtil.format(s.getDate()), (a, b) -> a)));
            updateInsights();
            onSearch();
        });
    }

    private void onSearch() throws SdamsException {
        RatingSearchCriteria criteria = buildCriteria();
        List<Rating> ratings = service.search(instructor.getId(), criteria);
        tableModel.setRows(ratings);
        updateSummary(service.getSummary(instructor.getId(), criteria));
    }

    private void onResetSearch() throws SdamsException {
        cmbClass.setSelectedItem(null);
        cmbPeriod.setSelectedIndex(0);
        spnMinScore.setValue(1);
        spnMaxScore.setValue(5);
        onSearch();
    }

    private void onExport() throws SdamsException {
        Path target = chooseExportFile("rating_report_" + instructor.getId() + ".txt");
        if (target != null) {
            reportService.exportRatingReport(instructor, target);
            showSuccess("The rating report was exported to:\n" + target.toAbsolutePath());
        }
    }

    private void updateSummary(RatingSummary summary) {
        boolean any = summary.getTotalRatings() > 0;
        lblAverage.setText(any ? String.format(Locale.ROOT, "%.2f", summary.getAverageScore()) : "-");
        lblAverage.setForeground(!any ? Theme.MUTED
                : summary.getAverageScore() >= 4 ? Theme.SUCCESS
                : summary.getAverageScore() >= LOW_RATING_THRESHOLD ? Theme.WARNING : Theme.ACCENT);
        lblTotal.setText("out of 5  |  " + summary.getTotalRatings() + " rating(s) shown");
        chart.setSummary(summary);
    }

    /** Shows monthly averages of this year and classes rated below 3. */
    private void updateInsights() {
        int year = LocalDate.now().getYear();
        Map<YearMonth, Double> monthly = service.getMonthlyAverages(instructor.getId(), year);
        List<ClassSession> low = service.getLowRatedSessions(instructor.getId(), LOW_RATING_THRESHOLD);
        StringBuilder html = new StringBuilder("<html><b>Monthly average " + year + ":</b> ");
        if (monthly.isEmpty()) {
            html.append("no ratings yet");
        } else {
            html.append(monthly.entrySet().stream()
                    .map(e -> e.getKey().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " "
                            + String.format(Locale.ROOT, "%.1f", e.getValue()))
                    .collect(Collectors.joining(" &middot; ")));
        }
        html.append("<br><b>Needs attention (below ").append(LOW_RATING_THRESHOLD).append("):</b> ");
        if (low.isEmpty()) {
            html.append("<font color='#2E7D32'>none, well done</font>");
        } else {
            html.append("<font color='#C62828'>").append(low.stream()
                    .map(s -> s.getId() + " " + s.getTitle()).collect(Collectors.joining(", "))).append("</font>");
        }
        lblInsights.setText(html.append("</html>").toString());
    }

    private RatingSearchCriteria buildCriteria() {
        RatingSearchCriteria criteria = new RatingSearchCriteria();
        ClassSession chosen = (ClassSession) cmbClass.getSelectedItem();
        criteria.setClassId(chosen == null ? null : chosen.getId());
        criteria.setScoreRange((Integer) spnMinScore.getValue(), (Integer) spnMaxScore.getValue());
        LocalDate today = LocalDate.now();
        switch (cmbPeriod.getSelectedIndex()) {
            case 1 -> criteria.setDateRange(today.minusDays(30), today);
            case 2 -> criteria.setDateRange(today.minusDays(90), today);
            case 3 -> criteria.setDateRange(today.withDayOfYear(1), today);
            default -> criteria.setDateRange(null, null);
        }
        return criteria;
    }

    private void setUpTable() {
        Theme.styleTable(tblRatings);
        tblRatings.setRowSorter(new TableRowSorter<>(tableModel));
        tblRatings.setDefaultRenderer(Integer.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(javax.swing.JTable table, Object value,
                    boolean selected, boolean focus, int row, int column) {
                super.getTableCellRendererComponent(table, value, selected, focus, row, column);
                int score = (Integer) value;
                setText("★".repeat(score) + "☆".repeat(5 - score) + "  " + score);
                setForeground(score >= 4 ? Theme.SUCCESS : score == 3 ? Theme.WARNING : Theme.ACCENT);
                // the logical Dialog font falls back to a symbol font, so the stars show on every OS
                setFont(new java.awt.Font(java.awt.Font.DIALOG, java.awt.Font.PLAIN, 13));
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        });
        Theme.setColumnWidths(tblRatings, 95, 75, 200, 120, 420);
    }

    private JPanel buildSummary() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(24, 0));
        JPanel left = Theme.transparent(new JPanel());
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(Theme.heading("Average rating"));
        lblAverage.setFont(Theme.STAT.deriveFont(38f));
        left.add(lblAverage);
        left.add(lblTotal);
        left.add(javax.swing.Box.createVerticalStrut(12));
        lblInsights.setFont(Theme.SMALL);
        left.add(lblInsights);
        card.add(left, BorderLayout.WEST);
        JPanel right = Theme.transparent(new JPanel(new BorderLayout(0, 6)));
        right.add(Theme.heading("Score distribution"), BorderLayout.NORTH);
        right.add(chart, BorderLayout.CENTER);
        card.add(right, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildFilterBar() {
        JPanel bar = Theme.transparent(new JPanel(new BorderLayout()));
        JPanel left = Theme.transparent(new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)));
        JButton btnSearch = Theme.primaryButton("Search");
        JButton btnReset = Theme.secondaryButton("Reset");
        JButton btnExport = Theme.secondaryButton("Export Report");
        btnSearch.addActionListener(e -> perform(this::onSearch));
        btnReset.addActionListener(e -> perform(this::onResetSearch));
        btnExport.addActionListener(e -> perform(this::onExport));
        left.add(new JLabel("Class"));
        left.add(cmbClass);
        left.add(new JLabel("Period"));
        left.add(cmbPeriod);
        left.add(new JLabel("Score"));
        left.add(spnMinScore);
        left.add(new JLabel("to"));
        left.add(spnMaxScore);
        left.add(btnSearch);
        left.add(btnReset);
        bar.add(left, BorderLayout.WEST);
        JPanel right = Theme.transparent(new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0)));
        right.add(btnExport);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }
}
