// Room 3's unfinished canvas in a wooden frame: a detailed landscape (LandscapePainting) with 3 blank spots
// (the grass and 2 bushes). Clicking a blank spot while holding Green Paint (chosen with Hold) paints that
// spot (House.paintCanvasSpot).
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;
import javax.swing.Timer;

// BEYOND CSC110: "extends JPanel" makes CanvasPanel a kind of panel (inheritance).
public class CanvasPanel extends JPanel {
    // How thick the wooden frame around the painting is, in pixels.
    private static final int BORDER = 12;

    private GameWindow window;
    private boolean[] painted;

    public CanvasPanel(GameWindow window) {
        this.window = window;
        painted = new boolean[LandscapePainting.SPOT_COUNT];
        setPreferredSize(new Dimension(420 + BORDER * 2, 220 + BORDER * 2));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // BEYOND CSC110: a MouseAdapter is a small unnamed class whose mousePressed runs when the panel is clicked.
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                canvasClicked(e.getX(), e.getY());
            }
        });
    }

    // The painting inside the frame.
    private LandscapePainting painting() {
        return new LandscapePainting(BORDER, BORDER, getWidth() - BORDER * 2, getHeight() - BORDER * 2);
    }

    // Not holding the Green Paint: House explains why nothing happens. Holding it: a click on a spot
    // paints it, and a click between the spots does nothing.
    private void canvasClicked(int x, int y) {
        House house = window.getHouse();
        String held = window.getHeldItem();
        int spot = painting().spotAt(x, y);
        if (spot == -1 && held.equals("Green Paint")) {
            return;
        }
        int paintedBefore = house.getPaintedSpotCount();
        String message = house.paintCanvasSpot(held, spot);
        if (paintedBefore < 3 && house.getPaintedSpotCount() == 3) {
            // The last spot: click right away like the other two, redraw the whole screen (green spot +
            // "3/3 painted"), then show the memory pop-up after a short pause.
            window.playSound(House.SOUND_TICK);
            window.refresh();
            // BEYOND CSC110: a Swing Timer waits 1500 milliseconds (1.5 s), then runs the lambda once.
            Timer pause = new Timer(1500, e -> window.showResult(message));
            pause.setRepeats(false);
            pause.start();
        } else {
            window.showResult(message);
        }
    }

    // Copies which spots are painted from the House, then asks Swing to draw the picture again.
    public void refresh(House house) {
        for (int i = 0; i < painted.length; i++) {
            painted[i] = house.isCanvasSpotPainted(i);
        }
        repaint();
    }

    // BEYOND CSC110: Swing calls paintComponent whenever the panel needs drawing; Graphics is the "pen".
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g.setPaint(new GradientPaint(0, 0, new Color(176, 124, 78), w, h, new Color(110, 70, 40)));
        g.fillRect(0, 0, w, h);
        g.setColor(new Color(210, 170, 120));
        g.drawRect(2, 2, w - 5, h - 5);
        g.setColor(new Color(70, 44, 26));
        g.drawRect(BORDER - 2, BORDER - 2, w - BORDER * 2 + 3, h - BORDER * 2 + 3);
        painting().draw(g, painted);
    }
}
