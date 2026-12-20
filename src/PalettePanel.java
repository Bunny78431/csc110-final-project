// Room 3's puzzle tab: the color palette. The player clicks two colors to mix them.
// The first pick waits here until the second click; then House.mixColors decides what happens.
// Once the canvas is finished, the colors can't be clicked any more.
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

// BEYOND CSC110: "extends JPanel" makes PalettePanel a kind of panel (inheritance).
public class PalettePanel extends JPanel {
    private GameWindow window;
    private String firstColor;
    private JLabel statusLabel;
    private ArrayList<JButton> colorButtons;

    public PalettePanel(GameWindow window) {
        this.window = window;
        firstColor = "";
        colorButtons = new ArrayList<JButton>();
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(new JLabel("Color palette: pick two colors to mix", JLabel.CENTER), BorderLayout.NORTH);
        JPanel colors = new JPanel(new GridLayout(2, 4, 10, 10));
        colors.add(makeColorButton("Red", new Color(220, 40, 40), Color.WHITE));
        colors.add(makeColorButton("Orange", new Color(250, 140, 30), Color.BLACK));
        colors.add(makeColorButton("Yellow", Color.YELLOW, Color.BLACK));
        colors.add(makeColorButton("Pink", new Color(250, 150, 190), Color.BLACK));
        colors.add(makeColorButton("Purple", new Color(140, 70, 180), Color.WHITE));
        colors.add(makeColorButton("Brown", new Color(124, 78, 44), Color.WHITE));
        colors.add(makeColorButton("White", Color.WHITE, Color.BLACK));
        colors.add(makeColorButton("Black", Color.BLACK, Color.WHITE));
        add(colors, BorderLayout.CENTER);

        statusLabel = new JLabel("", JLabel.CENTER);
        JPanel bottom = new JPanel(new GridLayout(0, 1, 0, 4));
        bottom.add(statusLabel);
        bottom.add(new JLabel("Then click the white spots on the canvas to paint them.", JLabel.CENTER));
        add(bottom, BorderLayout.SOUTH);
    }

    private JButton makeColorButton(String name, Color background, Color text) {
        JButton button = new JButton(name);
        button.setBackground(background);
        button.setForeground(text);
        // Pill-shaped: fully rounded ends (see ThemedButtonUI).
        button.putClientProperty(ThemedButtonUI.PILL, Boolean.TRUE);
        // BEYOND CSC110: "e -> ..." is a lambda, a tiny method that runs when the button is clicked.
        button.addActionListener(e -> colorClicked(name));
        colorButtons.add(button);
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

    // Shows how much of the canvas is painted (unless a first color is waiting), and turns the colors
    // off once all 3 spots are painted.
    public void refresh(House house) {
        boolean finished = house.getPaintedSpotCount() == LandscapePainting.SPOT_COUNT;
        for (JButton button : colorButtons) {
            button.setEnabled(!finished);
        }
        if (finished) {
            firstColor = "";
            statusLabel.setText("Canvas: complete!");
        } else if (firstColor.equals("")) {
            statusLabel.setText("Canvas: " + house.getPaintedSpotCount() + "/3 painted");
        }
    }
}
