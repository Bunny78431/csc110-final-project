// The "Look around" tab: the current room drawn as a picture (RoomArt) that you can click.
// Hovering a thing outlines it and shows its name; clicking it tells RoomPanel. It scales to fit the tab,
// animates gently, and fades in when you walk into a new room. Easy mode outlines every clickable thing.
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.JPanel;
import javax.swing.Timer;

public class RoomScene extends JPanel {
    private static final double FADE_SECONDS = 0.45;

    private RoomPanel roomPanel;
    private House house;
    private ArrayList<Hotspot> hotspots;
    private Hotspot hovered;
    private int mouseX;
    private int mouseY;
    private long startTime;
    private double fadeStart;
    private int shownRoom;

    public RoomScene(RoomPanel roomPanel) {
        this.roomPanel = roomPanel;
        hotspots = new ArrayList<Hotspot>();
        startTime = System.currentTimeMillis();
        fadeStart = -10;
        setBackground(new Color(30, 22, 20));
        MouseAdapter mouse = new MouseAdapter() {
            public void mouseMoved(MouseEvent e) {
                updateHover(e.getX(), e.getY());
            }

            public void mouseExited(MouseEvent e) {
                hovered = null;
                repaint();
            }

            public void mousePressed(MouseEvent e) {
                updateHover(e.getX(), e.getY());
                if (hovered != null) {
                    roomPanel.sceneClicked(hovered, RoomScene.this, e.getX(), e.getY());
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        // About 25 frames a second, but only does any work while the picture is on screen.
        Timer animation = new Timer(40, e -> {
            if (isShowing()) {
                repaint();
            }
        });
        animation.start();
    }

    // Called after every action: re-reads what's clickable. Walking into a new room starts the fade-in.
    public void refresh(House house) {
        this.house = house;
        hotspots = RoomArt.hotspots(house);
        int room = house.getCurrentRoom().getNumber();
        if (room != shownRoom) {
            shownRoom = room;
            fadeStart = seconds();
        }
        hovered = findHotspot(mouseX, mouseY);
        repaint();
    }

    private double seconds() {
        return (System.currentTimeMillis() - startTime) / 1000.0;
    }

    // ---------- Mouse ----------

    private void updateHover(int x, int y) {
        mouseX = x;
        mouseY = y;
        hovered = findHotspot(x, y);
        if (hovered == null) {
            setCursor(Cursor.getDefaultCursor());
        } else {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        repaint();
    }

    // The smallest hotspot under the mouse, so small things on top of big things can still be clicked.
    private Hotspot findHotspot(int screenX, int screenY) {
        double x = (screenX - offsetX()) / scale();
        double y = (screenY - offsetY()) / scale();
        Hotspot best = null;
        for (Hotspot spot : hotspots) {
            if (spot.contains(x, y) && (best == null || spot.area() < best.area())) {
                best = spot;
            }
        }
        return best;
    }

    // The picture keeps its 800 x 480 shape and is as big as the tab allows, centered.
    private double scale() {
        return Math.min(getWidth() / (double) RoomArt.WIDTH, getHeight() / (double) RoomArt.HEIGHT);
    }

    private double offsetX() {
        return (getWidth() - RoomArt.WIDTH * scale()) / 2;
    }

    private double offsetY() {
        return (getHeight() - RoomArt.HEIGHT * scale()) / 2;
    }

    // ---------- Drawing ----------

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (house == null) {
            return;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.translate(offsetX(), offsetY());
        g.scale(scale(), scale());
        g.clipRect(0, 0, RoomArt.WIDTH, RoomArt.HEIGHT);
        double time = seconds();
        RoomArt.draw(g, house, time);
        drawOutlines(g, time);
        drawFade(g, time);
        g.dispose();
        drawHoverTag((Graphics2D) graphics);
    }

    // Easy: every clickable thing has a soft dashed outline. Easy and Normal: the hovered thing glows.
    // Hard: no outlines at all (just the name tag), so you have to really look.
    private void drawOutlines(Graphics2D g, double time) {
        String difficulty = house.getDifficulty();
        if (difficulty.equals(House.EASY)) {
            int alpha = (int) (90 + 50 * Math.sin(time * 2));
            g.setColor(new Color(255, 240, 200, alpha));
            g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1, new float[] {6, 5}, 0));
            for (Hotspot spot : hotspots) {
                outline(g, spot.getBox());
            }
        }
        if (hovered != null && !difficulty.equals(House.HARD)) {
            g.setStroke(new BasicStroke(5f));
            g.setColor(new Color(255, 230, 160, 70));
            outline(g, hovered.getBox());
            g.setStroke(new BasicStroke(2f));
            g.setColor(new Color(255, 244, 214, 230));
            outline(g, hovered.getBox());
        }
        g.setStroke(new BasicStroke(1));
    }

    private void outline(Graphics2D g, Rectangle box) {
        g.drawRoundRect(box.x - 3, box.y - 3, box.width + 6, box.height + 6, 12, 12);
    }

    // Walking into a room fades in from dark.
    private void drawFade(Graphics2D g, double time) {
        double age = time - fadeStart;
        if (age < FADE_SECONDS) {
            int alpha = (int) (255 * (1 - age / FADE_SECONDS));
            g.setColor(new Color(12, 8, 8, Math.max(0, Math.min(255, alpha))));
            g.fillRect(0, 0, RoomArt.WIDTH, RoomArt.HEIGHT);
        }
    }

    // The name of the hovered thing in a small dark tag next to the mouse (in screen pixels, so it stays readable).
    private void drawHoverTag(Graphics2D g) {
        if (hovered == null) {
            return;
        }
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        FontMetrics metrics = g.getFontMetrics();
        String text = hovered.getLabel();
        int width = metrics.stringWidth(text) + 20;
        int height = metrics.getHeight() + 8;
        int x = Math.min(mouseX + 14, getWidth() - width - 4);
        int y = Math.max(4, mouseY - height - 6);
        g.setColor(new Color(40, 28, 26, 220));
        g.fillRoundRect(x, y, width, height, 12, 12);
        g.setColor(Theme.GOLD);
        g.drawString(text, x + 10, y + 4 + metrics.getAscent());
    }
}
