// The main window. It holds the House, switches between screens (start, story, game),
// and after every button click shows the message House returned, then redraws the game.
import java.awt.BorderLayout;
import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// BEYOND CSC110: "extends JFrame" means GameWindow IS a window and gets all of JFrame's methods (inheritance).
public class GameWindow extends JFrame {
    private static final String INTRO = "2014.\n\n"
            + "A woman sits in the back of a rideshare. She asks the driver a few questions. He doesn't answer.\n\n"
            + "After a few minutes he pipes up in a low hum: \"Have you ever wanted to be a millionaire?\"\n\n"
            + "She laughs, a little uneasy. \"Of course.\"\n\n"
            + "Silence. They stop at a stop sign.\n"
            + "\"Turn left and you can go home. Turn right, and you can find out if you're the lucky one.\"\n\n"
            + "\"Let's go right,\" she says. \"I'm intrigued.\"";

    private House house;
    private CardLayout cards;
    private JPanel screens;
    private StoryPanel storyPanel;
    private RoomPanel roomPanel;
    private NavigationPanel navigationPanel;

    public GameWindow() {
        super("Hidden in the Colors");
        house = new House();
        storyPanel = new StoryPanel(this);
        roomPanel = new RoomPanel(this);
        navigationPanel = new NavigationPanel(this);

        // BEYOND CSC110: CardLayout stacks the screens like a deck of cards and shows one at a time.
        cards = new CardLayout();
        screens = new JPanel(cards);
        screens.add(new StartPanel(this), "start");
        screens.add(storyPanel, "story");
        screens.add(buildGameScreen(), "game");
        add(screens);

        setSize(1050, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // Left: the room and its puzzle. Right: navigation on top, the tabs (later) below.
    private JPanel buildGameScreen() {
        JPanel rightSide = new JPanel(new BorderLayout());
        rightSide.add(navigationPanel, BorderLayout.NORTH);
        rightSide.add(new JLabel("(Objectives / Found clues / Inventory tabs come later)", SwingConstants.CENTER),
                BorderLayout.CENTER);

        JPanel game = new JPanel(new BorderLayout());
        game.add(roomPanel, BorderLayout.CENTER);
        game.add(rightSide, BorderLayout.EAST);
        return game;
    }

    public House getHouse() {
        return house;
    }

    // New Game button: a fresh House, then the intro story.
    public void startNewGame() {
        house = new House();
        storyPanel.setStory(INTRO, "Click the screen to enter the house");
        cards.show(screens, "story");
    }

    // Called when the player clicks past a story screen.
    public void showGame() {
        refresh();
        cards.show(screens, "game");
    }

    // Every game button ends here: show what happened in a pop-up (if there's anything to say), then redraw.
    public void showResult(String message) {
        if (!message.equals("")) {
            // setVisible(true) waits here until the player clicks through every page.
            new MessageDialog(this, message).setVisible(true);
        }
        refresh();
    }

    private void refresh() {
        roomPanel.refresh(house);
        navigationPanel.refresh(house);
    }
}
