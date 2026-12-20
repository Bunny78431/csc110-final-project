// The game's one warm, nostalgic color theme (D39): cream backgrounds, dusty rose and deep teal accents,
// dark cocoa text. install() makes these the default colors for every Swing part before the window opens.
import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.UIManager;

public class Theme {
    public static final Color CREAM = new Color(250, 243, 234);       // backgrounds
    public static final Color PAPER = new Color(255, 251, 246);       // text areas, lists, pop-ups
    public static final Color COCOA = new Color(74, 52, 46);          // text
    public static final Color COCOA_DARK = new Color(58, 41, 37);     // the toast
    public static final Color MUTED = new Color(160, 142, 134);       // done objectives, greyed-out buttons
    public static final Color ROSE = new Color(196, 120, 128);        // borders, accents
    public static final Color ROSE_DEEP = new Color(160, 82, 96);     // titles
    public static final Color TEAL = new Color(46, 110, 115);         // the open tab, main buttons
    public static final Color TEAL_LIGHT = new Color(221, 236, 233);  // the Holding bar
    public static final Color SAND = new Color(238, 218, 204);        // normal buttons, closed tabs
    public static final Color TEAL_BUBBLE = new Color(72, 158, 158);  // click-menu bubble buttons
    public static final Color PINK_BUBBLE = new Color(242, 184, 196);
    public static final Color GOLD = new Color(250, 228, 170);        // the objective you're working on
    public static final Color SHADOW = new Color(112, 94, 88);        // hidden objectives
    public static final Color SHADOW_TEXT = new Color(232, 222, 214);

    // Call once, after the look and feel is set and before any window is built.
    public static void install() {
        UIManager.put("Panel.background", CREAM);
        UIManager.put("Viewport.background", CREAM);
        UIManager.put("ScrollPane.background", CREAM);
        UIManager.put("TabbedPane.background", CREAM);
        UIManager.put("OptionPane.background", CREAM);
        UIManager.put("Label.foreground", COCOA);
        UIManager.put("TextArea.background", PAPER);
        UIManager.put("TextArea.foreground", COCOA);
        UIManager.put("ComboBox.background", PAPER);
        UIManager.put("ComboBox.foreground", COCOA);
        UIManager.put("TitledBorder.titleColor", ROSE_DEEP);
        UIManager.put("TitledBorder.border", BorderFactory.createLineBorder(ROSE, 1, true));
        installButtons();
    }

    // Every JButton is drawn by ThemedButtonUI: rounded, sand-colored, lighter on hover, darker when pressed.
    private static void installButtons() {
        UIManager.put("ButtonUI", ThemedButtonUI.class.getName());
        // Handing Swing the class itself means it never has to search for it by name.
        UIManager.put(ThemedButtonUI.class.getName(), ThemedButtonUI.class);
        UIManager.put("Button.background", SAND);
        UIManager.put("Button.foreground", COCOA);
        UIManager.put("Button.rollover", true);
        UIManager.put("Button.border", BorderFactory.createEmptyBorder(7, 16, 7, 16));
    }
}
