package sdams.gui.instructor;

import java.awt.BorderLayout;
import java.awt.Window;
import java.io.File;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.ParseException;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.JTextComponent;
import sdams.exception.ActionNotAllowedException;
import sdams.exception.RecordNotFoundException;
import sdams.exception.ScheduleConflictException;
import sdams.exception.SdamsException;
import sdams.exception.ValidationException;
import sdams.gui.common.Theme;
import sdams.model.Instructor;

/**
 * Parent of every Instructor screen. It gives all screens the same title
 * style, the same message dialogs and the same error handling, and lets the
 * dashboard refresh any screen through {@link #refresh()} (polymorphism).
 *
 * @author Su Simin (TP095292)
 */
public abstract class BasePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    protected final transient Instructor instructor;
    protected final JLabel lblTitle;
    private final Map<String, JComponent> fieldComponents = new HashMap<>();

    /**
     * An action triggered by a button that may fail with a business error.
     */
    @FunctionalInterface
    protected interface UiAction {
        void run() throws SdamsException;
    }

    /**
     * @param title      screen title shown at the top
     * @param instructor the logged-in instructor
     */
    protected BasePanel(String title, Instructor instructor) {
        super(new BorderLayout(0, 12));
        this.instructor = instructor;
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        lblTitle = new JLabel(title);
        lblTitle.setFont(Theme.TITLE);
        lblTitle.setForeground(Theme.PRIMARY);
        add(lblTitle, BorderLayout.NORTH);
    }

    /**
     * Reloads the data shown on this screen. Called whenever the screen is opened.
     */
    public abstract void refresh();

    /** Shows an input error ("Invalid Input"). */
    protected void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid Input", JOptionPane.ERROR_MESSAGE);
    }

    /** Shows that a business rule blocked the action ("Action Not Allowed"). */
    protected void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Action Not Allowed", JOptionPane.WARNING_MESSAGE);
    }

    /** Shows that an action succeeded ("Success"). */
    protected void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Asks a yes/no question ("Confirm").
     *
     * @return true if the user chose Yes
     */
    protected boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Confirm", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /**
     * Shows the right dialog for each kind of business error.
     *
     * @param e the error thrown by a service
     */
    protected void handle(SdamsException e) {
        if (e instanceof ValidationException ve) {
            showError(ve.getMessage());
            focusField(ve.getFieldName());
        } else if (e instanceof ScheduleConflictException) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Schedule Conflict",
                    JOptionPane.WARNING_MESSAGE);
        } else if (e instanceof RecordNotFoundException) {
            showWarning(e.getMessage());
            refresh();
        } else if (e instanceof ActionNotAllowedException) {
            showWarning(e.getMessage());
        } else {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Runs a button action and turns any error into a friendly dialog, so the
     * program never crashes because of bad input or a data file problem.
     *
     * @param action the work to do
     */
    protected void perform(UiAction action) {
        try {
            action.run();
        } catch (SdamsException e) {
            handle(e);
        } catch (UncheckedIOException e) {
            JOptionPane.showMessageDialog(this, "A data file could not be read or written.\n"
                    + e.getMessage(), "File Error", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Something went wrong: " + e.getMessage(),
                    "Unexpected Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Links a field name used by {@link ValidationException} to its component,
     * so a validation error puts the cursor in the right place.
     */
    protected void registerField(String fieldName, JComponent component) {
        fieldComponents.put(fieldName, component);
    }

    /**
     * Makes a spinner accept what the user typed.
     *
     * @throws ValidationException if the typed text is not a valid value
     */
    protected void commitSpinner(JSpinner spinner, String fieldName, String label)
            throws ValidationException {
        try {
            spinner.commitEdit();
        } catch (ParseException e) {
            throw new ValidationException(fieldName, label + " is not valid. Please use the format shown.");
        }
    }

    /**
     * Asks where to save an exported report.
     *
     * @param suggestedName default file name, e.g. schedule.txt
     * @return the chosen file, or null if the user cancelled
     */
    protected Path chooseExportFile(String suggestedName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Report");
        chooser.setFileFilter(new FileNameExtensionFilter("Text files (*.txt)", "txt"));
        chooser.setSelectedFile(new File(suggestedName));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        Path path = chooser.getSelectedFile().toPath();
        if (!path.getFileName().toString().toLowerCase().endsWith(".txt")) {
            path = path.resolveSibling(path.getFileName() + ".txt");
        }
        if (Files.exists(path) && !confirm(path.getFileName() + " already exists. Replace it?")) {
            return null;
        }
        return path;
    }

    /** @return the window that contains this screen, used as dialog owner */
    protected Window owner() {
        return SwingUtilities.getWindowAncestor(this);
    }

    private void focusField(String fieldName) {
        JComponent component = fieldComponents.get(fieldName);
        if (component == null) {
            return;
        }
        JComponent target = component instanceof JSpinner spinner
                ? ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField() : component;
        // run after the message dialog has closed and focus has returned to the window
        SwingUtilities.invokeLater(() -> {
            target.requestFocusInWindow();
            if (target instanceof JTextComponent text) {
                text.selectAll();
            }
        });
    }
}
