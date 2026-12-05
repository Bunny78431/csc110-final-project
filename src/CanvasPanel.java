// Room 3's unfinished canvas, drawn as a very basic landscape with 3 blank spots (grass and 2 shrubs).
// Clicking a blank spot while holding Green Paint (chosen with Hold) paints that spot (House.paintCanvasSpot).
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;
import javax.swing.Timer;

// BEYOND CSC110: "extends JPanel" makes CanvasPanel a kind of panel (inheritance).
public class CanvasPanel extends JPanel {
    private static final Color SKY = new Color(170, 215, 245);
    private static final Color PATH = new Color(170, 130, 90);
    private static final Color GRASS = new Color(70, 170, 70);
    private static final Color SHRUB = new Color(35, 120, 50);
    private static final int GRASS_SPOT = 0;

    private GameWindow window;
    private boolean[] painted;

    public CanvasPanel(GameWindow window) {
        this.window = window;
        painted = new boolean[3];
        setPreferredSize(new Dimension(420, 220));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // BEYOND CSC110: a MouseAdapter is a small unnamed class whose mousePressed runs when the panel is clicked.
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                canvasClicked(e.getX(), e.getY());
            }
        });
    }

    // Not holding the Green Paint: House explains why nothing happens. Holding it: a click on a spot
    // paints it, and a click between the spots does nothing.
    private void canvasClicked(int x, int y) {
        House house = window.getHouse();
        String held = window.getHeldItem();
        int spot = findSpotAt(x, y);
        if (spot == -1 && held.equals("Green Paint")) {
            return;
        }
        int paintedBefore = house.getPaintedSpotCount();
        String message = house.paintCanvasSpot(held, spot);
        if (paintedBefore < 3 && house.getPaintedSpotCount() == 3) {
            // The last spot: redraw the whole screen first (green spot + "3/3 painted"),
            // then show the memory pop-up after a short pause.
            window.refresh();
            // BEYOND CSC110: a Swing Timer waits 1500 milliseconds (1.5 s), then runs the lambda once.
            Timer pause = new Timer(1500, e -> window.showResult(message));
            pause.setRepeats(false);
            pause.start();
        } else {
            window.showResult(message);
        }
    }

    // Which spot is at (x, y), or -1 for none. Shrubs are checked before the grass because they overlap it.
    private int findSpotAt(int x, int y) {
        for (int spot = 2; spot >= 0; spot--) {
            int[] box = spotBox(spot);
            if (x >= box[0] && x <= box[0] + box[2] && y >= box[1] && y <= box[1] + box[3]) {
                return spot;
            }
        }
        return -1;
    }

    // Where a spot sits: {x, y, width, height}. Fractions of the panel size, so it stretches with the window.
    private int[] spotBox(int spot) {
        int w = getWidth();
        int h = getHeight();
        if (spot == GRASS_SPOT) {
            int[] grass = {0, h * 60 / 100, w, h - h * 60 / 100};
            return grass;
        } else if (spot == 1) {
            int[] leftShrub = {w * 8 / 100, h * 42 / 100, w * 22 / 100, h * 26 / 100};
            return leftShrub;
        }
        int[] rightShrub = {w * 68 / 100, h * 40 / 100, w * 24 / 100, h * 28 / 100};
        return rightShrub;
    }

    // Copies which spots are painted from the House, then asks Swing to draw the picture again.
    public void refresh(House house) {
        for (int i = 0; i < painted.length; i++) {
            painted[i] = house.isCanvasSpotPainted(i);
        }
        repaint();
    }

    // BEYOND CSC110: Swing calls paintComponent whenever the panel needs drawing; Graphics is the "pen".
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int w = getWidth();
        int h = getHeight();
        int horizon = h * 60 / 100;

        g.setColor(SKY);
        g.fillRect(0, 0, w, horizon);
        g.setColor(Color.YELLOW);
        g.fillOval(w * 78 / 100, h * 8 / 100, w * 12 / 100, w * 12 / 100);

        drawSpot(g, GRASS_SPOT, GRASS);
        int[] pathX = {w * 48 / 100, w * 52 / 100, w * 64 / 100, w * 36 / 100};
        int[] pathY = {horizon, horizon, h, h};
        g.setColor(PATH);
        g.fillPolygon(pathX, pathY, 4);
        drawSpot(g, 1, SHRUB);
        drawSpot(g, 2, SHRUB);

        g.setColor(Color.DARK_GRAY);
        g.drawRect(0, 0, w - 1, h - 1);
    }

    // Draws one spot: white with a gray outline, or green once it's painted. The grass is a rectangle, shrubs are ovals.
    private void drawSpot(Graphics g, int spot, Color green) {
        int[] box = spotBox(spot);
        if (painted[spot]) {
            g.setColor(green);
        } else {
            g.setColor(Color.WHITE);
        }
        if (spot == GRASS_SPOT) {
            g.fillRect(box[0], box[1], box[2], box[3]);
            g.setColor(Color.GRAY);
            g.drawRect(box[0], box[1], box[2], box[3]);
        } else {
            g.fillOval(box[0], box[1], box[2], box[3]);
            g.setColor(Color.GRAY);
            g.drawOval(box[0], box[1], box[2], box[3]);
        }
    }
}
