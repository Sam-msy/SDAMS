package sdams.gui.instructor;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.table.TableRowSorter;
import sdams.exception.SdamsException;
import sdams.gui.common.Theme;
import sdams.model.Instructor;
import sdams.model.enums.SessionPhase;
import sdams.model.report.ClassPerformance;
import sdams.service.InstructorReportService;
import sdams.util.DataFormat;
import sdams.util.DateUtil;

/**
 * "Class Performance" report: how full each class in a period was and how
 * students rated it, with totals and export.
 *
 * @author Su Simin (TP095292)
 */
public class ClassPerformancePanel extends BasePanel {

    private static final long serialVersionUID = 1L;

    private final transient InstructorReportService reportService;
    private final ClassPerformanceTableModel tableModel = new ClassPerformanceTableModel();
    private final JTable tblPerformance = new JTable(tableModel);
    private final JSpinner spnFrom = new JSpinner(new SpinnerDateModel());
    private final JSpinner spnTo = new JSpinner(new SpinnerDateModel());
    private final JLabel lblTotals = new JLabel(" ");

    public ClassPerformancePanel(Instructor instructor, InstructorReportService reportService) {
        super("Class Performance", instructor);
        this.reportService = reportService;
        spnFrom.setEditor(new JSpinner.DateEditor(spnFrom, DateUtil.DATE_PATTERN));
        spnTo.setEditor(new JSpinner.DateEditor(spnTo, DateUtil.DATE_PATTERN));
        ((JSpinner.DefaultEditor) spnFrom.getEditor()).getTextField().setColumns(8);
        ((JSpinner.DefaultEditor) spnTo.getEditor()).getTextField().setColumns(8);
        LocalDate today = LocalDate.now();
        spnFrom.setValue(DateUtil.toDate(today.withDayOfYear(1)));
        spnTo.setValue(DateUtil.toDate(today.withDayOfYear(today.lengthOfYear())));
        registerField("from", spnFrom);
        setUpTable();

        JPanel body = Theme.transparent(new JPanel(new BorderLayout(0, 12)));
        JPanel bar = Theme.transparent(new JPanel(new BorderLayout()));
        JPanel left = Theme.transparent(new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)));
        JButton btnGenerate = Theme.primaryButton("Generate");
        JButton btnExport = Theme.secondaryButton("Export Report");
        btnGenerate.addActionListener(e -> perform(this::onGenerate));
        btnExport.addActionListener(e -> perform(this::onExport));
        left.add(new JLabel("From"));
        left.add(spnFrom);
        left.add(new JLabel("To"));
        left.add(spnTo);
        left.add(btnGenerate);
        left.add(Theme.hint("Cancelled classes are excluded."));
        bar.add(left, BorderLayout.WEST);
        JPanel right = Theme.transparent(new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0)));
        right.add(btnExport);
        bar.add(right, BorderLayout.EAST);
        body.add(bar, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(tblPerformance);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        body.add(scroll, BorderLayout.CENTER);
        JPanel totals = Theme.card();
        totals.setLayout(new BorderLayout());
        totals.add(lblTotals, BorderLayout.CENTER);
        body.add(totals, BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        perform(this::onGenerate);
    }

    private void onGenerate() throws SdamsException {
        List<ClassPerformance> rows = reportService.getClassPerformance(instructor.getId(), from(), to());
        tableModel.setRows(rows);
        updateTotals(rows);
    }

    private void onExport() throws SdamsException {
        Path target = chooseExportFile("class_performance_" + instructor.getId() + ".txt");
        if (target != null) {
            reportService.exportPerformanceReport(instructor, from(), to(), target);
            showSuccess("The performance report was exported to:\n" + target.toAbsolutePath());
        }
    }

    private void updateTotals(List<ClassPerformance> rows) {
        if (rows.isEmpty()) {
            lblTotals.setText("No classes in this period.");
            return;
        }
        int booked = rows.stream().mapToInt(p -> p.getSession().getBookedSeat()).sum();
        int seats = rows.stream().mapToInt(p -> p.getSession().getCapacity()).sum();
        long completed = rows.stream().filter(p -> p.getSession().getPhase() == SessionPhase.COMPLETED).count();
        double bookedValue = rows.stream().mapToDouble(p -> p.getSession().getPrice() * p.getSession().getBookedSeat()).sum();
        int ratings = rows.stream().mapToInt(ClassPerformance::getRatingCount).sum();
        double ratingSum = rows.stream().mapToDouble(p -> p.getAverageRating() * p.getRatingCount()).sum();
        lblTotals.setText(String.format(Locale.ROOT,
                "<html><b>%d classes</b> (%d completed) &nbsp;|&nbsp; %d of %d seats booked (%.0f%%)"
                + " &nbsp;|&nbsp; booked value %s &nbsp;|&nbsp; average rating %s</html>",
                rows.size(), completed, booked, seats, booked * 100.0 / seats, DataFormat.formatPrice(bookedValue),
                ratings == 0 ? "-" : String.format(Locale.ROOT, "%.2f from %d rating(s)", ratingSum / ratings, ratings)));
    }

    private LocalDate from() throws SdamsException {
        commitSpinner(spnFrom, "from", "From date");
        return DateUtil.toLocalDate((Date) spnFrom.getValue());
    }

    private LocalDate to() throws SdamsException {
        commitSpinner(spnTo, "from", "To date");
        return DateUtil.toLocalDate((Date) spnTo.getValue());
    }

    private void setUpTable() {
        Theme.styleTable(tblPerformance);
        tblPerformance.setRowSorter(new TableRowSorter<>(tableModel));
        tblPerformance.setDefaultRenderer(SessionPhase.class, new StatusCellRenderer());
        tblPerformance.getColumnModel().getColumn(6).setCellRenderer(Theme.numberRenderer("%.0f%%", "-"));
        tblPerformance.getColumnModel().getColumn(8).setCellRenderer(Theme.numberRenderer("%.1f", "-"));
        Theme.setColumnWidths(tblPerformance, 70, 110, 100, 120, 100, 90, 70, 70, 90);
    }
}
