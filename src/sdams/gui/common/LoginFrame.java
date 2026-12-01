package sdams.gui.common;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import sdams.model.Instructor;
import sdams.model.Staff;
import sdams.repository.StaffRepository;
import sdams.util.Constants;

/**
 * PLACEHOLDER login window so the Instructor module can be run on its own.
 * The shared framework's login replaces it at integration. It shows the core
 * idea: find the user, check the password, then call
 * {@code user.openDashboard()} and let polymorphism open the right window.
 *
 * @author Su Simin (TP095292) - placeholder for the shared framework
 */
public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final StaffRepository staffRepo = new StaffRepository();
    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField pwdPassword = new JPasswordField(18);

    public LoginFrame() {
        super(Constants.APP_SHORT_NAME + " - Login");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(Theme.PRIMARY);
        banner.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));
        JLabel lblApp = new JLabel(Constants.APP_SHORT_NAME);
        lblApp.setFont(Theme.TITLE.deriveFont(26f));
        lblApp.setForeground(java.awt.Color.WHITE);
        JLabel lblName = new JLabel(Constants.APP_NAME);
        lblName.setForeground(new java.awt.Color(0xC9D6E8));
        banner.add(lblApp, BorderLayout.NORTH);
        banner.add(lblName, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.SURFACE);
        form.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 0, 6, 12);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;
        form.add(new JLabel("Staff ID"), c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(txtUsername, c);
        c.gridx = 0;
        c.gridy = 1;
        c.fill = GridBagConstraints.NONE;
        form.add(new JLabel("Password"), c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(pwdPassword, c);

        JButton btnLogin = Theme.primaryButton("Log In");
        c.gridx = 1;
        c.gridy = 2;
        c.insets = new Insets(14, 0, 4, 12);
        form.add(btnLogin, c);
        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        c.insets = new Insets(10, 0, 0, 0);
        form.add(Theme.hint("Demo instructor: I004 / Wong@004"), c);

        btnLogin.addActionListener(e -> login());
        getRootPane().setDefaultButton(btnLogin);

        add(banner, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        setMinimumSize(new Dimension(420, 0));
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void login() {
        String staffId = txtUsername.getText().trim().toUpperCase();
        String password = new String(pwdPassword.getPassword());
        if (staffId.isEmpty() || password.isEmpty()) {
            showError("Please enter your staff ID and password.");
            return;
        }
        Optional<Staff> found;
        try {
            found = staffRepo.findById(staffId);
        } catch (RuntimeException e) {
            showError("The staff file could not be read: " + e.getMessage());
            return;
        }
        if (found.isEmpty() || !found.get().checkPassword(password)) {
            pwdPassword.setText("");
            showError("Incorrect staff ID or password. (This build only contains instructor accounts.)");
            return;
        }
        if (!(found.get() instanceof Instructor)) {
            JOptionPane.showMessageDialog(this, "This build contains only the Instructor module.",
                    "Login", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        dispose();
        found.get().openDashboard();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Login Failed", JOptionPane.ERROR_MESSAGE);
    }
}
