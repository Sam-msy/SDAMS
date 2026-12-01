package sdams.gui.instructor;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import sdams.gui.common.Theme;
import sdams.model.FacilityProblem;
import sdams.util.DateUtil;

/**
 * Read-only view of every detail of a facility problem, including how long
 * it has been open or how long it took to resolve.
 *
 * @author Su Simin (TP095292)
 */
public class ProblemDetailDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    /**
     * @param owner   the parent window
     * @param problem the problem to show
     */
    public ProblemDetailDialog(Window owner, FacilityProblem problem) {
        super(owner, "Facility Problem " + problem.getId(), ModalityType.APPLICATION_MODAL);
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(Theme.SURFACE);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 0, 4, 14);
        c.anchor = GridBagConstraints.NORTHWEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;
        row = addRow(grid, c, row, "Problem ID", new JLabel(problem.getId()));
        JLabel status = new JLabel(problem.getStatus().getDisplayName());
        status.setFont(Theme.BODY_BOLD);
        row = addRow(grid, c, row, "Status", status);
        row = addRow(grid, c, row, "Classroom", new JLabel("Room " + problem.getLocation()));
        row = addRow(grid, c, row, "Priority", new JLabel(problem.getPriority().getDisplayName()));
        row = addRow(grid, c, row, "Description", textBlock(problem.getDescription()));
        row = addRow(grid, c, row, "Recorded", new JLabel(DateUtil.format(problem.getRecordedDate())
                + "  (" + DateUtil.formatDays(problem.getAgeInDays()) + " ago)"));
        row = addRow(grid, c, row, "Last updated", new JLabel(DateUtil.format(problem.getUpdateDate())));
        addRow(grid, c, row, "Time to resolve", new JLabel(problem.isOpen() ? "Not resolved yet"
                : DateUtil.formatDays(problem.getDaysToResolve())));

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(Theme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(16, 20, 14, 20));
        content.add(grid, BorderLayout.CENTER);
        JPanel buttons = Theme.transparent(new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0)));
        JButton btnClose = Theme.primaryButton("Close");
        btnClose.addActionListener(e -> dispose());
        buttons.add(btnClose);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private static int addRow(JPanel grid, GridBagConstraints c, int row, String label, JComponent value) {
        c.gridy = row;
        c.gridx = 0;
        c.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setForeground(Theme.MUTED);
        grid.add(lbl, c);
        c.gridx = 1;
        c.weightx = 1;
        grid.add(value, c);
        return row + 1;
    }

    private static JComponent textBlock(String text) {
        JTextArea area = new JTextArea(text, 3, 34);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setBackground(Theme.BACKGROUND);
        area.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        return scroll;
    }
}
