// Every hint in the game, grouped by the step the player is stuck on. Each step has three hints,
// from a gentle nudge to the full answer. House decides which step you're on and how many you may see.
// (Draft text: Bekah rewrites these in her own words.)
public class HintBook {
    public static final String WORDLE = "wordle";
    public static final String MASTER_KEY = "masterKey";
    public static final String DOOR = "door";
    public static final String INK = "ink";
    public static final String NEON = "neon";
    public static final String MIX = "mix";
    public static final String PAINT = "paint";
    public static final String SHAPES = "shapes";
    public static final String PHOTOS = "photos";
    public static final String LIGHT = "light";
    public static final String PAINTING = "painting";
    public static final String HEART_KEY = "heartKey";
    public static final String ESCAPE = "escape";
    public static final String SAFE = "safe";
    public static final String DONE = "done";

    public static String[] hintsFor(String step) {
        if (step.equals(WORDLE)) {
            return new String[] {
                "The Room Puzzle tab has a 3-letter word to find. Green letters are in the right spot, yellow ones are in the word but somewhere else.",
                "Think about what this house is full of: locks and doors.",
                "The word is KEY." };
        }
        if (step.equals(MASTER_KEY)) {
            return new String[] {
                "Something new appeared in the Library. Check the In this room tab.",
                "A key is hanging above the new door's lock.",
                "Press Pick up next to the Master Key." };
        }
        if (step.equals(DOOR)) {
            return new String[] {
                "A door is waiting for you. Look at the Navigation map.",
                "The Master Key opens every inside door.",
                "Press Unlock next to the locked room on the Navigation map (or click the door in the picture)." };
        }
        if (step.equals(INK)) {
            return new String[] {
                "Something on the Gallery's shelf could be useful.",
                "Pick up the Neon Ink and Brush.",
                "Press Pick up next to the Neon Ink and Brush, then Hold it in the Inventory tab." };
        }
        if (step.equals(NEON)) {
            return new String[] {
                "One of these paintings is hiding something. Neon ink shows what you can't see.",
                "Who is the party for? Try the painting of a person.",
                "Hold the Neon Ink and Brush, then press Use next to the Woman's painting." };
        }
        if (step.equals(MIX)) {
            return new String[] {
                "The canvas is missing grass and bushes. What color are those?",
                "Green isn't on the palette. You'll have to mix it.",
                "In the Room Puzzle tab, click Yellow, then Black." };
        }
        if (step.equals(PAINT)) {
            return new String[] {
                "You've got the right color. Now use it.",
                "Hold the Green Paint in the Inventory tab first.",
                "Hold the Green Paint, then click each white spot on the canvas (grass and both bushes)." };
        }
        if (step.equals(SHAPES)) {
            return new String[] {
                "The shape sorter is in the Room Puzzle tab.",
                "Click a shape, then the hole with the same outline.",
                "Every shape goes in the hole with its own name: circle in circle, star in star." };
        }
        if (step.equals(PHOTOS)) {
            return new String[] {
                "Four photo pieces are hidden around the house. Use Search on things in earlier rooms.",
                "Two pieces are in the Kitchen, one is in the Library, and one is in the Playroom.",
                "Search the Pink curtains, the Sink, the Cabinet and the Dollhouse." };
        }
        if (step.equals(LIGHT)) {
            return new String[] {
                "Something fell in the Family Room, but it's too dark to see.",
                "There's a light switch on the wall.",
                "In the Family Room, press Flip next to the Light switch." };
        }
        if (step.equals(PAINTING)) {
            return new String[] {
                "Now that the lights are on, take a closer look at the wall.",
                "The painting looks a lot like your photo.",
                "Press Inspect next to the Family painting." };
        }
        if (step.equals(HEART_KEY)) {
            return new String[] {
                "Something small is hanging from the painting's frame.",
                "It's shaped like a heart.",
                "Press Pick up next to the Heart Key." };
        }
        if (step.equals(ESCAPE)) {
            return new String[] {
                "You have both keys. Where does a heart-shaped lock go?",
                "The front door is back in the Library.",
                "Go to Room 1 and press Unlock next to the front door. (Some say the neon ink still has one secret left...)" };
        }
        if (step.equals(SAFE)) {
            return new String[] {
                "A little silver key has to open something. Something heavy, in the first room.",
                "The Library has a safe in the corner.",
                "Hold the Silver Key, then press Use next to the Safe in the Library." };
        }
        return new String[] {
            "You've found everything this house has to give.",
            "Really, everything. Even the secret.",
            "Go on, start a New Game on Hard." };
    }
}
