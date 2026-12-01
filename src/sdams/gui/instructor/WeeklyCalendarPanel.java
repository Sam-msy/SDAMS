package sdams.gui.instructor;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.JPanel;
import sdams.gui.common.Theme;
import sdams.model.ClassSession;
import sdams.model.enums.SessionPhase;
import sdams.service.ClassScheduleService;
import sdams.util.DateUtil;

/**
 * Week calendar drawn with Graphics2D (no external library): one column per
 * day, one row per hour, and a coloured block for each class. Clicking a
 * block reports the class to a listener.
 *
 * @author Su Simin (TP095292)
 */
public class WeeklyCalendarPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int TIME_COLUMN = 56;
    /** Space above the first hour line, so the "08:00" label is not cut. */
    private static final int HEADER_HEIGHT = 12;
    private static final int DAY_HEADER_HEIGHT = 34;
    private static final int HOUR_HEIGHT = 58;
    private static final int FIRST_HOUR = ClassScheduleService.EARLIEST_START.getHour();
    private static final int LAST_HOUR = ClassScheduleService.LATEST_START.getHour() + 1;
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("EEE d MMM", Locale.ENGLISH);

    private LocalDate weekStart = DateUtil.startOfWeek(LocalDate.now());
    private transient Map<LocalDate, List<ClassSession>> sessions = new LinkedHashMap<>();
    private final transient List<SessionBox> boxes = new ArrayList<>();
    private transient Consumer<ClassSession> sessionClickListener;
    private int dayWidth;

    /** A drawn class block and the area it covers, used for mouse clicks. */
    private record SessionBox(Rectangle area, ClassSession session) {
    }

    public WeeklyCalendarPanel() {
        setBackground(Theme.SURFACE);
        setPreferredSize(new Dimension(TIME_COLUMN + 7 * 120,
                HEADER_HEIGHT + (LAST_HOUR - FIRST_HOUR) * HOUR_HEIGHT + 2));
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                ClassSession session = sessionAt(e.getX(), e.getY());
                if (session != null && sessionClickListener != null) {
                    sessionClickListener.accept(session);
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                ClassSession session = sessionAt(e.getX(), e.getY());
                setCursor(Cursor.getPredefinedCursor(session == null ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
                setToolTipText(session == null ? null : "<html><b>" + session.getId() + " " + session.getTitle()
                        + "</b><br>" + session.getTimeRange() + ", Room " + session.getClassroomNumber() + "<br>"
                        + session.getBookedSeat() + "/" + session.getCapacity() + " booked, "
                        + session.getPhase() + "</html>");
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    /**
     * Shows a week.
     *
     * @param weekStart the Monday of the week
     * @param sessions  classes of the week grouped by date
     */
    public void setWeek(LocalDate weekStart, Map<LocalDate, List<ClassSession>> sessions) {
        LocalDate old = this.weekStart;
        this.weekStart = DateUtil.startOfWeek(weekStart);
        this.sessions = new LinkedHashMap<>(sessions);
        firePropertyChange("week", old, this.weekStart);
        repaint();
    }

    /** @return the Monday of the week shown */
    public LocalDate getWeekStart() {
        return weekStart;
    }

    /** Moves to the next week; the caller then loads that week's classes. */
    public void nextWeek() {
        setWeek(weekStart.plusWeeks(1), Map.of());
    }

    /** Moves to the previous week; the caller then loads that week's classes. */
    public void previousWeek() {
        setWeek(weekStart.minusWeeks(1), Map.of());
    }

    /**
     * Creates the row of day names. Placed as the column header of the scroll
     * pane, it stays visible while the hours scroll.
     *
     * @return the header component
     */
    public JComponent createDayHeader() {
        JComponent header = new JComponent() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(Theme.HEADER_ROW);
                g2.fillRect(0, 0, getWidth(), getHeight());
                int width = Math.max(80, (getWidth() - TIME_COLUMN) / 7);
                LocalDate today = LocalDate.now();
                g2.setFont(Theme.BODY_BOLD);
                for (int day = 0; day < 7; day++) {
                    int x = TIME_COLUMN + day * width;
                    LocalDate date = weekStart.plusDays(day);
                    g2.setColor(date.equals(today) ? Theme.INFO : Theme.PRIMARY);
                    drawCentered(g2, date.equals(today) ? date.format(DAY_FORMAT) + " (today)"
                            : date.format(DAY_FORMAT), x, width, 22);
                    g2.setColor(Theme.BORDER);
                    g2.drawLine(x, 0, x, getHeight());
                }
                g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                g2.dispose();
            }
        };
        header.setPreferredSize(new Dimension(getPreferredSize().width, DAY_HEADER_HEIGHT));
        addPropertyChangeListener("week", e -> header.repaint());
        return header;
    }

    /**
     * Scrolls so that the earliest class of the week is visible.
     */
    public void scrollToFirstSession() {
        sessions.values().stream().flatMap(List::stream).map(ClassSession::getTime).min(LocalTime::compareTo)
                .ifPresent(first -> javax.swing.SwingUtilities.invokeLater(() -> scrollRectToVisible(
                        new Rectangle(0, Math.max(0, yOf(first) - 10), 1, getVisibleRect().height))));
    }

    /**
     * @param listener called with the class whose block was clicked
     */
    public void setSessionClickListener(Consumer<ClassSession> listener) {
        this.sessionClickListener = listener;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        dayWidth = Math.max(80, (getWidth() - TIME_COLUMN) / 7);
        int gridBottom = HEADER_HEIGHT + (LAST_HOUR - FIRST_HOUR) * HOUR_HEIGHT;
        LocalDate today = LocalDate.now();

        // today's column and day lines (day names are drawn by the sticky header)
        for (int day = 0; day < 7; day++) {
            int x = TIME_COLUMN + day * dayWidth;
            if (weekStart.plusDays(day).equals(today)) {
                g2.setColor(new Color(0xEAF1FB));
                g2.fillRect(x, 0, dayWidth, gridBottom);
            }
            g2.setColor(Theme.BORDER);
            g2.drawLine(x, 0, x, gridBottom);
        }
        // hour rows
        g2.setFont(Theme.SMALL);
        for (int hour = FIRST_HOUR; hour <= LAST_HOUR; hour++) {
            int y = HEADER_HEIGHT + (hour - FIRST_HOUR) * HOUR_HEIGHT;
            g2.setColor(Theme.BORDER);
            g2.drawLine(TIME_COLUMN, y, TIME_COLUMN + 7 * dayWidth, y);
            g2.setColor(Theme.MUTED);
            g2.drawString(String.format("%02d:00", hour), 10, y + 4);
        }
        // class blocks
        boxes.clear();
        for (int day = 0; day < 7; day++) {
            for (ClassSession session : sessions.getOrDefault(weekStart.plusDays(day), List.of())) {
                drawSession(g2, session, TIME_COLUMN + day * dayWidth, yOf(session.getTime()));
            }
        }
        if (sessions.values().stream().allMatch(List::isEmpty)) {
            g2.setColor(Theme.MUTED);
            g2.setFont(Theme.BODY);
            drawCentered(g2, "No classes this week", TIME_COLUMN, 7 * dayWidth, HEADER_HEIGHT + 3 * HOUR_HEIGHT);
        }
        g2.dispose();
    }

    /**
     * Draws one class block starting at (x, y) in its day column.
     */
    private void drawSession(Graphics2D g2, ClassSession session, int x, int y) {
        int height = Math.max(24, yOf(session.getEndTime()) - y - 2);
        Rectangle area = new Rectangle(x + 3, y + 1, dayWidth - 6, height);
        Color colour = colourOf(session.getPhase());
        g2.setColor(new Color(colour.getRed(), colour.getGreen(), colour.getBlue(), 38));
        g2.fillRoundRect(area.x, area.y, area.width, area.height, 8, 8);
        g2.setColor(colour);
        g2.fillRoundRect(area.x, area.y, 4, area.height, 4, 4);
        g2.drawRoundRect(area.x, area.y, area.width, area.height, 8, 8);

        int textX = area.x + 9;
        int textWidth = area.width - 13;
        g2.setFont(Theme.SMALL.deriveFont(java.awt.Font.BOLD));
        g2.setColor(Theme.TEXT);
        String title = fit(g2.getFontMetrics(), session.getId() + " " + session.getTitle(), textWidth);
        g2.drawString(title, textX, area.y + 15);
        if (session.getPhase() == SessionPhase.CANCELLED) {
            int lineY = area.y + 11;
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawLine(textX, lineY, textX + g2.getFontMetrics().stringWidth(title), lineY);
        }
        g2.setFont(Theme.SMALL);
        g2.setColor(Theme.MUTED);
        if (height >= 38) {
            g2.drawString(fit(g2.getFontMetrics(), session.getTimeRange(), textWidth), textX, area.y + 30);
        }
        if (height >= 54) {
            g2.drawString(fit(g2.getFontMetrics(), "Room " + session.getClassroomNumber() + " | "
                    + session.getBookedSeat() + "/" + session.getCapacity(), textWidth), textX, area.y + 45);
        }
        boxes.add(new SessionBox(area, session));
    }

    private ClassSession sessionAt(int x, int y) {
        for (SessionBox box : boxes) {
            if (box.area().contains(x, y)) {
                return box.session();
            }
        }
        return null;
    }

    private static int yOf(LocalTime time) {
        long minutes = Duration.between(LocalTime.of(FIRST_HOUR, 0), time).toMinutes();
        return HEADER_HEIGHT + (int) (minutes * HOUR_HEIGHT / 60);
    }

    private static Color colourOf(SessionPhase phase) {
        return switch (phase) {
            case UPCOMING -> Theme.INFO;
            case ONGOING -> Theme.SUCCESS;
            case COMPLETED -> Theme.MUTED;
            case CANCELLED -> Theme.ACCENT;
        };
    }

    private static void drawCentered(Graphics2D g2, String text, int x, int width, int baseline) {
        int textWidth = g2.getFontMetrics().stringWidth(text);
        g2.drawString(text, x + (width - textWidth) / 2, baseline);
    }

    private static String fit(FontMetrics metrics, String text, int width) {
        if (metrics.stringWidth(text) <= width) {
            return text;
        }
        String shortened = text;
        while (!shortened.isEmpty() && metrics.stringWidth(shortened + "...") > width) {
            shortened = shortened.substring(0, shortened.length() - 1);
        }
        return shortened + "...";
    }
}
