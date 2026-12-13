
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
import sdams.model.Rating;
import sdams.model.Student;
import sdams.repository.BookingRepository;
import sdams.repository.ClassSessionRepository;
import sdams.repository.RatingRepository;
import sdams.service.StudentRatingService;

/**
 * Provides the instructor rating interface for students.
 *
 * Allows students to submit ratings for completed classes
 * and view their previously submitted ratings.
 *
 * @author Shin Thant Naing (TP095262)
 */

public class InstructorRatingsPage extends BasePage {

    private static final long serialVersionUID = 1L;

    private final RatingRepository ratingRepo = new RatingRepository();
    private final BookingRepository bookingRepo = new BookingRepository();
    private final ClassSessionRepository classRepo =
            new ClassSessionRepository();

    private final StudentRatingService ratingService =
            new StudentRatingService(ratingRepo, bookingRepo, classRepo);

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Rating ID", "Instructor ID", "Class ID",
                "Score", "Comment", "Rating Date"}, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tblRatings = new JTable(tableModel);

    public InstructorRatingsPage() {

        JPanel mainPanel = new JPanel(new BorderLayout(0, 12));
        mainPanel.setOpaque(false);

        JLabel heading = new JLabel("My Instructor Ratings");
        heading.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 18));

        tblRatings.setRowHeight(28);
        tblRatings.setAutoCreateRowSorter(true);

        JScrollPane scrollPane = new JScrollPane(tblRatings);

        JButton addRatingButton = new JButton("Add Rating");
        JButton refreshButton = new JButton("Refresh");

        addRatingButton.addActionListener(e -> addRating());
        refreshButton.addActionListener(e -> loadRatings());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);

        buttonPanel.add(refreshButton);
        buttonPanel.add(addRatingButton);

        mainPanel.add(heading, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setBody(mainPanel);

        loadRatings();
    }

    /**
     * Loads ratings belonging to the logged-in student.
     */
    private void loadRatings() {

        Student student = (Student) Session.getUser();

        List<Rating> ratings =
                ratingService.getRatingsByStudent(student.getId());

        displayRatings(ratings);
    }

    /**
     * Displays the student's ratings in the table.
     */
    private void displayRatings(List<Rating> ratings) {

        tableModel.setRowCount(0);

        for (Rating rating : ratings) {

            String ratingDate = rating.getRatingDate() == null
                    ? "-"
                    : rating.getRatingDate().format(dateFormatter);

            tableModel.addRow(new Object[]{
                rating.getId(),
                rating.getInstructorId(),
                rating.getClassId(),
                rating.getScore() + "/5",
                rating.getComment(),
                ratingDate
            });
        }
    }

    /**
     * Adds a rating for a completed class.
     */
    private void addRating() {

        Student student = (Student) Session.getUser();

        JTextField txtBookingId = new JTextField(15);
        JComboBox<Integer> scoreBox =
                new JComboBox<>(new Integer[]{1, 2, 3, 4, 5});
        JTextField txtComment = new JTextField(15);

        JPanel inputPanel = new JPanel(new java.awt.GridLayout(0, 2, 8, 8));

        inputPanel.add(new JLabel("Booking ID:"));
        inputPanel.add(txtBookingId);

        inputPanel.add(new JLabel("Rating Score:"));
        inputPanel.add(scoreBox);

        inputPanel.add(new JLabel("Comment:"));
        inputPanel.add(txtComment);

        int result = JOptionPane.showConfirmDialog(
                this,
                inputPanel,
                "Add Instructor Rating",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String bookingId = txtBookingId.getText().trim();
        int score = (Integer) scoreBox.getSelectedItem();
        String comment = txtComment.getText().trim();

        if (bookingId.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter your Booking ID.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {

            Rating rating = ratingService.addRating(
                    student.getId(),
                    bookingId,
                    score,
                    comment
            );

            JOptionPane.showMessageDialog(this,
                    "Rating submitted successfully!\n"
                    + "Rating ID: " + rating.getId(),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            loadRatings();

        } catch (IllegalArgumentException | IllegalStateException ex) {

            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Rating Failed",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    @Override
    public void onShow() {
        loadRatings();
    }
}
