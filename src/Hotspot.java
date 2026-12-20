// One clickable area in a room picture: a thing to inspect, an item to pick up, a door, or the room's puzzle.
// The box is in picture coordinates (RoomArt's 800 x 480), not screen pixels.
import java.awt.Rectangle;

public class Hotspot {
    public static final String OBJECT = "object";
    public static final String ITEM = "item";
    public static final String DOOR = "door";
    public static final String FRONT_DOOR = "frontDoor";
    public static final String PUZZLE = "puzzle";

    private String name;
    private String label;
    private String kind;
    private Rectangle box;
    private int roomNumber;

    // roomNumber is only used by doors: the room on the other side.
    public Hotspot(String name, String label, String kind, Rectangle box, int roomNumber) {
        this.name = name;
        this.label = label;
        this.kind = kind;
        this.box = box;
        this.roomNumber = roomNumber;
    }

    public String getName() {
        return name;
    }

    // What the hover tag says, e.g. "Pink curtains" or "Door to The Kitchen".
    public String getLabel() {
        return label;
    }

    public String getKind() {
        return kind;
    }

    public Rectangle getBox() {
        return box;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public boolean contains(double x, double y) {
        return box.contains(x, y);
    }

    // Smaller areas win when two overlap (the knick knacks sit on the bookshelves).
    public int area() {
        return box.width * box.height;
    }
}
