// The first screen: the game title over slowly drifting paint drops, a difficulty picker,
// and the New Game / Continue / Load sample buttons. Continue is greyed out until there is a save.
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

// BEYOND CSC110: "extends JPanel" makes StartPanel a kind of panel (inheritance).
public class StartPanel extends JPanel {
    private static final String[] LEVELS = {House.EASY, House.NORMAL, House.HARD};
    // What each difficulty means, shown under the picker. (Draft text.)
    private static final String[] LEVEL_NOTES = {
        "Every clickable thing glows. Hints give the full answer.",
        "Things glow when you point at them. Hints nudge, but never give the answer.",
        "No glow, no hints, and the Wordle clears after 6 wrong guesses." };
    private static final Color[] DROP_COLORS = {new Color(232, 150, 176), new Color(120, 190, 200),
        new Color(250, 210, 110), new Color(150, 200, 140), new Color(190, 150, 220), new Color(240, 160, 120)};

    private JButton continueButton;
    private ArrayList<JButton> levelButtons;
    private JLabel levelNote;
    private String difficulty;
    private long startTime;

    public StartPanel(GameWindow window) {
        difficulty = House.NORMAL;
        levelButtons = new ArrayList<JButton>();
        startTime = System.currentTimeMillis();
        // BEYOND CSC110: GridBagLayout with one child puts that child in the middle of the screen.
        setLayout(new GridBagLayout());
        JPanel column = new JPanel(new GridLayout(0, 1, 0, 12));
        column.setOpaque(false);

        JLabel title = new JLabel("Hidden in the Colors", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 46));
        title.setForeground(Theme.ROSE_DEEP);
        column.add(title);
        JLabel tagline = new JLabel("Every room holds a memory.", SwingConstants.CENTER);
        tagline.setFont(new Font("Serif", Font.ITALIC, 18));
        column.add(tagline);
        column.add(buildLevelPicker());
        levelNote = new JLabel("", SwingConstants.CENTER);
        levelNote.setFont(new Font("SansSerif", Font.PLAIN, 14));
        column.add(levelNote);

        JButton newGameButton = new JButton("New Game");
        newGameButton.setBackground(Theme.TEAL);
        newGameButton.setForeground(Color.WHITE);
        newGameButton.addActionListener(e -> window.startNewGame(difficulty));
        column.add(newGameButton);

        continueButton = new JButton("Continue");
        continueButton.setEnabled(false);
        continueButton.addActionListener(e -> window.continueGame());
        column.add(continueButton);

        JButton sampleButton = new JButton("Load sample (Room 5)");
        sampleButton.addActionListener(e -> window.loadSample());
        column.add(sampleButton);

        // A see-through panel must paint its own background (and say it isn't opaque), or Swing leaves smears.
        JPanel card = new JPanel(new GridLayout(1, 1)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 251, 246, 228));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 28, 28);
                g2.setColor(Theme.ROSE);
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 28, 28);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));
        card.add(column);
        add(card);
        chooseLevel(House.NORMAL);

        Timer animation = new Timer(40, e -> {
            if (isShowing()) {
                repaint();
            }
        });
        animation.start();
    }

    // Three buttons side by side; the chosen one is teal.
    private JPanel buildLevelPicker() {
        JPanel row = new JPanel(new GridLayout(1, 3, 8, 0));
        row.setOpaque(false);
        for (String level : LEVELS) {
            JButton button = new JButton(level);
            button.addActionListener(e -> chooseLevel(level));
            levelButtons.add(button);
            row.add(button);
        }
        return row;
    }

    private void chooseLevel(String level) {
        difficulty = level;
        for (int i = 0; i < LEVELS.length; i++) {
            JButton button = levelButtons.get(i);
            if (LEVELS[i].equals(level)) {
                button.setBackground(Theme.TEAL);
                button.setForeground(Color.WHITE);
                levelNote.setText(LEVEL_NOTES[i]);
            } else {
                button.setBackground(Theme.SAND);
                button.setForeground(Theme.COCOA);
            }
        }
    }

    // Greys out Continue (false) or lets the player click it (true).
    public void setContinueEnabled(boolean enabled) {
        continueButton.setEnabled(enabled);
    }

    // The background: a warm gradient with soft paint drops slowly drifting upward and swaying.
    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g.setPaint(new GradientPaint(0, 0, Theme.CREAM, 0, h, new Color(240, 214, 206)));
        g.fillRect(0, 0, w, h);
        double time = (System.currentTimeMillis() - startTime) / 1000.0;
        for (int i = 0; i < 26; i++) {
            double speed = 12 + (i * 7) % 20;
            double size = 30 + (i * 37) % 90;
            double x = ((i * 173) % 1000) / 1000.0 * w + Math.sin(time * 0.4 + i) * 24;
            double y = h + size - ((time * speed + i * 97) % (h + size * 2));
            Color c = DROP_COLORS[i % DROP_COLORS.length];
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 70));
            g.fillOval((int) x, (int) y, (int) size, (int) size);
        }
        g.dispose();
    }
}
