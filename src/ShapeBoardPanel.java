// Room 4's shape sorter, drawn: the six loose shapes on top, the wooden board with six holes below.
// Click a shape to pick it up, then click a hole; House.placeShape decides if it fits.
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;

// BEYOND CSC110: "extends JPanel" makes ShapeBoardPanel a kind of panel (inheritance).
public class ShapeBoardPanel extends JPanel {
    // The holes are in a mixed-up order so the answer isn't just "straight down".
    private static final String[] HOLE_ORDER = {"Heart", "Trapezoid", "Circle", "Star", "Square", "Triangle"};
    // One color per shape, in the same order as ShapeBoard.SHAPES (parallel arrays).
    private static final Color[] SHAPE_COLORS = {Color.RED, Color.BLUE, Color.YELLOW,
            Color.PINK, new Color(40, 160, 60), Color.ORANGE};
    private static final Color WOOD = new Color(205, 165, 110);
    private static final Color HOLE = new Color(70, 55, 40);

    private GameWindow window;
    private ShapeBoard board;
    // The shape picked up but not placed yet, or "" for none. Temporary: it isn't saved (D20).
    private String selectedShape;

    public ShapeBoardPanel(GameWindow window) {
        this.window = window;
        selectedShape = "";
        setPreferredSize(new Dimension(480, 250));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // BEYOND CSC110: a MouseAdapter is a small unnamed class whose mousePressed runs when the panel is clicked.
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                panelClicked(e.getX(), e.getY());
            }
        });
    }

    // How big each shape is drawn: fits its column, but never bigger than 90 pixels.
    private int shapeSize() {
        return Math.min(getWidth() / 6 - 24, 90);
    }

    // The y where the wooden board starts, just under the row of loose shapes.
    private int boardTop() {
        return shapeSize() + 34;
    }

    // Above the board = the loose shapes, on the board = the holes. Both rows have 6 columns.
    // Once all 6 are in, any click says "Completed", like the other finished puzzles.
    private void panelClicked(int x, int y) {
        if (board.isComplete()) {
            window.showResult("Completed");
            return;
        }
        int column = x / (getWidth() / 6);
        if (column > 5) {
            column = 5;
        }
        if (y < boardTop()) {
            pickUpShape(ShapeBoard.SHAPES[column]);
        } else {
            dropInHole(HOLE_ORDER[column]);
        }
    }

    private void pickUpShape(String shape) {
        if (!board.isPlaced(shape)) {
            selectedShape = shape;
            repaint();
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
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int cellWidth = getWidth() / 6;
        int size = shapeSize();

        g.setColor(Color.DARK_GRAY);
        g.drawString("Shapes (click one)", 8, 14);
        for (int i = 0; i < ShapeBoard.SHAPES.length; i++) {
            String shape = ShapeBoard.SHAPES[i];
            int x = i * cellWidth + (cellWidth - size) / 2;
            if (shape.equals(selectedShape)) {
                g.setColor(Color.BLUE);
                g.drawRect(x - 4, 18, size + 8, size + 8);
                g.drawRect(x - 5, 17, size + 10, size + 10);
            }
            if (!board.isPlaced(shape)) {
                drawShape(g, shape, x, 22, size, SHAPE_COLORS[i]);
            }
        }
        drawBoard(g, cellWidth, size);
    }

    // The wooden board right under the shapes: dark holes, or the colored shape once it's placed.
    private void drawBoard(Graphics g, int cellWidth, int size) {
        int top = boardTop();
        g.setColor(WOOD);
        g.fillRoundRect(4, top, getWidth() - 8, size + 28, 20, 20);
        for (int i = 0; i < HOLE_ORDER.length; i++) {
            String hole = HOLE_ORDER[i];
            int x = i * cellWidth + (cellWidth - size) / 2;
            Color color = HOLE;
            if (board.isPlaced(hole)) {
                color = colorOf(hole);
            }
            drawShape(g, hole, x, top + 14, size, color);
        }
    }

    private Color colorOf(String shape) {
        for (int i = 0; i < ShapeBoard.SHAPES.length; i++) {
            if (ShapeBoard.SHAPES[i].equals(shape)) {
                return SHAPE_COLORS[i];
            }
        }
        return HOLE;
    }

    // Draws one shape inside a size-by-size box whose top-left corner is (x, y).
    // Corner points are written as percents of the box (0-100), then scaled by fillPoints.
    private void drawShape(Graphics g, String shape, int x, int y, int size, Color color) {
        g.setColor(color);
        if (shape.equals("Circle")) {
            g.fillOval(x, y, size, size);
        } else if (shape.equals("Square")) {
            g.fillRect(x + size / 10, y + size / 10, size * 8 / 10, size * 8 / 10);
        } else if (shape.equals("Star")) {
            int[] px = {50, 61, 98, 68, 79, 50, 21, 32, 2, 39};
            int[] py = {0, 35, 35, 57, 91, 70, 91, 57, 35, 35};
            fillPoints(g, px, py, x, y, size);
        } else if (shape.equals("Heart")) {
            g.fillOval(x, y + size / 10, size * 52 / 100, size / 2);
            g.fillOval(x + size * 48 / 100, y + size / 10, size * 52 / 100, size / 2);
            int[] px = {3, 97, 50};
            int[] py = {42, 42, 95};
            fillPoints(g, px, py, x, y, size);
        } else if (shape.equals("Triangle")) {
            int[] px = {50, 100, 0};
            int[] py = {5, 95, 95};
            fillPoints(g, px, py, x, y, size);
        } else {
            int[] px = {25, 75, 100, 0};
            int[] py = {20, 20, 80, 80};
            fillPoints(g, px, py, x, y, size);
        }
    }

    // Turns percent points into real screen points and fills the polygon they make.
    private void fillPoints(Graphics g, int[] px, int[] py, int x, int y, int size) {
        int[] xs = new int[px.length];
        int[] ys = new int[py.length];
        for (int i = 0; i < px.length; i++) {
            xs[i] = x + px[i] * size / 100;
            ys[i] = y + py[i] * size / 100;
        }
        g.fillPolygon(xs, ys, xs.length);
    }
}
