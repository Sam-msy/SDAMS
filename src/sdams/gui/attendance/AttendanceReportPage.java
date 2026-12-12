package sdams.gui.attendance;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import sdams.exception.SdamsException;
import sdams.gui.common.BasePage;
import sdams.gui.common.Card;
import sdams.gui.common.Dialogs;
import sdams.gui.common.Inputs;
import sdams.gui.common.StatCard;
import sdams.gui.common.StyledButton;
import sdams.gui.common.TableStyler;
import sdams.gui.common.Theme;
import sdams.gui.common.Toolbar;
import sdams.model.Staff;
import sdams.service.AttendanceReportService;
import sdams.service.AttendanceReportService.ClassRow;
import sdams.service.AttendanceReportService.StudentRow;
import sdams.service.AttendanceReportService.Summary;
import sdams.util.DateUtil;

/**
 * Reports: attendance figures for a period of class dates, shown by class or by student, with the totals
 * above the table and an export to a text file.
 *
 * @author Attendance Officer module
 */
final class AttendanceReportPage extends BasePage {

    private static final long serialVersionUID = 1L;
    private static final String BY_CLASS = "By class";
    private static final String BY_STUDENT = "By student";

    private final transient AttendanceReportService reports;
    private final transient Staff officer;
    private final JTextField fromField = Inputs.textField(10);
    private final JTextField toField = Inputs.textField(10);
    private final JComboBox<String> typeBox = new JComboBox<>(new String[] {BY_CLASS, BY_STUDENT});
    private final JTable table = new JTable();
    private final StatCard totalCard = new StatCard("Records marked", "-");
    private final StatCard presentCard = new StatCard("Present", "-");
    private final StatCard lateCard = new StatCard("Late", "-");
    private final StatCard absentCard = new StatCard("Absent", "-");
    private final StatCard rateCard = new StatCard("Attendance rate", "-");

    AttendanceReportPage(AttendanceReportService reports, Staff officer) {
        this.reports = reports;
        this.officer = officer;

        LocalDate today = LocalDate.now();
        fromField.setText(DateUtil.format(today.withDayOfYear(1)));
        toField.setText(DateUtil.format(today));
        fromField.setToolTipText("First class date, dd/mm/yyyy");
        toField.setToolTipText("Last class date, dd/mm/yyyy");
        StyledButton generate = StyledButton.primary("Generate");
        generate.addActionListener(e -> generate());
        typeBox.addActionListener(e -> generate());
        StyledButton export = StyledButton.secondary("Export report");
        export.addActionListener(e -> export());
        setToolbar(new Toolbar().addLeft(fromField).addLeft(toField).addLeft(typeBox).addLeft(generate).addRight(export));

        JPanel cards = new JPanel(new GridLayout(1, 0, Theme.MD, 0));
        cards.setOpaque(false);
        for (StatCard card : new StatCard[] {totalCard, presentCard, lateCard, absentCard, rateCard}) {
            cards.add(card);
        }
        Card tableCard = new Card(null, 0);
        tableCard.setContent(TableStyler.scrollPane(table));
        JPanel body = new JPanel(new BorderLayout(0, Theme.MD));
        body.setOpaque(false);
        body.add(cards, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);
        setBody(body);
    }

    @Override
    public void onShow() {
        generate();
    }

    // ------------------------------------------------------------ generating

    private void generate() {
        LocalDate[] period = readPeriod();
        if (period == null) {
            return;
        }
        Summary summary = reports.summary(period[0], period[1]);
        totalCard.setValue(String.valueOf(summary.getTotal()));
        totalCard.setHint(summary.getUnmarked() + " not marked yet");
        presentCard.setValue(String.valueOf(summary.getPresent()));
        presentCard.setHint(share(summary.getPresent(), summary.getTotal()));
        lateCard.setValue(String.valueOf(summary.getLate()));
        lateCard.setHint(share(summary.getLate(), summary.getTotal()));
        absentCard.setValue(String.valueOf(summary.getAbsent()));
        absentCard.setHint(share(summary.getAbsent(), summary.getTotal()));
        rateCard.setValue(summary.getRate() == null ? "-" : String.format(Locale.ROOT, "%.0f%%", summary.getRate()));
        rateCard.setHint("Present and late");

        if (BY_STUDENT.equals(typeBox.getSelectedItem())) {
            showStudents(reports.byStudent(period[0], period[1]));
        } else {
            showClasses(reports.byClass(period[0], period[1]));
        }
    }

    private void showClasses(List<ClassRow> rows) {
        DefaultTableModel model = newModel(new String[] {"Class", "Title", "Date", "Time", "Booked", "Present", "Late",
            "Absent", "Not marked", "Rate"}, 4, 8);
        for (ClassRow row : rows) {
            model.addRow(new Object[] {row.getSession().getId(), row.getSession().getTitle().toString(),
                DateUtil.format(row.getSession().getDate()), row.getSession().getTimeRange(), row.getBooked(),
                row.getPresent(), row.getLate(), row.getAbsent(), row.getUnmarked(), row.getRate()});
        }
        install(model, 9, 70, 100, 100, 125, 70, 80, 60, 70, 100, 70);
    }

    private void showStudents(List<StudentRow> rows) {
        DefaultTableModel model = newModel(new String[] {"Student ID", "Name", "Present", "Late", "Absent", "Total",
            "Rate"}, 2, 5);
        for (StudentRow row : rows) {
            model.addRow(new Object[] {row.getStudentId(), row.getName(), row.getPresent(), row.getLate(),
                row.getAbsent(), row.getTotal(), row.getRate()});
        }
        install(model, 6, 90, 240, 90, 70, 80, 70, 80);
    }

    /** A table model whose columns from {@code firstNumber} to {@code lastNumber} are integers and the one after is the rate. */
    private static DefaultTableModel newModel(String[] columns, int firstNumber, int lastNumber) {
        return new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                if (column >= firstNumber && column <= lastNumber) {
                    return Integer.class;
                }
                return column == lastNumber + 1 ? Double.class : String.class;
            }
        };
    }

    private void install(DefaultTableModel model, int rateColumn, int... widths) {
        table.setModel(model);
        Theme.styleTable(table);
        Theme.setColumnWidths(table, widths);
        table.getColumnModel().getColumn(rateColumn).setCellRenderer(Theme.numberRenderer("%.0f%%", "-"));
    }

    private static String share(int part, int total) {
        return total == 0 ? " " : String.format(Locale.ROOT, "%.0f%% of records", 100.0 * part / total);
    }

    /** @return {from, to}, or null (after telling the person) if the dates are not usable */
    private LocalDate[] readPeriod() {
        Inputs.setError(fromField, false);
        Inputs.setError(toField, false);
        LocalDate from = parse(fromField);
        LocalDate to = parse(toField);
        if (from == null || to == null) {
            Dialogs.error(this, "Check the dates", "Enter both dates as dd/mm/yyyy, for example 01/01/2026.");
            return null;
        }
        if (from.isAfter(to)) {
            Inputs.setError(fromField, true);
            Dialogs.error(this, "Check the dates", "The first date must not be after the last date.");
            return null;
        }
        return new LocalDate[] {from, to};
    }

    private static LocalDate parse(JTextField field) {
        try {
            return DateUtil.parseDate(field.getText().trim());
        } catch (RuntimeException ex) {
            Inputs.setError(field, true);
            return null;
        }
    }

    // ------------------------------------------------------------ export

    private void export() {
        LocalDate[] period = readPeriod();
        if (period == null) {
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save attendance report");
        chooser.setSelectedFile(new File("attendance-report-" + period[0] + "-to-" + period[1] + ".txt"));
        chooser.setFileFilter(new FileNameExtensionFilter("Text files (*.txt)", "txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path target = chooser.getSelectedFile().toPath();
        try {
            reports.export(officer, period[0], period[1], target);
            Dialogs.info(this, "Report saved", "The attendance report was saved to\n" + target);
        } catch (SdamsException ex) {
            Dialogs.error(this, "Cannot save the report", ex.getMessage());
        }
    }
}
