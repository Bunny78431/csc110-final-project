// Tests the after-class rules: the easter egg and safe, hints by difficulty, Hard mode's Wordle,
// mistake counting and sounds, and that all of it survives a save and load.
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class ExtrasTest {

    // The sample save (Room 5, every puzzle done), with the light on and the painting looked at.
    private House houseWithFamilyPainting() {
        House house = SaveFile.load(SaveFile.SAMPLE_PATH);
        house.flipLightSwitch();
        house.inspect("Family painting");
        return house;
    }

    @Test
    void neonInkOnFamilyPaintingShowsTheCodeAndRevealsSecretObjective() {
        House house = houseWithFamilyPainting();
        assertFalse(house.findObjective(7).isRevealed());
        String reply = house.useItemOn("Neon Ink and Brush", "Family painting");
        assertTrue(reply.contains("05 08 89"));
        assertTrue(house.findObjective(7).isRevealed());
        assertEquals("Completed", house.useItemOn("Neon Ink and Brush", "Family painting"));
    }

    @Test
    void onlyTheRightCodeOpensTheSafeOnceAndPutsKeepsakesInRoomOne() {
        House house = houseWithFamilyPainting();
        assertEquals("The safe is in the Library.", house.enterSafeCode(House.SAFE_CODE));
        house.moveTo(1);
        assertEquals(House.WRONG_CODE, house.enterSafeCode("051089"));
        assertFalse(house.isSafeOpen());
        house.enterSafeCode("050889");
        assertTrue(house.isSafeOpen());
        assertNotNull(house.getRoom(1).findItem("Cassette tape"));
        assertTrue(house.findObjective(7).isDone());
        assertEquals("Completed", house.enterSafeCode("050889"));
    }

    @Test
    void cassettePlaysOnlyInTheTvTogglesAndIsSaved() {
        House house = houseWithFamilyPainting();
        house.moveTo(1);
        house.enterSafeCode(House.SAFE_CODE);
        house.pickUp("Cassette tape");
        house.moveTo(5);
        assertEquals("No result", house.useItemOn("Cassette tape", "Lamp"));
        house.useItemOn("Cassette tape", "TV");
        assertTrue(house.isTapePlaying());
        assertTrue(house.hasItem("Cassette tape"));
        House copy = new House();
        copy.applySaveLines(house.toSaveLines());
        assertTrue(copy.isTapePlaying());
        house.useItemOn("Cassette tape", "TV");
        assertFalse(house.isTapePlaying());
    }

    @Test
    void eatingPaintSavesTheDeathSoundForTheYouDiedPage() {
        String reply = House.YUMMY + House.NEXT_PAGE + House.YOU_DIED;
        assertEquals(House.SOUND_TICK, House.soundFor(reply));
        assertEquals(House.SOUND_DEATH, House.soundForPage(reply, House.YOU_DIED));
        String shot = "You have been shot on sight." + House.NEXT_PAGE + House.YOU_DIED;
        assertEquals(House.SOUND_SHOT, House.soundFor(shot));
        assertEquals("", House.soundForPage(shot, House.YOU_DIED));
    }

    @Test
    void hintsGetClearerButNormalNeverGivesTheAnswer() {
        House house = new House(House.NORMAL);
        String first = house.getHint();
        String second = house.getHint();
        String third = house.getHint();
        assertNotEquals(first, second);
        assertEquals(second, third);            // stuck at Normal's limit of 2
        assertEquals(2, house.getHintsUsed());
        assertFalse(third.contains("REVEAL"));
    }

    @Test
    void easyGivesTheAnswerAndHardGivesNoHints() {
        House easy = new House(House.EASY);
        easy.getHint();
        easy.getHint();
        assertTrue(easy.getHint().contains("REVEAL"));

        House hard = new House(House.HARD);
        hard.getHint();
        assertEquals(0, hard.getHintsUsed());
    }

    @Test
    void hintsFollowTheGameNotTheObjectives() {
        House house = new House();
        house.guessWord("reveal");                 // solved, but the Master Key is still on the wall
        assertEquals(HintBook.MASTER_KEY, house.getHintStep());
        house.pickUp("Master Key");
        assertEquals(HintBook.DOOR, house.getHintStep());
    }

    @Test
    void afterDoorThreeOpensTheHintSaysGoToTheKitchenFirst() {
        House house = new House();
        house.guessWord("reveal");
        house.pickUp("Master Key");
        house.unlockDoor(2);
        house.moveTo(2);
        house.pickUp("Neon Ink and Brush");
        house.useItemOn("Neon Ink and Brush", "Woman's painting");
        house.unlockDoor(3);
        assertEquals(HintBook.KITCHEN, house.getHintStep());
        house.moveTo(3);
        assertEquals(HintBook.MIX, house.getHintStep());
    }

    @Test
    void hardModeClearsTheWordleAfterSixWrongGuesses() {
        House house = new House(House.HARD);
        // "leaver" uses only letters that are in REVEAL, so it never gets blocked by an earlier gray.
        String[] wrong = {"leaver", "leaver", "leaver", "leaver", "leaver", "leaver"};
        String last = "";
        for (String guess : wrong) {
            last = house.guessWord(guess);
        }
        assertEquals(House.OUT_OF_GUESSES, last);
        assertEquals(0, house.getWordPuzzle().getGuesses().size());
        assertEquals(-1, new House(House.NORMAL).getGuessesLeft());
    }

    @Test
    void mistakesAreCountedAndGetTheMistakeSound() {
        House house = new House();
        house.recordResult(":( Wrong Shape. Try Again.");
        house.recordResult("You picked up the Master Key.");
        assertEquals(2, house.getMoves());
        assertEquals(1, house.getMistakes());
        assertEquals(House.SOUND_MISTAKE, House.soundFor("No result"));
    }

    @Test
    void doorTwoTicksThenItsLockedPagePlaysTheDeadbolt() {
        House house = new House();
        house.guessWord("reveal");
        house.pickUp("Master Key");
        String message = house.unlockDoor(2);
        assertEquals(House.SOUND_TICK, House.soundFor(message));
        String[] pages = message.split(House.NEXT_PAGE);
        assertEquals(House.SOUND_DOOR_LOCK, House.soundForPage(message, pages[1]));
        assertEquals("", House.soundForPage(message, pages[2]));
    }

    @Test
    void roomItemsListsEverythingInTheRoomIncludingNewItems() {
        House house = new House();
        assertEquals(6, house.getRoomThingNames().size());   // 5 objects plus the Word puzzle
        assertTrue(house.getRoomThingNames().contains(House.WORD_PUZZLE));
        house.guessWord("reveal");                 // the Master Key appears in the Library
        assertTrue(house.getRoomThingNames().contains("Master Key"));
    }

    @Test
    void hintsTabShowsHintsSoFarAndClearsOnTheNextStep() {
        House house = new House(House.EASY);
        assertEquals(0, house.getHintsSoFar().size());
        house.getHint();
        house.getHint();
        assertEquals(2, house.getHintsSoFar().size());
        assertTrue(house.getHintsSoFar().get(1).contains("R and V"));
        house.guessWord("reveal");                 // on to the next step: picking up the Master Key
        assertEquals(0, house.getHintsSoFar().size());
    }

    @Test
    void difficultyStatsAndSecretSurviveSaveAndLoad() {
        House house = houseWithFamilyPainting();
        house.useItemOn("Neon Ink and Brush", "Family painting");
        house.recordResult("No result");
        house.tickSecond();
        House copy = new House();
        copy.applySaveLines(house.toSaveLines());
        assertTrue(copy.isFamilyInked());
        assertTrue(copy.findObjective(7).isRevealed());
        assertEquals(1, copy.getMistakes());
        assertEquals(1, copy.getSecondsPlayed());

        House hard = new House(House.HARD);
        House hardCopy = new House();
        hardCopy.applySaveLines(hard.toSaveLines());
        assertEquals(House.HARD, hardCopy.getDifficulty());
    }
}
