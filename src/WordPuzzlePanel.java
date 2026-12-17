// The room 1 word puzzle screen: a board of past guesses (colored tiles), the row being typed,
// and an on-screen keyboard whose keys turn green / yellow / gray. The typed letters live only here (D20).
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

// BEYOND CSC110: "extends JPanel" makes WordPuzzlePanel a kind of panel (inheritance).
public class WordPuzzlePanel extends JPanel {
    private static final String[] KEY_ROWS = {"qwertyuiop", "asdfghjkl", "zxcvbnm"};
    // BEYOND CSC110: Color(red, green, blue) makes a color from three numbers 0-255.
    private static final Color GREEN = new Color(106, 170, 100);
    private static final Color YELLOW = new Color(201, 180, 88);
    private static final Color GRAY = new Color(120, 124, 126);
    private static final Color BLANK = new Color(235, 235, 235);

    private GameWindow window;
    private String typed;
    private JPanel board;
    private JPanel keyboard;
    private ArrayList<JButton> letterKeys;
    private JLabel title;

    public WordPuzzlePanel(GameWindow window) {
        this.window = window;
        typed = "";
        letterKeys = new ArrayList<JButton>();
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        title = new JLabel("", JLabel.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        board = new JPanel(new GridLayout(0, 1, 0, 4));
        JPanel boardHolder = new JPanel(new FlowLayout());
        boardHolder.add(board);
        keyboard = buildKeyboard();

        // Title, board and keyboard are stacked together and pinned to the top,
        // so the keyboard sits right under the tiles instead of at the bottom of the tab.
        JPanel stack = new JPanel(new BorderLayout(0, 6));
        stack.add(title, BorderLayout.NORTH);
        stack.add(boardHolder, BorderLayout.CENTER);
        stack.add(keyboard, BorderLayout.SOUTH);
        add(stack, BorderLayout.NORTH);

        addLaptopKeys();
    }

    // BEYOND CSC110: key bindings connect laptop keys to actions. WHEN_IN_FOCUSED_WINDOW means they
    // work anywhere in the window, but only while this panel is actually on screen.
    private void addLaptopKeys() {
        InputMap keyNames = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap actions = getActionMap();
        for (char letter = 'a'; letter <= 'z'; letter++) {
            String label = "" + letter;
            keyNames.put(KeyStroke.getKeyStroke("pressed " + label.toUpperCase()), label);
            actions.put(label, new PressKeyAction(label));
        }
        keyNames.put(KeyStroke.getKeyStroke("pressed ENTER"), "ENTER");
        actions.put("ENTER", new PressKeyAction("ENTER"));
        // Backspace and Delete both erase the last letter.
        keyNames.put(KeyStroke.getKeyStroke("pressed BACK_SPACE"), "DEL");
        keyNames.put(KeyStroke.getKeyStroke("pressed DELETE"), "DEL");
        actions.put("DEL", new PressKeyAction("DEL"));
    }

    // BEYOND CSC110: a small class inside this class (an "inner class"). It extends AbstractAction,
    // which is what key bindings need. When its key is pressed, it does the same as clicking that key.
    private class PressKeyAction extends AbstractAction {
        private String label;

        public PressKeyAction(String label) {
            this.label = label;
        }

        public void actionPerformed(ActionEvent e) {
            pressKey(label);
        }
    }

    private JPanel buildKeyboard() {
        JPanel keys = new JPanel(new GridLayout(3, 1, 0, 4));
        for (int row = 0; row < KEY_ROWS.length; row++) {
            JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 3, 0));
            if (row == 2) {
                rowPanel.add(makeKey("ENTER"));
            }
            for (int i = 0; i < KEY_ROWS[row].length(); i++) {
                JButton key = makeKey("" + KEY_ROWS[row].charAt(i));
                letterKeys.add(key);
                rowPanel.add(key);
            }
            if (row == 2) {
                rowPanel.add(makeKey("DEL"));
            }
            keys.add(rowPanel);
        }
        return keys;
    }

    private JButton makeKey(String label) {
        JButton key = new JButton(label.toUpperCase());
        key.setMargin(new Insets(4, 6, 4, 6));
        // BEYOND CSC110: Windows-style buttons ignore colors unless we draw the background ourselves.
        key.setContentAreaFilled(false);
        key.setOpaque(true);
        key.setBackground(BLANK);
        // Keys never take the keyboard focus, so pressing Space can't "re-click" the last key.
        key.setFocusable(false);
        // BEYOND CSC110: "e -> ..." is a lambda, a tiny method that runs when the key is clicked.
        key.addActionListener(e -> pressKey(label));
        return key;
    }

    private void pressKey(String label) {
        if (window.getHouse().getWordPuzzle().isSolved()) {
            return;
        }
        if (label.equals("ENTER")) {
            submit();
        } else if (label.equals("DEL")) {
            if (typed.length() > 0) {
                typed = typed.substring(0, typed.length() - 1);
            }
            refresh(window.getHouse());
        } else if (typed.length() < 3) {
            typed = typed + label;
            refresh(window.getHouse());
        }
    }

    // Sends the typed word to House. If it was accepted (the guess list grew), the row is cleared.
    // A winning guess shows "Solved!" for a moment before the pop-up.
    private void submit() {
        House house = window.getHouse();
        WordPuzzle puzzle = house.getWordPuzzle();
        int guessesBefore = puzzle.getGuesses().size();
        String message = house.guessWord(typed);
        // Accepted (the list grew), or on Hard the board was just wiped: either way the typed row empties.
        if (puzzle.getGuesses().size() > guessesBefore || message.equals(House.OUT_OF_GUESSES)) {
            typed = "";
        }
        if (puzzle.isSolved()) {
            refresh(house);
            // BEYOND CSC110: a Swing Timer waits 1500 milliseconds (1.5 s), then runs the lambda once.
            Timer pause = new Timer(1500, e -> window.showResult(message));
            pause.setRepeats(false);
            pause.start();
        } else {
            window.showResult(message);
        }
    }

    // Redraws the board and recolors the keyboard from the House's WordPuzzle.
    public void refresh(House house) {
        WordPuzzle puzzle = house.getWordPuzzle();
        String heading = "Word puzzle: guess the 3-letter word";
        int left = house.getGuessesLeft();
        if (left >= 0 && !puzzle.isSolved()) {
            heading = heading + "  (" + left + " guesses left)";
        }
        title.setText(heading);
        board.removeAll();
        for (String guess : puzzle.getGuesses()) {
            board.add(makeRow(guess, puzzle.colorLetters(guess)));
        }
        if (puzzle.isSolved()) {
            JLabel solved = new JLabel("Solved!", JLabel.CENTER);
            solved.setFont(new Font("SansSerif", Font.BOLD, 16));
            board.add(solved);
        } else {
            board.add(makeRow(typed, "   "));
        }
        keyboard.setVisible(!puzzle.isSolved());
        for (JButton key : letterKeys) {
            char letter = key.getText().toLowerCase().charAt(0);
            key.setBackground(colorFor(puzzle.getLetterColor(letter)));
        }
        // BEYOND CSC110: after adding/removing parts, Swing must re-lay out and redraw the panel.
        revalidate();
        repaint();
    }

    // Three tiles. colors holds one letter per tile: G, Y, X, or a space for "not guessed yet".
    private JPanel makeRow(String letters, String colors) {
        JPanel row = new JPanel(new GridLayout(1, 3, 4, 0));
        for (int i = 0; i < 3; i++) {
            String letter = "";
            if (i < letters.length()) {
                letter = ("" + letters.charAt(i)).toUpperCase();
            }
            JLabel tile = new JLabel(letter, JLabel.CENTER);
            tile.setPreferredSize(new Dimension(48, 48));
            tile.setFont(new Font("SansSerif", Font.BOLD, 22));
            tile.setOpaque(true);
            tile.setBackground(colorFor(colors.charAt(i)));
            tile.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
            row.add(tile);
        }
        return row;
    }

    private Color colorFor(char code) {
        if (code == WordPuzzle.GREEN) {
            return GREEN;
        } else if (code == WordPuzzle.YELLOW) {
            return YELLOW;
        } else if (code == WordPuzzle.GRAY) {
            return GRAY;
        }
        return BLANK;
    }
}
