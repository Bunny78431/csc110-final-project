// The right side under the map: three tabs. Objectives (with the All / Solved / Unsolved filter),
// Found clues, and Inventory, where you pick the item you're holding (or eat it).
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;

// BEYOND CSC110: "extends JPanel" makes SidePanel a kind of panel (inheritance).
public class SidePanel extends JPanel {
    // Pale gold behind the objective you're working on now.
    private static final Color CURRENT_BOX = new Color(255, 236, 170);

    private GameWindow window;
    private JComboBox<String> filterBox;
    private JPanel objectivesList;
    private JPanel cluesList;
    private JLabel holdingLabel;
    private JPanel inventoryList;

    public SidePanel(GameWindow window) {
        this.window = window;
        setLayout(new BorderLayout());
        // BEYOND CSC110: JTabbedPane shows one tab at a time and remembers which one is open.
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Objectives", buildObjectivesTab());
        tabs.addTab("Found clues", buildCluesTab());
        tabs.addTab("Inventory", buildInventoryTab());
        TabStyle.highlightOpenTab(tabs);
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildObjectivesTab() {
        filterBox = new JComboBox<String>();
        filterBox.addItem(House.ALL);
        filterBox.addItem(House.SOLVED);
        filterBox.addItem(House.UNSOLVED);
        // BEYOND CSC110: a lambda that runs when the player picks a different filter.
        filterBox.addActionListener(e -> showObjectives(window.getHouse()));

        JPanel filterRow = new JPanel(new BorderLayout());
        filterRow.add(filterBox, BorderLayout.CENTER);
        objectivesList = new JPanel(new GridLayout(0, 1, 0, 4));
        return buildTab(filterRow, objectivesList);
    }

    private JPanel buildCluesTab() {
        cluesList = new JPanel(new GridLayout(0, 1, 0, 4));
        return buildTab(null, cluesList);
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
        tab.add(new JScrollPane(listHolder), BorderLayout.CENTER);
        return tab;
    }

    // Redraws all three tabs from the House.
    public void refresh(House house) {
        showObjectives(house);
        showClues(house);
        showInventory(house);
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
                line.setBackground(Color.DARK_GRAY);
                line.setForeground(Color.LIGHT_GRAY);
            } else if (objective.isDone()) {
                line.setText("✓ " + objective.getDisplayText());
                line.setForeground(Color.GRAY);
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

    private void showClues(House house) {
        cluesList.removeAll();
        for (String clue : house.getFoundClues()) {
            cluesList.add(new JLabel("• " + clue));
        }
        if (house.getFoundClues().size() == 0) {
            cluesList.add(new JLabel("No clues yet."));
        }
    }

    // One row per item: its name, then Hold (make it the held item) and Look (read its description).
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
        JButton lookButton = new JButton("Look");
        lookButton.addActionListener(e -> window.showResult(item.getDescription()));

        JPanel buttons = new JPanel(new GridLayout(1, 0, 6, 0));
        buttons.add(holdButton);
        buttons.add(lookButton);
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.add(name, BorderLayout.CENTER);
        row.add(buttons, BorderLayout.EAST);
        return row;
    }
}
