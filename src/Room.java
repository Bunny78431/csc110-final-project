// One room of the house: its description, the objects in it, the items lying in it,
// and the status of the door that leads INTO this room.
import java.util.ArrayList;

public class Room {
    public static final String HIDDEN = "Hidden";
    public static final String LOCKED = "Locked";
    public static final String OPEN = "Open";

    private int number;
    private String name;
    private String description;
    private String doorStatus;
    private ArrayList<RoomObject> objects;
    private ArrayList<Item> items;

    public Room(int number, String name, String description) {
        this.number = number;
        this.name = name;
        this.description = description;
        this.doorStatus = HIDDEN;
        this.objects = new ArrayList<RoomObject>();
        this.items = new ArrayList<Item>();
    }

    public int getNumber() {
        return number;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getDoorStatus() {
        return doorStatus;
    }

    public ArrayList<RoomObject> getObjects() {
        return objects;
    }

    public ArrayList<Item> getItems() {
        return items;
    }

    // Only the three door constants are allowed. Anything else is ignored.
    public void setDoorStatus(String status) {
        if (status.equals(HIDDEN) || status.equals(LOCKED) || status.equals(OPEN)) {
            doorStatus = status;
        }
    }

    public void addObject(RoomObject object) {
        objects.add(object);
    }

    // Returns the object with this name, or null if it isn't in this room.
    public RoomObject findObject(String objectName) {
        for (RoomObject object : objects) {
            if (object.getName().equals(objectName)) {
                return object;
            }
        }
        return null;
    }

    // Only used for Room 5's "???" when the light comes on.
    public void removeObject(String objectName) {
        RoomObject object = findObject(objectName);
        if (object != null) {
            objects.remove(object);
        }
    }

    public void addItem(Item item) {
        items.add(item);
    }

    // Returns the item with this name, or null if it isn't lying in this room.
    public Item findItem(String itemName) {
        for (Item item : items) {
            if (item.getName().equals(itemName)) {
                return item;
            }
        }
        return null;
    }

    // Only used when loading a save, which lists every item still lying in a room.
    public void clearItems() {
        items.clear();
    }

    public void removeItem(String itemName) {
        Item item = findItem(itemName);
        if (item != null) {
            items.remove(item);
        }
    }
}
