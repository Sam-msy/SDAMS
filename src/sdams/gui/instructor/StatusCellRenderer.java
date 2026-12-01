package sdams.gui.instructor;

import java.awt.Color;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import sdams.gui.common.Theme;
import sdams.model.enums.Priority;
import sdams.model.enums.ProblemStatus;
import sdams.model.enums.SessionPhase;

/**
 * Colours status columns so the state of a record is visible at a glance,
 * e.g. upcoming classes blue, cancelled red, open problems amber.
 *
 * @author Su Simin (TP095292)
 */
public class StatusCellRenderer extends DefaultTableCellRenderer {

    private static final long serialVersionUID = 1L;

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {
        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
        setFont(Theme.BODY_BOLD);
        setForeground(colourOf(value));
        return this;
    }

    private static Color colourOf(Object value) {
        if (value instanceof SessionPhase phase) {
            return switch (phase) {
                case UPCOMING -> Theme.INFO;
                case ONGOING -> Theme.SUCCESS;
                case COMPLETED -> Theme.MUTED;
                case CANCELLED -> Theme.ACCENT;
            };
        }
        if (value instanceof ProblemStatus status) {
            return switch (status) {
                case OPEN -> Theme.WARNING;
                case IN_PROGRESS -> Theme.INFO;
                case RESOLVED -> Theme.SUCCESS;
            };
        }
        if (value instanceof Priority priority) {
            return switch (priority) {
                case HIGH -> Theme.ACCENT;
                case MEDIUM -> Theme.WARNING;
                case LOW -> Theme.MUTED;
            };
        }
        return Theme.TEXT;
    }
}
