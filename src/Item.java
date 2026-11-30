// One thing the player can carry, like the Master Key or a photo piece.
// Items can be used forever, so an item never changes after it is made.
public class Item {
    private String name;
    private String description;

    public Item(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String toString() {
        return name;
    }
}
