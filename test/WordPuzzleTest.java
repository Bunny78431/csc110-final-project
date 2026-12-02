// Tests the room 1 word puzzle rules: letter colors, blocked gray letters, and the one-time reward.
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class WordPuzzleTest {

    @Test
    void colorsRepeatedLetterOnlyOnce() {
        WordPuzzle puzzle = new WordPuzzle();
        assertEquals("GGX", puzzle.colorLetters("kek"));   // the answer "key" has only one k
        assertEquals("YYX", puzzle.colorLetters("eke"));
    }

    @Test
    void rejectsShortWordsNonWordsAndBlockedLetters() {
        WordPuzzle puzzle = new WordPuzzle();
        assertNotEquals("", puzzle.submitGuess("ke"));     // not 3 letters
        assertNotEquals("", puzzle.submitGuess("zzq"));    // not a real word
        assertEquals("", puzzle.submitGuess("cab"));       // c, a, b are all gray now
        assertNotEquals("", puzzle.submitGuess("cat"));    // uses blocked letter c
        assertEquals(1, puzzle.getGuesses().size());       // only "cab" was kept
    }

    @Test
    void solvingRevealsDoorAndMasterKeyOnlyOnce() {
        House house = new House();
        house.guessWord("key");
        assertEquals(Room.LOCKED, house.getRoom(2).getDoorStatus());
        assertNotNull(house.getRoom(1).findItem("Master Key"));
        assertTrue(house.findObjective(1).isDone());

        assertEquals("Completed", house.guessWord("key"));   // no second key
        house.pickUp("Master Key");
        assertNull(house.getRoom(1).findItem("Master Key"));
    }
}
