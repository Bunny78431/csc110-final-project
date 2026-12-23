// The stats screen after the ending: a round, bubbly card in the middle of the screen with "Your Stats:",
// one pastel bubble per stat, and the player's title in a gold bubble. Soft bubbles float up behind it.
// A click goes back to the start screen.
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.Timer;

public class StatsPanel extends JPanel {
    private static final int CARD_WIDTH = 520;
    private static final int ROW_HEIGHT = 46;
    private static final int ROW_GAP = 12;
    private static final Color[] ROW_COLORS = {Theme.TEAL_LIGHT, new Color(252, 222, 228)};
    private static final Color[] BUBBLE_COLORS = {new Color(242, 184, 196, 90), new Color(72, 158, 158, 60),
        new Color(250, 228, 170, 110)};
    private static final int BUBBLE_COUNT = 22;

    private ArrayList<String> rows;
    private String title;
    private double time;

    public StatsPanel(GameWindow window) {
        setBackground(Theme.CREAM);
        rows = new ArrayList<String>();
        title = "";
        Timer floater = new Timer(40, e -> {
            time += 0.04;
            if (isShowing()) {
                repaint();
            }
        });
        floater.start();
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                window.statsClicked();
            }
        });
    }

    public void setStats(House house) {
        rows = house.getStatsRows();
        title = house.getRating();
        repaint();
    }

    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        drawFloatingBubbles(g);
        int cardHeight = 110 + rows.size() * (ROW_HEIGHT + ROW_GAP) + 110;
        int left = (getWidth() - CARD_WIDTH) / 2;
        int top = Math.max(10, (getHeight() - cardHeight) / 2 - 20);
        drawCard(g, left, top, cardHeight);
        int y = top + 104;
        for (int i = 0; i < rows.size(); i++) {
            drawRow(g, rows.get(i), left + 36, y, ROW_COLORS[i % 2]);
            y += ROW_HEIGHT + ROW_GAP;
        }
        drawTitle(g, left + CARD_WIDTH / 2, y + 14);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.setColor(Theme.TEAL);
        centerText(g, "Click to go back to the start screen", getWidth() / 2, top + cardHeight + 40);
    }

    // Soft circles drifting upward behind the card, each at its own speed.
    private void drawFloatingBubbles(Graphics2D g) {
        Random random = new Random(7);
        int height = getHeight() + 120;
        for (int i = 0; i < BUBBLE_COUNT; i++) {
            int size = 24 + random.nextInt(70);
            double speed = 14 + random.nextInt(30);
            int x = random.nextInt(Math.max(1, getWidth()));
            int y = height - (int) ((random.nextInt(height) + time * speed) % height) - 60;
            x += (int) (Math.sin(time + i) * 10);
            g.setColor(BUBBLE_COLORS[i % BUBBLE_COLORS.length]);
            g.fillOval(x, y, size, size);
            g.setColor(new Color(255, 255, 255, 120));
            g.fillOval(x + size / 5, y + size / 5, size / 4, size / 4);
        }
    }

    // A big rounded card with a soft shadow, a dusty rose outline and the "Your Stats:" heading.
    private void drawCard(Graphics2D g, int left, int top, int height) {
        g.setColor(new Color(120, 80, 70, 40));
        g.fillRoundRect(left + 6, top + 8, CARD_WIDTH, height, 60, 60);
        g.setColor(Theme.PAPER);
        g.fillRoundRect(left, top, CARD_WIDTH, height, 60, 60);
        g.setColor(Theme.ROSE);
        g.setStroke(new BasicStroke(4));
        g.drawRoundRect(left, top, CARD_WIDTH, height, 60, 60);
        g.setStroke(new BasicStroke(1));
        g.setFont(new Font("Serif", Font.BOLD, 40));
        g.setColor(Theme.ROSE_DEEP);
        centerText(g, "Your Stats:", left + CARD_WIDTH / 2, top + 66);
    }

    // One stat as a pill-shaped bubble: the label on the left, the value on the right.
    private void drawRow(Graphics2D g, String row, int x, int y, Color color) {
        String[] parts = row.split("\\|");
        int width = CARD_WIDTH - 72;
        g.setColor(color);
        g.fillRoundRect(x, y, width, ROW_HEIGHT, ROW_HEIGHT, ROW_HEIGHT);
        g.setColor(new Color(255, 255, 255, 140));
        g.fillRoundRect(x + 14, y + 6, width - 28, 8, 8, 8);
        g.setColor(Theme.COCOA);
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.drawString(parts[0], x + 24, y + 30);
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(parts[1], x + width - 24 - metrics.stringWidth(parts[1]), y + 30);
    }

    // The player's title ("Wandering Dreamer" and the others) in a big gold bubble with a star on each side.
    private void drawTitle(Graphics2D g, int centerX, int y) {
        g.setFont(new Font("Serif", Font.BOLD, 30));
        int width = g.getFontMetrics().stringWidth(title) + 110;
        int bob = (int) (Math.sin(time * 2) * 3);
        g.setColor(Theme.GOLD);
        g.fillRoundRect(centerX - width / 2, y + bob, width, 60, 60, 60);
        g.setColor(new Color(214, 170, 90));
        g.setStroke(new BasicStroke(3));
        g.drawRoundRect(centerX - width / 2, y + bob, width, 60, 60, 60);
        g.setStroke(new BasicStroke(1));
        g.setColor(Theme.ROSE_DEEP);
        centerText(g, title, centerX, y + bob + 40);
        g.setColor(new Color(214, 150, 70));
        centerText(g, "\u2605", centerX - width / 2 + 28, y + bob + 40);
        centerText(g, "\u2605", centerX + width / 2 - 28, y + bob + 40);
    }

    private void centerText(Graphics2D g, String text, int centerX, int baseline) {
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(text, centerX - metrics.stringWidth(text) / 2, baseline);
    }
}
