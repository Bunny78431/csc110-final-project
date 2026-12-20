// The strip above the Navigation map: the difficulty ("Easy") on the left, then How to play
// and the Music / Sound switches. Play time is still counted for the stats screen, just not shown here.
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

        JButton howToPlayButton = new JButton("How to play");
        howToPlayButton.setBackground(Theme.GOLD);
        howToPlayButton.addActionListener(e -> window.showHowToPlay());
        musicButton = new JButton();
        musicButton.addActionListener(e -> window.toggleMusic());
        soundButton = new JButton();
        soundButton.addActionListener(e -> window.toggleSound());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttons.add(howToPlayButton);
        buttons.add(musicButton);
        buttons.add(soundButton);
        add(buttons, BorderLayout.EAST);
    }

    // e.g. "Normal" (short, so it never hides behind the buttons), and the Music / Sound switches.
    public void refresh(House house, boolean musicOn, boolean soundOn) {
        statusLabel.setText(house.getDifficulty());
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
