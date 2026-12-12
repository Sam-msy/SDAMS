package sdams.gui.attendance;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import sdams.exception.RecordNotFoundException;
import sdams.gui.common.BasePage;
import sdams.gui.common.Card;
import sdams.gui.common.Dialogs;
import sdams.gui.common.Inputs;
import sdams.gui.common.StyledButton;
import sdams.gui.common.TableStyler;
import sdams.gui.common.Theme;
import sdams.gui.common.Toolbar;
import sdams.model.Attendance;
import sdams.model.Staff;
import sdams.model.enums.AttendanceStatus;
import sdams.service.AttendanceService;
import sdams.service.AttendanceService.Row;
import sdams.util.DateUtil;

/**
 * Attendance Records: every record in one table. Search by ID, student, class or remark, filter by status
 * and by class date, then edit or delete the selected record.
 *
 * @author Attendance Officer module
 */
final class AttendanceRecordsPage extends BasePage {

    private static final long serialVersionUID = 1L;

    private final transient AttendanceService service;
    private final transient Staff officer;
    private final JTextField search = Inputs.textField(16);
    private final JComboBox<Object> statusBox = new JComboBox<>();
    private final JTextField fromField = Inputs.textField(10);
    private final JTextField toField = Inputs.textField(10);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"ID", "Date", "Class", "Student", "Status", "Marked by", "Time", "Remark"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final StyledButton editButton = StyledButton.secondary("Edit");
    private final StyledButton deleteButton = StyledButton.danger("Delete");
    private transient List<Row> rows = new ArrayList<>();

    AttendanceRecordsPage(AttendanceService service, Staff officer) {
        this.service = service;
        this.officer = officer;

        Inputs.setPlaceholder(search, "Search records");
        Inputs.setPlaceholder(fromField, "From date");
        Inputs.setPlaceholder(toField, "To date");
        fromField.setToolTipText("Class date, dd/mm/yyyy");
        toField.setToolTipText("Class date, dd/mm/yyyy");
        DefaultComboBoxModel<Object> statuses = new DefaultComboBoxModel<>();
        statuses.addElement(null); // null means "all statuses"
        for (AttendanceStatus status : AttendanceStatus.values()) {
            statuses.addElement(status);
        }
        statusBox.setModel(statuses);
        statusBox.setRenderer(Theme.allOptionRenderer("All statuses"));

        StyledButton reset = StyledButton.ghost("Reset");
        reset.addActionListener(e -> {
            search.setText("");
            fromField.setText("");
            toField.setText("");
            statusBox.setSelectedIndex(0);
        });
        editButton.addActionListener(e -> editSelected());
        deleteButton.addActionListener(e -> deleteSelected());
        setToolbar(new Toolbar().addLeft(search).addLeft(statusBox).addLeft(fromField).addLeft(toField)
                .addLeft(reset).addRight(editButton).addRight(deleteButton));

        DocumentListener refreshOnChange = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refresh();
            }
        };
        search.getDocument().addDocumentListener(refreshOnChange);
        fromField.getDocument().addDocumentListener(refreshOnChange);
        toField.getDocument().addDocumentListener(refreshOnChange);
        statusBox.addActionListener(e -> refresh());

        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(4).setCellRenderer(TableStyler.statusRenderer());
        Theme.setColumnWidths(table, 70, 90, 120, 190, 90, 80, 60, 230);
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    editSelected();
                }
            }
        });
        Card card = new Card(null, 0);
        card.setContent(TableStyler.scrollPane(table));
        setBody(card);
        updateButtons();
    }

    @Override
    public void onShow() {
        refresh();
    }

    private void refresh() {
        String keepId = selectedRow() == null ? null : selectedRow().getAttendance().getId();
        rows = service.search(search.getText(), (AttendanceStatus) statusBox.getSelectedItem(),
                readDate(fromField), readDate(toField));
        model.setRowCount(0);
        int select = -1;
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            Attendance a = row.getAttendance();
            model.addRow(new Object[] {a.getId(), DateUtil.format(a.getDate()), a.getClassId() + " " + row.getClassTitle(),
                a.getStudentId() + " " + row.getStudentName(), a.getStatus().toString(), a.getMarkedBy(),
                DateUtil.format(a.getMarkedTime()), a.getRemark() == null ? "-" : a.getRemark()});
            if (a.getId().equals(keepId)) {
                select = i;
            }
        }
        if (select >= 0) {
            table.setRowSelectionInterval(select, select);
        }
        updateButtons();
    }

    /** A blank field means "no limit". A wrong date turns the field red and is ignored. */
    private static LocalDate readDate(JTextField field) {
        String text = field.getText().trim();
        Inputs.setError(field, false);
        if (text.isEmpty()) {
            return null;
        }
        try {
            return DateUtil.parseDate(text);
        } catch (RuntimeException ex) {
            Inputs.setError(field, true);
            return null;
        }
    }

    private Row selectedRow() {
        int index = table.getSelectedRow();
        return index >= 0 && index < rows.size() ? rows.get(index) : null;
    }

    private void updateButtons() {
        boolean selected = selectedRow() != null;
        editButton.setEnabled(selected);
        deleteButton.setEnabled(selected);
    }

    private void editSelected() {
        Row row = selectedRow();
        if (row == null) {
            return;
        }
        Attendance a = row.getAttendance();
        if (AttendanceDialog.show(this, service, officer, a.getStudentId() + "  " + row.getStudentName(),
                a.getClassId() + "  " + row.getClassTitle() + "  " + DateUtil.format(a.getDate()), a.getBookingId(), a)) {
            refresh();
        }
    }

    private void deleteSelected() {
        Row row = selectedRow();
        if (row == null) {
            return;
        }
        Attendance a = row.getAttendance();
        if (Dialogs.confirm(this, "Delete record", "Delete attendance record " + a.getId() + " of "
                + row.getStudentName() + " (" + a.getStatus() + ", " + DateUtil.format(a.getDate())
                + ")? This cannot be undone.", "Delete")) {
            try {
                service.delete(a.getId());
            } catch (RecordNotFoundException ex) {
                Dialogs.error(this, "Cannot delete", ex.getMessage());
            }
            refresh();
        }
    }
}
