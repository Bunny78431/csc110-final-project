// The left side of the game screen: the room's name and description on top, then three tabs.
// "Look around" is the room as a clickable picture; "In this room" lists things to inspect or use your
// held item on, and items to pick up; "Room Puzzle" holds the puzzle.
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;

// BEYOND CSC110: "extends JPanel" makes RoomPanel a kind of panel (inheritance).
public class RoomPanel extends JPanel {
    private static final int SCENE_TAB = 0;
    private static final int PUZZLE_TAB = 2;
    // The action buttons. "Look closer" calls House.inspect().
    private static final String LOOK_CLOSER = "Look closer";
    private static final String USE = "Use";

    private GameWindow window;
    private RoomScene scene;
    private JLabel nameLabel;
    private JTextArea descriptionArea;
    private JLabel holdingLabel;
    private JPanel thingsPanel;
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
        tabs.addTab("In this room", buildThingsTab());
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

    // The "Holding:" line on top, then one row per thing. The scroll pane adds a scroll bar if the list gets long.
    private JScrollPane buildThingsTab() {
        holdingLabel = new JLabel();
        TabStyle.makeHoldingBar(holdingLabel);

        thingsPanel = new JPanel(new GridLayout(0, 1, 0, 4));
        JPanel holder = new JPanel(new BorderLayout(0, 10));
        holder.add(holdingLabel, BorderLayout.NORTH);
        holder.add(thingsPanel, BorderLayout.CENTER);
        JPanel top = new JPanel(new BorderLayout());
        top.add(holder, BorderLayout.NORTH);
        return new JScrollPane(top);
    }

    // Shows what you're holding (chosen with Hold in the Inventory tab). Hidden when your hands are empty.
    private void refreshHoldingLabel() {
        String held = window.getHeldItem();
        holdingLabel.setText("Holding: " + held);
        holdingLabel.setVisible(!held.equals(""));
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

        refreshHoldingLabel();
        thingsPanel.removeAll();
        for (RoomObject object : room.getObjects()) {
            addThingRow(object.getName(), objectActions(house, object.getName()));
        }
        for (Item item : room.getItems()) {
            ArrayList<String> pickUp = new ArrayList<String>();
            pickUp.add("Pick up");
            addThingRow(item.getName(), pickUp);
        }
        showPuzzleFor(house);
        // BEYOND CSC110: after adding/removing buttons, Swing must re-lay out and redraw the whole panel.
        revalidate();
        repaint();
    }

    // What you can do to a room object, used by both the list and the picture's click menu:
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
        return actions;
    }

    // A row: the thing's name on the left, its button(s) pinned to the right.
    private void addThingRow(String name, ArrayList<String> actions) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        row.add(new JLabel(name), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new GridLayout(1, 0, 6, 0));
        for (String action : actions) {
            buttons.add(makeButton(name, action));
        }
        row.add(buttons, BorderLayout.EAST);
        thingsPanel.add(row);
    }

    // A click in the picture. Items are picked up, doors are used and puzzles open right away;
    // room objects get a small menu with the same buttons as the "In this room" list.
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
            window.playSound(House.SOUND_TICK);
            tabs.setSelectedIndex(PUZZLE_TAB);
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

    private JButton makeButton(String name, String action) {
        JButton button = new JButton(action);
        // BEYOND CSC110: "e -> ..." is a lambda, a tiny method that runs when the button is clicked.
        button.addActionListener(e -> doAction(name, action));
        return button;
    }

    // Runs one action button, from the list or from the picture's bubble menu.
    public void doAction(String name, String action) {
        House house = window.getHouse();
        if (action.equals(LOOK_CLOSER)) {
            window.showResult(house.inspect(name));
        } else if (action.equals(USE)) {
            window.showResult(house.useItemOn(window.getHeldItem(), name));
        } else if (action.equals("Search")) {
            window.showResult(house.search(name));
        } else if (action.equals("Flip")) {
            window.showResult(house.flipLightSwitch());
        } else {
            window.showResult(house.pickUp(name));
        }
    }
}
