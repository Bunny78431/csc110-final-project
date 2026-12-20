// The right side under the map: four tabs. Objectives (with the All / Solved / Unsolved filter),
// Room Items (the names of everything in this room), Inventory, where you pick the item you're
// holding (or eat it), and Hints, with a "Get a hint" button and the hints you've had so far.
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;

public class SidePanel extends JPanel {
    // Gold behind the objective you're working on now.
    private static final Color CURRENT_BOX = Theme.GOLD;
    // How far one notch of the mouse wheel scrolls a tab (Swing's default is a slow 1 pixel).
    private static final int SCROLL_SPEED = 18;

    private GameWindow window;
    private JComboBox<String> filterBox;
    private JPanel objectivesList;
    private JPanel roomItemsList;
    private JLabel holdingLabel;
    private JPanel inventoryList;
    private JButton hintButton;
    private JPanel hintsList;
    private JTabbedPane tabs;

    public SidePanel(GameWindow window) {
        this.window = window;
        setLayout(new BorderLayout());
        tabs = new JTabbedPane();
        tabs.addTab("Objectives", buildObjectivesTab());
        tabs.addTab("Room Items", buildRoomItemsTab());
        tabs.addTab("Inventory", buildInventoryTab());
        tabs.addTab("Hints", buildHintsTab());
        TabStyle.highlightOpenTab(tabs);
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildObjectivesTab() {
        filterBox = new JComboBox<String>();
        filterBox.addItem(House.ALL);
        filterBox.addItem(House.SOLVED);
        filterBox.addItem(House.UNSOLVED);
        filterBox.addActionListener(e -> showObjectives(window.getHouse()));

        JPanel filterRow = new JPanel(new BorderLayout());
        filterRow.add(filterBox, BorderLayout.CENTER);
        objectivesList = new JPanel(new GridLayout(0, 1, 0, 4));
        return buildTab(filterRow, objectivesList);
    }

    private JPanel buildRoomItemsTab() {
        roomItemsList = new JPanel(new GridLayout(0, 1, 0, 4));
        return buildTab(null, roomItemsList);
    }

    private JPanel buildInventoryTab() {
        holdingLabel = new JLabel();
        TabStyle.makeHoldingBar(holdingLabel);
        JPanel holdingRow = new JPanel(new BorderLayout(8, 0));
        holdingRow.add(holdingLabel, BorderLayout.CENTER);
        JButton eatButton = new JButton("Eat");
        eatButton.addActionListener(e -> window.showResult(window.getHouse().eat(window.getHeldItem())));
        holdingRow.add(eatButton, BorderLayout.EAST);
        inventoryList = new JPanel(new GridLayout(0, 1, 0, 4));
        return buildTab(holdingRow, inventoryList);
    }

    private JPanel buildHintsTab() {
        hintButton = new JButton("Get a hint");
        hintButton.setBackground(Theme.GOLD);
        hintButton.addActionListener(e -> window.showResult(window.getHouse().getHint()));
        JPanel buttonRow = new JPanel(new BorderLayout());
        buttonRow.add(hintButton, BorderLayout.CENTER);
        hintsList = new JPanel();
        // BoxLayout stacks the hints top to bottom, each only as tall as its text.
        hintsList.setLayout(new BoxLayout(hintsList, BoxLayout.Y_AXIS));
        return buildTab(buttonRow, hintsList);
    }

    // Every tab has the same shape: a row on top (or null for none), then a list that scrolls if it gets long.
    private JPanel buildTab(JPanel topRow, JPanel list) {
        JPanel listHolder = new JPanel(new BorderLayout());
        listHolder.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        listHolder.add(list, BorderLayout.NORTH);
        JPanel tab = new JPanel(new BorderLayout());
        if (topRow != null) {
            topRow.setBorder(BorderFactory.createEmptyBorder(6, 6, 2, 6));
            tab.add(topRow, BorderLayout.NORTH);
        }
        JScrollPane scroller = new JScrollPane(listHolder);
        scroller.getVerticalScrollBar().setUnitIncrement(SCROLL_SPEED);
        tab.add(scroller, BorderLayout.CENTER);
        return tab;
    }

    // A new game always starts on the Objectives tab.
    public void openObjectives() {
        tabs.setSelectedIndex(0);
    }

    // Redraws all four tabs from the House.
    public void refresh(House house) {
        showObjectives(house);
        showRoomItems(house);
        showInventory(house);
        showHints(house);
        revalidate();
        repaint();
    }

    // Current objectives get an arrow and a highlighted box, hidden ones are dark placeholders,
    // done ones get a check mark.
    private void showObjectives(House house) {
        objectivesList.removeAll();
        String filter = (String) filterBox.getSelectedItem();
        for (Objective objective : house.getObjectives(filter)) {
            JLabel line = new JLabel(objective.getDisplayText());
            line.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
            if (!objective.isRevealed()) {
                line.setOpaque(true);
                line.setBackground(Theme.SHADOW);
                line.setForeground(Theme.SHADOW_TEXT);
            } else if (objective.isDone()) {
                line.setText("✓ " + objective.getDisplayText());
                line.setForeground(Theme.MUTED);
            } else {
                line.setText("▶ " + objective.getDisplayText());
                line.setFont(line.getFont().deriveFont(Font.BOLD));
                line.setOpaque(true);
                line.setBackground(CURRENT_BOX);
            }
            objectivesList.add(line);
        }
        if (objectivesList.getComponentCount() == 0) {
            objectivesList.add(new JLabel("No puzzles here yet."));
        }
        objectivesList.revalidate();
        objectivesList.repaint();
    }

    private void showRoomItems(House house) {
        roomItemsList.removeAll();
        for (String name : house.getRoomThingNames()) {
            JLabel line = new JLabel("• " + name);
            line.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            roomItemsList.add(line);
        }
    }

    // One row per item: its name, then Hold (make it the held item) and Look closer (read its description).
    private void showInventory(House house) {
        String held = window.getHeldItem();
        if (held.equals("")) {
            holdingLabel.setText("Holding: nothing");
        } else {
            holdingLabel.setText("Holding: " + held);
        }
        inventoryList.removeAll();
        for (Item item : house.getInventory()) {
            inventoryList.add(buildItemRow(item, item.getName().equals(held)));
        }
        if (house.getInventory().size() == 0) {
            inventoryList.add(new JLabel("Your pockets are empty."));
        }
    }

    private JPanel buildItemRow(Item item, boolean isHeld) {
        JLabel name = new JLabel(item.getName());
        if (isHeld) {
            name.setFont(name.getFont().deriveFont(Font.BOLD));
        }
        JButton holdButton = new JButton("Hold");
        holdButton.addActionListener(e -> window.holdItem(item.getName()));
        JButton lookButton = new JButton("Look closer");
        lookButton.addActionListener(e -> window.showResult(window.getHouse().inspect(item.getName())));

        JPanel buttons = new JPanel(new GridLayout(1, 0, 6, 0));
        buttons.add(holdButton);
        buttons.add(lookButton);
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.add(name, BorderLayout.CENTER);
        row.add(buttons, BorderLayout.EAST);
        return row;
    }

    // The hints you've had for what you're doing now, numbered. Hard mode has none.
    private void showHints(House house) {
        hintsList.removeAll();
        boolean hintsAllowed = house.getHintLimit() > 0;
        hintButton.setEnabled(hintsAllowed);
        if (!hintsAllowed) {
            hintsList.add(new JLabel("No hints on Hard mode."));
            return;
        }
        int number = 1;
        for (String hint : house.getHintsSoFar()) {
            JLabel line = new JLabel("<html><div style='width:230px'><b>" + number + ".</b> " + hint + "</div></html>");
            line.setBorder(BorderFactory.createEmptyBorder(3, 4, 6, 4));
            hintsList.add(line);
            number++;
        }
        if (number == 1) {
            hintsList.add(new JLabel("Stuck? Press Get a hint."));
        }
    }
}
