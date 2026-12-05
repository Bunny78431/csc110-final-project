// The shared teal look: colors a tab bar so you can always see which tab is open (the open tab is dark teal with bold
// white text, the others light gray), and styles the Holding bars. Used by RoomPanel and SidePanel.
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;

public class TabStyle {
    private static final Color OPEN_TAB = new Color(30, 110, 125);
    private static final Color HOLDING_BAR = new Color(215, 238, 240);
    private static final Color OTHER_TAB = new Color(225, 225, 225);

    // Call once after all the tabs are added. Keeps all tabs in one row so they never jump around.
    public static void highlightOpenTab(JTabbedPane tabs) {
        // BEYOND CSC110: with the normal "wrap" layout, tabs that don't fit go on a 2nd row, and clicking
        // one swaps the rows. Scroll layout keeps one fixed row (with arrows if it ever gets too narrow).
        tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        for (int i = 0; i < tabs.getTabCount(); i++) {
            JLabel title = new JLabel(tabs.getTitleAt(i));
            title.setOpaque(true);
            title.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            // BEYOND CSC110: setTabComponentAt swaps the tab's plain title for our own label, so we can color it.
            tabs.setTabComponentAt(i, title);
        }
        recolor(tabs);
        // BEYOND CSC110: a lambda that runs every time a different tab is opened.
        tabs.addChangeListener(e -> recolor(tabs));
    }

    private static void recolor(JTabbedPane tabs) {
        for (int i = 0; i < tabs.getTabCount(); i++) {
            JLabel title = (JLabel) tabs.getTabComponentAt(i);
            if (i == tabs.getSelectedIndex()) {
                title.setBackground(OPEN_TAB);
                title.setForeground(Color.WHITE);
                title.setFont(title.getFont().deriveFont(Font.BOLD));
            } else {
                title.setBackground(OTHER_TAB);
                title.setForeground(Color.DARK_GRAY);
                title.setFont(title.getFont().deriveFont(Font.PLAIN));
            }
        }
    }

    // Turns a label into a light teal bar with a teal outline, so "Holding: ..." stands out.
    public static void makeHoldingBar(JLabel label) {
        label.setOpaque(true);
        label.setBackground(HOLDING_BAR);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(OPEN_TAB, 2),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
    }
}
