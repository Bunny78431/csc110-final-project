// The main window. It holds the House, switches between screens (start, story, game),
// and after every button click shows the message House returned, plays its sound, then redraws the game.
// It also runs the play-time clock and the music.
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;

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
    // The How to play pop-up, one page per idea. (Draft text: Bekah may rewrite it.)
    private static final String HOW_TO_PLAY = "Your goal is to escape the house."
            + House.NEXT_PAGE + "Click things in the room to look closer at them or use what you're holding. "
            + "Click items to pick them up."
            + House.NEXT_PAGE + "Solve each room's puzzle to open the next door and make your way through the house."
            + House.NEXT_PAGE + "Use your tabs to help you: Objectives, Room Items, Inventory and Hints.";

    // What a click on the story screen does next: go to the game, or show the stats (StatsPanel).
    private static final String NEXT_GAME = "game";
    private static final String NEXT_STATS = "stats";

    private House house;
    private String afterStory;
    private CardLayout cards;
    private JPanel screens;
    private StartPanel startPanel;
    private StoryPanel storyPanel;
    private StatsPanel statsPanel;
    private RoomPanel roomPanel;
    private NavigationPanel navigationPanel;
    private SidePanel sidePanel;
    private GameBar gameBar;
    private Toast toast;
    private SoundPlayer sound;
    private boolean onGameScreen;
    // The item picked with Hold in the Inventory tab, or "" for nothing. Picking up a new item doesn't change it.
    private String heldItem;

    public GameWindow() {
        super("Hidden in the Colors");
        house = new House();
        heldItem = "";
        sound = new SoundPlayer(Settings.load());
        startPanel = new StartPanel(this);
        storyPanel = new StoryPanel(this);
        statsPanel = new StatsPanel(this);
        roomPanel = new RoomPanel(this);
        navigationPanel = new NavigationPanel(this);
        sidePanel = new SidePanel(this);
        gameBar = new GameBar(this);

        // BEYOND CSC110: CardLayout stacks the screens like a deck of cards and shows one at a time.
        cards = new CardLayout();
        screens = new JPanel(cards);
        screens.add(startPanel, "start");
        screens.add(storyPanel, "story");
        screens.add(statsPanel, "stats");
        screens.add(buildGameScreen(), "game");
        add(screens);
        toast = new Toast(getLayeredPane());
        startPanel.setContinueEnabled(SaveFile.exists(SaveFile.SAVE_PATH));
        startClock();
        saveOnClose();

        setSize(1240, 780);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // Left: the room and its puzzle. Right: the bar, navigation, then the Objectives / Found clues / Inventory tabs.
    private JPanel buildGameScreen() {
        JPanel top = new JPanel(new BorderLayout());
        top.add(gameBar, BorderLayout.NORTH);
        top.add(navigationPanel, BorderLayout.CENTER);
        JPanel rightSide = new JPanel(new BorderLayout());
        rightSide.add(top, BorderLayout.NORTH);
        rightSide.add(sidePanel, BorderLayout.CENTER);
        // A fixed width for the right side; the room on the left gets whatever is left over.
        rightSide.setPreferredSize(new Dimension(470, 0));

        JPanel game = new JPanel(new BorderLayout());
        game.add(roomPanel, BorderLayout.CENTER);
        game.add(rightSide, BorderLayout.EAST);
        return game;
    }

    // Once a second: count play time (only on the game screen) and update the clock.
    private void startClock() {
        Timer clock = new Timer(1000, e -> {
            if (onGameScreen) {
                house.tickSecond();
                refreshBar();
            }
        });
        clock.start();
    }

    // Closing the window saves the game, so the play time isn't lost.
    private void saveOnClose() {
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if (onGameScreen) {
                    SaveFile.save(house, SaveFile.SAVE_PATH);
                }
            }
        });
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
        playSound(House.SOUND_TICK);
        refresh();
    }

    public void playSound(String name) {
        sound.play(name);
    }

    // The How to play button: the rules in a pop-up. It isn't a move, so it skips showResult.
    public void showHowToPlay() {
        playSound(House.SOUND_TICK);
        new MessageDialog(this, HOW_TO_PLAY).setVisible(true);
    }

    public void toggleMusic() {
        sound.setMusicOn(!sound.isMusicOn());
        refreshBar();
    }

    public void toggleSound() {
        sound.setSoundOn(!sound.isSoundOn());
        refreshBar();
    }

    // New Game button: a fresh House on the chosen difficulty (saved right away, replacing the old save),
    // then the intro story.
    public void startNewGame(String difficulty) {
        house = new House(difficulty);
        heldItem = "";
        SaveFile.save(house, SaveFile.SAVE_PATH);
        playSound(House.SOUND_TICK);
        roomPanel.openLookAround();
        sidePanel.openObjectives();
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
        onGameScreen = false;
        sound.setTune(SoundPlayer.HOUSE_TUNE);
        startPanel.setContinueEnabled(SaveFile.exists(SaveFile.SAVE_PATH));
        cards.show(screens, "start");
    }

    private void showStory(String story, String hint, String next) {
        onGameScreen = false;
        afterStory = next;
        storyPanel.setStory(story, hint);
        cards.show(screens, "story");
    }

    // Called when the player clicks a story screen (after the text has finished typing out).
    public void storyClicked() {
        if (afterStory.equals(NEXT_STATS)) {
            statsPanel.setStats(house);
            cards.show(screens, "stats");
        } else {
            showGame();
        }
    }

    // Called when the player clicks the stats screen.
    public void statsClicked() {
        showStartScreen();
    }

    // Every way into the game screen starts with no toast left over.
    private void showGame() {
        toast.hideNow();
        onGameScreen = true;
        refresh();
        cards.show(screens, "game");
    }

    // Every game button ends here: count the move, save, play its sound, show what happened (big moments in a
    // pop-up, short replies in a toast, D38), then go back to the start screen if you died, show the ending
    // if you escaped, or redraw the room.
    public void showResult(String message) {
        house.recordResult(message);
        SaveFile.save(house, SaveFile.SAVE_PATH);
        boolean escaped = house.getGameState().equals(House.ESCAPED);
        if (escaped) {
            playSound(House.SOUND_ESCAPE);
        } else {
            playSound(House.soundFor(message));
        }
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
        } else if (escaped) {
            showStory(ENDING, "The End. Click to see your stats", NEXT_STATS);
        } else {
            refresh();
        }
    }

    // Redraws the room, navigation, tabs and bar from the House. Public so a puzzle can redraw before a delayed pop-up.
    public void refresh() {
        roomPanel.refresh(house);
        navigationPanel.refresh(house);
        sidePanel.refresh(house);
        refreshBar();
        // The cassette from the safe, playing in Room 5's TV, swaps the music for its lullaby.
        if (house.isTapePlaying()) {
            sound.setTune(SoundPlayer.LULLABY);
        } else {
            sound.setTune(SoundPlayer.HOUSE_TUNE);
        }
    }

    private void refreshBar() {
        gameBar.refresh(house, sound.isMusicOn(), sound.isSoundOn());
    }
}
