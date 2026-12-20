// The room 1 word puzzle screen, drawn as if you're standing at the Library's letter board: striped
// wallpaper behind a wood-framed board of past guesses (colored tiles), the row being typed, and an
// on-screen keyboard on a little wooden desk. The typed letters live only here (D20).
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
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

public class WordPuzzlePanel extends JPanel {
    private static final String[] KEY_ROWS = {"qwertyuiop", "asdfghjkl", "zxcvbnm"};
    private static final Color GREEN = new Color(106, 170, 100);
    private static final Color YELLOW = new Color(201, 180, 88);
    private static final Color GRAY = new Color(120, 124, 126);
    private static final Color BLANK = new Color(245, 238, 228);
    private static final Color WALL_LIGHT = new Color(122, 78, 88);
    private static final Color WALL_DARK = new Color(104, 64, 74);
    private static final Color WOOD = new Color(128, 86, 56);
    private static final Color WOOD_DARK = new Color(84, 54, 36);
    private static final Color BOARD = new Color(44, 38, 36);
    private static final int TILE = 54;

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
        setBorder(BorderFactory.createEmptyBorder(14, 10, 10, 10));

        title = new JLabel("", JLabel.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 18));
        title.setForeground(Theme.PAPER);
        board = new JPanel(new GridLayout(0, 1, 0, 5));
        board.setOpaque(false);
        JPanel boardHolder = new JPanel(new FlowLayout());
        boardHolder.setOpaque(false);
        boardHolder.add(new FramedBoard(board));
        keyboard = buildKeyboard();

        // Title, board and keyboard are stacked together and pinned to the top,
        // so the keyboard sits right under the tiles instead of at the bottom of the tab.
        JPanel stack = new JPanel(new BorderLayout(0, 8));
        stack.setOpaque(false);
        stack.add(title, BorderLayout.NORTH);
        stack.add(boardHolder, BorderLayout.CENTER);
        stack.add(keyboard, BorderLayout.SOUTH);
        add(stack, BorderLayout.NORTH);

        addLaptopKeys();
    }

    // The room behind the board: striped wallpaper, a wood rail, and a wood floor at the bottom.
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        int width = getWidth();
        int height = getHeight();
        for (int x = 0; x < width; x += 36) {
            g2.setColor(WALL_LIGHT);
            g2.fillRect(x, 0, 18, height);
            g2.setColor(WALL_DARK);
            g2.fillRect(x + 18, 0, 18, height);
        }
        int floorTop = height - 40;
        g2.setColor(WOOD_DARK);
        g2.fillRect(0, floorTop - 12, width, 12);
        g2.setPaint(new GradientPaint(0, floorTop, WOOD, 0, height, WOOD_DARK));
        g2.fillRect(0, floorTop, width, 40);
    }

    // Holds the tiles and draws a chunky wooden frame with a dark board inside it.
    private class FramedBoard extends JPanel {
        public FramedBoard(JPanel tiles) {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
            add(tiles, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0, 0, 0, 70));
            g2.fillRoundRect(6, 8, getWidth() - 6, getHeight() - 8, 16, 16);
            g2.setColor(WOOD);
            g2.fillRoundRect(0, 0, getWidth() - 6, getHeight() - 8, 16, 16);
            g2.setColor(WOOD_DARK);
            g2.setStroke(new BasicStroke(3));
            g2.drawRoundRect(1, 1, getWidth() - 8, getHeight() - 10, 16, 16);
            g2.setColor(BOARD);
            g2.fillRoundRect(12, 12, getWidth() - 30, getHeight() - 32, 8, 8);
        }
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

    // A small class inside this class. When its key is pressed, it does the same as clicking that key.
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
        keys.setOpaque(false);
        for (int row = 0; row < KEY_ROWS.length; row++) {
            JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 3, 0));
            rowPanel.setOpaque(false);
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
        key.setMargin(new Insets(5, 8, 5, 8));
        key.setFont(new Font("SansSerif", Font.BOLD, 13));
        key.setBackground(BLANK);
        // Keys never take the keyboard focus, so pressing Space can't "re-click" the last key.
        key.setFocusable(false);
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
        } else if (typed.length() < WordPuzzle.LENGTH) {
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
            // A Swing Timer waits 1500 milliseconds (1.5 s), then runs the lambda once.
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
        String heading = "Word puzzle: guess the " + WordPuzzle.LENGTH + "-letter word";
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
            solved.setFont(new Font("Serif", Font.BOLD, 20));
            solved.setForeground(Theme.PAPER);
            board.add(solved);
        } else {
            board.add(makeRow(typed, "      "));
        }
        keyboard.setVisible(!puzzle.isSolved());
        for (JButton key : letterKeys) {
            char letter = key.getText().toLowerCase().charAt(0);
            key.setBackground(colorFor(puzzle.getLetterColor(letter)));
        }
        // After adding/removing parts, Swing must re-lay out and redraw the panel.
        revalidate();
        repaint();
    }

    // One row of tiles. colors holds one letter per tile: G, Y, X, or a space for "not guessed yet".
    private JPanel makeRow(String letters, String colors) {
        JPanel row = new JPanel(new GridLayout(1, WordPuzzle.LENGTH, 5, 0));
        row.setOpaque(false);
        for (int i = 0; i < WordPuzzle.LENGTH; i++) {
            String letter = "";
            if (i < letters.length()) {
                letter = ("" + letters.charAt(i)).toUpperCase();
            }
            JLabel tile = new JLabel(letter, JLabel.CENTER);
            tile.setPreferredSize(new Dimension(TILE, TILE));
            tile.setFont(new Font("SansSerif", Font.BOLD, 26));
            tile.setOpaque(true);
            tile.setBackground(colorFor(colors.charAt(i)));
            if (colors.charAt(i) == ' ') {
                tile.setForeground(Theme.COCOA);
            } else {
                tile.setForeground(Color.WHITE);
            }
            tile.setBorder(BorderFactory.createLineBorder(WOOD_DARK, 2));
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
