// The left side of the game screen: the room's name and description on top, then two tabs.
// "In this room" lists things to inspect and items to pick up; "Room Puzzle" holds the puzzle.
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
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
    private JPanel thingsPanel;
    private JPanel puzzleTab;
    private WordPuzzlePanel wordPuzzlePanel;

    public RoomPanel(GameWindow window) {
        this.window = window;
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(buildTop(), BorderLayout.NORTH);

        // BEYOND CSC110: JTabbedPane shows one tab at a time; it's built once so it remembers the open tab.
        JTabbedPane tabs = new JTabbedPane();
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
        JPanel top = new JPanel(new BorderLayout());
        top.add(nameLabel, BorderLayout.NORTH);
        top.add(descriptionArea, BorderLayout.CENTER);
        return top;
    }

    // One row per thing, stacked at the top. The scroll pane adds a scroll bar if the list gets long.
    private JScrollPane buildThingsTab() {
        thingsPanel = new JPanel(new GridLayout(0, 1, 0, 4));
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(thingsPanel, BorderLayout.NORTH);
        return new JScrollPane(holder);
    }

    private JPanel buildPuzzleTab() {
        puzzleTab = new JPanel(new BorderLayout());
        wordPuzzlePanel = new WordPuzzlePanel(window);
        return puzzleTab;
    }

    // Puts the current room's puzzle into the Room Puzzle tab. Only room 1's puzzle exists so far.
    private void showPuzzleFor(House house) {
        puzzleTab.removeAll();
        if (house.getCurrentRoom().getNumber() == 1) {
            wordPuzzlePanel.refresh(house);
            puzzleTab.add(wordPuzzlePanel, BorderLayout.CENTER);
        } else {
            puzzleTab.add(new JLabel("(This room's puzzle goes here in a later feature.)", JLabel.CENTER));
        }
    }

    // Redraws everything from the House, so the screen always matches the game.
    public void refresh(House house) {
        Room room = house.getCurrentRoom();
        nameLabel.setText("Room " + room.getNumber() + ": " + room.getName());
        descriptionArea.setText(room.getDescription());

        thingsPanel.removeAll();
        for (RoomObject object : room.getObjects()) {
            addThingRow(object.getName(), "Inspect");
        }
        for (Item item : room.getItems()) {
            addThingRow(item.getName(), "Pick up");
        }
        showPuzzleFor(house);
        // BEYOND CSC110: after adding/removing buttons, Swing must re-lay out and redraw the whole panel.
        revalidate();
        repaint();
    }

    // A row: the thing's name on the left, its button pinned to the right.
    private void addThingRow(String name, String action) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        row.add(new JLabel(name), BorderLayout.CENTER);
        JButton button = new JButton(action);
        // BEYOND CSC110: "e -> ..." is a lambda, a tiny method that runs when the button is clicked.
        button.addActionListener(e -> doAction(name, action));
        row.add(button, BorderLayout.EAST);
        thingsPanel.add(row);
    }

    private void doAction(String name, String action) {
        House house = window.getHouse();
        if (action.equals("Inspect")) {
            window.showResult(house.inspect(name));
        } else {
            window.showResult(house.pickUp(name));
        }
    }
}
