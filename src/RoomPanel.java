// The left side of the game screen: the room's name and description on top, then two tabs.
// "In this room" lists things to inspect or use your held item on, and items to pick up;
// "Room Puzzle" holds the puzzle.
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;

// BEYOND CSC110: "extends JPanel" makes RoomPanel a kind of panel (inheritance).
public class RoomPanel extends JPanel {
    private GameWindow window;
    private JLabel nameLabel;
    private JTextArea descriptionArea;
    private JComboBox<String> holdingBox;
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
        tabs.addTab("In this room", buildThingsTab());
        tabs.addTab("Room Puzzle", buildPuzzleTab());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildTop() {
        nameLabel = new JLabel();
        nameLabel.setFont(new Font("Serif", Font.BOLD, 22));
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

    // The "Holding:" box on top, then one row per thing. The scroll pane adds a scroll bar if the list gets long.
    private JScrollPane buildThingsTab() {
        // BEYOND CSC110: JComboBox is a drop-down list. <String> means it holds Strings, like ArrayList<String>.
        // It's a stand-in: later the Inventory tab will choose the held item instead.
        holdingBox = new JComboBox<String>();
        JPanel holdingRow = new JPanel(new BorderLayout(10, 0));
        holdingRow.setBorder(BorderFactory.createEmptyBorder(2, 6, 8, 6));
        holdingRow.add(new JLabel("Holding:"), BorderLayout.WEST);
        holdingRow.add(holdingBox, BorderLayout.CENTER);
        // Eat lives here for now; it moves to the Inventory tab with the Holding box later.
        holdingRow.add(makeButton("", "Eat"), BorderLayout.EAST);

        thingsPanel = new JPanel(new GridLayout(0, 1, 0, 4));
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(holdingRow, BorderLayout.NORTH);
        holder.add(thingsPanel, BorderLayout.CENTER);
        JPanel top = new JPanel(new BorderLayout());
        top.add(holder, BorderLayout.NORTH);
        return new JScrollPane(top);
    }

    // Refills the Holding box from the inventory and keeps the same item chosen if you still have it.
    private void refreshHoldingBox(House house) {
        String held = getHeldItem();
        holdingBox.removeAllItems();
        for (Item item : house.getInventory()) {
            holdingBox.addItem(item.getName());
        }
        if (house.hasItem(held)) {
            holdingBox.setSelectedItem(held);
        }
    }

    // The name of the chosen item, or "" if you aren't holding anything.
    private String getHeldItem() {
        Object selected = holdingBox.getSelectedItem();
        if (selected == null) {
            return "";
        }
        return selected.toString();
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

    // Puts the current room's puzzle into the Room Puzzle tab. Rooms 1, 3 and 4 have theirs so far.
    // (Room 2's puzzle is using the neon ink, so it has no puzzle panel.)
    private void showPuzzleFor(House house) {
        puzzleTab.removeAll();
        int roomNumber = house.getCurrentRoom().getNumber();
        if (roomNumber == 1) {
            wordPuzzlePanel.refresh(house);
            puzzleTab.add(wordPuzzlePanel, BorderLayout.CENTER);
        } else if (roomNumber == 3) {
            palettePanel.refresh(house);
            canvasPanel.refresh(house);
            puzzleTab.add(kitchenPuzzle, BorderLayout.CENTER);
        } else if (roomNumber == 4) {
            shapeBoardPanel.refresh(house);
            // NORTH keeps the board at its own height at the top, instead of stretching to fill the tab.
            puzzleTab.add(shapeBoardPanel, BorderLayout.NORTH);
        } else {
            puzzleTab.add(new JLabel("(This room's puzzle goes here in a later feature.)", JLabel.CENTER));
        }
    }

    // Redraws everything from the House, so the screen always matches the game.
    public void refresh(House house) {
        Room room = house.getCurrentRoom();
        // Entering a different room always opens the "In this room" tab first (D34).
        if (room.getNumber() != shownRoomNumber) {
            tabs.setSelectedIndex(0);
            shownRoomNumber = room.getNumber();
        }
        nameLabel.setText("Room " + room.getNumber() + ": " + room.getName());
        descriptionArea.setText(room.getDescription());

        refreshHoldingBox(house);
        thingsPanel.removeAll();
        // Search buttons only show up once the photo hunt (objective 5) has started (D21).
        boolean canSearch = house.findObjective(5).isRevealed();
        for (RoomObject object : room.getObjects()) {
            addThingRow(object.getName(), "Inspect", true, canSearch);
        }
        for (Item item : room.getItems()) {
            addThingRow(item.getName(), "Pick up", false, false);
        }
        showPuzzleFor(house);
        // BEYOND CSC110: after adding/removing buttons, Swing must re-lay out and redraw the whole panel.
        revalidate();
        repaint();
    }

    // A row: the thing's name on the left, its button(s) pinned to the right.
    // Room objects also get a Use button (use the held item on it), and a Search button during the photo hunt.
    private void addThingRow(String name, String action, boolean canUse, boolean canSearch) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        row.add(new JLabel(name), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new GridLayout(1, 0, 6, 0));
        buttons.add(makeButton(name, action));
        if (canUse) {
            buttons.add(makeButton(name, "Use"));
        }
        if (canSearch) {
            buttons.add(makeButton(name, "Search"));
        }
        if (name.equals("Light switch")) {
            buttons.add(makeButton(name, "Flip"));
        }
        row.add(buttons, BorderLayout.EAST);
        thingsPanel.add(row);
    }

    private JButton makeButton(String name, String action) {
        JButton button = new JButton(action);
        // BEYOND CSC110: "e -> ..." is a lambda, a tiny method that runs when the button is clicked.
        button.addActionListener(e -> doAction(name, action));
        return button;
    }

    private void doAction(String name, String action) {
        House house = window.getHouse();
        if (action.equals("Inspect")) {
            window.showResult(house.inspect(name));
        } else if (action.equals("Use")) {
            window.showResult(house.useItemOn(getHeldItem(), name));
        } else if (action.equals("Search")) {
            window.showResult(house.search(name));
        } else if (action.equals("Flip")) {
            window.showResult(house.flipLightSwitch());
        } else if (action.equals("Eat")) {
            window.showResult(house.eat(getHeldItem()));
        } else {
            window.showResult(house.pickUp(name));
        }
    }
}
