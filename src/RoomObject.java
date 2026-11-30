// Something that stays in a room: it can be inspected or have an item used on it
// (curtains, paintings, the sink, the canvas, the dollhouse, the light switch).
public class RoomObject {
    private String name;
    private String description;
    private boolean painting;

    public RoomObject(String name, String description, boolean painting) {
        this.name = name;
        this.description = description;
        this.painting = painting;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isPainting() {
        return painting;
    }
}
