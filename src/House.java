// The whole game. House owns the rooms, the inventory and the objectives, checks every rule,
// and changes the world. Each action returns the message to show the player.
import java.util.ArrayList;

public class House {
    public static final String PLAYING = "Playing";
    public static final String SHOT = "Shot";
    public static final String POISONED = "Poisoned";
    public static final String ESCAPED = "Escaped";
    // The Objectives tab filter (D9). SOLVED and UNSOLVED only count puzzles you've already found.
    public static final String ALL = "All";
    public static final String SOLVED = "Solved";
    public static final String UNSOLVED = "Unsolved";
    // Marks where one pop-up page ends and the next begins (see MessageDialog, D27).
    public static final String NEXT_PAGE = "##";
    // One-page story lines that still get a pop-up. Every other one-page reply goes in the message line (D38).
    public static final String UNLOCKED = "Unlocked!";
    public static final String SECOND_LOCK = "The Master Key turns, but there's a second lock. It has a little heart around the keyhole.";
    public static final String DONT_DO_THAT = "Don't do that again. Don't ever do that again";
    // The palette's next wrong mixes (after DONT_DO_THAT), and its reply to a pair you already tried.
    public static final String C_MON_MAN = "C'mon man.";
    public static final String DUDE = "Dude.";
    public static final String ALREADY_TRIED = "You've already tried that.";
    // The safe's keypad code: the daughter's birthday, May 8th, 1989. (She turns 4 in the Family painting,
    // dated May 8th, 1993, and is 25 in 2014.)
    public static final String SAFE_CODE = "050889";
    public static final String WRONG_CODE = "The keypad buzzes. Wrong code.";
    public static final String LAMP_ON = "Click! The lamp flickers on.";
    public static final String FUZZY_FEELING = "This house gives me a weird fuzzy feeling";
    public static final String YOU_DIED = "You Died :(";
    public static final String YUMMY = "MMMmm.. Yummy";
    public static final String FRONT_DOOR_LOCKED = "Front door status: Locked.";
    private static final String[] POP_UP_LINES = { UNLOCKED, SECOND_LOCK, DONT_DO_THAT, C_MON_MAN, DUDE, LAMP_ON,
        FUZZY_FEELING };
    public static final String HANDS_EMPTY = "Your hands are empty. Press Hold next to an item in the Inventory tab first.";
    public static final String OUT_OF_GUESSES = "Out of guesses! The letters fade from the board. Try again.";
    public static final String HINT_PREFIX = "Hint: ";
    // Each room's puzzle, by room number (index 0 is unused). Rooms 2 and 5 have no puzzle to click.
    public static final String WORD_PUZZLE = "Word puzzle";
    public static final String PALETTE = "Color palette";
    public static final String SORTER = "Shape sorter";
    private static final String[] PUZZLE_NAMES = { "", WORD_PUZZLE, "", PALETTE, SORTER, "" };
    // Replies that mean "that didn't work". They count as mistakes on the stats screen and play the "nope" sound.
    private static final String[] MISTAKE_LINES = { "No result", "Nothing happened", "Nothing here.", DONT_DO_THAT,
        ":( Wrong Shape. Try Again.", "You can't eat that.", "You can't use this here", "That door isn't open.",
        "The door is locked. You need a key.", "Click. Nothing happens.", HANDS_EMPTY, OUT_OF_GUESSES,
        "You already have Green Paint.", C_MON_MAN, DUDE, ALREADY_TRIED, WRONG_CODE };
    private static final String[] MISTAKE_STARTS = { "Your guess must be", "You already know" };

    // Difficulty, picked on the start screen. It changes hints, the Wordle and how the room pictures show things.
    public static final String EASY = "Easy";
    public static final String NORMAL = "Normal";
    public static final String HARD = "Hard";
    public static final int HARD_GUESS_LIMIT = 6;

    // Which sound a reply plays (SoundPlayer turns these names into actual sounds).
    public static final String SOUND_TICK = "tick";
    public static final String SOUND_MISTAKE = "mistake";
    public static final String SOUND_PICKUP = "pickup";
    public static final String SOUND_SUCCESS = "success";
    public static final String SOUND_DISCOVER = "discover";
    public static final String SOUND_UNLOCK = "unlock";
    public static final String SOUND_DEATH = "death";
    public static final String SOUND_SHOT = "shot";
    public static final String SOUND_DOOR_LOCK = "doorLock";
    public static final String SOUND_LIGHT = "light";
    public static final String SOUND_HINT = "hint";
    public static final String SOUND_EERIE = "eerie";
    public static final String SOUND_ESCAPE = "escape";

    private ArrayList<Room> rooms;
    private ArrayList<Item> inventory;
    private ArrayList<Objective> objectives;
    private int currentRoom;
    private String gameState;
    private boolean frontDoorLocked;
    private WordPuzzle wordPuzzle;
    private boolean womanPaintingDone;
    // Room 3's canvas has 3 blank spots: 0 = grass, 1 = left hedge, 2 = right hedge. True = painted green.
    private boolean[] canvasPainted;
    // Wrong color pairs already tried on the palette, in alphabetical order, e.g. "Black+Red".
    private ArrayList<String> triedMixes;
    private ShapeBoard shapeBoard;
    // Room 5 puzzle: which photo-piece spots were already searched (each gives its piece once).
    private boolean curtainsSearched;
    private boolean sinkSearched;
    private boolean cabinetSearched;
    private boolean dollhouseSearched;
    // Room 5's light. It can only be turned on after the photo is complete.
    private boolean lightOn;
    // True after the first look at the Family painting (that look shows the Heart Key).
    private boolean paintingInspected;
    // The easter egg: neon ink on the Family painting shows the code to Room 1's safe.
    private boolean familyInked;
    // Old saves may list the Silver Key, which the safe's keypad replaced (Dec 22). Loading skips it.
    private static final String OLD_SILVER_KEY = "Silver Key";
    private boolean safeOpen;
    // True while the cassette from the safe plays in Room 5's TV (the music becomes its lullaby).
    private boolean tapePlaying;
    private String difficulty;
    // Hints: the step the last hint was for, and how many hints for that step you've seen.
    private String hintStep;
    private int hintTier;
    // Stats for the end screen.
    private int moves;
    private int mistakes;
    private int hintsUsed;
    private int secondsPlayed;

    // A new game on Normal (the tests and old saves use this).
    public House() {
        this(NORMAL);
    }

    // Builds a brand-new game: 5 rooms, the ink on room 2's shelf, objective 1 showing.
    public House(String difficulty) {
        rooms = new ArrayList<Room>();
        inventory = new ArrayList<Item>();
        objectives = new ArrayList<Objective>();
        currentRoom = 1;
        gameState = PLAYING;
        frontDoorLocked = false;
        wordPuzzle = new WordPuzzle();
        womanPaintingDone = false;
        canvasPainted = new boolean[3];
        triedMixes = new ArrayList<String>();
        shapeBoard = new ShapeBoard();
        curtainsSearched = false;
        sinkSearched = false;
        cabinetSearched = false;
        dollhouseSearched = false;
        lightOn = false;
        paintingInspected = false;
        familyInked = false;
        safeOpen = false;
        tapePlaying = false;
        setDifficulty(difficulty);
        hintStep = "";
        hintTier = 0;
        moves = 0;
        mistakes = 0;
        hintsUsed = 0;
        secondsPlayed = 0;
        buildRooms();
        buildObjectives();
    }

    private void buildRooms() {
        Room library = new Room(1, "The Library", "Bookshelves tower over you, holding knick knacks and aged books. A safe stands beside the shelves, and silky pink curtains frame a window with a cushioned seat beneath it. This home looks lived in.");
        library.setDoorStatus(Room.OPEN);
        library.addObject(new RoomObject("Bookshelves", "Tall wooden shelves with engravings along the sides. The books seem loved, yet forgotten.", false));
        library.addObject(new RoomObject("Books", "Covered in dust, they have worn spines with crease lines from repetitive use.", false));
        library.addObject(new RoomObject("Knick knacks", "Little keepsakes. A small silver constellation, and a ceramic cat missing an ear.", false));
        library.addObject(new RoomObject("Safe", "A big, heavy safe with a keypad and books stacked on top. A lace cloth is draped over it, failing to conceal it.", false));
        library.addObject(new RoomObject("Pink curtains", "Silky pink curtains. They look like something from a memory.", false));
        rooms.add(library);

        Room gallery = new Room(2, "The Gallery", "A tall room, covered in handmade paintings. One shelf hangs on the wall.");
        gallery.addObject(new RoomObject("Woman's painting", "A blonde woman. She's smiling at you. She holds up a tiny sonogram picture.", true));
        gallery.addObject(new RoomObject("Child's drawing", "Three stick figures and a dog, drawn in crayon by a little kid.", true));
        gallery.addObject(new RoomObject("Ferris wheel painting", "A ferris wheel at sunset. The lights have a nostalgic hue to them.", true));
        gallery.addObject(new RoomObject("Christmas tree painting", "A Christmas tree with a ton of ornaments. Everything sits slightly uneven.", true));
        gallery.addObject(new RoomObject("Shelf", "A small wall shelf.", false));
        gallery.addItem(makeItem("Neon Ink and Brush"));
        rooms.add(gallery);

        buildLaterRooms();
    }

    private void buildLaterRooms() {
        Room kitchen = new Room(3, "The Kitchen", "A bronze sink sits under a sparkly pink backsplash. Flower and lace patterns surround you. On the dining table there is a color palette and an unfinished canvas.");
        kitchen.addObject(new RoomObject("Backsplash", "Pink tiles that sparkle when you move.", false));
        kitchen.addObject(new RoomObject("Canvas", "A landscape that's missing some color.", false));
        kitchen.addObject(new RoomObject("Sink", "A bronze sink that looks untouched.", false));
        kitchen.addObject(new RoomObject("Cabinet", "A cabinet that has flowers glued to the corner and lace lining the top.", false));
        rooms.add(kitchen);

        Room childsRoom = new Room(4, "The Playroom", "There is an old dollhouse, a gray bed frame, and a closet full of children's clothes. A shape-sorter sits on the floor.");
        childsRoom.addObject(new RoomObject("Dollhouse", "A dollhouse with a tiny front door.", false));
        childsRoom.addObject(new RoomObject("Gray bed frame", "A small bed with a gray frame and a handmade blanket.", false));
        childsRoom.addObject(new RoomObject("Closet", "Children's clothes and small shoes.", false));
        rooms.add(childsRoom);

        Room familiar = new Room(5, "The Family Room", "A very familiar room. You see a worn couch, a TV, and a night stand with a pretty lamp. It emits a dim glow.");
        familiar.addObject(new RoomObject("Worn couch", "The cushions sag in exactly the right places.", false));
        familiar.addObject(new RoomObject("TV", "An old TV that sits on the night stand, next to the lamp.", false));
        familiar.addObject(new RoomObject("Lamp", "The lamp shade is lined with lace and a soft white fabric. The light has almost burned out.", false));
        familiar.addObject(new RoomObject("Light switch", "A light switch on the wall.", false));
        rooms.add(familiar);
    }

    private void buildObjectives() {
        objectives.add(new Objective(1, "Solve the Wordle", "Room 1 puzzle", true));
        objectives.add(new Objective(2, "Use the ink", "Room 2 puzzle", true));
        objectives.add(new Objective(3, "Mix mix mix", "Room 3 puzzle", true));
        objectives.add(new Objective(4, "Sort the blocks", "Room 4 puzzle", true));
        objectives.add(new Objective(5, "Complete the picture 0/4", "Room 5 puzzle", true));
        // Id 8 was added later (Dec 4), so it sits here in the list to keep the story order.
        objectives.add(new Objective(8, "Investigate the noise", "???", false));
        objectives.add(new Objective(6, "Escape the house", "Final objective", false));
        // The secret objective: it stays "???" until the neon ink finds the Silver Key.
        objectives.add(new Objective(7, "Open the safe", "???", false));
        objectives.get(0).reveal();
    }

    // ---------- Messages ----------

    // True if a reply is a big moment that needs a pop-up: more than one page (new doors, deaths,
    // the Heart Key...) or one of the POP_UP_LINES. Everything else goes in the message line (D38).
    public static boolean needsPopUp(String message) {
        if (message.contains(NEXT_PAGE)) {
            return true;
        }
        for (String line : POP_UP_LINES) {
            if (message.equals(line)) {
                return true;
            }
        }
        return false;
    }

    // True if a reply means the move didn't work (wrong guess, wrong shape, nothing there...).
    public static boolean isMistake(String message) {
        for (String line : MISTAKE_LINES) {
            if (message.equals(line)) {
                return true;
            }
        }
        for (String start : MISTAKE_STARTS) {
            if (message.startsWith(start)) {
                return true;
            }
        }
        return message.contains("isn't in my word list");
    }

    // A sound for one later page of a pop-up, played when the player clicks to it. "" = no sound.
    public static String soundForPage(String message, String page) {
        if (page.trim().equals(FRONT_DOOR_LOCKED)) {
            return SOUND_DOOR_LOCK;
        }
        if (page.trim().equals(YOU_DIED) && message.startsWith(YUMMY)) {
            return SOUND_DEATH;
        }
        return "";
    }

    // Which sound a reply plays. Big discoveries chime, mistakes go "nope", everything else ticks.
    public static String soundFor(String message) {
        if (message.contains("shot on sight")) {
            return SOUND_SHOT;
        }
        // Eating the paint just ticks; its "You Died :(" page plays the death sound (see soundForPage).
        if (message.startsWith(YUMMY)) {
            return SOUND_TICK;
        }
        if (message.contains(YOU_DIED)) {
            return SOUND_DEATH;
        }
        if (isMistake(message)) {
            return SOUND_MISTAKE;
        }
        if (message.startsWith(HINT_PREFIX)) {
            return SOUND_HINT;
        }
        if (message.equals(LAMP_ON)) {
            return SOUND_LIGHT;
        }
        if (message.equals(FUZZY_FEELING)) {
            return SOUND_EERIE;
        }
        // Door 2 just ticks; its "Front door status: Locked." page plays the deadbolt (see soundForPage).
        if (message.contains(FRONT_DOOR_LOCKED)) {
            return SOUND_TICK;
        }
        if (message.startsWith(UNLOCKED) || message.equals(SECOND_LOCK)) {
            return SOUND_UNLOCK;
        }
        if (message.contains(NEXT_PAGE) || message.contains("photo piece")) {
            return SOUND_DISCOVER;
        }
        if (message.startsWith("You picked up")) {
            return SOUND_PICKUP;
        }
        if (message.startsWith("Success!") || message.startsWith("You painted")) {
            return SOUND_SUCCESS;
        }
        return SOUND_TICK;
    }

    // ---------- Getters and lookups ----------

    public Room getCurrentRoom() {
        return getRoom(currentRoom);
    }

    // Room numbers start at 1, but ArrayList positions start at 0.
    public Room getRoom(int roomNumber) {
        return rooms.get(roomNumber - 1);
    }

    public int getRoomCount() {
        return rooms.size();
    }

    public ArrayList<Item> getInventory() {
        return inventory;
    }

    public String getGameState() {
        return gameState;
    }

    public WordPuzzle getWordPuzzle() {
        return wordPuzzle;
    }

    public ShapeBoard getShapeBoard() {
        return shapeBoard;
    }

    // The Room Items tab: the names of everything in the current room: objects, the room's puzzle (if it has one),
    // then items lying there.
    public ArrayList<String> getRoomThingNames() {
        ArrayList<String> names = new ArrayList<String>();
        for (RoomObject object : getCurrentRoom().getObjects()) {
            names.add(object.getName());
        }
        String puzzle = PUZZLE_NAMES[getCurrentRoom().getNumber()];
        if (!puzzle.equals("")) {
            names.add(puzzle);
        }
        for (Item item : getCurrentRoom().getItems()) {
            names.add(item.getName());
        }
        return names;
    }

    // The Hints tab: the hints you've already asked for on the step you're on now, in order.
    // Once you move on to a new step, the list starts empty again.
    public ArrayList<String> getHintsSoFar() {
        ArrayList<String> hints = new ArrayList<String>();
        if (!hintStep.equals(getHintStep())) {
            return hints;
        }
        String[] all = HintBook.hintsFor(hintStep);
        for (int i = 0; i < hintTier; i++) {
            hints.add(all[i]);
        }
        return hints;
    }

    public boolean isCanvasSpotPainted(int spot) {
        return canvasPainted[spot];
    }

    public int getPaintedSpotCount() {
        int count = 0;
        for (int i = 0; i < canvasPainted.length; i++) {
            if (canvasPainted[i]) {
                count++;
            }
        }
        return count;
    }

    // Both ways to die: shot at the front door, or eating the Green Paint.
    public boolean isDead() {
        return gameState.equals(SHOT) || gameState.equals(POISONED);
    }

    public boolean isFrontDoorLocked() {
        return frontDoorLocked;
    }

    public boolean isLightOn() {
        return lightOn;
    }

    public boolean isFamilyInked() {
        return familyInked;
    }

    public boolean isTapePlaying() {
        return tapePlaying;
    }

    public boolean isSafeOpen() {
        return safeOpen;
    }

    public boolean isWomanPaintingDone() {
        return womanPaintingDone;
    }

    // Was this photo-piece hiding spot already searched? ("Pink curtains", "Sink", "Cabinet", "Dollhouse")
    public boolean wasSearched(String objectName) {
        if (objectName.equals("Pink curtains")) {
            return curtainsSearched;
        } else if (objectName.equals("Sink")) {
            return sinkSearched;
        } else if (objectName.equals("Cabinet")) {
            return cabinetSearched;
        } else if (objectName.equals("Dollhouse")) {
            return dollhouseSearched;
        }
        return false;
    }

    public String getDifficulty() {
        return difficulty;
    }

    // Only the three difficulty names are allowed; anything else means Normal.
    private void setDifficulty(String name) {
        difficulty = NORMAL;
        if (name.equals(EASY) || name.equals(HARD)) {
            difficulty = name;
        }
    }

    public int getMoves() {
        return moves;
    }

    public int getMistakes() {
        return mistakes;
    }

    public int getHintsUsed() {
        return hintsUsed;
    }

    public int getSecondsPlayed() {
        return secondsPlayed;
    }

    // Guesses left before the board clears on Hard, or -1 when there is no limit.
    public int getGuessesLeft() {
        if (!difficulty.equals(HARD)) {
            return -1;
        }
        return HARD_GUESS_LIMIT - wordPuzzle.getGuesses().size();
    }

    // The objectives in the order the Objectives tab shows them: current ones first, hidden ones next,
    // done ones at the bottom. SOLVED / UNSOLVED keep only puzzles that are already revealed.
    public ArrayList<Objective> getObjectives(String filter) {
        ArrayList<Objective> current = new ArrayList<Objective>();
        ArrayList<Objective> hidden = new ArrayList<Objective>();
        ArrayList<Objective> done = new ArrayList<Objective>();
        for (Objective objective : objectives) {
            if (passesFilter(objective, filter)) {
                if (!objective.isRevealed()) {
                    hidden.add(objective);
                } else if (objective.isDone()) {
                    done.add(objective);
                } else {
                    current.add(objective);
                }
            }
        }
        ArrayList<Objective> result = new ArrayList<Objective>();
        result.addAll(current);
        result.addAll(hidden);
        result.addAll(done);
        return result;
    }

    private boolean passesFilter(Objective objective, String filter) {
        if (filter.equals(ALL)) {
            return true;
        }
        if (!objective.isPuzzle() || !objective.isRevealed()) {
            return false;
        }
        if (filter.equals(SOLVED)) {
            return objective.isDone();
        }
        return !objective.isDone();
    }

    // Returns the objective with this id, or null if there isn't one.
    public Objective findObjective(int id) {
        for (Objective objective : objectives) {
            if (objective.getId() == id) {
                return objective;
            }
        }
        return null;
    }

    public boolean hasItem(String itemName) {
        for (Item item : inventory) {
            if (item.getName().equals(itemName)) {
                return true;
            }
        }
        return false;
    }

    // The exit buttons for the current room: the front door in room 1, plus every other
    // room you can walk to (D34: jump straight to any open room, not just the next one).
    public ArrayList<String> getExits() {
        ArrayList<String> exits = new ArrayList<String>();
        if (currentRoom == 1) {
            exits.add("Front door");
        }
        for (int number = 1; number <= rooms.size(); number++) {
            if (number != currentRoom && canReach(number)) {
                exits.add("Room " + number);
            }
        }
        return exits;
    }

    // A room can be reached if every door on the way to it is open (doors 2 up to that room).
    private boolean canReach(int roomNumber) {
        for (int door = 2; door <= roomNumber; door++) {
            if (!getRoom(door).getDoorStatus().equals(Room.OPEN)) {
                return false;
            }
        }
        return true;
    }

    // ---------- Actions ----------

    // Looks at an object in this room or an item you carry (the "Look closer" button). Never changes the game,
    // except the first look at the Family painting (D32).
    public String inspect(String name) {
        RoomObject object = getCurrentRoom().findObject(name);
        if (object != null && name.equals("Family painting")) {
            return inspectFamilyPainting(object);
        }
        if (object != null && name.equals("Safe") && safeOpen) {
            return "The safe door hangs open. Whatever was kept here was kept for you.";
        }
        if (object != null) {
            return object.getDescription();
        }
        for (Item item : inventory) {
            if (item.getName().equals(name)) {
                return item.getDescription();
            }
        }
        return "No result";
    }

    // You can walk to any room whose doors are all open, near or far (D34).
    public String moveTo(int roomNumber) {
        if (roomNumber < 1 || roomNumber > rooms.size() || roomNumber == currentRoom) {
            return "You can't get there from here.";
        }
        if (!canReach(roomNumber)) {
            return "That door isn't open.";
        }
        currentRoom = roomNumber;
        return "You walk into " + getCurrentRoom().getName() + ".";
    }

    // The Unlock button. Needs the Master Key and must be used from the room just before the door.
    public String unlockDoor(int doorNumber) {
        if (doorNumber < 2 || doorNumber > rooms.size() || doorNumber != currentRoom + 1) {
            return "There's no door like that here.";
        }
        Room room = getRoom(doorNumber);
        if (room.getDoorStatus().equals(Room.HIDDEN)) {
            return "There's no door like that here.";
        }
        if (room.getDoorStatus().equals(Room.OPEN)) {
            return "Completed";
        }
        if (!hasItem("Master Key")) {
            return "The door is locked. You need a key.";
        }
        room.setDoorStatus(Room.OPEN);
        findObjective(doorNumber).reveal();
        if (doorNumber == 2) {
            frontDoorLocked = true;
            return "Unlocked!" + NEXT_PAGE + FRONT_DOOR_LOCKED + NEXT_PAGE + "The game begins.";
        }
        return UNLOCKED;
    }

    // The Enter key on the word puzzle. Solving it shows door 2 (locked) and puts the Master Key in room 1.
    public String guessWord(String guess) {
        if (wordPuzzle.isSolved()) {
            return "Completed";
        }
        String error = wordPuzzle.submitGuess(guess.toLowerCase());
        if (!error.equals("")) {
            return error;
        }
        if (!wordPuzzle.isSolved()) {
            if (getGuessesLeft() == 0) {
                wordPuzzle.clearGuesses();
                return OUT_OF_GUESSES;
            }
            return "";
        }
        getRoom(2).setDoorStatus(Room.LOCKED);
        getRoom(1).addItem(makeItem("Master Key"));
        findObjective(1).complete();
        return "A door appears!" + NEXT_PAGE + "A key hangs above the lock: \"Master Key\"";
    }

    // The front door button in Room 1. Before door 2 opens, leaving gets you shot.
    // After that it's locked, and it needs both the Master Key and the Heart Key.
    public String useFrontDoor() {
        if (currentRoom != 1) {
            return "The front door is back in Room 1.";
        }
        if (!frontDoorLocked) {
            gameState = SHOT;
            return "You have been shot on sight." + NEXT_PAGE + YOU_DIED;
        }
        if (hasItem("Master Key") && hasItem("Heart Key")) {
            findObjective(6).complete();
            gameState = ESCAPED;
            return "";
        }
        return SECOND_LOCK;
    }

    // Moves an item from the current room into the inventory.
    public String pickUp(String itemName) {
        Room room = getCurrentRoom();
        Item item = room.findItem(itemName);
        if (item == null) {
            return "There's no " + itemName + " here.";
        }
        room.removeItem(itemName);
        inventory.add(item);
        if (itemName.equals("Heart Key")) {
            findObjective(6).reveal();
        }
        return "You picked up the " + itemName + ".";
    }

    // The Use button: uses a carried item on a thing in this room. Each item has its own helper.
    // (Keys aren't used here: doors have their own Unlock button, D26.)
    public String useItemOn(String itemName, String target) {
        if (!hasItem(itemName)) {
            return HANDS_EMPTY;
        }
        if (getCurrentRoom().findObject(target) == null) {
            return "No result";
        }
        if (itemName.equals("Neon Ink and Brush")) {
            return useNeonInk(target);
        }
        if (itemName.equals("Green Paint")) {
            return useGreenPaint(target);
        }
        if (itemName.equals("Cassette tape")) {
            return useCassette(target);
        }
        return "No result";
    }

    // The cassette plays in Room 5's old TV. Using it again stops it. The tape stays in your inventory. (Draft text.)
    private String useCassette(String target) {
        if (!target.equals("TV")) {
            return "No result";
        }
        tapePlaying = !tapePlaying;
        if (tapePlaying) {
            return "You slide the tape into the slot under the screen. The static fades, and a soft lullaby begins to play.";
        }
        return "Click. You press stop, and the tape pops back out.";
    }

    // Room 2 puzzle. Only the woman's painting hides something, and only the first time.
    private String useNeonInk(String target) {
        if (target.equals("Woman's painting")) {
            if (womanPaintingDone) {
                return "Completed";
            }
            womanPaintingDone = true;
            getRoom(3).setDoorStatus(Room.LOCKED);
            findObjective(2).complete();
            return "The neon ink reveals a date: 1989" + NEXT_PAGE + "A door appears!";
        }
        if (target.equals("Family painting")) {
            return inkFamilyPainting();
        }
        if (getCurrentRoom().findObject(target).isPainting()) {
            return "Nothing happened";
        }
        return "No result";
    }

    // Room 3 palette. Only yellow + black (either order) makes Green Paint, and you can carry just one.
    public String mixColors(String first, String second) {
        if (currentRoom != 3) {
            return "The palette is in the Kitchen.";
        }
        if (getPaintedSpotCount() == 3) {
            return "Completed";
        }
        boolean yellowAndBlack = (first.equals("Yellow") && second.equals("Black"))
                || (first.equals("Black") && second.equals("Yellow"));
        if (!yellowAndBlack) {
            return wrongMix(first, second);
        }
        if (hasItem("Green Paint")) {
            return "You already have Green Paint.";
        }
        inventory.add(makeItem("Green Paint"));
        return "Success! Green Paint has been added to your inventory.";
    }

    // A wrong mix. Trying the same pair again (in either order) gets "You've already tried that";
    // each new wrong pair gets more fed up: the first, then "C'mon man.", then "Dude." from then on.
    private String wrongMix(String first, String second) {
        String pair = first + "+" + second;
        if (first.compareTo(second) > 0) {
            pair = second + "+" + first;
        }
        if (triedMixes.contains(pair)) {
            return ALREADY_TRIED;
        }
        triedMixes.add(pair);
        if (triedMixes.size() == 1) {
            return DONT_DO_THAT;
        } else if (triedMixes.size() == 2) {
            return C_MON_MAN;
        }
        return DUDE;
    }

    // The Use button on the Canvas row: paints the first blank spot (the picture isn't visible from that tab).
    private String useGreenPaint(String target) {
        if (!target.equals("Canvas")) {
            return "No result";
        }
        int spot = 0;
        while (spot < canvasPainted.length - 1 && canvasPainted[spot]) {
            spot++;
        }
        String result = paintCanvasSpot("Green Paint", spot);
        if (result.equals("")) {
            return "You painted a spot (" + getPaintedSpotCount() + "/3)";
        }
        return result;
    }

    // Room 3 puzzle: clicking a blank spot on the canvas while holding Green Paint paints it (no message).
    // Spots can be painted in any order; painting the last one shows the memory and door 4.
    // You must be holding the Green Paint (chosen with Hold), not just carrying it.
    public String paintCanvasSpot(String heldItem, int spot) {
        if (currentRoom != 3 || !hasItem("Green Paint") || !heldItem.equals("Green Paint")) {
            return "You can't use this here";
        }
        if (getPaintedSpotCount() == 3) {
            return "Completed";
        }
        if (spot < 0 || spot >= canvasPainted.length || canvasPainted[spot]) {
            return "";
        }
        canvasPainted[spot] = true;
        if (getPaintedSpotCount() < 3) {
            return "";
        }
        getRoom(4).setDoorStatus(Room.LOCKED);
        findObjective(3).complete();
        return "I remember this! We vacationed here growing up!" + NEXT_PAGE + "A door appears!";
    }

    // Room 4 puzzle: put a shape in a hole. The last right shape shows door 5.
    // A right shape that isn't the last one returns "" (no pop-up; the board just redraws).
    public String placeShape(String shape, String hole) {
        if (currentRoom != 4) {
            return "The shape sorter is in the Playroom.";
        }
        if (shapeBoard.isComplete()) {
            return "Completed";
        }
        if (!shapeBoard.placeShape(shape, hole)) {
            return ":( Wrong Shape. Try Again.";
        }
        if (!shapeBoard.isComplete()) {
            return "";
        }
        getRoom(5).setDoorStatus(Room.LOCKED);
        findObjective(4).complete();
        return "What a creative kid" + NEXT_PAGE + "A door appears!";
    }

    // The Eat button. Only Green Paint can be eaten, and it kills you. Nothing else changes,
    // so Continue can put you right back where you were.
    public String eat(String itemName) {
        if (!hasItem(itemName)) {
            return HANDS_EMPTY;
        }
        if (!itemName.equals("Green Paint")) {
            return "You can't eat that.";
        }
        gameState = POISONED;
        return YUMMY + NEXT_PAGE + YOU_DIED;
    }

    // Room 5 puzzle: the Search button. Four spots hide a photo piece, each found only once.
    // Search only works after door 5 opens (objective 5 showing).
    public String search(String objectName) {
        if (!findObjective(5).isRevealed()) {
            return "No result";
        }
        if (getCurrentRoom().findObject(objectName) == null) {
            return "No result";
        }
        if (objectName.equals("Pink curtains") && !curtainsSearched) {
            curtainsSearched = true;
            return givePhotoPiece();
        }
        if (objectName.equals("Sink") && !sinkSearched) {
            sinkSearched = true;
            return givePhotoPiece();
        }
        if (objectName.equals("Cabinet") && !cabinetSearched) {
            cabinetSearched = true;
            return givePhotoPiece();
        }
        if (objectName.equals("Dollhouse") && !dollhouseSearched) {
            dollhouseSearched = true;
            return givePhotoPiece();
        }
        return "Nothing here.";
    }

    // Adds the next numbered piece and updates the counter. The 4th piece finishes the picture.
    private String givePhotoPiece() {
        int number = getPhotoPieceCount() + 1;
        inventory.add(makeItem("Photo Piece " + number));
        updatePictureText();
        String message = "You found a photo piece! (" + number + "/4)";
        if (number < 4) {
            return message;
        }
        finishPicture();
        return message + NEXT_PAGE + "You hear something fall in Room 5.";
    }

    // At 4/4 something appears on Room 5's wall, but it's too dark to see what it is (D32).
    private void finishPicture() {
        hangDarkThing();
        findObjective(5).complete();
        findObjective(8).reveal();
    }

    // The Flip button on Room 5's light switch. After the photo is complete, the light shows
    // the Family painting with the Heart Key hanging from it (D32).
    public String flipLightSwitch() {
        if (currentRoom != 5) {
            return "The light switch is in the Family Room.";
        }
        if (lightOn) {
            return "Completed";
        }
        if (getRoom(5).findObject("???") == null) {
            return "Click. Nothing happens.";
        }
        lightOn = true;
        findObjective(8).complete();
        showFamilyPainting();
        return LAMP_ON;
    }

    // The one time Inspect changes the game: the first look at the Family painting shows the date
    // and the Heart Key hanging from the frame (D32).
    private String inspectFamilyPainting(RoomObject painting) {
        if (paintingInspected) {
            return painting.getDescription();
        }
        paintingInspected = true;
        getRoom(5).addItem(makeItem("Heart Key"));
        return painting.getDescription() + NEXT_PAGE + "A little heart-shaped key hangs from the frame.";
    }

    // ---------- The easter egg (game details, Part 6) ----------

    // Neon ink on the Family painting: handprints glow, and the date glows as a six-digit code.
    // The secret objective appears. (Draft text.)
    private String inkFamilyPainting() {
        if (familyInked) {
            return "Completed";
        }
        familyInked = true;
        findObjective(7).reveal();
        return "The neon ink glows across the painting. Tiny handprints appear all around the dog."
                + NEXT_PAGE + "Under the date, glowing numbers appear: 05 08 89. It looks like a code.";
    }

    // The safe's keypad in Room 1 (its "Enter code" button). Guessing the code early works too.
    // Inside: three keepsakes to pick up. (Draft text.)
    public String enterSafeCode(String code) {
        if (currentRoom != 1) {
            return "The safe is in the Library.";
        }
        if (safeOpen) {
            return "Completed";
        }
        if (!code.equals(SAFE_CODE)) {
            return WRONG_CODE;
        }
        safeOpen = true;
        Room library = getRoom(1);
        library.addItem(makeItem("Birthday card"));
        library.addItem(makeItem("Cassette tape"));
        library.addItem(makeItem("Letter from Mom"));
        findObjective(7).reveal();
        findObjective(7).complete();
        return "Beep beep beep. Click! The safe door swings open."
                + NEXT_PAGE + "Inside the safe: a birthday card, a cassette tape, and a folded letter.";
    }

    // ---------- Hints ----------

    // Works out what the player should do next, from the state of the game. (Not from the objectives:
    // between puzzles, like right after the Wordle, no objective is "current".)
    public String getHintStep() {
        if (!wordPuzzle.isSolved()) {
            return HintBook.WORDLE;
        }
        if (!hasItem("Master Key")) {
            return HintBook.MASTER_KEY;
        }
        if (isDoorLocked(2) || isDoorLocked(3) || isDoorLocked(4) || isDoorLocked(5)) {
            return HintBook.DOOR;
        }
        if (!womanPaintingDone) {
            if (!hasItem("Neon Ink and Brush")) {
                return HintBook.INK;
            }
            return HintBook.NEON;
        }
        return getLaterHintStep();
    }

    private String getLaterHintStep() {
        if (getPaintedSpotCount() < 3) {
            // The canvas hints only make sense once you're standing in the Kitchen.
            if (currentRoom != 3) {
                return HintBook.KITCHEN;
            }
            if (!hasItem("Green Paint")) {
                return HintBook.MIX;
            }
            return HintBook.PAINT;
        }
        if (!shapeBoard.isComplete()) {
            return HintBook.SHAPES;
        }
        if (getPhotoPieceCount() < 4) {
            return HintBook.PHOTOS;
        }
        if (!lightOn) {
            return HintBook.LIGHT;
        }
        if (!paintingInspected) {
            return HintBook.PAINTING;
        }
        if (familyInked && !safeOpen) {
            return HintBook.SAFE;
        }
        if (!hasItem("Heart Key")) {
            return HintBook.HEART_KEY;
        }
        if (!findObjective(6).isDone()) {
            return HintBook.ESCAPE;
        }
        return HintBook.DONE;
    }

    private boolean isDoorLocked(int doorNumber) {
        return getRoom(doorNumber).getDoorStatus().equals(Room.LOCKED);
    }

    // How many hints per step this difficulty allows: Easy all 3, Normal 2 (never the full answer), Hard none.
    public int getHintLimit() {
        if (difficulty.equals(EASY)) {
            return 3;
        }
        if (difficulty.equals(HARD)) {
            return 0;
        }
        return 2;
    }

    // The Hint button. Each press on the same step gives the next, clearer hint, up to the difficulty's limit.
    // Asking again at the limit repeats the last hint and doesn't count as a new one.
    public String getHint() {
        if (getHintLimit() == 0) {
            return "No hints on Hard. You've got this.";
        }
        String step = getHintStep();
        if (!step.equals(hintStep)) {
            hintStep = step;
            hintTier = 0;
        }
        if (hintTier < getHintLimit()) {
            hintTier++;
            hintsUsed++;
        }
        return HINT_PREFIX + HintBook.hintsFor(step)[hintTier - 1];
    }

    // ---------- Stats ----------

    // Every button reply passes through here (GameWindow.showResult): one move, plus a mistake if it didn't work.
    public void recordResult(String message) {
        moves++;
        if (isMistake(message)) {
            mistakes++;
        }
    }

    // Called once a second by the window's clock. Only counts while playing (not after escaping).
    public void tickSecond() {
        if (gameState.equals(PLAYING)) {
            secondsPlayed++;
        }
    }

    // Seconds as minutes:seconds, e.g. 754 -> "12:34". Over an hour: "1:02:34".
    public static String formatTime(int seconds) {
        int hours = seconds / 3600;
        int minutes = seconds / 60 % 60;
        String text = twoDigits(minutes) + ":" + twoDigits(seconds % 60);
        if (hours > 0) {
            return hours + ":" + text;
        }
        return text;
    }

    private static String twoDigits(int number) {
        if (number < 10) {
            return "0" + number;
        }
        return "" + number;
    }

    // The rows of the stats screen after the ending, each "label|value". Mistakes still count toward
    // the title (getRating), but aren't shown. (Draft text.)
    public ArrayList<String> getStatsRows() {
        String secret = "Not yet...";
        if (safeOpen) {
            secret = "Yes! You opened the safe.";
        }
        ArrayList<String> rows = new ArrayList<String>();
        rows.add("Difficulty|" + difficulty);
        rows.add("Time|" + formatTime(secondsPlayed));
        rows.add("Moves|" + moves);
        rows.add("Hints used|" + hintsUsed);
        rows.add("Secret found|" + secret);
        return rows;
    }

    // A title for the stats screen, from how cleanly you played. (Draft text.)
    public String getRating() {
        if (hintsUsed == 0 && mistakes <= 5) {
            if (difficulty.equals(HARD)) {
                return "Keeper of Every Color";
            }
            return "Sharp Eye";
        }
        if (hintsUsed <= 3 && mistakes <= 15) {
            return "Memory Painter";
        }
        return "Wandering Dreamer";
    }

    // Counts the "Photo Piece ..." items you carry.
    public int getPhotoPieceCount() {
        int count = 0;
        for (Item item : inventory) {
            if (item.getName().startsWith("Photo Piece")) {
                count++;
            }
        }
        return count;
    }

    // The counter in objective 5's text, e.g. "Complete the picture 2/4".
    private void updatePictureText() {
        findObjective(5).setText("Complete the picture " + getPhotoPieceCount() + "/4");
    }

    // At 4/4 photo pieces: a dark "???" appears on Room 5's wall.
    private void hangDarkThing() {
        getRoom(5).addObject(new RoomObject("???", "Something hangs on the wall, but it's too dark to see.", false));
    }

    // When the light comes on, the "???" turns out to be the Family painting.
    private void showFamilyPainting() {
        Room familiar = getRoom(5);
        familiar.removeObject("???");
        familiar.addObject(new RoomObject("Family painting", "A painting of a woman, your dad, a child and a dog. There are birthday hats stickered onto the painting. In the corner, a date: May 8th, 1993.", true));
    }

    // Makes an item from its name. Every item is made here, so a save file only needs to store names.
    private Item makeItem(String name) {
        if (name.equals("Master Key")) {
            return new Item(name, "A heavy brass key. It opens every inside door.");
        }
        if (name.equals("Neon Ink and Brush")) {
            return new Item(name, "A jar of glowing neon ink and a small brush.");
        }
        if (name.equals("Green Paint")) {
            return new Item(name, "A little pot of green paint. It smells like lime.");
        }
        if (name.equals("Heart Key")) {
            return new Item(name, "A small gold key shaped like a heart.");
        }
        return makeSecretItem(name);
    }

    // The easter egg's items (draft text). Anything else is a photo piece.
    private Item makeSecretItem(String name) {
        if (name.equals("Birthday card")) {
            return new Item(name, "A pink card with a glittery 4 on the front. Inside: \"Happy birthday, my sweet girl. I love you more than all the colors. Love, Mom\"");
        }
        if (name.equals("Cassette tape")) {
            return new Item(name, "A cassette labeled \"Lullabies\" in round, loopy handwriting. You can almost hear it.");
        }
        if (name.equals("Letter from Mom")) {
            return new Item(name, "\"If you found this, you remembered. Everything in this house is yours. It always was.\"");
        }
        return new Item(name, "A torn piece of an old family photo.");   // "Photo Piece 1" to "Photo Piece 4"
    }

    // Continue: back to playing, with the room, items and puzzles just as they were.
    // Works after a death, and after escaping so the player can look around the house again.
    public void revive() {
        if (isDead() || gameState.equals(ESCAPED)) {
            gameState = PLAYING;
        }
    }

    // ---------- Saving (format in docs/03-class-design.md) ----------

    // The whole game as lines of text, one fact per line, fields split by "|".
    public ArrayList<String> toSaveLines() {
        ArrayList<String> lines = new ArrayList<String>();
        lines.add("ROOM|" + currentRoom);
        lines.add("STATE|" + gameState);
        lines.add("DIFF|" + difficulty);
        lines.add("STATS|" + moves + "|" + mistakes + "|" + hintsUsed + "|" + secondsPlayed);
        if (!hintStep.equals("")) {
            lines.add("HINT|" + hintStep + "|" + hintTier);
        }
        for (Room room : rooms) {
            lines.add("DOOR|" + room.getNumber() + "|" + room.getDoorStatus());
            for (Item item : room.getItems()) {
                lines.add("ROOMITEM|" + room.getNumber() + "|" + item.getName());
            }
        }
        for (Item item : inventory) {
            lines.add("INV|" + item.getName());
        }
        for (String guess : wordPuzzle.getGuesses()) {
            lines.add("GUESS|" + guess);
        }
        lines.add("CANVAS|" + canvasPainted[0] + "|" + canvasPainted[1] + "|" + canvasPainted[2]);
        for (String pair : triedMixes) {
            lines.add("MIX|" + pair);
        }
        for (String shape : ShapeBoard.SHAPES) {
            if (shapeBoard.isPlaced(shape)) {
                lines.add("SHAPE|" + shape);
            }
        }
        addFlagLines(lines);
        for (Objective objective : objectives) {
            lines.add("OBJ|" + objective.getId() + "|" + objective.isRevealed() + "|" + objective.isDone());
        }
        return lines;
    }

    private void addFlagLines(ArrayList<String> lines) {
        lines.add("FLAG|frontDoorLocked|" + frontDoorLocked);
        lines.add("FLAG|womanPaintingDone|" + womanPaintingDone);
        lines.add("FLAG|curtainsSearched|" + curtainsSearched);
        lines.add("FLAG|sinkSearched|" + sinkSearched);
        lines.add("FLAG|cabinetSearched|" + cabinetSearched);
        lines.add("FLAG|dollhouseSearched|" + dollhouseSearched);
        lines.add("FLAG|lightOn|" + lightOn);
        lines.add("FLAG|paintingInspected|" + paintingInspected);
        lines.add("FLAG|familyInked|" + familyInked);
        lines.add("FLAG|safeOpen|" + safeOpen);
        lines.add("FLAG|tapePlaying|" + tapePlaying);
    }

    // Makes this brand-new House match the saved lines. Items lying in rooms are all listed in the
    // file, so the new-game items are cleared first. Room 5's wall and the photo counter aren't
    // saved: they are worked out again from the saved objective and light switch.
    public void applySaveLines(ArrayList<String> lines) {
        for (Room room : rooms) {
            room.clearItems();
        }
        for (String line : lines) {
            // BEYOND CSC110: split takes a "regular expression", where | has a special meaning, so "\\|" means a plain |.
            applySaveLine(line.split("\\|"));
        }
        // A save from before the word puzzle became REVEAL: it was solved, so it stays solved.
        if (findObjective(1).isDone() && !wordPuzzle.isSolved()) {
            wordPuzzle.addSavedGuess(WordPuzzle.ANSWER);
        }
        if (findObjective(5).isDone()) {
            hangDarkThing();
        }
        if (lightOn) {
            showFamilyPainting();
        }
        updatePictureText();
    }

    // One saved line, already split into its fields. parts[0] says what kind of line it is.
    private void applySaveLine(String[] parts) {
        String kind = parts[0];
        if (kind.equals("ROOM")) {
            currentRoom = Integer.parseInt(parts[1]);
        } else if (kind.equals("STATE")) {
            gameState = parts[1];
        } else if (kind.equals("DOOR")) {
            getRoom(Integer.parseInt(parts[1])).setDoorStatus(parts[2]);
        } else if (kind.equals("ROOMITEM") && !parts[2].equals(OLD_SILVER_KEY)) {
            getRoom(Integer.parseInt(parts[1])).addItem(makeItem(parts[2]));
        } else if (kind.equals("INV") && !parts[1].equals(OLD_SILVER_KEY)) {
            inventory.add(makeItem(parts[1]));
        } else if (kind.equals("GUESS")) {
            wordPuzzle.addSavedGuess(parts[1]);
        } else if (kind.equals("CANVAS")) {
            for (int spot = 0; spot < canvasPainted.length; spot++) {
                canvasPainted[spot] = parts[spot + 1].equals("true");
            }
        } else if (kind.equals("MIX")) {
            triedMixes.add(parts[1]);
        } else if (kind.equals("SHAPE")) {
            shapeBoard.placeShape(parts[1], parts[1]);
        } else if (kind.equals("FLAG")) {
            setFlag(parts[1], parts[2].equals("true"));
        } else if (kind.equals("OBJ")) {
            applyObjectiveLine(parts);
        } else if (kind.equals("DIFF")) {
            setDifficulty(parts[1]);
        } else if (kind.equals("STATS")) {
            applyStatsLine(parts);
        } else if (kind.equals("HINT")) {
            hintStep = parts[1];
            hintTier = Integer.parseInt(parts[2]);
        }
    }

    private void setFlag(String name, boolean value) {
        if (name.equals("frontDoorLocked")) {
            frontDoorLocked = value;
        } else if (name.equals("womanPaintingDone")) {
            womanPaintingDone = value;
        } else if (name.equals("curtainsSearched")) {
            curtainsSearched = value;
        } else if (name.equals("sinkSearched")) {
            sinkSearched = value;
        } else if (name.equals("cabinetSearched")) {
            cabinetSearched = value;
        } else if (name.equals("dollhouseSearched")) {
            dollhouseSearched = value;
        } else if (name.equals("lightOn")) {
            lightOn = value;
        } else if (name.equals("paintingInspected")) {
            paintingInspected = value;
        } else if (name.equals("familyInked")) {
            familyInked = value;
        } else if (name.equals("safeOpen")) {
            safeOpen = value;
        } else if (name.equals("tapePlaying")) {
            tapePlaying = value;
        }
    }

    // STATS|moves|mistakes|hintsUsed|secondsPlayed
    private void applyStatsLine(String[] parts) {
        moves = Integer.parseInt(parts[1]);
        mistakes = Integer.parseInt(parts[2]);
        hintsUsed = Integer.parseInt(parts[3]);
        secondsPlayed = Integer.parseInt(parts[4]);
    }

    // OBJ|id|revealed|done. Objectives only ever move forward, so only "true" needs doing.
    private void applyObjectiveLine(String[] parts) {
        Objective objective = findObjective(Integer.parseInt(parts[1]));
        if (objective == null) {
            return;
        }
        if (parts[2].equals("true")) {
            objective.reveal();
        }
        if (parts[3].equals("true")) {
            objective.complete();
        }
    }
}
