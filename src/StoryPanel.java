// One "click to continue" text screen, used for the intro and the ending,
// each with its own hint line at the bottom. GameWindow decides what the click does.
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

// BEYOND CSC110: "extends JPanel" makes StoryPanel a kind of panel (inheritance).
public class StoryPanel extends JPanel {
    private JTextArea storyText;
    private JLabel hintLabel;

    public StoryPanel(GameWindow window) {
        setLayout(new BorderLayout());
        storyText = new JTextArea();
        storyText.setEditable(false);
        storyText.setLineWrap(true);
        storyText.setWrapStyleWord(true);
        storyText.setFont(new Font("Serif", Font.PLAIN, 21));
        storyText.setMargin(new Insets(40, 70, 40, 70));
        add(storyText, BorderLayout.CENTER);

        hintLabel = new JLabel("", SwingConstants.CENTER);
        hintLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        hintLabel.setForeground(Theme.TEAL);
        hintLabel.setBorder(BorderFactory.createEmptyBorder(16, 0, 24, 0));
        add(hintLabel, BorderLayout.SOUTH);

        // BEYOND CSC110: a MouseAdapter listens for mouse clicks; this one tells GameWindow to move on.
        MouseAdapter clickToContinue = new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                window.storyClicked();
            }
        };
        storyText.addMouseListener(clickToContinue);
        hintLabel.addMouseListener(clickToContinue);
    }

    // Shows a story and the hint telling the player what clicking will do.
    public void setStory(String story, String hint) {
        storyText.setText(story);
        hintLabel.setText(hint);
    }
}
