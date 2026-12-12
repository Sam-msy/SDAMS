package sdams.gui.attendance;

import java.awt.Component;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.gui.common.Dialogs;
import sdams.gui.common.FormDialog;
import sdams.gui.common.FormField;
import sdams.gui.common.Inputs;
import sdams.gui.common.Theme;
import sdams.model.Attendance;
import sdams.model.Staff;
import sdams.model.enums.AttendanceStatus;
import sdams.service.AttendanceService;

/**
 * The small form used to mark one student or to change an existing record: status and an optional
 * remark. Both the Manage Attendance and the Attendance Records screens use it.
 *
 * @author Attendance Officer module
 */
final class AttendanceDialog {

    private AttendanceDialog() {
    }

    /**
     * @param studentText e.g. "S002  Sarah Chong"
     * @param classText   e.g. "CL011  Karate  07/03/2026"
     * @param bookingId   the booking to mark (used when {@code existing} is null)
     * @param existing    the record to change, or null to create one for {@code bookingId}
     * @return true if a record was saved
     */
    static boolean show(Component parent, AttendanceService service, Staff officer, String studentText,
            String classText, String bookingId, Attendance existing) {
        JComboBox<AttendanceStatus> status = new JComboBox<>(AttendanceStatus.values());
        status.setSelectedItem(existing == null ? AttendanceStatus.PRESENT : existing.getStatus());
        JTextField remark = Inputs.textField(24);
        if (existing != null && existing.getRemark() != null) {
            remark.setText(existing.getRemark());
        }
        FormField statusField = new FormField("Status", status);
        FormField remarkField = new FormField("Remark (optional)", remark);

        JLabel who = new JLabel(studentText);
        who.setFont(Theme.FONT_BODY_BOLD);
        who.setForeground(Theme.TEXT);
        JLabel what = new JLabel(classText);
        what.setFont(Theme.FONT_CAPTION);
        what.setForeground(Theme.TEXT_MUTED);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        for (JComponent c : new JComponent[] {who, what, statusField, remarkField}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        body.add(who);
        body.add(what);
        body.add(javax.swing.Box.createVerticalStrut(Theme.MD));
        body.add(statusField);
        body.add(remarkField);

        boolean[] saved = {false};
        FormDialog dialog = new FormDialog(SwingUtilities.getWindowAncestor(parent),
                existing == null ? "Mark attendance" : "Update attendance", body, "Save");
        dialog.setSubmitHandler(() -> {
            remarkField.clearError();
            try {
                AttendanceStatus chosen = (AttendanceStatus) status.getSelectedItem();
                if (existing == null) {
                    service.mark(bookingId, chosen, remark.getText(), officer);
                } else {
                    service.update(existing.getId(), chosen, remark.getText(), officer);
                }
                saved[0] = true;
                return true;
            } catch (ValidationException ex) {
                remarkField.setError(ex.getMessage());
                return false;
            } catch (SdamsException ex) {
                Dialogs.error(body, "Cannot save", ex.getMessage());
                return false;
            }
        });
        dialog.showDialog();
        return saved[0];
    }
}
