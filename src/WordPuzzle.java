// The room 1 six-letter word puzzle (the answer is REVEAL). It checks guesses, colors letters
// green/yellow/gray, and blocks gray letters. Its only saved state is the list of guesses (D13, D23).
import java.util.ArrayList;

public class WordPuzzle {
    public static final String ANSWER = "reveal";
    public static final int LENGTH = 6;
    public static final char GREEN = 'G';
    public static final char YELLOW = 'Y';
    public static final char GRAY = 'X';

    private static final String WORD_LIST = "absent accept access across action active actors admire advice afford afraid "
            + "agency agenda almost always amount anchor animal answer anyone appeal appear arctic around arrive "
            + "artist asleep attach attack attend autumn avenue badger banana bandit banner barely barrel basket battle "
            + "beauty become before behave behind belong better beyond bishop bistro bitter blazer blonde bloody "
            + "border borrow bother bottle bottom bounce branch breath breeze bridge bright broken bronze bubble "
            + "bucket budget bundle burden butter button cabins camera candle canvas carpet carrot castle casual "
            + "cattle center chance change charge cheese cherry choice choose church circle client closed closet "
            + "coffee collar colony colors column combat comedy commit common cookie copper corner costly cotton "
            + "county couple course cousin cradle create credit crisis cruise custom damage dancer danger daring "
            + "dealer debate decade decide defeat defend degree demand denial depend desert design desire detail "
            + "device devote dinner direct divide doctor dollar donkey double dragon drawer dreamy driven driver "
            + "during easily eating editor effect effort eighth either eleven elbows emerge empire employ enable "
            + "ending energy engage engine enjoys entire escape estate evolve exceed except excite excuse expand "
            + "expect expert export extend fabric facing factor fairly fallen family famous farmer faster father "
            + "fellow female figure finger finish flight flower flying follow forest forget formal fossil frozen "
            + "fruity future galaxy garage garden gentle giggle ginger glossy golden gospel gotten govern grassy "
            + "ground growth guilty guitar hammer handle happen harbor hardly health heaven height helmet hidden "
            + "highly hockey holder hollow honest hoping horror humble hunger hunter hungry ignore impact import "
            + "income indeed indoor infant inform injury insect inside invite island itself jacket jersey jigsaw "
            + "jockey joyful jumble jungle junior kettle kidney kindly kitten ladder lately latter laughs launch "
            + "lawyer leader league leaver legacy legend lemons lesson letter lights likely linear liquid listen "
            + "little lively living locked lonely lovely lovers locket luxury magnet maiden manner marble margin "
            + "marine market master matter meadow medium melody member memory mental mentor merely middle mighty "
            + "minute mirror mobile modern modest moment monkey mostly mother motion museum muffin myself narrow "
            + "nation nature nearby nearly needle nephew nickel nobody normal notice number object obtain office "
            + "online option orange orchid origin outfit oxygen palace parade parcel parent parrot pastel peanut "
            + "pebble pencil people pepper period permit person petals pickle picnic pillow planet player please "
            + "pledge plenty pocket poetry poison police polish poster potato powder praise prayer pretty prince "
            + "prison profit prompt proper public puddle punish puppet purple puzzle rabbit racket random rarely "
            + "rather reader really reason recall recent recipe record reduce reform refuse regard region relate "
            + "relief remain remedy remind remote remove render rental repair repeal repeat replay report rescue "
            + "resort result retail retire return reveal review reward rhythm ribbon riddle rocket rubber ruined "
            + "sacred saddle safety salmon sample saving scarce scared school scream screen script search season "
            + "second secret sector secure seldom select seller senior sensor serene series settle shadow shield "
            + "should shower shrimp signal silent silver simple singer single sister sketch slight smooth snakes "
            + "soccer social socket sodium soften solely sorrow source speech sphere spider spirit spoken spring "
            + "square stable statue steady stolen strain stream street strict stripe strong studio submit sudden "
            + "suffer summer summit sunset supply surely survey sweets switch symbol system tablet talent target "
            + "teapot temple tender tennis thanks theory thirty thread thrill throat ticket timber tissue toggle "
            + "tomato tongue toward travel treaty tricky trophy trusty tunnel turtle twelve twenty unfold unique "
            + "unless unlock update upward useful valley values velvet vendor verify versus victim violet virtue "
            + "vision visual volume voyage waffle wallet walnut wander warmth wealth weapon weekly weight wicked "
            + "window winter wisdom within wizard wonder wooden worker worthy writer yellow yogurt zipper";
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

    private boolean isRealWord(String guess) {
        for (String word : WORDS) {
            if (word.equals(guess)) {
                return true;
            }
        }
        return false;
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
