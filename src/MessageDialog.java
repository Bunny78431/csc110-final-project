// One pop-up window that shows a message one page at a time. Clicking anywhere (or pressing Enter or Space) shows
// the next page, and the last click closes it. House marks page breaks with House.NEXT_PAGE (D27).
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextArea;

// BEYOND CSC110: "extends JDialog" makes MessageDialog a kind of pop-up window (inheritance).
public class MessageDialog extends JDialog {
    private String[] pages;
    private int pageNumber;
    private JTextArea textArea;
    private JButton nextButton;

    public MessageDialog(JFrame owner, String message) {
        // BEYOND CSC110: "true" makes the dialog modal: the game waits until it closes.
        super(owner, "Hidden in the Colors", true);
        pages = message.split(House.NEXT_PAGE);
        pageNumber = 0;

        textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFont(new Font("Serif", Font.PLAIN, 20));
        textArea.setMargin(new Insets(20, 24, 10, 24));
        // The text can't take the keyboard focus, so the Next/OK button gets it, and a focused button
        // is clicked by the Space bar.
        textArea.setFocusable(false);
        add(textArea, BorderLayout.CENTER);

        nextButton = new JButton();
        nextButton.setBackground(Theme.TEAL);
        nextButton.setForeground(Color.WHITE);
        // BEYOND CSC110: "e -> ..." is a lambda, a tiny method that runs when the button is clicked.
        nextButton.addActionListener(e -> nextPage());
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonRow.setBackground(Theme.PAPER);
        // A cream card with a dusty rose frame (warm theme, D39).
        getRootPane().setBorder(BorderFactory.createLineBorder(Theme.ROSE, 3));
        buttonRow.add(nextButton);
        add(buttonRow, BorderLayout.SOUTH);

        // BEYOND CSC110: a MouseAdapter listens for the mouse. Pressing anywhere in the pop-up (the text
        // or the strip around the button) goes to the next page, just like the button does.
        MouseAdapter clickAnywhere = new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                nextPage();
            }
        };
        textArea.addMouseListener(clickAnywhere);
        buttonRow.addMouseListener(clickAnywhere);
        // The "default button" is pressed when the player hits Enter.
        getRootPane().setDefaultButton(nextButton);

        showPage();
        setSize(440, 220);
        setLocationRelativeTo(owner);
    }

    private void showPage() {
        textArea.setText(pages[pageNumber].trim());
        if (pageNumber == pages.length - 1) {
            nextButton.setText("OK");
        } else {
            nextButton.setText("Next  (" + (pageNumber + 1) + "/" + pages.length + ")");
        }
    }

    // Moves to the next page, or closes the pop-up after the last one.
    private void nextPage() {
        pageNumber++;
        if (pageNumber < pages.length) {
            showPage();
        } else {
            dispose();
        }
    }
}
