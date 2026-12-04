// Room 3's puzzle tab: the color palette. The player clicks two colors to mix them.
// The first pick waits here until the second click; then House.mixColors decides what happens.
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

// BEYOND CSC110: "extends JPanel" makes PalettePanel a kind of panel (inheritance).
public class PalettePanel extends JPanel {
    private GameWindow window;
    private String firstColor;
    private JLabel statusLabel;

    public PalettePanel(GameWindow window) {
        this.window = window;
        firstColor = "";
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(new JLabel("Color palette: pick two colors to mix", JLabel.CENTER), BorderLayout.NORTH);
        JPanel colors = new JPanel(new GridLayout(1, 4, 10, 0));
        colors.add(makeColorButton("Black", Color.BLACK, Color.WHITE));
        colors.add(makeColorButton("Yellow", Color.YELLOW, Color.BLACK));
        colors.add(makeColorButton("White", Color.WHITE, Color.BLACK));
        colors.add(makeColorButton("Red", Color.RED, Color.WHITE));
        add(colors, BorderLayout.CENTER);

        statusLabel = new JLabel("", JLabel.CENTER);
        JPanel bottom = new JPanel(new GridLayout(0, 1, 0, 4));
        bottom.add(statusLabel);
        bottom.add(new JLabel("Then click the white spots on the canvas to paint them.", JLabel.CENTER));
        add(bottom, BorderLayout.SOUTH);
    }

    private JButton makeColorButton(String name, Color background, Color text) {
        JButton button = new JButton(name);
        // BEYOND CSC110: Windows-style buttons ignore colors unless we draw the background ourselves.
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setBackground(background);
        button.setForeground(text);
        // BEYOND CSC110: "e -> ..." is a lambda, a tiny method that runs when the button is clicked.
        button.addActionListener(e -> colorClicked(name));
        return button;
    }

    // First click remembers the color. Second click mixes the two and forgets the first.
    private void colorClicked(String color) {
        if (firstColor.equals("")) {
            firstColor = color;
            statusLabel.setText("First color: " + color + ". Pick the second.");
            return;
        }
        String first = firstColor;
        firstColor = "";
        window.showResult(window.getHouse().mixColors(first, color));
    }

    // Shows how much of the canvas is painted (unless a first color is waiting).
    public void refresh(House house) {
        if (firstColor.equals("")) {
            statusLabel.setText("Canvas: " + house.getPaintedSpotCount() + "/3 painted");
        }
    }
}
