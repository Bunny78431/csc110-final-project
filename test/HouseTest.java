// Tests the core House rules: doors, moving between rooms, and the Master Key.
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class HouseTest {

    @Test
    void cannotWalkThroughADoorThatIsNotOpen() {
        House house = new House();
        house.moveTo(2);                       // door 2 is still hidden in a new game
        assertEquals(1, house.getCurrentRoom().getNumber());
    }

    @Test
    void unlockingDoorTwoNeedsMasterKeyAndLocksFrontDoor() {
        House house = new House();
        house.getRoom(2).setDoorStatus(Room.LOCKED);   // as if the word puzzle were solved

        house.unlockDoor(2);                           // no key yet
        assertEquals(Room.LOCKED, house.getRoom(2).getDoorStatus());

        house.getCurrentRoom().addItem(new Item("Master Key", "An old brass key."));
        house.pickUp("Master Key");
        house.unlockDoor(2);
        assertEquals(Room.OPEN, house.getRoom(2).getDoorStatus());
        assertTrue(house.isFrontDoorLocked());
        assertTrue(house.findObjective(2).isRevealed());
    }

    // Puts the player in Room 2 holding the neon ink, as if door 2 were already open.
    private House houseInGalleryWithInk() {
        House house = new House();
        house.getRoom(2).setDoorStatus(Room.OPEN);
        house.moveTo(2);
        house.pickUp("Neon Ink and Brush");
        return house;
    }

    @Test
    void neonInkOnWomansPaintingRevealsDoorThreeAndClue() {
        House house = houseInGalleryWithInk();
        house.useItemOn("Neon Ink and Brush", "Woman's painting");
        assertEquals(Room.LOCKED, house.getRoom(3).getDoorStatus());
        assertTrue(house.getFoundClues().contains("1989"));
        assertTrue(house.findObjective(2).isDone());
    }

    @Test
    void neonInkOnWomansPaintingOnlyRewardsOnce() {
        House house = houseInGalleryWithInk();
        house.useItemOn("Neon Ink and Brush", "Woman's painting");
        String second = house.useItemOn("Neon Ink and Brush", "Woman's painting");
        assertEquals("Completed", second);
        assertEquals(1, house.getFoundClues().size());
    }

    @Test
    void neonInkOnOtherThingsGivesNothingHappenedOrNoResult() {
        House house = houseInGalleryWithInk();
        assertEquals("Nothing happened", house.useItemOn("Neon Ink and Brush", "Christmas tree painting"));
        assertEquals("No result", house.useItemOn("Neon Ink and Brush", "Shelf"));
        assertEquals(Room.HIDDEN, house.getRoom(3).getDoorStatus());
    }

    @Test
    void doorStatusIgnoresUnknownValues() {
        Room room = new Room(3, "The Kitchen", "A kitchen.");
        room.setDoorStatus("Wide open");
        assertEquals(Room.HIDDEN, room.getDoorStatus());
    }
}
