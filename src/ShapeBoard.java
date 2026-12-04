// The Room 4 shape sorter: six shapes, six holes, and each shape fits only its own hole.
// It remembers which shapes are already in their holes.
public class ShapeBoard {
    // Parallel arrays: placed[i] is true once SHAPES[i] is in its hole.
    public static final String[] SHAPES = {"Circle", "Square", "Star", "Heart", "Triangle", "Trapezoid"};

    private boolean[] placed;

    public ShapeBoard() {
        placed = new boolean[SHAPES.length];
    }

    // Each hole is named after the shape that fits it. Right hole: mark it placed and return true.
    public boolean placeShape(String shape, String hole) {
        int index = findShape(shape);
        if (index == -1 || !shape.equals(hole)) {
            return false;
        }
        placed[index] = true;
        return true;
    }

    public boolean isPlaced(String shape) {
        int index = findShape(shape);
        if (index == -1) {
            return false;
        }
        return placed[index];
    }

    public boolean isComplete() {
        for (int i = 0; i < placed.length; i++) {
            if (!placed[i]) {
                return false;
            }
        }
        return true;
    }

    // The position of this shape in SHAPES, or -1 if it isn't one of the six.
    private int findShape(String shape) {
        for (int i = 0; i < SHAPES.length; i++) {
            if (SHAPES[i].equals(shape)) {
                return i;
            }
        }
        return -1;
    }
}
