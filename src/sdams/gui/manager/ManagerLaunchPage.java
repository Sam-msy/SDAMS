/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sdams.gui.manager;

import java.awt.Window;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import sdams.gui.common.BasePage;
import sdams.gui.common.StyledButton;
import sdams.gui.common.Theme;
import GUI.ManagerJFrame; 

/**
 *
 * @author Bob Lau
 */
public class ManagerLaunchPage extends BasePage {
    private static Window shellWindow;
    private static boolean opened;

    public ManagerLaunchPage() {
        JLabel note = new JLabel("The Manager system opens in its own window.");
        note.setFont(Theme.FONT_BODY);
        StyledButton open = StyledButton.primary("Open Manager System");
        open.addActionListener(e -> openManagerSystem());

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
        if (!opened) {
            opened = true;
            SwingUtilities.invokeLater(this::openManagerSystem);
        }
    }

    private void openManagerSystem() {
        shellWindow = SwingUtilities.getWindowAncestor(this);
        ManagerJFrame frame = new ManagerJFrame();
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
}
