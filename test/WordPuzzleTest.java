// Tests the room 1 word puzzle rules: letter colors, blocked gray letters, the one-time reward,
// and that saves from the old 3-letter puzzle still load.
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;

public class WordPuzzleTest {

    @Test
    void colorsRepeatedLettersOnlyAsOftenAsTheAnswerHasThem() {
        WordPuzzle puzzle = new WordPuzzle();
        assertEquals("XGXGXX", puzzle.colorLetters("eeeeee"));   // "reveal" has only two e's
        assertEquals("YGYYYY", puzzle.colorLetters("leaver"));
        assertEquals("GGGGGG", puzzle.colorLetters("reveal"));
    }

    @Test
    void rejectsShortWordsNonWordsAndBlockedLetters() {
        WordPuzzle puzzle = new WordPuzzle();
        assertNotEquals("", puzzle.submitGuess("rev"));       // not 6 letters
        assertNotEquals("", puzzle.submitGuess("zzzzzq"));    // not a real word
        assertEquals("", puzzle.submitGuess("bishop"));       // b, i, s, h, o, p are all gray now
        assertNotEquals("", puzzle.submitGuess("bistro"));    // uses blocked letter b
        assertEquals(1, puzzle.getGuesses().size());          // only "bishop" was kept
    }

    @Test
    void acceptsEverydayWordsFromTheWordFile() {
        WordPuzzle puzzle = new WordPuzzle();
        assertEquals("", puzzle.checkGuess("ration"));
        assertEquals("", puzzle.checkGuess("ravish"));
        assertEquals("", puzzle.checkGuess("planet"));
    }

    @Test
    void solvingRevealsDoorAndMasterKeyOnlyOnce() {
        House house = new House();
        house.guessWord("reveal");
        assertEquals(Room.LOCKED, house.getRoom(2).getDoorStatus());
        assertNotNull(house.getRoom(1).findItem("Master Key"));
        assertTrue(house.findObjective(1).isDone());

        assertEquals("Completed", house.guessWord("reveal"));   // no second key
        house.pickUp("Master Key");
        assertNull(house.getRoom(1).findItem("Master Key"));
    }

    @Test
    void oldSaveSolvedWithKeyStaysSolved() {
        House house = new House();
        house.guessWord("reveal");
        ArrayList<String> lines = new ArrayList<String>();
        for (String line : house.toSaveLines()) {
            lines.add(line.replace("GUESS|reveal", "GUESS|key"));
        }
        House old = new House();
        old.applySaveLines(lines);
        assertTrue(old.getWordPuzzle().isSolved());
        assertEquals("Completed", old.guessWord("reveal"));
    }
}
