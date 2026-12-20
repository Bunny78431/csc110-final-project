// The little pop-up you get when you click a thing in the room picture: the thing's name as a bold
// centered title, then one bubble button per action, colored teal and pink in turn.
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;

public class ObjectMenu extends JPopupMenu {
    private RoomPanel roomPanel;
    private String thingName;

    // labels are what the buttons say ("Use Brass key"); actions are what RoomPanel does ("Use").
    public ObjectMenu(RoomPanel roomPanel, String thingName, ArrayList<String> labels, ArrayList<String> actions) {
        this.roomPanel = roomPanel;
        this.thingName = thingName;
        setBackground(Theme.PAPER);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.ROSE, 2, true),
                BorderFactory.createEmptyBorder(10, 14, 12, 14)));

        JPanel content = new JPanel(new GridLayout(0, 1, 0, 8));
        content.setBackground(Theme.PAPER);
        content.add(buildTitle());
        for (int i = 0; i < labels.size(); i++) {
            content.add(buildBubble(labels.get(i), actions.get(i), i));
        }
        add(content);
    }

    private JLabel buildTitle() {
        JLabel title = new JLabel(thingName, JLabel.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 20));
        title.setForeground(Theme.ROSE_DEEP);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        return title;
    }

    // Even buttons are teal with white text, odd ones pink with cocoa text.
    private JButton buildBubble(String label, String action, int index) {
        JButton bubble = new JButton(label);
        bubble.setFont(new Font("SansSerif", Font.BOLD, 14));
        if (index % 2 == 0) {
            bubble.setBackground(Theme.TEAL_BUBBLE);
            bubble.setForeground(Color.WHITE);
        } else {
            bubble.setBackground(Theme.PINK_BUBBLE);
            bubble.setForeground(Theme.COCOA);
        }
        bubble.setFocusable(false);
        bubble.setPreferredSize(new Dimension(170, 34));
        bubble.addActionListener(e -> {
            setVisible(false);
            roomPanel.doAction(thingName, action);
        });
        return bubble;
    }
}
