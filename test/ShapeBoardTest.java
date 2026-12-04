// Tests the Room 4 shape sorter rules: right hole only, and all six makes it complete.
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class ShapeBoardTest {

    @Test
    void wrongHoleIsRejectedAndNothingIsPlaced() {
        ShapeBoard board = new ShapeBoard();
        assertFalse(board.placeShape("Star", "Heart"));
        assertFalse(board.isPlaced("Star"));
    }

    @Test
    void boardIsCompleteOnlyAfterAllSixShapesArePlaced() {
        ShapeBoard board = new ShapeBoard();
        assertTrue(board.placeShape("Circle", "Circle"));
        assertTrue(board.isPlaced("Circle"));
        board.placeShape("Square", "Square");
        board.placeShape("Star", "Star");
        board.placeShape("Heart", "Heart");
        board.placeShape("Triangle", "Triangle");
        assertFalse(board.isComplete());
        board.placeShape("Trapezoid", "Trapezoid");
        assertTrue(board.isComplete());
    }
}
