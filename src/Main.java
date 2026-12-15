import java.awt.Font;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

// Entry point for the app. Sets up how the window looks, then opens the game window.
public class Main {
    public static void main(String[] args) {
        setUpLook();
        // BEYOND CSC110: Swing windows must be created on the "event thread"; invokeLater does that.
        SwingUtilities.invokeLater(() -> new GameWindow().setVisible(true));
    }

    // Uses the computer's own look (Windows on Windows), makes the default text bigger,
    // then puts the warm theme's colors on top (D39).
    private static void setUpLook() {
        // BEYOND CSC110: try/catch runs the code in "try"; if it fails, "catch" runs instead of crashing.
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Couldn't use the system look, so the default look is used.");
        }
        // BEYOND CSC110: UIManager holds the default font for each kind of Swing component.
        Font normal = new Font("SansSerif", Font.PLAIN, 17);
        UIManager.put("Label.font", normal);
        UIManager.put("Button.font", normal);
        UIManager.put("TextArea.font", normal);
        UIManager.put("TabbedPane.font", normal);
        UIManager.put("TitledBorder.font", new Font("SansSerif", Font.BOLD, 17));
        UIManager.put("OptionPane.messageFont", new Font("SansSerif", Font.PLAIN, 18));
        UIManager.put("OptionPane.buttonFont", normal);
        Theme.install();
    }
}
