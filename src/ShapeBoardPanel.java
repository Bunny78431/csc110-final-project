// Room 4's shape sorter, drawn: on top, a foam play mat with the six loose shapes scattered across it,
// a little tipped, as if a child left them there; underneath, the blue board with six holes (2 rows of 3).
// Click a shape to pick it up, then click a hole; House.placeShape decides if it fits.
// The shapes are bright and wear little smiley faces.
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

// BEYOND CSC110: "extends JPanel" makes ShapeBoardPanel a kind of panel (inheritance).
public class ShapeBoardPanel extends JPanel {
    // One color per shape, in the same order as ShapeBoard.SHAPES (parallel arrays). The room picture uses them too.
    public static final Color[] SHAPE_COLORS = {new Color(255, 92, 120), new Color(70, 150, 255),
        new Color(255, 206, 40), new Color(255, 130, 200), new Color(70, 200, 110), new Color(255, 150, 50)};
    // The holes are in a mixed-up order so the answer isn't just "straight down".
    private static final String[] HOLE_ORDER = {"Heart", "Trapezoid", "Circle", "Star", "Square", "Triangle"};
    // Where each loose shape lies on the mat, same order as ShapeBoard.SHAPES:
    // {how far across (0-1), how far down (0-1), how much it's tipped (radians)}.
    private static final double[][] SCATTER = {{0.02, 0.25, -0.30}, {0.21, 0.85, 0.25}, {0.40, 0.05, 0.12},
        {0.59, 0.80, -0.22}, {0.78, 0.12, 0.35}, {0.98, 0.70, -0.15}};
    private static final Color[] MAT_TILES = {new Color(255, 214, 228), new Color(214, 240, 200),
        new Color(255, 238, 180), new Color(214, 226, 255)};
    private static final Color BOARD = new Color(150, 200, 250);
    private static final Color HOLE = new Color(44, 56, 104);
    private static final Color LABEL = new Color(90, 70, 90);

    private GameWindow window;
    private ShapeBoard board;
    // The shape picked up but not placed yet, or "" for none. Temporary: it isn't saved (D20).
    private String selectedShape;

    public ShapeBoardPanel(GameWindow window) {
        this.window = window;
        selectedShape = "";
        setPreferredSize(new Dimension(480, 420));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // BEYOND CSC110: a MouseAdapter is a small unnamed class whose mousePressed runs when the panel is clicked.
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                panelClicked(e.getX(), e.getY());
            }
        });
    }

    // The play mat on top and the board underneath, each under its own label.
    private Rectangle matBox() {
        return new Rectangle(8, 22, getWidth() - 16, (getHeight() - 52) / 2);
    }

    private Rectangle boardBox() {
        Rectangle mat = matBox();
        int top = mat.y + mat.height + 22;
        return new Rectangle(8, top, getWidth() - 16, getHeight() - top - 8);
    }

    // How big each shape is drawn: fits a board cell and the mat, but never bigger than 72 pixels.
    private int shapeSize() {
        Rectangle box = boardBox();
        int size = Math.min(box.width / 3 - 18, box.height / 2 - 14);
        return Math.min(Math.min(size, matBox().height - 16), 72);
    }

    // The square a loose shape lies in on the mat (before it's tipped).
    private Rectangle matSpot(int shape) {
        Rectangle mat = matBox();
        int size = shapeSize();
        int x = mat.x + 8 + (int) (SCATTER[shape][0] * (mat.width - 16 - size));
        int y = mat.y + 8 + (int) (SCATTER[shape][1] * (mat.height - 16 - size));
        return new Rectangle(x, y, size, size);
    }

    // Which hole cell (2 rows of 3, numbered across then down) holds (x, y), or -1 if it's off the board.
    private int holeAt(int x, int y) {
        Rectangle box = boardBox();
        if (!box.contains(x, y)) {
            return -1;
        }
        int column = Math.min(2, (x - box.x) * 3 / box.width);
        int row = Math.min(1, (y - box.y) * 2 / box.height);
        return row * 3 + column;
    }

    // The top-left corner where a hole sits on the board.
    private int holeX(int cell) {
        Rectangle box = boardBox();
        return box.x + (cell % 3) * box.width / 3 + (box.width / 3 - shapeSize()) / 2;
    }

    private int holeY(int cell) {
        Rectangle box = boardBox();
        return box.y + (cell / 3) * box.height / 2 + (box.height / 2 - shapeSize()) / 2;
    }

    // A click on a loose shape picks it up; a click on the board tries a hole.
    // Once all 6 are in, any click says "Completed", like the other finished puzzles.
    private void panelClicked(int x, int y) {
        if (board.isComplete()) {
            window.showResult("Completed");
            return;
        }
        for (int i = 0; i < ShapeBoard.SHAPES.length; i++) {
            if (!board.isPlaced(ShapeBoard.SHAPES[i]) && matSpot(i).contains(x, y)) {
                selectedShape = ShapeBoard.SHAPES[i];
                repaint();
                return;
            }
        }
        int hole = holeAt(x, y);
        if (hole != -1) {
            dropInHole(HOLE_ORDER[hole]);
        }
    }

    private void dropInHole(String hole) {
        if (selectedShape.equals("")) {
            window.showResult("Click a shape first, then a hole.");
            return;
        }
        String message = window.getHouse().placeShape(selectedShape, hole);
        selectedShape = "";
        window.showResult(message);
    }

    // Remembers this game's board (New Game makes a new one), then asks Swing to redraw.
    public void refresh(House house) {
        board = house.getShapeBoard();
        repaint();
    }

    // BEYOND CSC110: Swing calls paintComponent whenever the panel needs drawing; Graphics is the "pen".
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(LABEL);
        g.drawString("Play mat (click a shape)", matBox().x + 6, 15);
        g.drawString("Shape board (then click a hole)", boardBox().x + 6, boardBox().y - 7);
        drawMat(g);
        drawBoard(g);
    }

    // The foam play mat: big pastel squares in a checker pattern, with the loose shapes lying on it.
    private void drawMat(Graphics2D g) {
        Rectangle mat = matBox();
        Shape matShape = new RoundRectangle2D.Double(mat.x, mat.y, mat.width, mat.height, 24, 24);
        Graphics2D inside = (Graphics2D) g.create();
        inside.clip(matShape);
        int tile = mat.height / 2;
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col * tile < mat.width; col++) {
                inside.setColor(MAT_TILES[(row * 2 + col) % MAT_TILES.length]);
                inside.fillRect(mat.x + col * tile, mat.y + row * tile, tile, tile + 2);
                inside.setColor(new Color(255, 255, 255, 140));
                inside.drawRect(mat.x + col * tile, mat.y + row * tile, tile, tile);
            }
        }
        inside.dispose();
        g.setColor(new Color(220, 170, 190));
        g.setStroke(new BasicStroke(3));
        g.draw(matShape);
        g.setStroke(new BasicStroke(1));
        for (int i = 0; i < ShapeBoard.SHAPES.length; i++) {
            if (!board.isPlaced(ShapeBoard.SHAPES[i])) {
                drawLooseShape(g, i);
            }
        }
    }

    // One loose shape on the mat, tipped a little; a sunny glow behind it if it's the one you're holding.
    private void drawLooseShape(Graphics2D g, int i) {
        String shape = ShapeBoard.SHAPES[i];
        Rectangle spot = matSpot(i);
        AffineTransform saved = g.getTransform();
        g.rotate(SCATTER[i][2], spot.getCenterX(), spot.getCenterY());
        if (shape.equals(selectedShape)) {
            g.setColor(new Color(255, 244, 140));
            g.fillRoundRect(spot.x - 8, spot.y - 8, spot.width + 16, spot.height + 16, 24, 24);
        }
        drawCuteShape(g, shape, spot.x, spot.y, spot.width, SHAPE_COLORS[i]);
        g.setTransform(saved);
    }

    // The blue board: dark holes, or the smiling colored shape once it's in.
    private void drawBoard(Graphics2D g) {
        Rectangle box = boardBox();
        g.setColor(BOARD);
        g.fillRoundRect(box.x, box.y, box.width, box.height, 28, 28);
        g.setColor(new Color(255, 255, 255, 110));
        for (int dotY = box.y + 12; dotY < box.y + box.height - 8; dotY += 22) {
            for (int dotX = box.x + 12 + (dotY / 22 % 2) * 11; dotX < box.x + box.width - 8; dotX += 22) {
                g.fillOval(dotX, dotY, 4, 4);
            }
        }
        g.setColor(new Color(90, 140, 210));
        g.setStroke(new BasicStroke(3));
        g.drawRoundRect(box.x + 1, box.y + 1, box.width - 3, box.height - 3, 28, 28);
        int size = shapeSize();
        for (int i = 0; i < HOLE_ORDER.length; i++) {
            String hole = HOLE_ORDER[i];
            if (board.isPlaced(hole)) {
                drawCuteShape(g, hole, holeX(i), holeY(i), size, colorOf(hole));
            } else {
                Shape outline = shapeOutline(hole, holeX(i), holeY(i), size);
                g.setColor(HOLE);
                g.fill(outline);
                g.setColor(new Color(255, 255, 255, 90));
                g.setStroke(new BasicStroke(2));
                g.draw(outline);
            }
        }
        g.setStroke(new BasicStroke(1));
    }

    // A shape in its color with a white outline, a shiny spot, and a smiley face.
    private void drawCuteShape(Graphics2D g, String shape, int x, int y, int size, Color color) {
        Shape outline = shapeOutline(shape, x, y, size);
        g.setColor(color);
        g.fill(outline);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(outline);
        g.setStroke(new BasicStroke(1));
        int faceY = y + size / 2;
        if (shape.equals("Triangle")) {
            faceY = y + size * 64 / 100;
        } else if (shape.equals("Heart")) {
            faceY = y + size * 42 / 100;
        }
        int cx = x + size / 2;
        g.setColor(new Color(255, 255, 255, 120));
        g.fillOval(cx - size / 4 - 2, faceY - size / 4 - 2, size / 7 + 2, size / 9 + 2);
        g.setColor(new Color(60, 40, 50));
        int eye = Math.max(3, size / 12);
        g.fillOval(cx - size / 8 - eye / 2, faceY - eye, eye, eye);
        g.fillOval(cx + size / 8 - eye / 2, faceY - eye, eye, eye);
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawArc(cx - size / 9, faceY - size / 20, size * 2 / 9, size / 8, 200, 140);
        g.setStroke(new BasicStroke(1));
    }

    private Color colorOf(String shape) {
        for (int i = 0; i < ShapeBoard.SHAPES.length; i++) {
            if (ShapeBoard.SHAPES[i].equals(shape)) {
                return SHAPE_COLORS[i];
            }
        }
        return HOLE;
    }

    // One shape inside a size-by-size box whose top-left corner is (x, y), as a Shape that can be filled or outlined.
    // Corner points are written as percents of the box (0-100), then scaled by points().
    private Shape shapeOutline(String shape, int x, int y, int size) {
        if (shape.equals("Circle")) {
            return new Ellipse2D.Double(x, y, size, size);
        } else if (shape.equals("Square")) {
            return new RoundRectangle2D.Double(x + size / 10, y + size / 10, size * 8 / 10, size * 8 / 10, size / 5, size / 5);
        } else if (shape.equals("Star")) {
            return points(new int[] {50, 61, 98, 68, 79, 50, 21, 32, 2, 39}, new int[] {0, 35, 35, 57, 91, 70, 91, 57, 35, 35}, x, y, size);
        } else if (shape.equals("Heart")) {
            Area heart = new Area(new Ellipse2D.Double(x, y + size / 10, size * 52 / 100, size / 2));
            heart.add(new Area(new Ellipse2D.Double(x + size * 48 / 100, y + size / 10, size * 52 / 100, size / 2)));
            heart.add(new Area(points(new int[] {3, 97, 50}, new int[] {42, 42, 95}, x, y, size)));
            return heart;
        } else if (shape.equals("Triangle")) {
            return points(new int[] {50, 100, 0}, new int[] {5, 95, 95}, x, y, size);
        }
        return points(new int[] {25, 75, 100, 0}, new int[] {20, 20, 80, 80}, x, y, size);
    }

    // Turns percent points into a real polygon on the screen.
    private Polygon points(int[] px, int[] py, int x, int y, int size) {
        Polygon polygon = new Polygon();
        for (int i = 0; i < px.length; i++) {
            polygon.addPoint(x + px[i] * size / 100, y + py[i] * size / 100);
        }
        return polygon;
    }
}
