
package sdams.gui.student;

import javax.swing.JButton;
import javax.swing.JOptionPane;

import sdams.repository.PaymentRepository;
import sdams.service.BookingService;

import java.awt.FlowLayout;
import java.awt.BorderLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import sdams.core.Session;
import sdams.gui.common.BasePage;
import sdams.model.Booking;
import sdams.model.ClassSession;
import sdams.model.Student;
import sdams.repository.BookingRepository;
import sdams.repository.ClassSessionRepository;

/**
 * This class provides the interface for students to view and manage
 * their class bookings.
 *
 * Students can view their booking details, cancel existing bookings
 * and reschedule bookings to another available class.
 *
 * @author Shin Thant Naing(TP095262)
 */


public class MyBookingsPage extends BasePage {

    private static final long serialVersionUID = 1L;

    private final BookingRepository bookingRepo = new BookingRepository();

    private final ClassSessionRepository classRepo = new ClassSessionRepository();

    private final BookingService bookingService = new BookingService(bookingRepo, new PaymentRepository());

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Booking ID", "Class ID", "Class", "Date",
                "Time", "Status"}, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tblBookings = new JTable(tableModel);

    public MyBookingsPage() {

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        JLabel heading = new JLabel("My Bookings");
        heading.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 18));

        tblBookings.setRowHeight(28);
        tblBookings.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(tblBookings);

        JButton cancelButton = new JButton("Cancel Selected Booking");
        JButton rescheduleButton = new JButton("Reschedule Selected Booking");

        cancelButton.addActionListener(e -> cancelSelectedBooking());
        rescheduleButton.addActionListener(e -> rescheduleSelectedBooking());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.add(rescheduleButton);
        buttonPanel.add(cancelButton);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        setBody(panel);

        loadBookings();
    }

    private void loadBookings() {

        tableModel.setRowCount(0);

        Student student = (Student) Session.getUser();

        // Retrieve all bookings, then display only those belonging to the logged-in student.

        List<Booking> bookings = bookingRepo.findAll();

        for (Booking booking : bookings) {

            if (!booking.getStudentId().equals(student.getId())) {
                continue;
            }

            ClassSession classSession = classRepo.findById(
                    booking.getClassId()).orElse(null);

            String className = "Class information unavailable";
            String classDate = "-";
            String classTime = "-";

            if (classSession != null) {
                className = classSession.getTitle().getDisplayName();
                classDate = classSession.getDate().format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                classTime = classSession.getTimeRange();
            }

            tableModel.addRow(new Object[]{
                booking.getId(),
                booking.getClassId(),
                className,
                classDate,
                classTime,
                booking.getStatus()
            });
        }
    }

    private void rescheduleSelectedBooking() {

    int selectedRow = tblBookings.getSelectedRow();

    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this,
                "Please select a booking first.");
        return;
    }

    // Convert the selected table row to its original model index because sorting is enabled.

    int modelRow = tblBookings.convertRowIndexToModel(selectedRow);

    String bookingId = tableModel.getValueAt(modelRow, 0).toString();

    String newClassId = JOptionPane.showInputDialog(this,
            "Enter the new Class ID:\n"
            + "You can find available Class IDs on the Book Classes page.",
            "Reschedule Booking",
            JOptionPane.QUESTION_MESSAGE);

    if (newClassId == null || newClassId.trim().isEmpty()) {
        return;
    }

    newClassId = newClassId.trim();

    int confirm = JOptionPane.showConfirmDialog(this,
            "Reschedule booking " + bookingId
            + " to class " + newClassId + "?",
            "Confirm Rescheduling",
            JOptionPane.YES_NO_OPTION);

    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    Student student = (Student) Session.getUser();

    try {
        bookingService.rescheduleBooking(
                student.getId(), bookingId, newClassId);

        JOptionPane.showMessageDialog(this,
                "Your booking has been rescheduled successfully!");

        loadBookings();

    } catch (IllegalArgumentException | IllegalStateException ex) {

        JOptionPane.showMessageDialog(this,
                ex.getMessage(),
                "Rescheduling Failed",
                JOptionPane.WARNING_MESSAGE);
    }
}


private void cancelSelectedBooking() {

    int selectedRow = tblBookings.getSelectedRow();

    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this,
                "Please select a booking first.");
        return;
    }

    // Convert the selected table row to its original model index because sorting is enabled.

    int modelRow = tblBookings.convertRowIndexToModel(selectedRow);

    String bookingId = tableModel.getValueAt(modelRow, 0).toString();

    Student student = (Student) Session.getUser();

    int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to cancel booking " + bookingId + "?",
            "Confirm Cancellation",
            JOptionPane.YES_NO_OPTION);

    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    try {
        bookingService.cancelBooking(student.getId(), bookingId);

        JOptionPane.showMessageDialog(this,
                "Booking cancelled successfully.");

        loadBookings();

    } catch (IllegalArgumentException | IllegalStateException ex) {
        JOptionPane.showMessageDialog(this,
                ex.getMessage(),
                "Cancellation Failed",
                JOptionPane.ERROR_MESSAGE);
    }
}

    @Override
    public void onShow() {
        loadBookings();
    }
}
