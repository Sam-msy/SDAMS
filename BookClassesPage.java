
package sdams.gui.student;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import sdams.core.Session;
import sdams.gui.common.BasePage;
import sdams.model.ClassSession;
import sdams.model.Student;
import sdams.model.enums.SessionPhase;
import sdams.repository.BookingRepository;
import sdams.repository.ClassSessionRepository;
import sdams.repository.PaymentRepository;
import sdams.service.BookingService;

/**
 * This class provides the interface for students to view and search
 * available upcoming classes and book their selected classes.
 *
 * It also allows students to search classes by Class ID, class name,
 * instructor ID and date.
 *
 * @author Shin Thant Naing (TP095262)
 */

public class BookClassesPage extends BasePage {

    private static final long serialVersionUID = 1L;

    private final ClassSessionRepository classRepo = new ClassSessionRepository();

    private final BookingService bookingService = new BookingService(
            new BookingRepository(), new PaymentRepository());

    private final JTextField txtSearch = new JTextField(20);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Class ID", "Class", "Instructor", "Date",
                "Time", "Price (RM)", "Available Seats"}, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tblClasses = new JTable(tableModel);

    public BookClassesPage() {

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        JLabel heading = new JLabel("Available Classes");
        heading.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 18));

        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setOpaque(false);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setOpaque(false);

        JButton btnSearch = new JButton("Search");
        JButton btnClear = new JButton("Clear");

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnClear);

        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        tblClasses.setRowHeight(28);
        tblClasses.setAutoCreateRowSorter(true);
        tblClasses.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(tblClasses);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JButton btnBook = new JButton("Book Selected Class");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.add(btnBook);

        btnBook.addActionListener(e -> bookSelectedClass());

        btnSearch.addActionListener(e -> searchClasses());
        btnClear.addActionListener(e -> clearSearch());

        txtSearch.addActionListener(e -> searchClasses());

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        setBody(panel);

        loadClasses();
    }

    private void loadClasses() {

        loadClasses(txtSearch.getText().trim());
    }

    private void loadClasses(String keyword) {

        tableModel.setRowCount(0);

        List<ClassSession> classes = classRepo.findAll();

        String searchText = keyword.toLowerCase();

        for (ClassSession session : classes) {

            if (session.getPhase() != SessionPhase.UPCOMING
                    || session.getAvailableSeats() <= 0) {
                continue;
            }

            String classId = session.getId();
            String className = session.getTitle().getDisplayName();
            String instructorId = session.getInstructorId();
            String classDate = session.getDate().format(
                    DateTimeFormatter.ofPattern("dd/MM/yyyy"));

            boolean matches = classId.toLowerCase().contains(searchText)
                    || className.toLowerCase().contains(searchText)
                    || instructorId.toLowerCase().contains(searchText)
                    || classDate.contains(searchText);

            if (matches) {

                tableModel.addRow(new Object[]{
                    classId,
                    className,
                    instructorId,
                    classDate,
                    session.getTimeRange(),
                    String.format("%.2f", session.getPrice()),
                    session.getAvailableSeats()
                });
            }
        }
    }


    private void searchClasses() {

        String keyword = txtSearch.getText().trim();

        if (keyword.isEmpty()) {
            loadClasses();
            return;
        }

        loadClasses(keyword);

        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,
                    "No matching available classes found.",
                    "Search Results",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void clearSearch() {

        txtSearch.setText("");
        loadClasses();
    }

    private void bookSelectedClass() {

        int selectedRow = tblClasses.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a class first.",
                    "No Class Selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = tblClasses.convertRowIndexToModel(selectedRow);
        String classId = tableModel.getValueAt(modelRow, 0).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to book class " + classId + "?",
                "Confirm Booking",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Student student = (Student) Session.getUser();

            bookingService.bookClass(student.getId(), classId);

            JOptionPane.showMessageDialog(this,
                    "Your class has been booked successfully!",
                    "Booking Successful",
                    JOptionPane.INFORMATION_MESSAGE);

            loadClasses();

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Booking Failed",
                    JOptionPane.WARNING_MESSAGE);

            loadClasses();

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(this,
                    "Something went wrong: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void onShow() {
        loadClasses();
    }
}
