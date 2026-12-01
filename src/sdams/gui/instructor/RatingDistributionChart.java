package sdams.gui.instructor;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Locale;
import javax.swing.JPanel;
import sdams.gui.common.Theme;
import sdams.model.report.RatingSummary;

/**
 * Horizontal bar chart of how many ratings gave each score (5 to 1 stars),
 * drawn with Graphics2D.
 *
 * @author Su Simin (TP095292)
 */
public class RatingDistributionChart extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int LABEL_WIDTH = 62;
    private static final int VALUE_WIDTH = 92;

    private transient RatingSummary summary;

    public RatingDistributionChart() {
        setBackground(Theme.SURFACE);
        setPreferredSize(new Dimension(420, 150));
    }

    /**
     * @param summary the statistics to draw
     */
    public void setSummary(RatingSummary summary) {
        this.summary = summary;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(Theme.BODY);
        if (summary == null || summary.getTotalRatings() == 0) {
            g2.setColor(Theme.MUTED);
            g2.drawString("No ratings for this selection.", 8, getHeight() / 2);
            g2.dispose();
            return;
        }
        int rowHeight = Math.max(18, (getHeight() - 8) / 5);
        int barMax = getWidth() - LABEL_WIDTH - VALUE_WIDTH;
        int highest = 1;
        for (int score = 1; score <= 5; score++) {
            highest = Math.max(highest, summary.getCount(score));
        }
        for (int score = 5; score >= 1; score--) {
            int y = 4 + (5 - score) * rowHeight;
            int barHeight = rowHeight - 8;
            g2.setColor(Theme.TEXT);
            g2.drawString(score + (score == 1 ? " star" : " stars"), 4, y + barHeight - 3);
            g2.setColor(Theme.HEADER_ROW);
            g2.fillRoundRect(LABEL_WIDTH, y, barMax, barHeight, 6, 6);
            int width = (int) Math.round(barMax * summary.getCount(score) / (double) highest);
            g2.setColor(colourOf(score));
            if (width > 0) {
                g2.fillRoundRect(LABEL_WIDTH, y, width, barHeight, 6, 6);
            }
            g2.setColor(Theme.MUTED);
            g2.drawString(String.format(Locale.ROOT, "%d  (%.0f%%)", summary.getCount(score),
                    summary.getPercentage(score)), LABEL_WIDTH + barMax + 10, y + barHeight - 3);
        }
        g2.dispose();
    }

    private static Color colourOf(int score) {
        return switch (score) {
            case 5, 4 -> Theme.SUCCESS;
            case 3 -> Theme.WARNING_FILL;
            default -> Theme.ACCENT;
        };
    }
}
