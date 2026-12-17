// The room 1 three-letter word puzzle. It checks guesses, colors letters green/yellow/gray,
// and blocks gray letters. Its only saved state is the list of guesses (D13, D23).
import java.util.ArrayList;

public class WordPuzzle {
    public static final String ANSWER = "key";
    public static final char GREEN = 'G';
    public static final char YELLOW = 'Y';
    public static final char GRAY = 'X';

    private static final String WORD_LIST = "ace act add age ago aid aim air all and ant any ape apt arc are ark arm art ash ask ate awe axe "
            + "bad bag ban bar bat bay bed bee beg bet bib bid big bin bit boa bob bog boo bow box boy bud bug bun bus but buy bye "
            + "cab can cap car cat cob cod cog cop cot cow coy cry cub cue cup cut dab dad dam day den dew did die dig dim din dip "
            + "doe dog don dot dry dub dud due dug dye ear eat ebb eel egg ego elf elk elm emu end era eve ewe eye fad fan far fat "
            + "fax fed fee few fig fin fir fit fix flu fly foe fog for fox fry fun fur gab gag gal gap gas gel gem get gig gin gnu "
            + "god got gum gun gut guy gym had ham has hat hay hem hen her hey hid him hip his hit hog hop hot how hub hue hug hum "
            + "hut ice icy ill imp ink inn ion ire irk its ivy jab jam jar jaw jay jet jig job jog jot joy jug keg ken key kid kin "
            + "kit lab lad lag lap law lay led leg let lid lie lip lit log lot low mad man map mat may men met mid mix mob mom mop "
            + "mow mud mug mum nab nag nap nay net new nil nip nod nor not now nun nut oak oar oat odd off oil old one opt orb ore "
            + "our out owe owl own pad pal pan par pat paw pay pea peg pen pep per pet pew pie pig pin pit ply pod pop pot pry pub "
            + "pug pun pup put rag ram ran rap rat raw ray red rib rid rig rim rip rob rod rot row rub rug run rut rye sad sag sap "
            + "sat saw say sea see set sew she shy sin sip sir sis sit six ski sky sly sob sod son sow soy spa spy sub sue sum sun "
            + "tab tag tan tap tar tax tea tee ten the tie tin tip toe ton too top tot tow toy try tub tug two urn use van vat vet "
            + "vow wag war was wax way web wed wee wet who why wig win wit woe wok won woo wow yak yam yap yay yes yet yew you zap "
            + "zip zoo";
    // split(" ") cuts the long String at every space and returns an array of the words.
    private static final String[] WORDS = WORD_LIST.split(" ");

    private ArrayList<String> guesses;

    public WordPuzzle() {
        guesses = new ArrayList<String>();
    }

    public ArrayList<String> getGuesses() {
        return guesses;
    }

    // Used only when loading a save file: puts back a guess that was already accepted.
    public void addSavedGuess(String guess) {
        guesses.add(guess);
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
        if (guess.length() != 3) {
            return "Your guess must be exactly 3 letters.";
        }
        if (!isRealWord(guess)) {
            return "\"" + guess.toUpperCase() + "\" isn't in my word list. Try another 3-letter word.";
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

    private boolean isRealWord(String guess) {
        for (String word : WORDS) {
            if (word.equals(guess)) {
                return true;
            }
        }
        return false;
    }

    // Returns 3 color letters, e.g. "kek" -> "GGX". Greens are found first, then yellows,
    // and each answer letter can only be "used" once, so a repeated letter isn't colored twice.
    public String colorLetters(String guess) {
        char[] colors = {GRAY, GRAY, GRAY};
        char[] answerLeft = ANSWER.toCharArray();
        for (int i = 0; i < 3; i++) {
            if (guess.charAt(i) == answerLeft[i]) {
                colors[i] = GREEN;
                answerLeft[i] = '-';
            }
        }
        for (int i = 0; i < 3; i++) {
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
            for (int i = 0; i < 3; i++) {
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
