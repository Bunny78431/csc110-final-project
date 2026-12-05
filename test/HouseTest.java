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
    void canJumpToAnyOpenRoomButNotAHiddenOne() {
        House house = houseInKitchen();        // doors 2 and 3 open, standing in room 3
        house.getRoom(5).setDoorStatus(Room.OPEN);   // pretend door 5 is open but door 4 is not
        house.moveTo(5);                       // can't skip past door 4
        assertEquals(3, house.getCurrentRoom().getNumber());

        house.moveTo(1);                       // straight back to room 1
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
    void leavingBeforeDoorTwoOpensGetsYouShot() {
        House house = new House();
        house.useFrontDoor();
        assertEquals(House.SHOT, house.getGameState());
    }

    // Puts the player in Room 1 with door 2 open (so the front door is locked) and the Master Key in hand.
    private House houseWithFrontDoorLocked() {
        House house = new House();
        house.getRoom(2).setDoorStatus(Room.LOCKED);
        house.getCurrentRoom().addItem(new Item("Master Key", "An old brass key."));
        house.pickUp("Master Key");
        house.unlockDoor(2);
        return house;
    }

    @Test
    void lockedFrontDoorNeedsTheHeartKeyToo() {
        House house = houseWithFrontDoorLocked();
        house.useFrontDoor();
        assertEquals(House.PLAYING, house.getGameState());
    }

    @Test
    void bothKeysLetYouEscape() {
        House house = houseWithFrontDoorLocked();
        house.getCurrentRoom().addItem(new Item("Heart Key", "A small key with a heart-shaped handle."));
        house.pickUp("Heart Key");
        house.useFrontDoor();
        assertEquals(House.ESCAPED, house.getGameState());
        assertTrue(house.findObjective(6).isDone());
    }

    // Puts the player in Room 3 (the Kitchen), as if doors 2 and 3 were already open.
    private House houseInKitchen() {
        House house = new House();
        house.getRoom(2).setDoorStatus(Room.OPEN);
        house.getRoom(3).setDoorStatus(Room.OPEN);
        house.moveTo(2);
        house.moveTo(3);
        return house;
    }

    @Test
    void onlyYellowAndBlackMakeGreenPaintAndOnlyOnce() {
        House house = houseInKitchen();
        house.mixColors("Red", "White");
        assertFalse(house.hasItem("Green Paint"));

        house.mixColors("Black", "Yellow");
        assertTrue(house.hasItem("Green Paint"));
        assertEquals("You already have Green Paint.", house.mixColors("Yellow", "Black"));
    }

    @Test
    void canvasNeedsAllThreeSpotsInAnyOrderBeforeDoorFourAppears() {
        House house = houseInKitchen();
        house.mixColors("Yellow", "Black");
        house.paintCanvasSpot(2);
        house.paintCanvasSpot(0);
        assertEquals(Room.HIDDEN, house.getRoom(4).getDoorStatus());

        house.paintCanvasSpot(1);
        assertEquals(Room.LOCKED, house.getRoom(4).getDoorStatus());
        assertTrue(house.findObjective(3).isDone());
    }

    @Test
    void paintingTheSameSpotTwiceDoesNotCountTwice() {
        House house = houseInKitchen();
        house.mixColors("Yellow", "Black");
        house.paintCanvasSpot(0);
        house.paintCanvasSpot(0);
        house.paintCanvasSpot(0);
        assertEquals(1, house.getPaintedSpotCount());
        assertEquals(Room.HIDDEN, house.getRoom(4).getDoorStatus());
    }

    @Test
    void finishedCanvasCannotRewardTwice() {
        House house = houseInKitchen();
        house.mixColors("Yellow", "Black");
        for (int i = 0; i < 3; i++) {
            house.useItemOn("Green Paint", "Canvas");
        }
        int cluesBefore = house.getFoundClues().size();
        assertEquals("Completed", house.useItemOn("Green Paint", "Canvas"));
        assertEquals("Completed", house.mixColors("Yellow", "Black"));
        assertEquals(3, house.getPaintedSpotCount());
        assertEquals(cluesBefore, house.getFoundClues().size());
    }

    @Test
    void eatingGreenPaintKillsYouAndReviveKeepsEverything() {
        House house = houseInKitchen();
        house.mixColors("Yellow", "Black");
        house.useItemOn("Green Paint", "Canvas");
        house.eat("Green Paint");
        assertTrue(house.isDead());

        house.revive();
        assertEquals(House.PLAYING, house.getGameState());
        assertTrue(house.hasItem("Green Paint"));
        assertEquals(1, house.getPaintedSpotCount());
        assertEquals(3, house.getCurrentRoom().getNumber());
    }

    @Test
    void doorStatusIgnoresUnknownValues() {
        Room room = new Room(3, "The Kitchen", "A kitchen.");
        room.setDoorStatus("Wide open");
        assertEquals(Room.HIDDEN, room.getDoorStatus());
    }

    @Test
    void sortingAllShapesRevealsDoorFiveOnlyOnce() {
        House house = new House();
        for (int door = 2; door <= 4; door++) {        // as if rooms 1-3 were solved and opened
            house.getRoom(door).setDoorStatus(Room.OPEN);
            house.moveTo(door);
        }
        assertEquals(":( Wrong Shape. Try Again.", house.placeShape("Star", "Heart"));
        for (String shape : ShapeBoard.SHAPES) {
            house.placeShape(shape, shape);
        }
        assertEquals(Room.LOCKED, house.getRoom(5).getDoorStatus());
        assertTrue(house.findObjective(4).isDone());
        assertEquals("Completed", house.placeShape("Star", "Star"));
    }

    // ---------- Puzzle 5: the photo hunt ----------

    // Opens doors 2-5 so the player can walk anywhere. Starts the photo hunt (objective 5) only if asked.
    private House houseWithAllDoorsOpen(boolean photoHuntStarted) {
        House house = new House();
        for (int door = 2; door <= 5; door++) {
            house.getRoom(door).setDoorStatus(Room.OPEN);
        }
        if (photoHuntStarted) {
            house.findObjective(5).reveal();
        }
        return house;
    }

    @Test
    void searchGivesNothingBeforeThePhotoHuntStarts() {
        House house = houseWithAllDoorsOpen(false);
        house.search("Pink curtains");
        assertEquals(0, house.getPhotoPieceCount());
    }

    @Test
    void eachPhotoPieceIsGivenOnlyOnce() {
        House house = houseWithAllDoorsOpen(true);
        house.search("Pink curtains");
        house.search("Pink curtains");
        assertEquals(1, house.getPhotoPieceCount());
        assertEquals("Complete the picture 1/4", house.findObjective(5).getText());
    }

    // Finds all 4 photo pieces, ending in Room 4.
    private House houseWithAllPhotoPieces() {
        House house = houseWithAllDoorsOpen(true);
        house.search("Pink curtains");
        house.moveTo(2);
        house.moveTo(3);
        house.search("Sink");
        house.search("Cabinet");
        house.moveTo(4);
        house.search("Dollhouse");
        return house;
    }

    @Test
    void fourthPieceAddsOnlyADarkShapeToRoomFive() {
        House house = houseWithAllPhotoPieces();
        assertEquals(4, house.getPhotoPieceCount());
        assertTrue(house.findObjective(5).isDone());
        assertNotNull(house.getRoom(5).findObject("???"));
        assertNull(house.getRoom(5).findObject("Family painting"));
        assertNull(house.getRoom(5).findItem("Heart Key"));
    }

    @Test
    void flippingLightAfterPhotoRevealsPaintingButNotKey() {
        House house = houseWithAllDoorsOpen(true);
        house.moveTo(2);
        house.moveTo(3);
        house.moveTo(4);
        house.moveTo(5);
        house.flipLightSwitch();                       // before 4/4: nothing changes
        assertNull(house.getRoom(5).findItem("Heart Key"));

        house = houseWithAllPhotoPieces();
        house.moveTo(5);
        house.flipLightSwitch();
        assertNull(house.getRoom(5).findObject("???"));
        assertNotNull(house.getRoom(5).findObject("Family painting"));
        assertNull(house.getRoom(5).findItem("Heart Key"));      // not until you look at the painting
        assertEquals("Completed", house.flipLightSwitch());
    }

    @Test
    void inspectingFamilyPaintingRevealsKeyAndDateOnce() {
        House house = houseWithAllPhotoPieces();
        house.moveTo(5);
        house.flipLightSwitch();
        int cluesBefore = house.getFoundClues().size();

        house.inspect("Family painting");
        house.inspect("Family painting");
        assertNotNull(house.getRoom(5).findItem("Heart Key"));
        assertEquals(1, house.getRoom(5).getItems().size());    // only one Heart Key
        assertEquals(cluesBefore + 1, house.getFoundClues().size());
        assertTrue(house.getFoundClues().contains("May 10th, 1989"));
    }
}
