// The room 1 six-letter word puzzle (the answer is REVEAL). It checks guesses, colors letters
// green/yellow/gray, and blocks gray letters. Real words come from data/words.txt.
// Its only saved state is the list of guesses (D13, D23).
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Scanner;

public class WordPuzzle {
    public static final String ANSWER = "reveal";
    public static final int LENGTH = 6;
    public static final char GREEN = 'G';
    public static final char YELLOW = 'Y';
    public static final char GRAY = 'X';
    // Accepted guesses, one word per line: the six-letter words of the public-domain ENABLE word list.
    public static final String WORDS_PATH = "data/words.txt";
    // Read once, the first time the WordPuzzle class is used. A HashSet finds a word instantly.
    private static final HashSet<String> WORDS = loadWords();

    private ArrayList<String> guesses;

    public WordPuzzle() {
        guesses = new ArrayList<String>();
    }

    public ArrayList<String> getGuesses() {
        return guesses;
    }

    // Used only when loading a save file: puts back a guess that was already accepted.
    // Guesses from the old 3-letter puzzle are skipped, so old saves still load.
    public void addSavedGuess(String guess) {
        if (guess.length() == LENGTH) {
            guesses.add(guess);
        }
    }

    // Hard mode: after too many guesses the board is wiped and you start over.
    public void clearGuesses() {
        guesses.clear();
    }

    public boolean isSolved() {
        return guesses.size() > 0 && guesses.get(guesses.size() - 1).equals(ANSWER);
    }

    // Returns an error message for the player, or "" if the guess is allowed.
    public String checkGuess(String guess) {
        if (guess.length() != LENGTH) {
            return "Your guess must be exactly " + LENGTH + " letters.";
        }
        if (!isRealWord(guess)) {
            return "\"" + guess.toUpperCase() + "\" isn't in my word list. Try another " + LENGTH + "-letter word.";
        }
        for (int i = 0; i < guess.length(); i++) {
            char letter = guess.charAt(i);
            if (isLetterBlocked(letter)) {
                return "You already know \"" + letter + "\" isn't in the word.";
            }
        }
        return "";
    }

    // Checks the guess; if it's allowed, remembers it. Returns the error or "".
    public String submitGuess(String guess) {
        String error = checkGuess(guess);
        if (error.equals("")) {
            guesses.add(guess);
        }
        return error;
    }

    // If the word file is missing, every 6-letter guess counts as a word, so the puzzle still works.
    private boolean isRealWord(String guess) {
        return WORDS.isEmpty() || WORDS.contains(guess);
    }

    private static HashSet<String> loadWords() {
        HashSet<String> words = new HashSet<String>();
        try (Scanner file = new Scanner(new File(WORDS_PATH))) {
            while (file.hasNextLine()) {
                words.add(file.nextLine().trim());
            }
        } catch (FileNotFoundException e) {
            System.out.println("No " + WORDS_PATH + ", so any 6 letters count as a word.");
        }
        return words;
    }

    // Returns one color letter per tile, e.g. "eeeeee" -> "XGXGXX". Greens are found first, then yellows,
    // and each answer letter can only be "used" once, so a repeated letter isn't colored too many times.
    public String colorLetters(String guess) {
        char[] colors = new char[LENGTH];
        char[] answerLeft = ANSWER.toCharArray();
        for (int i = 0; i < LENGTH; i++) {
            colors[i] = GRAY;
            if (guess.charAt(i) == answerLeft[i]) {
                colors[i] = GREEN;
                answerLeft[i] = '-';
            }
        }
        for (int i = 0; i < LENGTH; i++) {
            if (colors[i] != GREEN) {
                int spot = findLetter(answerLeft, guess.charAt(i));
                if (spot != -1) {
                    colors[i] = YELLOW;
                    answerLeft[spot] = '-';
                }
            }
        }
        return new String(colors);
    }

    // Position of the letter in the array, or -1 if it isn't there.
    private int findLetter(char[] letters, char letter) {
        for (int i = 0; i < letters.length; i++) {
            if (letters[i] == letter) {
                return i;
            }
        }
        return -1;
    }

    // Best color this letter has had in any guess: green beats yellow beats gray.
    // Returns ' ' (a space) if the letter hasn't been guessed. The keyboard uses this.
    public char getLetterColor(char letter) {
        char best = ' ';
        for (String guess : guesses) {
            String colors = colorLetters(guess);
            for (int i = 0; i < LENGTH; i++) {
                if (guess.charAt(i) == letter) {
                    char color = colors.charAt(i);
                    if (color == GREEN || (color == YELLOW && best != GREEN) || best == ' ') {
                        best = color;
                    }
                }
            }
        }
        return best;
    }

    // Blocked = gray in some guess and never green or yellow in any guess.
    public boolean isLetterBlocked(char letter) {
        return getLetterColor(letter) == GRAY;
    }
}
