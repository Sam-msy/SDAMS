/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui.facilities;

//import facilitiesofficer.FOFrame;
import static java.awt.Component.LEFT_ALIGNMENT;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import sdams.gui.common.BasePage;
import sdams.gui.common.StyledButton;
import sdams.gui.common.Theme;
import sdams.gui.facilities.legacy.FOFrame;



/**
 *
 * @author Bob Lau
 */
public class FacilitiesLauncherPage extends BasePage{
    private static Window shellWindow;
    private static boolean opened;

    public FacilitiesLauncherPage() {
        JLabel note = new JLabel("The Facilities Officer system opens in its own window.");
        note.setFont(Theme.FONT_BODY);
        StyledButton open = StyledButton.primary("Open Facilities System");
        open.addActionListener(e -> openSystem());

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        note.setAlignmentX(LEFT_ALIGNMENT);
        open.setAlignmentX(LEFT_ALIGNMENT);
        box.add(note);
        box.add(Box.createVerticalStrut(Theme.MD));
        box.add(open);
        setBody(box);
    }

    @Override
    public void onShow() {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        if (!opened) {
            opened = true;
            SwingUtilities.invokeLater(this::openSystem);
        }
    }

    private void openSystem() {
        shellWindow = SwingUtilities.getWindowAncestor(this);
        FOFrame frame = new FOFrame();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        if (shellWindow != null) {
            shellWindow.setVisible(false);
        }
    }

    public static void returnToShell() {
        if (shellWindow != null) {
            shellWindow.setVisible(true);
        }
        opened = false;
    }

    private void setBody(JPanel box) {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        if (!opened) {
            opened = true;
            SwingUtilities.invokeLater(this::openSystem);
        } 
    }

}
