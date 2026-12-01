package sdams.gui.instructor;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import sdams.gui.common.Theme;
import sdams.model.ClassSession;
import sdams.model.Student;
import sdams.util.DateUtil;

/**
 * Read-only list of the students booked into a class.
 *
 * @author Su Simin (TP095292)
 */
public class ClassRosterDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final JTable tblRoster;

    /**
     * @param owner    the parent window
     * @param session  the class
     * @param students students with an active booking
     */
    public ClassRosterDialog(Window owner, ClassSession session, List<Student> students) {
        super(owner, "Class Roster - " + session.getId(), ModalityType.APPLICATION_MODAL);
        EntityTableModel<Student> model = new EntityTableModel<>(
                new String[] {"No.", "Student ID", "Name", "Gender", "Contact", "Emergency Contact"}) {
            private static final long serialVersionUID = 1L;

            @Override
            protected Object getColumnValue(Student s, int column) {
                return switch (column) {
                    case 0 -> findRow(x -> x == s) + 1;
                    case 1 -> s.getId();
                    case 2 -> s.getName();
                    case 3 -> s.getGender();
                    case 4 -> s.getContactNumber();
                    case 5 -> s.getEmergencyContact() == null ? "-" : s.getEmergencyContact();
                    default -> "";
                };
            }
        };
        model.setRows(students);
        tblRoster = new JTable(model);
        Theme.styleTable(tblRoster);
        Theme.setColumnWidths(tblRoster, 45, 85, 170, 70, 120, 140);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBackground(Theme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));
        JLabel lblHeader = new JLabel("<html><b>" + session.getId() + " " + session.getTitle() + "</b><br>"
                + session.getDate().format(DateUtil.DISPLAY_DATE) + ", " + session.getTimeRange() + ", Room "
                + session.getClassroomNumber() + "<br>" + students.size() + " student(s) booked, "
                + session.getBookedSeat() + " of " + session.getCapacity() + " seats taken</html>");
        content.add(lblHeader, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(tblRoster);
        scroll.setPreferredSize(new Dimension(660, 260));
        content.add(students.isEmpty() ? Theme.hint("No students have booked this class yet.") : scroll,
                BorderLayout.CENTER);
        JPanel buttons = Theme.transparent(new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0)));
        JButton btnClose = Theme.primaryButton("Close");
        btnClose.addActionListener(e -> dispose());
        buttons.add(btnClose);
        content.add(buttons, BorderLayout.SOUTH);

        setContentPane(content);
        pack();
        setLocationRelativeTo(owner);
    }
}
