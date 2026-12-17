// One "click to continue" text screen, used for the intro, the ending and the stats, each with its own
// hint line at the bottom. The text types itself out; a click finishes it, and the next click moves on.
// GameWindow decides what that click does.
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
import javax.swing.Timer;

// BEYOND CSC110: "extends JPanel" makes StoryPanel a kind of panel (inheritance).
public class StoryPanel extends JPanel {
    private static final int LETTERS_PER_TICK = 2;

    private JTextArea storyText;
    private JLabel hintLabel;
    private String story;
    private String hint;
    private int shown;
    private Timer typer;

    public StoryPanel(GameWindow window) {
        setLayout(new BorderLayout());
        story = "";
        hint = "";
        storyText = new JTextArea();
        storyText.setEditable(false);
        storyText.setLineWrap(true);
        storyText.setWrapStyleWord(true);
        storyText.setFocusable(false);
        storyText.setFont(new Font("Serif", Font.PLAIN, 21));
        storyText.setMargin(new Insets(40, 70, 40, 70));
        add(storyText, BorderLayout.CENTER);

        hintLabel = new JLabel("", SwingConstants.CENTER);
        hintLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        hintLabel.setForeground(Theme.TEAL);
        hintLabel.setBorder(BorderFactory.createEmptyBorder(16, 0, 24, 0));
        add(hintLabel, BorderLayout.SOUTH);

        typer = new Timer(22, e -> typeMore());

        // BEYOND CSC110: a MouseAdapter listens for mouse clicks. A click while typing shows all the text;
        // a click after that tells GameWindow to move on.
        MouseAdapter clickToContinue = new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                if (shown < story.length()) {
                    finishTyping();
                } else {
                    window.storyClicked();
                }
            }
        };
        storyText.addMouseListener(clickToContinue);
        hintLabel.addMouseListener(clickToContinue);
        addMouseListener(clickToContinue);
    }

    // Shows a story, typing it out, then the hint telling the player what clicking will do.
    public void setStory(String story, String hint) {
        this.story = story;
        this.hint = hint;
        shown = 0;
        storyText.setText("");
        hintLabel.setText("Click to skip");
        typer.restart();
    }

    private void typeMore() {
        shown = Math.min(story.length(), shown + LETTERS_PER_TICK);
        storyText.setText(story.substring(0, shown));
        if (shown == story.length()) {
            finishTyping();
        }
    }

    private void finishTyping() {
        typer.stop();
        shown = story.length();
        storyText.setText(story);
        hintLabel.setText(hint);
    }
}
