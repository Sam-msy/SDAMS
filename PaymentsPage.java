
package sdams.gui.student;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import sdams.core.Session;
import sdams.gui.common.BasePage;
import sdams.model.Payment;
import sdams.model.Student;
import sdams.repository.BookingRepository;
import sdams.repository.PaymentRepository;
import sdams.service.PaymentService;


/**
 * Provides the payment management interface for students.
 *
 * Allows students to make payments, complete pending payments,
 * search payment records and view their payment history.
 *
 * @author Shin Thant Naing (TP095262)
 */


public class PaymentsPage extends BasePage {

    private static final long serialVersionUID = 1L;

    private final PaymentRepository paymentRepo = new PaymentRepository();

    private final BookingRepository bookingRepo = new BookingRepository();

    private final PaymentService paymentService =
            new PaymentService(bookingRepo, paymentRepo);

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Payment ID", "Booking ID", "Class ID",
                "Amount", "Billing Date", "Payment Date",
                "Status", "Payment Method"}, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tblPayments = new JTable(tableModel);

    private final JTextField txtSearch = new JTextField(18);

    public PaymentsPage() {

        JPanel mainPanel = new JPanel(new BorderLayout(0, 12));
        mainPanel.setOpaque(false);

        JLabel heading = new JLabel("Payment Records");
        heading.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 18));

        tblPayments.setRowHeight(28);
        tblPayments.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(tblPayments);

        // Search toolbar
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setOpaque(false);

        JButton searchButton = new JButton("Search");
        JButton resetButton = new JButton("Reset");

        searchButton.addActionListener(e -> searchPayments());
        resetButton.addActionListener(e -> {
            txtSearch.setText("");
            loadPayments();
        });

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(txtSearch);
        searchPanel.add(searchButton);
        searchPanel.add(resetButton);

        // Payment action buttons
        JButton makePaymentButton = new JButton("Make Payment");
        JButton completePaymentButton =
                new JButton("Complete Pending Payment");

        makePaymentButton.addActionListener(e -> makePayment());
        completePaymentButton.addActionListener(e -> completePendingPayment());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);

        buttonPanel.add(completePaymentButton);
        buttonPanel.add(makePaymentButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setBody(mainPanel);

        loadPayments();
    }

    /**
     * Loads payment records belonging to the logged-in student.
     */
    private void loadPayments() {

        tableModel.setRowCount(0);

        Student student = (Student) Session.getUser();

        List<Payment> payments =
                paymentService.getPaymentsByStudent(student.getId());

        displayPayments(payments);
    }

    /**
     * Displays payment records in the table.
     */
    private void displayPayments(List<Payment> payments) {

        tableModel.setRowCount(0);

        for (Payment payment : payments) {

            String billingDate = payment.getBillingDate() == null
                    ? "-"
                    : payment.getBillingDate().format(dateFormatter);

            String paymentDate = payment.getPaymentDate() == null
                    ? "-"
                    : payment.getPaymentDate().format(dateFormatter);

            tableModel.addRow(new Object[]{
                payment.getId(),
                payment.getBookingId(),
                payment.getClassId(),
                String.format("RM %.2f", payment.getAmount()),
                billingDate,
                paymentDate,
                payment.getStatus().getDisplayName(),
                payment.getPaymentMethod()
            });
        }
    }

    /**
     * Searches the student's payment records.
     */
    private void searchPayments() {

        Student student = (Student) Session.getUser();

        String keyword = txtSearch.getText().trim();

        List<Payment> results =
                paymentService.searchPayments(student.getId(), keyword);

        displayPayments(results);
    }

    /**
     * Makes a payment for an existing unpaid booking.
     */
    private void makePayment() {

        Student student = (Student) Session.getUser();

        String bookingId = JOptionPane.showInputDialog(this,
                "Enter your Booking ID:\n"
                + "You can find your Booking ID on the My Bookings page.",
                "Make Payment",
                JOptionPane.QUESTION_MESSAGE);

        if (bookingId == null || bookingId.trim().isEmpty()) {
            return;
        }

        bookingId = bookingId.trim();

        String[] methods = {"card", "online"};

        JComboBox<String> methodBox = new JComboBox<>(methods);

        int methodChoice = JOptionPane.showConfirmDialog(this,
                methodBox,
                "Select Payment Method",
                JOptionPane.OK_CANCEL_OPTION);

        if (methodChoice != JOptionPane.OK_OPTION) {
            return;
        }

        String paymentMethod =
                (String) methodBox.getSelectedItem();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirm payment for booking " + bookingId + "?",
                "Confirm Payment",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            Payment payment = paymentService.makePayment(
                    student.getId(), bookingId, paymentMethod);

            JOptionPane.showMessageDialog(this,
                    "Payment completed successfully!\n"
                    + "Payment ID: " + payment.getId()
                    + "\nAmount: RM "
                    + String.format("%.2f", payment.getAmount()));

            loadPayments();

        } catch (IllegalArgumentException | IllegalStateException ex) {

            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Payment Failed",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Completes an existing pending payment.
     */
    private void completePendingPayment() {

        int selectedRow = tblPayments.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a pending payment first.");
            return;
        }

        int modelRow = tblPayments.convertRowIndexToModel(selectedRow);

        String paymentId =
                tableModel.getValueAt(modelRow, 0).toString();

        Student student = (Student) Session.getUser();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Complete pending payment " + paymentId + "?",
                "Confirm Payment",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            paymentService.completePendingPayment(
                    student.getId(), paymentId);

            JOptionPane.showMessageDialog(this,
                    "Pending payment completed successfully!");

            loadPayments();

        } catch (IllegalArgumentException | IllegalStateException ex) {

            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Payment Failed",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    @Override
    public void onShow() {
        loadPayments();
    }
}
