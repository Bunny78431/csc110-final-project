// The main window. It holds the House, switches between screens (start, story, game),
// and after every button click shows the message House returned, then redraws the game.
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;

// BEYOND CSC110: "extends JFrame" means GameWindow IS a window and gets all of JFrame's methods (inheritance).
public class GameWindow extends JFrame {
    private static final String INTRO = "2014.\n\n"
            + "A woman sits in the back of a rideshare. She asks the driver a few questions, but no response.\n\n"
            + "After a few minutes in silence, the driver says, quietly, \"Have you ever wanted to be a millionaire?\"\n\n"
            + "The woman laughs, a little uneasy. \"Of course.\"\n\n"
            + "She tries asking more questions, but once again, silence.\n\n"
            + "They stop at a stop sign. He speaks in a calm tone.\n"
            + "\"Turn left, and you can go home. Turn right, and you can find out if you're the lucky one.\"\n\n"
            + "\"Let's go right,\" she says. \"I'm intrigued.\"";
    private static final String ENDING = "The front door swings open. The woman is free to leave.\n\n"
            + "She was presented with the money, which came from her mother.\n\n"
            + "The smiling woman in the birthday hat, the woman next to her dad, was her mom. "
            + "She passed from a quick-acting cancer after her daughter's 4th birthday.\n\n"
            + "Every room in the house held a memory she had left behind for her.\n\n"
            + "She was always in her daughter's heart. She just had to remember.";

    // What a click on the story screen does next: go to the game, or go back to the start screen.
    private static final String NEXT_GAME = "game";
    private static final String NEXT_START = "start";

    private House house;
    private String afterStory;
    private CardLayout cards;
    private JPanel screens;
    private StartPanel startPanel;
    private StoryPanel storyPanel;
    private RoomPanel roomPanel;
    private NavigationPanel navigationPanel;
    private SidePanel sidePanel;
    private Toast toast;
    // The item picked with Hold in the Inventory tab, or "" for nothing. Picking up a new item doesn't change it.
    private String heldItem;

    public GameWindow() {
        super("Hidden in the Colors");
        house = new House();
        heldItem = "";
        startPanel = new StartPanel(this);
        storyPanel = new StoryPanel(this);
        roomPanel = new RoomPanel(this);
        navigationPanel = new NavigationPanel(this);
        sidePanel = new SidePanel(this);

        // BEYOND CSC110: CardLayout stacks the screens like a deck of cards and shows one at a time.
        cards = new CardLayout();
        screens = new JPanel(cards);
        screens.add(startPanel, "start");
        screens.add(storyPanel, "story");
        screens.add(buildGameScreen(), "game");
        add(screens);
        toast = new Toast(getLayeredPane());
        startPanel.setContinueEnabled(SaveFile.exists(SaveFile.SAVE_PATH));

        setSize(1120, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // Left: the room and its puzzle. Right: navigation on top, the Objectives / Found clues / Inventory tabs below.
    private JPanel buildGameScreen() {
        JPanel rightSide = new JPanel(new BorderLayout());
        rightSide.add(navigationPanel, BorderLayout.NORTH);
        rightSide.add(sidePanel, BorderLayout.CENTER);
        // A fixed width for the right side; the room on the left gets whatever is left over.
        rightSide.setPreferredSize(new Dimension(460, 0));

        JPanel game = new JPanel(new BorderLayout());
        game.add(roomPanel, BorderLayout.CENTER);
        game.add(rightSide, BorderLayout.EAST);
        return game;
    }

    public House getHouse() {
        return house;
    }

    public String getHeldItem() {
        return heldItem;
    }

    // The Hold button in the Inventory tab.
    public void holdItem(String itemName) {
        heldItem = itemName;
        refresh();
    }

    // New Game button: a fresh House (saved right away, replacing the old save), then the intro story.
    public void startNewGame() {
        house = new House();
        heldItem = "";
        SaveFile.save(house, SaveFile.SAVE_PATH);
        showStory(INTRO, "Click the screen to enter the house", NEXT_GAME);
    }

    // Continue button: loads data/save.txt. After a death it says "weird fuzzy feeling";
    // after the ending it just lets the player look around. The held item stays while the app is open.
    public void continueGame() {
        House saved = SaveFile.load(SaveFile.SAVE_PATH);
        if (saved == null) {
            new MessageDialog(this, "The save file couldn't be read. Try New Game.").setVisible(true);
            return;
        }
        boolean died = saved.isDead();
        saved.revive();
        house = saved;
        showGame();
        if (died) {
            showResult(House.FUZZY_FEELING);
        }
    }

    // Load sample button: the demo game in Room 5 (data/sample-save.txt). Playing it saves over data/save.txt.
    public void loadSample() {
        House sample = SaveFile.load(SaveFile.SAMPLE_PATH);
        if (sample == null) {
            new MessageDialog(this, "The sample save (data/sample-save.txt) is missing.").setVisible(true);
            return;
        }
        house = sample;
        heldItem = "";
        SaveFile.save(house, SaveFile.SAVE_PATH);
        showGame();
    }

    // Shows the start screen. Continue is only clickable if there is a save to go back to.
    private void showStartScreen() {
        startPanel.setContinueEnabled(SaveFile.exists(SaveFile.SAVE_PATH));
        cards.show(screens, "start");
    }

    private void showStory(String story, String hint, String next) {
        afterStory = next;
        storyPanel.setStory(story, hint);
        cards.show(screens, "story");
    }

    // Called when the player clicks a story screen.
    public void storyClicked() {
        if (afterStory.equals(NEXT_START)) {
            showStartScreen();
        } else {
            showGame();
        }
    }

    // Every way into the game screen starts with no toast left over.
    private void showGame() {
        toast.hideNow();
        refresh();
        cards.show(screens, "game");
    }

    // Every game button ends here: save, show what happened (big moments in a pop-up, short replies
    // in a toast, D38), then go back to the start screen if you died, show the ending if
    // you escaped, or redraw the room.
    // Saving here also covers inspecting, which only changes the game once (the Family painting, D32).
    public void showResult(String message) {
        SaveFile.save(house, SaveFile.SAVE_PATH);
        if (House.needsPopUp(message)) {
            toast.hideNow();
            // setVisible(true) waits here until the player clicks through every page.
            new MessageDialog(this, message).setVisible(true);
        } else if (!message.equals("")) {
            toast.display(message);
        }
        if (house.isDead()) {
            // New Game makes a brand-new House (D12); Continue loads this one from the save.
            showStartScreen();
        } else if (house.getGameState().equals(House.ESCAPED)) {
            showStory(ENDING, "The End. Click to go back to the start screen", NEXT_START);
        } else {
            refresh();
        }
    }

    // Redraws the room, navigation and tabs from the House. Public so a puzzle can redraw before a delayed pop-up.
    public void refresh() {
        roomPanel.refresh(house);
        navigationPanel.refresh(house);
        sidePanel.refresh(house);
    }
}
