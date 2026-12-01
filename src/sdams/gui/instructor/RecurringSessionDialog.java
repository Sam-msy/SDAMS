package sdams.gui.instructor;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import sdams.gui.common.Theme;
import sdams.model.ClassSession;
import sdams.service.ClassScheduleService;
import sdams.util.DateUtil;

/**
 * Asks how many weeks a class should repeat and previews the dates.
 *
 * @author Su Simin (TP095292)
 */
public class RecurringSessionDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final transient ClassSession template;
    private final JSpinner spnWeeks = new JSpinner(new SpinnerNumberModel(8,
            ClassScheduleService.MIN_RECURRING_WEEKS, ClassScheduleService.MAX_RECURRING_WEEKS, 1));
    private final JLabel lblPreview = new JLabel();
    private int weeks;

    /**
     * @param owner    the parent window
     * @param template the first class of the series
     */
    public RecurringSessionDialog(Window owner, ClassSession template) {
        super(owner, "Repeat Weekly", ModalityType.APPLICATION_MODAL);
        this.template = template;

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(Theme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(18, 20, 14, 20));
        JPanel row = Theme.transparent(new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)));
        row.add(new JLabel("Repeat the " + template.getTitle() + " class for"));
        row.add(spnWeeks);
        row.add(new JLabel("weeks (" + ClassScheduleService.MIN_RECURRING_WEEKS + " to "
                + ClassScheduleService.MAX_RECURRING_WEEKS + ")"));
        content.add(row, BorderLayout.NORTH);
        lblPreview.setBorder(Theme.cardBorder(10));
        content.add(lblPreview, BorderLayout.CENTER);

        JPanel buttons = Theme.transparent(new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)));
        JButton btnCreate = Theme.primaryButton("Create Classes");
        JButton btnBack = Theme.secondaryButton("Back");
        btnCreate.addActionListener(e -> {
            weeks = (Integer) spnWeeks.getValue();
            dispose();
        });
        btnBack.addActionListener(e -> dispose());
        buttons.add(btnBack);
        buttons.add(btnCreate);
        content.add(buttons, BorderLayout.SOUTH);

        spnWeeks.addChangeListener(e -> updatePreview());
        updatePreview();
        setContentPane(content);
        getRootPane().setDefaultButton(btnCreate);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /**
     * Shows the dialog and waits until it is closed.
     *
     * @return the number of weeks chosen, or 0 if the user went back
     */
    public int showDialog() {
        weeks = 0;
        setVisible(true);
        return weeks;
    }

    private void updatePreview() {
        int count = (Integer) spnWeeks.getValue();
        LocalDate first = template.getDate();
        LocalDate last = first.plusWeeks(count - 1L);
        String day = first.getDayOfWeek().getDisplayName(java.time.format.TextStyle.FULL, Locale.ENGLISH);
        lblPreview.setText("<html><b>Every " + day + ", " + template.getTimeRange() + "</b> in Room "
                + template.getClassroomNumber() + "<br>From " + first.format(DateUtil.DISPLAY_DATE) + " to "
                + last.format(DateUtil.DISPLAY_DATE) + " (" + count + " classes)<br><br>"
                + "All weeks are checked for clashes first;<br>"
                + "if any week clashes, no class is created.</html>");
    }
}
