// The always-visible Navigation box on the right: a map of the front door and all 5 rooms.
// Rooms show "???" until their door is open, the room you're in is bold, and each row
// gets a Leave / Unlock / Go button when that action makes sense from here.
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

// BEYOND CSC110: "extends JPanel" makes NavigationPanel a kind of panel (inheritance).
public class NavigationPanel extends JPanel {
    private GameWindow window;
    private JPanel mapPanel;

    public NavigationPanel(GameWindow window) {
        this.window = window;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Navigation"));
        setPreferredSize(new Dimension(340, 300));
        mapPanel = new JPanel(new GridLayout(0, 1, 0, 6));
        add(mapPanel, BorderLayout.NORTH);
    }

    // Rebuilds the map from the House each time something happens.
    public void refresh(House house) {
        mapPanel.removeAll();
        ArrayList<String> exits = house.getExits();
        addFrontDoorRow(house, exits);
        for (int number = 1; number <= house.getRoomCount(); number++) {
            addRoomRow(house, number, exits);
        }
        // BEYOND CSC110: after adding/removing buttons, Swing must re-lay out and redraw.
        revalidate();
        repaint();
    }

    // No status until the front door locks. The button only shows in Room 1.
    private void addFrontDoorRow(House house, ArrayList<String> exits) {
        String text = "Front door";
        String buttonText = "Leave";
        if (house.isFrontDoorLocked()) {
            text = "Front Door: Locked";
            buttonText = "Unlock";
        }
        JButton button = null;
        if (exits.contains("Front door")) {
            button = new JButton(buttonText);
            // BEYOND CSC110: "e -> ..." is a lambda, a tiny method that runs when the button is clicked.
            button.addActionListener(e -> window.showResult("(The front door rules come in a later feature.)"));
        }
        addRow(text, false, button);
    }

    // "???" until the door is open. Go if you can walk there, Unlock if it's the locked door next to you.
    private void addRoomRow(House house, int number, ArrayList<String> exits) {
        Room room = house.getRoom(number);
        String text = "Room " + number + ":  ???";
        if (room.getDoorStatus().equals(Room.OPEN)) {
            text = "Room " + number + ":  " + room.getName();
        }
        int current = house.getCurrentRoom().getNumber();

        JButton button = null;
        if (exits.contains("Room " + number)) {
            button = new JButton("Go");
            button.addActionListener(e -> window.showResult(window.getHouse().moveTo(number)));
        } else if (number == current + 1 && room.getDoorStatus().equals(Room.LOCKED)) {
            button = new JButton("Unlock");
            button.addActionListener(e -> window.showResult(window.getHouse().unlockDoor(number)));
        }
        addRow(text, number == current, button);
    }

    // One map row: the text on the left (bold if it's where you are), the button (if any) on the right.
    private void addRow(String text, boolean bold, JButton button) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        JLabel label = new JLabel(text);
        if (bold) {
            label.setFont(label.getFont().deriveFont(Font.BOLD));
        }
        row.add(label, BorderLayout.CENTER);
        if (button != null) {
            row.add(button, BorderLayout.EAST);
        }
        mapPanel.add(row);
    }
}
