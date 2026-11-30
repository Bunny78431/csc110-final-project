// One line on the Objectives tab. It starts hidden (showing a dark placeholder),
// gets revealed as the story moves on, and is finally marked done.
public class Objective {
    private int id;
    private String text;
    private String placeholder;
    private boolean puzzle;
    private boolean revealed;
    private boolean done;

    public Objective(int id, String text, String placeholder, boolean puzzle) {
        this.id = id;
        this.text = text;
        this.placeholder = placeholder;
        this.puzzle = puzzle;
        this.revealed = false;
        this.done = false;
    }

    public int getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public boolean isPuzzle() {
        return puzzle;
    }

    public boolean isRevealed() {
        return revealed;
    }

    public boolean isDone() {
        return done;
    }

    // One-way changes: an objective is never hidden again or "un-done".
    public void reveal() {
        revealed = true;
    }

    public void complete() {
        done = true;
    }

    // Only used for the photo counter, e.g. "Complete the picture 2/4".
    public void setText(String text) {
        this.text = text;
    }

    // What the Objectives tab shows: the real text once revealed, the placeholder before.
    public String getDisplayText() {
        if (revealed) {
            return text;
        }
        return placeholder;
    }
}
