// The safe's keypad: a little pop-up with a six-digit screen and buttons 0 to 9, Clear and Enter.
// Typing on the keyboard works too. It only collects the code: House.enterSafeCode decides if it's right.
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

public class SafeKeypadDialog extends JDialog {
    private static final int CODE_LENGTH = 6;
    private static final Color SCREEN = new Color(46, 58, 52);
    private static final Color SCREEN_TEXT = new Color(150, 240, 180);

    private GameWindow window;
    private String typed;
    private String code;
    private JLabel screen;

    public SafeKeypadDialog(GameWindow owner) {
        super(owner, "The safe's keypad", true);
        window = owner;
        typed = "";
        code = "";
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(Theme.PAPER);
        content.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.ROSE, 3),
                BorderFactory.createEmptyBorder(16, 20, 16, 20)));
        content.add(buildScreen(), BorderLayout.NORTH);
        content.add(buildButtons(), BorderLayout.CENTER);
        add(content);
        bindKeyboard();
        showTyped();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    // The code typed in, or "" if the player closed the keypad without pressing Enter.
    public String getCode() {
        return code;
    }

    private JLabel buildScreen() {
        screen = new JLabel("", JLabel.CENTER);
        screen.setOpaque(true);
        screen.setBackground(SCREEN);
        screen.setForeground(SCREEN_TEXT);
        screen.setFont(new Font("Monospaced", Font.BOLD, 30));
        screen.setPreferredSize(new Dimension(240, 56));
        screen.setBorder(BorderFactory.createLineBorder(new Color(30, 36, 32), 3));
        return screen;
    }

    // 1 to 9, then Clear, 0, Enter along the bottom row.
    private JPanel buildButtons() {
        JPanel grid = new JPanel(new GridLayout(4, 3, 8, 8));
        grid.setBackground(Theme.PAPER);
        for (int digit = 1; digit <= 9; digit++) {
            grid.add(digitButton("" + digit));
        }
        JButton clear = keyButton("Clear", Theme.PINK_BUBBLE, Theme.COCOA);
        clear.addActionListener(e -> clear());
        grid.add(clear);
        grid.add(digitButton("0"));
        JButton enter = keyButton("Enter", Theme.TEAL_BUBBLE, Color.WHITE);
        enter.addActionListener(e -> enter());
        grid.add(enter);
        return grid;
    }

    private JButton digitButton(String digit) {
        JButton button = keyButton(digit, Theme.SAND, Theme.COCOA);
        button.setFont(new Font("SansSerif", Font.BOLD, 20));
        button.addActionListener(e -> press(digit));
        return button;
    }

    private JButton keyButton(String label, Color background, Color text) {
        JButton button = new JButton(label);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setBackground(background);
        button.setForeground(text);
        button.setFocusable(false);
        button.setPreferredSize(new Dimension(72, 46));
        return button;
    }

    // Number keys type digits, Backspace clears, Enter tries the code, Escape closes.
    private void bindKeyboard() {
        for (int digit = 0; digit <= 9; digit++) {
            String text = "" + digit;
            bindKey(KeyStroke.getKeyStroke(KeyEvent.VK_0 + digit, 0), "digit" + text, () -> press(text));
            bindKey(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD0 + digit, 0), "pad" + text, () -> press(text));
        }
        bindKey(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), "clear", () -> clear());
        bindKey(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "enter", () -> enter());
        bindKey(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "close", () -> dispose());
    }

    private void bindKey(KeyStroke key, String name, Runnable action) {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(key, name);
        getRootPane().getActionMap().put(name, new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    private void press(String digit) {
        if (typed.length() < CODE_LENGTH) {
            typed = typed + digit;
            window.playSound(House.SOUND_TICK);
            showTyped();
        }
    }

    private void clear() {
        typed = "";
        window.playSound(House.SOUND_TICK);
        showTyped();
    }

    // Enter only works once all six digits are in.
    private void enter() {
        if (typed.length() == CODE_LENGTH) {
            code = typed;
            dispose();
        }
    }

    // The digits typed so far, then a dash for each one still to type, e.g. "0 5 0 _ _ _".
    private void showTyped() {
        String text = "";
        for (int i = 0; i < CODE_LENGTH; i++) {
            if (i < typed.length()) {
                text = text + typed.charAt(i);
            } else {
                text = text + "_";
            }
            if (i < CODE_LENGTH - 1) {
                text = text + " ";
            }
        }
        screen.setText(text);
    }
}
