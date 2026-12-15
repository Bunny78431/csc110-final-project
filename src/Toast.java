// A small Xbox-style notification for short replies: a dark rounded box that slides up at the bottom
// center of the window, stays about 3 seconds, then fades away (D38). Big moments still use MessageDialog.
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.Timer;

public class Toast extends JPanel {
    private static final int FADE_IN_MS = 250;
    private static final int HOLD_MS = 3000;
    private static final int LONG_HOLD_MS = 4500;     // long replies (like inspect text) stay a little longer
    private static final int LONG_TEXT = 80;          // characters
    private static final int FADE_OUT_MS = 400;
    private static final int SLIDE_PX = 24;           // how far it slides up while fading in
    private static final int MAX_TEXT_WIDTH = 420;
    private static final int PAD = 14;
    private static final int ICON = 30;
    private static final int BOTTOM_GAP = 40;
    private static final Color BOX = Theme.COCOA_DARK;
    private static final Color ICON_COLOR = Theme.TEAL;

    private JLayeredPane layers;
    private Timer ticker;
    private ArrayList<String> lines;
    private long shownAt;
    private int holdMs;
    private float alpha;

    // The toast floats above everything else in the window, on the window's top "popup" layer.
    // It has no mouse listeners, so clicks go straight through it to the buttons underneath.
    public Toast(JLayeredPane layers) {
        this.layers = layers;
        lines = new ArrayList<String>();
        setOpaque(false);
        setVisible(false);
        setFont(new Font("SansSerif", Font.PLAIN, 15));
        layers.add(this, JLayeredPane.POPUP_LAYER);
        ticker = new Timer(15, e -> tick());
    }

    // Shows a message. A new message replaces the one on screen and restarts the 3 seconds.
    public void display(String message) {
        FontMetrics metrics = getFontMetrics(getFont());
        lines = wrap(message, metrics);
        int textWidth = 0;
        for (String line : lines) {
            textWidth = Math.max(textWidth, metrics.stringWidth(line));
        }
        int textHeight = lines.size() * metrics.getHeight();
        setSize(PAD + ICON + PAD + textWidth + PAD * 2, Math.max(ICON, textHeight) + PAD * 2);
        holdMs = HOLD_MS;
        if (message.length() > LONG_TEXT) {
            holdMs = LONG_HOLD_MS;
        }
        shownAt = System.currentTimeMillis();
        setVisible(true);
        tick();
        ticker.restart();
    }

    public void hideNow() {
        ticker.stop();
        setVisible(false);
    }

    // Runs about 60 times a second: works out the fade and slide for this moment, then moves and redraws.
    private void tick() {
        long time = System.currentTimeMillis() - shownAt;
        int slide = 0;
        if (time < FADE_IN_MS) {
            alpha = time / (float) FADE_IN_MS;
            slide = (int) (SLIDE_PX * (1 - alpha));
        } else if (time < FADE_IN_MS + holdMs) {
            alpha = 1;
        } else if (time < FADE_IN_MS + holdMs + FADE_OUT_MS) {
            alpha = 1 - (time - FADE_IN_MS - holdMs) / (float) FADE_OUT_MS;
        } else {
            hideNow();
            return;
        }
        // Centered every tick, so it stays in place even if the window is resized.
        int x = (layers.getWidth() - getWidth()) / 2;
        int y = layers.getHeight() - getHeight() - BOTTOM_GAP + slide;
        setLocation(x, y);
        repaint();
    }

    // Splits the message into lines no wider than MAX_TEXT_WIDTH, breaking between words.
    private ArrayList<String> wrap(String message, FontMetrics metrics) {
        ArrayList<String> result = new ArrayList<String>();
        String line = "";
        for (String word : message.split(" ")) {
            String longer = word;
            if (!line.equals("")) {
                longer = line + " " + word;
            }
            if (metrics.stringWidth(longer) > MAX_TEXT_WIDTH && !line.equals("")) {
                result.add(line);
                line = word;
            } else {
                line = longer;
            }
        }
        result.add(line);
        return result;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setComposite(AlphaComposite.SrcOver.derive(alpha));

        int arc = Math.min(getHeight(), 44);
        g2.setColor(BOX);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
        paintIcon(g2);

        g2.setFont(getFont());
        g2.setColor(Color.WHITE);
        FontMetrics metrics = g2.getFontMetrics();
        int y = (getHeight() - lines.size() * metrics.getHeight()) / 2 + metrics.getAscent();
        for (String line : lines) {
            g2.drawString(line, PAD + ICON + PAD, y);
            y += metrics.getHeight();
        }
        g2.dispose();
    }

    // A teal circle with a white "i" on the left, like the icon on a console notification.
    private void paintIcon(Graphics2D g2) {
        int iconY = (getHeight() - ICON) / 2;
        g2.setColor(ICON_COLOR);
        g2.fillOval(PAD, iconY, ICON, ICON);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Serif", Font.BOLD, 20));
        FontMetrics metrics = g2.getFontMetrics();
        int letterX = PAD + (ICON - metrics.stringWidth("i")) / 2;
        int letterY = iconY + (ICON - metrics.getHeight()) / 2 + metrics.getAscent();
        g2.drawString("i", letterX, letterY);
    }
}
