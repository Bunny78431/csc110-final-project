// The first screen: the game title and the New Game / Continue / Load sample buttons.
// Continue is greyed out until there is a save file to go back to.
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// BEYOND CSC110: "extends JPanel" makes StartPanel a kind of panel (inheritance).
public class StartPanel extends JPanel {
    private JButton continueButton;

    public StartPanel(GameWindow window) {
        // BEYOND CSC110: GridBagLayout with one child puts that child in the middle of the screen.
        setLayout(new GridBagLayout());
        JPanel column = new JPanel(new GridLayout(0, 1, 0, 12));

        JLabel title = new JLabel("Hidden in the Colors", SwingConstants.CENTER);
        title.setFont(new Font("Serif", Font.BOLD, 40));
        title.setForeground(Theme.ROSE_DEEP);
        column.add(title);

        JButton newGameButton = new JButton("New Game");
        newGameButton.setBackground(Theme.TEAL);
        newGameButton.setForeground(Color.WHITE);
        // BEYOND CSC110: "e -> ..." is a lambda, a tiny method that runs when the button is clicked.
        newGameButton.addActionListener(e -> window.startNewGame());
        column.add(newGameButton);

        continueButton = new JButton("Continue");
        continueButton.setEnabled(false);
        continueButton.addActionListener(e -> window.continueGame());
        column.add(continueButton);

        JButton sampleButton = new JButton("Load sample (Room 5)");
        sampleButton.addActionListener(e -> window.loadSample());
        column.add(sampleButton);

        add(column);
    }

    // Greys out Continue (false) or lets the player click it (true).
    public void setContinueEnabled(boolean enabled) {
        continueButton.setEnabled(enabled);
    }
}
