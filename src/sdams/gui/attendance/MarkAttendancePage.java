package sdams.gui.attendance;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import sdams.exception.RecordNotFoundException;
import sdams.exception.SdamsException;
import sdams.gui.common.BasePage;
import sdams.gui.common.Card;
import sdams.gui.common.Dialogs;
import sdams.gui.common.StyledButton;
import sdams.gui.common.TableStyler;
import sdams.gui.common.Theme;
import sdams.gui.common.Toolbar;
import sdams.model.ClassSession;
import sdams.model.Staff;
import sdams.service.AttendanceService;
import sdams.service.AttendanceService.Progress;
import sdams.service.AttendanceService.RosterEntry;
import sdams.util.DateUtil;

/**
 * Manage Attendance: pick a class that has started, then mark each booked student as present, late or absent.
 * Marked students can be changed or cleared. The class list shows how many students of each class are marked.
 *
 * @author Attendance Officer module
 */
final class MarkAttendancePage extends BasePage {

    private static final long serialVersionUID = 1L;
    private static final String NOT_MARKED = "Not marked";

    private final transient AttendanceService service;
    private final transient Staff officer;
    private final JComboBox<ClassChoice> classBox = new JComboBox<>();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"Student ID", "Student", "Booking", "Status", "Remark", "Marked by", "Time"}, 0) {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);
    private final JLabel info = new JLabel(" ");
    private final StyledButton markButton = StyledButton.primary("Mark / Update");
    private final StyledButton allPresentButton = StyledButton.secondary("Mark all present");
    private final StyledButton deleteButton = StyledButton.danger("Delete record");
    private transient List<RosterEntry> roster = new ArrayList<>();
    private boolean loading;

    MarkAttendancePage(AttendanceService service, Staff officer) {
        this.service = service;
        this.officer = officer;

        classBox.setPreferredSize(new Dimension(400, Theme.BUTTON_HEIGHT));
        classBox.setMaximumSize(new Dimension(400, Theme.BUTTON_HEIGHT));
        classBox.addActionListener(e -> {
            if (!loading) {
                loadRoster();
            }
        });
        markButton.addActionListener(e -> markSelected());
        allPresentButton.addActionListener(e -> markAllPresent());
        deleteButton.addActionListener(e -> deleteSelected());
        setToolbar(new Toolbar().addLeft(classBox).addRight(allPresentButton).addRight(markButton));

        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(3).setCellRenderer(TableStyler.statusRenderer());
        Theme.setColumnWidths(table, 90, 190, 80, 110, 220, 90, 70);
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    markSelected();
                }
            }
        });

        info.setFont(Theme.FONT_BODY_BOLD);
        info.setForeground(Theme.TEXT);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(javax.swing.BorderFactory.createEmptyBorder(Theme.MD, Theme.MD, Theme.MD, Theme.MD));
        header.add(info, BorderLayout.WEST);
        header.add(deleteButton, BorderLayout.EAST);
        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.add(header, BorderLayout.NORTH);
        content.add(TableStyler.scrollPane(table), BorderLayout.CENTER);
        Card card = new Card(null, 0);
        card.setContent(content);
        setBody(card);
        updateButtons();
    }

    /** Reloads the class list (keeping the selected class) and its roster every time the screen is shown. */
    @Override
    public void onShow() {
        reload(selectedClassId(), -1);
    }

    // ------------------------------------------------------------ loading

    private void reload(String keepClassId, int keepRow) {
        List<Progress> classes = service.classesToMark();
        loading = true;
        classBox.removeAllItems();
        ClassChoice pick = null;
        for (Progress progress : classes) {
            ClassChoice choice = new ClassChoice(progress);
            classBox.addItem(choice);
            if (keepClassId != null && progress.getSession().getId().equals(keepClassId)) {
                pick = choice;
            }
        }
        if (pick == null) {
            for (int i = 0; i < classBox.getItemCount() && pick == null; i++) {
                if (classBox.getItemAt(i).progress.getUnmarked() > 0) {
                    pick = classBox.getItemAt(i); // the newest class that still needs marking
                }
            }
        }
        if (pick == null && classBox.getItemCount() > 0) {
            pick = classBox.getItemAt(0);
        }
        if (pick != null) {
            classBox.setSelectedItem(pick);
        }
        loading = false;
        loadRoster();
        if (keepRow >= 0 && keepRow < table.getRowCount()) {
            table.setRowSelectionInterval(keepRow, keepRow);
        }
    }

    private void loadRoster() {
        model.setRowCount(0);
        roster = new ArrayList<>();
        ClassChoice choice = (ClassChoice) classBox.getSelectedItem();
        if (choice == null) {
            info.setText("No class has started yet, so there is nothing to mark.");
            updateButtons();
            return;
        }
        try {
            roster = service.roster(choice.progress.getSession().getId());
        } catch (RecordNotFoundException ex) {
            info.setText("This class no longer exists.");
            updateButtons();
            return;
        }
        int marked = 0;
        for (RosterEntry entry : roster) {
            boolean isMarked = entry.isMarked();
            marked += isMarked ? 1 : 0;
            model.addRow(new Object[] {
                entry.getBooking().getStudentId(), entry.getStudentName(), entry.getBooking().getId(),
                isMarked ? entry.getAttendance().getStatus().toString() : NOT_MARKED,
                isMarked && entry.getAttendance().getRemark() != null ? entry.getAttendance().getRemark() : "-",
                isMarked ? entry.getAttendance().getMarkedBy() : "-",
                isMarked ? DateUtil.format(entry.getAttendance().getMarkedTime()) : "-"});
        }
        ClassSession session = choice.progress.getSession();
        info.setText(session.getTitle() + "  -  " + DateUtil.format(session.getDate()) + " " + session.getTimeRange()
                + "  -  Room " + session.getClassroomNumber() + "  -  " + marked + " of " + roster.size() + " marked");
        updateButtons();
    }

    private void updateButtons() {
        int row = table.getSelectedRow();
        boolean selected = row >= 0 && row < roster.size();
        markButton.setEnabled(selected);
        deleteButton.setEnabled(selected && roster.get(row).isMarked());
        boolean anyUnmarked = roster.stream().anyMatch(e -> !e.isMarked());
        allPresentButton.setEnabled(anyUnmarked);
    }

    // ------------------------------------------------------------ actions

    private void markSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= roster.size()) {
            Dialogs.info(this, "No student selected", "Select a student in the table first.");
            return;
        }
        RosterEntry entry = roster.get(row);
        ClassSession session = ((ClassChoice) classBox.getSelectedItem()).progress.getSession();
        boolean saved = AttendanceDialog.show(this, service, officer,
                entry.getBooking().getStudentId() + "  " + entry.getStudentName(),
                session.getId() + "  " + session.getTitle() + "  " + DateUtil.format(session.getDate()) + " "
                        + DateUtil.format(session.getTime()),
                entry.getBooking().getId(), entry.getAttendance());
        if (saved) {
            reload(session.getId(), nextUnmarkedAfter(row));
        }
    }

    /** After saving, move to the next student still to be marked (or stay on the same row). */
    private int nextUnmarkedAfter(int row) {
        for (int i = row + 1; i < roster.size(); i++) {
            if (!roster.get(i).isMarked()) {
                return i;
            }
        }
        return row;
    }

    private void markAllPresent() {
        ClassChoice choice = (ClassChoice) classBox.getSelectedItem();
        if (choice == null) {
            return;
        }
        long unmarked = roster.stream().filter(e -> !e.isMarked()).count();
        if (unmarked == 0) {
            Dialogs.info(this, "Nothing to mark", "Every student of this class is already marked.");
            return;
        }
        if (Dialogs.confirm(this, "Mark all present", "Mark the " + unmarked
                + " student(s) who are not marked yet as Present? Students who are already marked keep their status.",
                "Mark all present")) {
            try {
                service.markAllPresent(choice.progress.getSession().getId(), officer);
            } catch (SdamsException ex) {
                Dialogs.error(this, "Cannot mark", ex.getMessage());
            }
            reload(choice.progress.getSession().getId(), -1);
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= roster.size() || !roster.get(row).isMarked()) {
            return;
        }
        RosterEntry entry = roster.get(row);
        if (Dialogs.confirm(this, "Delete record", "Delete the attendance record of " + entry.getStudentName()
                + "? The student will show as not marked again.", "Delete")) {
            try {
                service.delete(entry.getAttendance().getId());
            } catch (SdamsException ex) {
                Dialogs.error(this, "Cannot delete", ex.getMessage());
            }
            reload(selectedClassId(), row);
        }
    }

    private String selectedClassId() {
        ClassChoice choice = (ClassChoice) classBox.getSelectedItem();
        return choice == null ? null : choice.progress.getSession().getId();
    }

    /** One entry of the class drop-down. */
    private static final class ClassChoice {
        private final Progress progress;

        ClassChoice(Progress progress) {
            this.progress = progress;
        }

        @Override
        public String toString() {
            ClassSession s = progress.getSession();
            return s.getId() + "  " + s.getTitle() + "  " + DateUtil.format(s.getDate()) + " "
                    + DateUtil.format(s.getTime()) + "   (" + progress.getMarked() + " of " + progress.getBooked()
                    + " marked)";
        }
    }
}
