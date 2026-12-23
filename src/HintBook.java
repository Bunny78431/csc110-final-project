// Every hint in the game, grouped by the step the player is stuck on. Each step has three hints,
// from a gentle nudge to the full answer. House decides which step you're on and how many you may see.
// (Draft text: Bekah rewrites these in her own words.)
public class HintBook {
    public static final String WORDLE = "wordle";
    public static final String MASTER_KEY = "masterKey";
    public static final String DOOR = "door";
    public static final String INK = "ink";
    public static final String NEON = "neon";
    public static final String KITCHEN = "kitchen";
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
                "The Room Puzzle tab has a 6-letter word to find. Green letters are in the right spot, yellow ones are in the word but somewhere else.",
                "The word contains R and V.",
                "The word is REVEAL." };
        }
        if (step.equals(MASTER_KEY)) {
            return new String[] {
                "Something new appeared in the Library. Look around the picture.",
                "A key is hanging above the new door's lock.",
                "Click the Master Key in the picture to pick it up." };
        }
        if (step.equals(DOOR)) {
            return new String[] {
                "A door is waiting for you. Look at the Navigation map.",
                "The Master Key opens every inside door.",
                "Click the locked door in the picture (or press Unlock on the Navigation map)." };
        }
        if (step.equals(INK)) {
            return new String[] {
                "Something on the Gallery's shelf could be useful.",
                "Pick up the Neon Ink and Brush.",
                "Click the Neon Ink and Brush on the shelf, then Hold it in the Inventory tab." };
        }
        if (step.equals(NEON)) {
            return new String[] {
                "One of these paintings is hiding something. Neon ink shows what you can't see.",
                "Who is the party for? Try the painting of a person.",
                "Hold the Neon Ink and Brush, then click the Woman's painting and choose Use." };
        }
        if (step.equals(KITCHEN)) {
            return new String[] {
                "The new door is open. Your next clue is in the next room.",
                "The next room is The Kitchen.",
                "Click the door to The Kitchen in the picture (or press Go on the Navigation map)." };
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
                "Click the Pink curtains, the Sink, the Cabinet and the Dollhouse, and choose Search." };
        }
        if (step.equals(LIGHT)) {
            return new String[] {
                "Something fell in the Family Room, but it's too dark to see.",
                "There's a light switch on the wall.",
                "In the Family Room, click the Light switch and choose Flip." };
        }
        if (step.equals(PAINTING)) {
            return new String[] {
                "Now that the lights are on, take a closer look at the wall.",
                "The painting looks a lot like your photo.",
                "Click the Family painting and choose Look closer." };
        }
        if (step.equals(HEART_KEY)) {
            return new String[] {
                "Something small is hanging from the painting's frame.",
                "It's shaped like a heart.",
                "Click the Heart Key hanging from the frame." };
        }
        if (step.equals(ESCAPE)) {
            return new String[] {
                "You have both keys. Where does a heart-shaped lock go?",
                "The front door is back in the Library.",
                "Go to Room 1 and click the front door. (Some say the neon ink still has one secret left...)" };
        }
        if (step.equals(SAFE)) {
            return new String[] {
                "Those glowing numbers look like a code. Something in the first room has a keypad.",
                "The safe in the Library has a keypad. Try the numbers glowing on the painting.",
                "Click the Safe in the Library, choose Enter code, and type 050889." };
        }
        return new String[] {
            "You've found everything this house has to give.",
            "Really, everything. Even the secret.",
            "Go on, start a New Game on Hard." };
    }
}
