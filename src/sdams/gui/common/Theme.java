package sdams.gui.common;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Colours, fonts and small component factories, so every screen of every
 * module looks the same.
 *
 * @author Su Simin (TP095292) - shared class, proposed for the common framework
 */
public final class Theme {

    public static final Color PRIMARY = new Color(0x1F3A5F);
    public static final Color PRIMARY_LIGHT = new Color(0x2F5A8C);
    public static final Color ACCENT = new Color(0xC62828);
    public static final Color BACKGROUND = new Color(0xF5F6F8);
    public static final Color SURFACE = Color.WHITE;
    public static final Color TEXT = new Color(0x212121);
    public static final Color MUTED = new Color(0x6B7280);
    public static final Color BORDER = new Color(0xD8DCE3);
    public static final Color SUCCESS = new Color(0x2E7D32);
    public static final Color WARNING = new Color(0xB26A00);
    public static final Color WARNING_FILL = new Color(0xF9A825);
    public static final Color INFO = new Color(0x1565C0);
    public static final Color SELECTION = new Color(0xDCE7F5);
    public static final Color HEADER_ROW = new Color(0xEEF1F6);
    public static final Color DISABLED = new Color(0xE5E7EB);

    public static final String FONT_FAMILY = pickFontFamily();
    public static final Font BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font BODY_BOLD = BODY.deriveFont(Font.BOLD);
    public static final Font SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font HEADING = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font TITLE = new Font(FONT_FAMILY, Font.BOLD, 20);
    public static final Font STAT = new Font(FONT_FAMILY, Font.BOLD, 26);

    public static final int WINDOW_WIDTH = 1220;
    public static final int WINDOW_HEIGHT = 800;

    private Theme() {
        // static helpers only
    }

    /**
     * Sets the default fonts of every Swing component. Call once at start-up.
     */
    public static void applyDefaults() {
        for (String key : new String[] {"Label", "Button", "TextField", "PasswordField", "TextArea",
            "ComboBox", "Spinner", "CheckBox", "RadioButton", "Table", "List", "ToolTip",
            "OptionPane.message", "OptionPane.button", "FormattedTextField", "TitledBorder"}) {
            UIManager.put(key.contains(".") ? key + "Font" : key + ".font", BODY);
        }
        UIManager.put("TableHeader.font", BODY_BOLD);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", SURFACE);
    }

    /** @return a filled dark-blue button for the main action */
    public static JButton primaryButton(String text) {
        return button(text, PRIMARY, Color.WHITE, PRIMARY);
    }

    /** @return a white button with a border for secondary actions */
    public static JButton secondaryButton(String text) {
        return button(text, SURFACE, PRIMARY, BORDER);
    }

    /** @return a red button for destructive actions such as cancel or delete */
    public static JButton dangerButton(String text) {
        return button(text, ACCENT, Color.WHITE, ACCENT);
    }

    private static JButton button(String text, Color background, Color foreground, Color border) {
        JButton button = new JButton(text);
        button.setFont(BODY_BOLD);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border), BorderFactory.createEmptyBorder(6, 14, 6, 14)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Color hover = background.equals(SURFACE) ? HEADER_ROW : background.brighter();
        button.addPropertyChangeListener("enabled", e -> button.setBackground(
                button.isEnabled() ? background : DISABLED));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(hover);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(button.isEnabled() ? background : DISABLED);
            }
        });
        return button;
    }

    /**
     * Applies the common look to a table: row height, header colours,
     * selection colour and single-row selection.
     */
    public static void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setFont(BODY);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setBackground(SURFACE);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 30));
        Border headerBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 1, BORDER), BorderFactory.createEmptyBorder(0, 6, 0, 6));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                    boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, false, false, row, column);
                setBackground(HEADER_ROW);
                setForeground(PRIMARY);
                setFont(BODY_BOLD);
                setBorder(headerBorder);
                return this;
            }
        });
        table.setDefaultRenderer(Double.class, numberRenderer("RM%.2f", "-"));
        table.setDefaultRenderer(java.time.LocalDate.class, new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value instanceof java.time.LocalDate d ? sdams.util.DateUtil.format(d) : "");
            }

            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                    boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        });
        table.setDefaultRenderer(Object.class, paddedRenderer());
    }

    /**
     * Sets the preferred width of each column, in order.
     */
    public static void setColumnWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    /**
     * @param format  e.g. "%.1f%%"
     * @param ifEmpty text shown for null
     * @return a right-aligned renderer for numbers
     */
    public static DefaultTableCellRenderer numberRenderer(String format, String ifEmpty) {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value == null ? ifEmpty : String.format(Locale.ROOT, format, value));
            }
        };
        renderer.setHorizontalAlignment(SwingConstants.RIGHT);
        renderer.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 10));
        return renderer;
    }

    private static DefaultTableCellRenderer paddedRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                    boolean focus, int row, int column) {
                super.getTableCellRendererComponent(table, value, selected, focus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        };
    }

    /**
     * Renderer for filter combo boxes whose first item is null meaning "all".
     *
     * @param allText text shown for null, e.g. "All disciplines"
     */
    public static ListCellRenderer<Object> allOptionRenderer(String allText) {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {
                return super.getListCellRendererComponent(list, value == null ? allText : value, index,
                        selected, focus);
            }
        };
    }

    /** @return a white panel with a thin border and inner padding */
    public static JPanel card() {
        JPanel panel = new JPanel();
        panel.setBackground(SURFACE);
        panel.setBorder(cardBorder(12));
        return panel;
    }

    /** @return the border of a card with the given inner padding */
    public static Border cardBorder(int padding) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(padding, padding, padding, padding));
    }

    /** @return a bold, dark-blue section heading */
    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(HEADING);
        label.setForeground(PRIMARY);
        return label;
    }

    /** @return a grey hint label */
    public static JLabel hint(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SMALL);
        label.setForeground(MUTED);
        return label;
    }

    /** Makes a component transparent so the panel background shows. */
    public static <T extends JComponent> T transparent(T component) {
        component.setOpaque(false);
        return component;
    }

    private static String pickFontFamily() {
        if (GraphicsEnvironment.isHeadless()) {
            return Font.SANS_SERIF;
        }
        String[] available = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String preferred : new String[] {"Segoe UI", "Helvetica Neue", "Inter", "Noto Sans", "DejaVu Sans"}) {
            if (Arrays.asList(available).contains(preferred)) {
                return preferred;
            }
        }
        return Font.SANS_SERIF;
    }
}
