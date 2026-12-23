// The left side of the game screen: the room's name and description on top, then two tabs.
// "Look around" is the room as a clickable picture (click a thing for its bubble menu);
// "Room Puzzle" holds the puzzle.
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;

// BEYOND CSC110: "extends JPanel" makes RoomPanel a kind of panel (inheritance).
public class RoomPanel extends JPanel {
    private static final int SCENE_TAB = 0;
    private static final int PUZZLE_TAB = 1;
    // The action buttons. "Look closer" calls House.inspect().
    private static final String LOOK_CLOSER = "Look closer";
    private static final String USE = "Use";
    private static final String GO_TO_PUZZLE = "Go to Room Puzzle";
    private static final String STAY = "Stay";
    private static final String ENTER_CODE = "Enter code";
    // The Room Puzzle tab's background in each room (index 0 unused): a light version of that room's colors,
    // so the puzzle feels like it's in the room. Library rose, Gallery teal, Kitchen yellow, Playroom sky
    // blue, Family Room tan.
    private static final Color[] PUZZLE_TINTS = {null, new Color(240, 220, 214), new Color(214, 232, 234),
        new Color(255, 251, 226), new Color(214, 232, 246), new Color(238, 226, 210)};

    private GameWindow window;
    private RoomScene scene;
    private JLabel nameLabel;
    private JTextArea descriptionArea;
    private JPanel puzzleTab;
    private WordPuzzlePanel wordPuzzlePanel;
    private PalettePanel palettePanel;
    private CanvasPanel canvasPanel;
    private JPanel kitchenPuzzle;
    private ShapeBoardPanel shapeBoardPanel;
    private JTabbedPane tabs;
    private int shownRoomNumber;   // the room on screen last time, so we know when the player moved

    public RoomPanel(GameWindow window) {
        this.window = window;
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(buildTop(), BorderLayout.NORTH);

        // BEYOND CSC110: JTabbedPane shows one tab at a time; it's built once so it remembers the open tab.
        tabs = new JTabbedPane();
        scene = new RoomScene(this);
        tabs.addTab("Look around", scene);
        tabs.addTab("Room Puzzle", buildPuzzleTab());
        TabStyle.highlightOpenTab(tabs);
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildTop() {
        nameLabel = new JLabel();
        nameLabel.setFont(new Font("Serif", Font.BOLD, 22));
        nameLabel.setForeground(Theme.ROSE_DEEP);
        descriptionArea = new JTextArea(3, 30);
        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setOpaque(false);
        // A text area grabs the keyboard focus and "eats" Backspace, so the Wordle never got it.
        descriptionArea.setFocusable(false);
        JPanel top = new JPanel(new BorderLayout());
        top.add(nameLabel, BorderLayout.NORTH);
        top.add(descriptionArea, BorderLayout.CENTER);
        return top;
    }

    private JPanel buildPuzzleTab() {
        puzzleTab = new JPanel(new BorderLayout());
        wordPuzzlePanel = new WordPuzzlePanel(window);
        // Room 3's puzzle: the palette on top, the canvas to paint underneath.
        palettePanel = new PalettePanel(window);
        canvasPanel = new CanvasPanel(window);
        kitchenPuzzle = new JPanel(new BorderLayout());
        kitchenPuzzle.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));
        kitchenPuzzle.add(palettePanel, BorderLayout.NORTH);
        kitchenPuzzle.add(canvasPanel, BorderLayout.CENTER);
        shapeBoardPanel = new ShapeBoardPanel(window);
        return puzzleTab;
    }

    // Puts the current room's puzzle into the Room Puzzle tab. Rooms 1, 3 and 4 have a puzzle panel.
    // Room 2's puzzle is using the neon ink, and room 5's is the photo hunt, so they only get a note.
    private void showPuzzleFor(House house) {
        puzzleTab.removeAll();
        int roomNumber = house.getCurrentRoom().getNumber();
        if (roomNumber == 1) {
            wordPuzzlePanel.refresh(house);
            puzzleTab.add(wordPuzzlePanel, BorderLayout.CENTER);
        } else if (roomNumber == 2) {
            puzzleTab.add(new JLabel("This room has no puzzle.", JLabel.CENTER));
        } else if (roomNumber == 3) {
            palettePanel.refresh(house);
            canvasPanel.refresh(house);
            puzzleTab.add(kitchenPuzzle, BorderLayout.CENTER);
        } else if (roomNumber == 4) {
            shapeBoardPanel.refresh(house);
            // NORTH keeps the board at its own height at the top, instead of stretching to fill the tab.
            puzzleTab.add(shapeBoardPanel, BorderLayout.NORTH);
        } else {
            puzzleTab.add(new JLabel("Search the house for the missing photo pieces.", JLabel.CENTER));
        }
        tint(puzzleTab, PUZZLE_TINTS[roomNumber]);
    }

    // Gives a panel and every panel inside it the same background color (buttons and labels keep their own).
    private void tint(Component component, Color color) {
        if (component instanceof JPanel) {
            component.setBackground(color);
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                tint(child, color);
            }
        }
    }

    // A new game always starts on the room picture.
    public void openLookAround() {
        tabs.setSelectedIndex(SCENE_TAB);
    }

    // Redraws everything from the House, so the screen always matches the game.
    public void refresh(House house) {
        Room room = house.getCurrentRoom();
        // Entering a different room always opens the picture first (D34, now the "Look around" tab).
        if (room.getNumber() != shownRoomNumber) {
            tabs.setSelectedIndex(SCENE_TAB);
            shownRoomNumber = room.getNumber();
        }
        scene.refresh(house);
        nameLabel.setText("Room " + room.getNumber() + ": " + room.getName());
        descriptionArea.setText(room.getDescription());
        showPuzzleFor(house);
        // BEYOND CSC110: after adding/removing parts, Swing must re-lay out and redraw the whole panel.
        revalidate();
        repaint();
    }

    // What you can do to a room object in its bubble menu:
    // Look closer, Use (your held item on it), Search once the photo hunt has started (D21), Flip for the light switch.
    private ArrayList<String> objectActions(House house, String name) {
        ArrayList<String> actions = new ArrayList<String>();
        actions.add(LOOK_CLOSER);
        actions.add(USE);
        if (house.findObjective(5).isRevealed()) {
            actions.add("Search");
        }
        if (name.equals("Light switch")) {
            actions.add("Flip");
        }
        if (name.equals("Safe") && !house.isSafeOpen()) {
            actions.add(ENTER_CODE);
        }
        return actions;
    }

    // A click in the picture. Items are picked up and doors are used right away;
    // room objects and puzzles get a bubble menu.
    public void sceneClicked(Hotspot spot, Component source, int x, int y) {
        House house = window.getHouse();
        String kind = spot.getKind();
        if (kind.equals(Hotspot.ITEM)) {
            doAction(spot.getName(), "Pick up");
        } else if (kind.equals(Hotspot.FRONT_DOOR)) {
            window.showResult(house.useFrontDoor());
        } else if (kind.equals(Hotspot.DOOR)) {
            int number = spot.getRoomNumber();
            if (house.getRoom(number).getDoorStatus().equals(Room.LOCKED)) {
                window.showResult(house.unlockDoor(number));
            } else {
                window.showResult(house.moveTo(number));
            }
        } else if (kind.equals(Hotspot.PUZZLE)) {
            showPuzzleChoice(spot.getName(), source, x, y);
        } else {
            showObjectMenu(house, spot.getName(), source, x, y);
        }
    }

    // The cute bubble menu (ObjectMenu). "Use" says what you're holding, like "Use Brass key".
    private void showObjectMenu(House house, String name, Component source, int x, int y) {
        ArrayList<String> actions = objectActions(house, name);
        ArrayList<String> labels = new ArrayList<String>();
        for (String action : actions) {
            if (action.equals(USE) && !window.getHeldItem().equals("")) {
                labels.add(USE + " " + window.getHeldItem());
            } else {
                labels.add(action);
            }
        }
        new ObjectMenu(this, name, labels, actions).show(source, x, y);
    }

    // A puzzle in the picture asks first: open the Room Puzzle tab, or stay and keep looking around.
    private void showPuzzleChoice(String name, Component source, int x, int y) {
        ArrayList<String> actions = new ArrayList<String>();
        actions.add(GO_TO_PUZZLE);
        actions.add(STAY);
        new ObjectMenu(this, name, actions, actions).show(source, x, y);
    }

    // Runs one action button from the picture's bubble menu.
    public void doAction(String name, String action) {
        House house = window.getHouse();
        if (action.equals(GO_TO_PUZZLE)) {
            window.playSound(House.SOUND_TICK);
            tabs.setSelectedIndex(PUZZLE_TAB);
        } else if (action.equals(STAY)) {
            window.playSound(House.SOUND_TICK);
        } else if (action.equals(LOOK_CLOSER)) {
            window.showResult(house.inspect(name));
        } else if (action.equals(USE)) {
            window.showResult(house.useItemOn(window.getHeldItem(), name));
        } else if (action.equals("Search")) {
            window.showResult(house.search(name));
        } else if (action.equals("Flip")) {
            window.showResult(house.flipLightSwitch());
        } else if (action.equals(ENTER_CODE)) {
            enterSafeCode(house);
        } else {
            window.showResult(house.pickUp(name));
        }
    }

    // The safe's keypad pop-up. Closing it without pressing Enter isn't a move.
    private void enterSafeCode(House house) {
        window.playSound(House.SOUND_TICK);
        SafeKeypadDialog keypad = new SafeKeypadDialog(window);
        keypad.setVisible(true);
        if (!keypad.getCode().equals("")) {
            window.showResult(house.enterSafeCode(keypad.getCode()));
        }
    }
}
