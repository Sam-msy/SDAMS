package sdams;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.metal.MetalLookAndFeel;
import sdams.gui.common.LoginFrame;
import sdams.gui.common.Theme;

/**
 * PLACEHOLDER entry point so the Instructor module can run on its own.
 * The shared framework's Main replaces it at integration.
 *
 * @author Su Simin (TP095292) - placeholder for the shared framework
 */
public final class Main {

    private Main() {
    }

    /**
     * Starts SDAMS on the Swing event thread.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // the cross-platform look keeps colours identical on Windows and macOS
                UIManager.setLookAndFeel(new MetalLookAndFeel());
            } catch (Exception e) {
                System.err.println("[SDAMS] Using the default look and feel: " + e.getMessage());
            }
            Theme.applyDefaults();
            new LoginFrame().setVisible(true);
        });
    }
}
