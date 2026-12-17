// The strip above the Navigation map: the difficulty and play time on the left, then the Hint button
// and the Music / Sound switches. GameWindow updates the clock every second.
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class GameBar extends JPanel {
    private GameWindow window;
    private JLabel statusLabel;
    private JButton hintButton;
    private JButton musicButton;
    private JButton soundButton;

    public GameBar(GameWindow window) {
        this.window = window;
        setLayout(new BorderLayout(8, 0));
        setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        statusLabel = new JLabel();
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        statusLabel.setForeground(Theme.ROSE_DEEP);
        add(statusLabel, BorderLayout.CENTER);

        hintButton = new JButton("Hint");
        hintButton.setBackground(Theme.GOLD);
        hintButton.addActionListener(e -> window.showResult(window.getHouse().getHint()));
        musicButton = new JButton();
        musicButton.addActionListener(e -> window.toggleMusic());
        soundButton = new JButton();
        soundButton.addActionListener(e -> window.toggleSound());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttons.add(hintButton);
        buttons.add(musicButton);
        buttons.add(soundButton);
        add(buttons, BorderLayout.EAST);
    }

    // e.g. "Normal · 04:12", and greys out Hint on Hard (no hints there).
    public void refresh(House house, boolean musicOn, boolean soundOn) {
        statusLabel.setText(house.getDifficulty() + "  ·  " + House.formatTime(house.getSecondsPlayed()));
        hintButton.setEnabled(house.getHintLimit() > 0);
        musicButton.setText(onOff("♪ Music", musicOn));
        soundButton.setText(onOff("Sound", soundOn));
        musicButton.setForeground(colorFor(musicOn));
        soundButton.setForeground(colorFor(soundOn));
    }

    private String onOff(String name, boolean on) {
        if (on) {
            return name + ": On";
        }
        return name + ": Off";
    }

    private Color colorFor(boolean on) {
        if (on) {
            return Theme.COCOA;
        }
        return Theme.MUTED;
    }
}
