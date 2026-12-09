# Class Design (Data Design)
<!-- Filled with /class-design on Nov 30. Keep this TRUE as the code changes: Claude reads it before every feature. -->

## Big picture
`House` is the manager: it owns the rooms, the inventory, the objectives, the found clues, the two puzzle objects and
every world flag, and it checks every rule. The UI never changes the game directly. A button calls one `House` method,
that method returns a message `String`, the UI shows it in a pop-up, then `SaveFile` saves. **If a value lives in
`House`, it is saved. If it lives only in a UI panel (a half-typed guess, a first color pick), it is temporary** (D20).

## Class diagram
```mermaid
classDiagram
    class House {
        -ArrayList~Room~ rooms
        -ArrayList~Item~ inventory
        -ArrayList~Objective~ objectives
        -ArrayList~String~ foundClues
        -int currentRoom
        -String gameState
        -boolean frontDoorLocked
        -WordPuzzle wordPuzzle
        -ShapeBoard shapeBoard
        +moveTo(int) String
        +unlockDoor(int) String
        +pickUp(String) String
        +useItemOn(String, String) String
        +eat(String) String
        +revive() void
        +guessWord(String) String
        +mixColors(String, String) String
        +placeShape(String, String) String
        +search(String) String
        +inspect(String) String
        +flipLightSwitch() String
        +useFrontDoor() String
        +toSaveLines() ArrayList~String~
        +applySaveLines(ArrayList~String~)
    }
    class Room {
        -int number
        -String name
        -String description
        -String doorStatus
        -ArrayList~RoomObject~ objects
        -ArrayList~Item~ items
    }
    class RoomObject {
        -String name
        -String description
        -boolean painting
    }
    class Item {
        -String name
        -String description
    }
    class Objective {
        -int id
        -String text
        -String placeholder
        -boolean puzzle
        -boolean revealed
        -boolean done
    }
    class WordPuzzle {
        -ArrayList~String~ guesses
        +submitGuess(String) String
        +colorLetters(String) String
        +isLetterBlocked(char) boolean
    }
    class ShapeBoard {
        -boolean[] placed
        +placeShape(String, String) boolean
        +isComplete() boolean
    }
    class SaveFile {
        +save(House, String)$
        +load(String)$ House
    }
    House "1" *-- "5" Room
    House "1" *-- "*" Item : inventory
    House "1" *-- "*" Objective
    House "1" *-- "1" WordPuzzle
    House "1" *-- "1" ShapeBoard
    Room "1" *-- "*" RoomObject
    Room "1" *-- "*" Item : lying here
    SaveFile ..> House : reads / writes
    GameWindow --> House : calls methods
    GameWindow ..> SaveFile : after each action
```

## Classes
Model classes never import Swing.

### `Item` (model)
**Responsibility:** One thing the player can carry. Items are infinite use, so an item never changes after it's made.

| Fields (all private) | Type | Meaning |
|---|---|---|
| `name` | `String` | Unique name, e.g. `"Master Key"`, `"Photo Piece 3"` (the save file refers to items by name) |
| `description` | `String` | Shown when inspected in the Inventory |

| Method | Purpose |
|---|---|
| `Item(String name, String description)` constructor | Makes the item |
| `getName()`, `getDescription()` | Getters (no setters) |
| `toString()` | Returns the name (for the Inventory list) |

**CSC110 concepts shown:** class, private fields, constructor, getters, `toString`.

### `RoomObject` (model)
**Responsibility:** Something that stays in a room and can be inspected or have an item used on it (curtains, paintings, sink, canvas, dollhouse, light switch).

| Fields (all private) | Type | Meaning |
|---|---|---|
| `name` | `String` | e.g. `"Pink curtains"`, `"Woman's painting"` |
| `description` | `String` | The short inspect text |
| `painting` | `boolean` | True for paintings, so neon ink on it says "Nothing happened" instead of "No result" |

| Method | Purpose |
|---|---|
| `RoomObject(String name, String description, boolean painting)` constructor | Makes it |
| `getName()`, `getDescription()`, `isPainting()` | Getters |

**CSC110 concepts shown:** class, `boolean` field, getters.

### `Room` (model)
**Responsibility:** One room: what it looks like, its room objects, the items lying in it, and the status of the door that leads **into** it.

| Fields (all private) | Type | Meaning |
|---|---|---|
| `number` | `int` | 1–5 |
| `name` | `String` | e.g. `"The Kitchen"` |
| `description` | `String` | Shown at the top of the room panel |
| `doorStatus` | `String` | `HIDDEN`, `LOCKED`, or `OPEN` (room 1's is always `OPEN`) |
| `objects` | `ArrayList<RoomObject>` | What can be inspected here |
| `items` | `ArrayList<Item>` | Items lying here that can be picked up |

Constants: `public static final String HIDDEN = "Hidden", LOCKED = "Locked", OPEN = "Open";`

| Method | Purpose |
|---|---|
| `Room(int number, String name, String description)` constructor | Empty room, door `HIDDEN` |
| getters for every field | |
| `setDoorStatus(String status)` | Only accepts the 3 constants (D14) |
| `addObject(RoomObject o)`, `findObject(String name)` | Build the room / look one up by name (`null` if missing) |
| `removeObject(String name)` | Only for Room 5's "???" when the light comes on (D32) |
| `addItem(Item i)`, `removeItem(String name)`, `findItem(String name)` | Items appearing / being picked up |
| `clearItems()` | Used only when loading a save |

**CSC110 concepts shown:** `ArrayList` of objects, for-each search loop, validating setter, `String` constants.

### `Objective` (model)
**Responsibility:** One line on the Objectives tab.

| Fields (all private) | Type | Meaning |
|---|---|---|
| `id` | `int` | 1–8, a fixed label (8 was added later, so the list order, not the id, is the story order) |
| `text` | `String` | e.g. `"Mix mix mix"` |
| `placeholder` | `String` | Shown while hidden, e.g. `"Room 3 puzzle"` |
| `puzzle` | `boolean` | Counts for the All / Solved / Unsolved filter (D9) |
| `revealed`, `done` | `boolean` | Progress |

| Method | Purpose |
|---|---|
| `Objective(int id, String text, String placeholder, boolean puzzle)` constructor | Starts hidden, not done |
| getters | |
| `reveal()`, `complete()` | One-way changes (no "un-done") |
| `setText(String text)` | Only used for the photo counter ("Complete the picture 2/4") |
| `getDisplayText()` | Returns `text` if revealed, otherwise `placeholder` |

The objectives, built in `House`'s constructor:

| id | Text | Puzzle? | Revealed when | Done when |
|---|---|---|---|---|
| 1 | Solve the Wordle | yes | New game | Word guessed |
| 2 | Use the ink | yes | Door 2 opened | Neon ink on the woman's painting |
| 3 | Mix mix mix | yes | Door 3 opened | Canvas painted (all 3 spots) |
| 4 | Sort the blocks | yes | Door 4 opened | All 6 shapes placed |
| 5 | Complete the picture 0/4 | yes | Door 5 opened | 4th piece found |
| 8 | Investigate the noise | no | 4th photo piece ("You hear something fall in Room 5") | Light switch flipped on |
| 6 | Escape the house *(OK for now, may change)* | no | Heart Key picked up | Front door opened |
| 7 | *(Easter egg text, TBD)* | no | Easter egg only (always shows as a dark "???" placeholder until then) | Not needed to win |

**CSC110 concepts shown:** booleans as state, method that picks between two values with `if/else`.

### `WordPuzzle` (model)
**Responsibility:** The room 1 three-letter word puzzle. It checks guesses, colors letters, and blocks gray letters (D13).
Its only saved state is the list of past guesses. Blocked letters are re-calculated from that list, so they can never disagree with it.

| Fields (all private) | Type | Meaning |
|---|---|---|
| `ANSWER` | `static final String` | `"key"` |
| `WORDS` | `static final String[]` | ~150 real 3-letter words, including "key" (D18) |
| `guesses` | `ArrayList<String>` | Every accepted guess, in order |

| Method | Purpose |
|---|---|
| `WordPuzzle()` constructor | No guesses yet |
| `checkGuess(String guess)` | Returns an error message, or `""` if OK: not 3 letters / not a real word / uses blocked letter `x` |
| `submitGuess(String guess)` | Checks it; if OK, adds it to `guesses`. Returns the error or `""` |
| `colorLetters(String guess)` | Returns 3 letters of `G` (green), `Y` (yellow), `X` (gray), e.g. `"kek"` → `"GGX"` |
| `getLetterColor(char c)` | Best color the letter has had in any guess (green > yellow > gray), or a space if never guessed. Colors the keyboard (D23) |
| `isLetterBlocked(char c)` | Gray in some guess and never green/yellow in any guess |
| `isSolved()` | Last guess equals `ANSWER` |
| `getGuesses()` | For the UI board and for saving |
| `addSavedGuess(String guess)` | Used only when loading |

**CSC110 concepts shown:** arrays, `ArrayList`, nested loops over characters, `charAt`, `static final` constants, methods that return `String`/`boolean`.

### `ShapeBoard` (model)
**Responsibility:** The room 4 shape sorter. Six shapes, six holes, one right hole each (D11, D16).

| Fields (all private) | Type | Meaning |
|---|---|---|
| `SHAPES` | `static final String[]` | `{"Circle", "Square", "Star", "Heart", "Triangle", "Trapezoid"}` |
| `placed` | `boolean[]` | `placed[i]` is true once `SHAPES[i]` is in its hole |

| Method | Purpose |
|---|---|
| `ShapeBoard()` constructor | Nothing placed |
| `placeShape(String shape, String hole)` | True and marks it placed if the shape matches the hole; false if wrong |
| `isPlaced(String shape)` | For drawing and saving |
| `isComplete()` | All 6 placed |

**CSC110 concepts shown:** parallel arrays (`SHAPES` and `placed`), loop to find an index, `boolean[]`.

### `House` (manager)
**Responsibility:** The whole game. It owns all the objects above, checks every rule, and changes the world. Each action returns the message to show the player.

| Fields (all private) | Type | Meaning |
|---|---|---|
| `rooms` | `ArrayList<Room>` | Rooms 1–5 (index 0 = room 1) |
| `inventory` | `ArrayList<Item>` | Items carried |
| `objectives` | `ArrayList<Objective>` | The 8 above |
| `foundClues` | `ArrayList<String>` | e.g. `"1989: glowing in neon ink across the woman's painting"` |
| `currentRoom` | `int` | 1–5 |
| `gameState` | `String` | `PLAYING`, `SHOT`, `POISONED` (ate the Green Paint, D30), or `ESCAPED`. The UI checks it after each action to switch screens |
| `frontDoorLocked` | `boolean` | False until door 2 opens |
| `wordPuzzle` | `WordPuzzle` | Room 1 |
| `womanPaintingDone` | `boolean` | Room 2 solved |
| `canvasPainted` | `boolean[3]` | Which canvas spots are green (0 grass, 1 left shrub, 2 right shrub), saved mid-way (D17, D31) |
| `shapeBoard` | `ShapeBoard` | Room 4 |
| `curtainsSearched`, `sinkSearched`, `cabinetSearched`, `dollhouseSearched` | `boolean` | Each photo piece given once |
| `lightOn` | `boolean` | Room 5's light, turned on with the Flip button after 4/4 (D32) |
| `paintingInspected` | `boolean` | True after the first look at the Family painting, which shows the Heart Key (D32) |

| Method | Purpose |
|---|---|
| `House()` constructor | Builds a brand-new game: 5 rooms with their objects, Neon Ink and Brush on room 2's shelf, objective 1 revealed |
| `getCurrentRoom()`, `getRoom(int)`, `getRoomCount()`, `findObjective(int id)`, `getInventory()`, `isFrontDoorLocked()`, `getFoundClues()`, `getGameState()`, `getWordPuzzle()`, `getShapeBoard()`, `isCanvasSpotPainted(int)`, `getPaintedSpotCount()` | Getters for the UI |
| `getExits()` | `ArrayList<String>` of exit buttons: every other room whose doors are all `OPEN` (helper `canReach`, D34), `"Front door"` in room 1 |
| `getObjectives(String filter)` | `ALL` / `SOLVED` / `UNSOLVED`, in display order: current one first, hidden next, done at the bottom |
| `hasItem(String name)` | Loops over the inventory |
| `getPhotoPieceCount()` | Counts "Photo Piece" items in the inventory |
| `inspect(String objectName)` | Returns the description. Changes nothing, no save. **One exception:** the first look at the Family painting (helper `inspectFamilyPainting`) adds the Heart Key to room 5 and the May 10th 1989 clue, so that one inspect must save (D32) |
| `moveTo(int roomNumber)` | Moves to any room whose doors on the way are all `OPEN`, near or far (D34) |
| `unlockDoor(int doorNumber)` | The **Unlock** button in the Navigation box (D26). Only from the room just before that door. Needs the Master Key in the inventory; sets the door `OPEN`, reveals that room's objective; door 2 also locks the front door (D22) |
| `pickUp(String itemName)` | Room → inventory |
| `useItemOn(String itemName, String target)` | The big one. Sends the work to a helper: `useNeonInk`, `useGreenPaint` (doors use `unlockDoor` instead) |
| `guessWord(String guess)` | Passes to `wordPuzzle`. On solve: door 2 `LOCKED`, Master Key added to room 1, objective 1 done |
| `mixColors(String first, String second)` | Yellow + black (either order) → Green Paint in inventory. Anything else → the funny error (D19) |
| `paintCanvasSpot(String heldItem, int spot)` | Needs Green Paint in room 3, and you must be **holding** it (Hold button). Paints one blank spot (no message). Last spot: clue, door 4 `LOCKED`, objective 3 done (D31) |
| `eat(String itemName)` | Only Green Paint can be eaten → `gameState = POISONED` (D30). Nothing else changes |
| `isDead()`, `revive()` | Dead = `SHOT` or `POISONED`. `revive()` sets `PLAYING` again for Continue after a death or after escaping; the room, items and puzzles stay the same (D30, D36) |
| `placeShape(String shape, String hole)` | Only in room 4. Passes to `shapeBoard`. Wrong → ":( Wrong Shape. Try Again." Right but not last → `""` (no pop-up). Last → "What a creative kid", door 5 `LOCKED`, objective 4 done. Already complete → "Completed" |
| `search(String objectName)` | Photo pieces. Works only once objective 5 is revealed, on an object in the current room. Each find adds "Photo Piece n" to the inventory and updates the objective text to n/4 (helper `givePhotoPiece`). Any object without a piece, or already searched → "Nothing here.", no change. At 4/4 (helper `finishPicture`), objective 5 is done and a dark **"???"** object appears in room 5 (D32) |
| `flipLightSwitch()` | The **Flip** button on Room 5's light switch. Before 4/4: "Click. Nothing happens." After 4/4: "Click! The lamp flickers on.", removes "???" and adds the **Family painting**. Again → "Completed" (D32) |
| `useFrontDoor()` | Unlocked → `gameState = SHOT`. Locked + both keys → `ESCAPED`. Locked otherwise → "second lock" message |
| `toSaveLines()` | Turns the whole game into lines of text (see below) |
| `applySaveLines(ArrayList<String> lines)` | Sets a fresh `House` to match saved lines |

"Try again" after being shot doesn't need a `House` method. The UI just makes a `new House()` (D12).

**CSC110 concepts shown:** `ArrayList`s of objects, objects holding other objects, `if/else` chains, `&&` / `||`, counters, `String` constants, helper methods.

### `SaveFile` (file store)
**Responsibility:** Only reads and writes `data/save.txt`. All the "what goes in a line" logic is in `House.toSaveLines()` / `applySaveLines()`, so a save/load round trip can be tested without touching a file.

| Method | Purpose |
|---|---|
| `static void save(House house, String path)` | Writes `house.toSaveLines()`, one per line |
| `static House load(String path)` | Reads the lines, makes a `new House()`, calls `applySaveLines`. Returns `null` if the file is missing |
| `static boolean exists(String path)` | Start screen shows **Continue** only if a save exists |

**CSC110 concepts shown:** `static` methods, `ArrayList<String>`. File I/O and try/catch are `// BEYOND CSC110:`.

### UI classes (Swing, all `// BEYOND CSC110:`)
| Class | Job |
|---|---|
| `Main` | Starts `GameWindow` |
| `GameWindow` (JFrame) | Holds the `House` and the held item name (`heldItem`, set by Hold, D35), switches screens (start → story → game), runs `SaveFile.save` in `showResult` after every action (inspect too, D36) and on New Game / Load sample, shows pop-ups |
| `StartPanel` | New Game / Continue / Load sample. Continue is greyed out until `data/save.txt` exists (D36) |
| `StoryPanel` | One reusable "click to continue" text screen for the intro, "shot on sight", and the ending |
| `RoomPanel` | Left side: room name + description, then two tabs: **In this room** (a light-teal **Holding:** bar, only while holding something, D35; Inspect + Use buttons per room object; Pick up button per item) and **Room Puzzle** (D26) |
| `TabStyle` | Static helper: keeps tabs in one fixed row, colors the open tab (teal, bold white text) on both tab bars, and styles both Holding bars (`makeHoldingBar`) |
| `NavigationPanel` | Right side, always visible above the tabs: a map of the front door + rooms 1–5. Unopened rooms show "???", the current room is bold, rows get Leave / Unlock / Go buttons; "Front Door: Locked" once it locks (D26) |
| `SidePanel` | The 3 tabs: **Objectives** (All / Solved / Unsolved filter; current one has ▶ and a gold box, hidden dark, done with a check mark at the bottom), **Found clues**, **Inventory** (Holding line + Eat button; Hold + Look per item, D35) |
| `MessageDialog` (JDialog) | One pop-up that shows a message page by page; pages are split at `House.NEXT_PAGE` (D27) |
| `WordPuzzlePanel` | On-screen keyboard (ENTER / DEL) and laptop keys + colored letter board, inside the Room Puzzle tab (D23). The typed guess lives here until Enter |
| `PalettePanel` | The 4 color buttons. The first pick lives here until the second |
| `CanvasPanel` | Room 3's drawn canvas under the palette. Works out which spot was clicked and calls `paintCanvasSpot(spot)`; draws painted spots green (D31) |
| `ShapeBoardPanel` | Room 4, drawn: the 6 loose shapes on top, a wooden board below with the holes in a fixed mixed-up order (`HOLE_ORDER`). Click a shape (blue box = picked up; lives only here, D20), then a hole. Placed shapes leave the top row and fill their hole in color |

## Where the rules live
| Rule | Class.method |
|---|---|
| Guess must be 3 letters, a real word, no blocked letters | `WordPuzzle.checkGuess` |
| Green / yellow / gray coloring | `WordPuzzle.colorLetters` |
| A door appears only after that room's puzzle | `House.guessWord`, `useNeonInk`, `useGreenPaint`, `placeShape` (each sets the next door to `LOCKED`) |
| Master Key opens doors 2–5 | `House.unlockDoor` |
| Opening door 2 locks the front door | `House.unlockDoor` |
| Can only walk through `OPEN` doors | `House.moveTo` |
| Front door: shot / second lock / escape | `House.useFrontDoor` |
| Ink on the woman's painting → 1989 + door 3; other paintings "Nothing happened"; non-paintings "No result" | `House.useNeonInk` |
| Only yellow + black makes green | `House.mixColors` |
| Canvas needs all 3 spots painted with Green Paint (any order, no double counting) | `House.paintCanvasSpot` |
| Right shape in the right hole | `ShapeBoard.placeShape` |
| Photo spots searchable only after objective 5 (the UI shows Search on every object only then, D21); each piece once | `House.search` |
| 4/4 pieces → painting, May 10th 1989, Heart Key | `House.search` |
| Solved puzzles say "Completed" and give nothing | Each action method checks its solved flag first |
| Inspecting never changes anything | `House.inspect` (changes no fields) |
| Objective order and filter | `House.getObjectives` |

## Save file format
`data/save.txt` (and `data/sample-save.txt`). One fact per line. The first field says what kind of line it is.
Lines missing from the file mean "still the new-game value".

```
ROOM|3
STATE|Playing
FLAG|frontDoorLocked|true
DOOR|2|Open
DOOR|3|Open
DOOR|4|Hidden
INV|Master Key
INV|Neon Ink and Brush
ROOMITEM|5|Heart Key
GUESS|cat
GUESS|key
FLAG|womanPaintingDone|true
CANVAS|true|false|false
SHAPE|Star
FLAG|curtainsSearched|true
FLAG|lightOn|true
FLAG|paintingInspected|true
CLUE|1989: glowing in neon ink across the woman's painting
OBJ|2|true|true
OBJ|3|true|false
```
`ROOMITEM` lines list every item still lying in a room, so loading first clears all rooms' items and then puts these back.
Every true/false world field is a `FLAG|name|value` line (written every time, true or false). Room 5's "???" / Family painting and the "n/4" photo counter are not saved; `applySaveLines` works them out again from objective 5 and `lightOn`. Items are saved by name only: `House.makeItem(name)` gives each one its description.
