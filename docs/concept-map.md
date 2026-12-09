# Concept Map
<!-- Filled by /final-writeup (Part 1). Mark your top 3 with ⭐ for the slides. -->

## CSC110 concepts in my code
| Concept | Where (File → method) | How it's used here |
|---|---|---|
| Classes & objects | `House.java:5` → `House` · `Room.java:5` → `Room` | The house is modelled as objects: one `House` holds 5 `Room` objects, and each room holds its own `RoomObject`s and `Item`s. |
| ⭐ Objects holding other objects | `House.java:17` → fields `rooms`, `wordPuzzle`, `shapeBoard` | `House` is the "manager" class: it keeps references to every room, the inventory, the objectives and the two puzzle objects, so the UI only ever talks to `House`. |
| Constructors & `this` | `Room.java:17` → `Room(int, String, String)` · `Objective.java:11` → `Objective(...)` | The constructor copies its parameters into fields with `this.name = name` and sets starting values (every door starts `HIDDEN`, every objective starts not revealed and not done). |
| Encapsulation (`private` + getters/setters) | `Objective.java:4` → fields + `reveal()` / `complete()` · `Room.java:51` → `setDoorStatus()` | Fields are `private`, so other classes can only change an objective through `reveal()` and `complete()`, and a door only through `setDoorStatus()`. |
| `toString` / helper methods | `Item.java:20` → `toString()` · `House.java:601` → `makeItem()` | `toString()` returns just the item's name for display. `makeItem()` is one helper that builds every item, so a save file only needs to store item names. |
| Methods with parameters & return values | `House.java:280` → `moveTo(int roomNumber)` · `House.java:316` → `guessWord(String guess)` | Each player action is a method that takes the choice as a parameter and **returns the message** to show, so the UI just displays whatever `House` returns. |
| ⭐ `if / else` validation | `House.java:292` → `unlockDoor()` · `WordPuzzle.java:49` → `checkGuess()` | A chain of `if` checks rejects bad actions with a clear message (wrong room, door hidden, already open, no Master Key) before anything changes. |
| ⭐ Boolean logic (`&&`, `\|\|`, `!`) | `House.java:403` → `mixColors()` · `House.java:170` → `isDead()` | `mixColors` accepts yellow + black in either order with `(a && b) \|\| (b && a)`; `isDead` is true if the state is `SHOT` **or** `POISONED`. |
| Loops (`for`, for-each, `while`) | `House.java:250` → `canReach()` (for) · `House.java:423` → `useGreenPaint()` (while) | `canReach` loops over every door from 2 up to the target room and stops early if one isn't open. `useGreenPaint` uses a `while` loop to walk to the first unpainted canvas spot. |
| Accumulators / counters | `House.java:573` → `getPhotoPieceCount()` · `House.java:159` → `getPaintedSpotCount()` | A counter starts at 0 and goes up for every photo piece in the inventory (or painted spot), which drives "Complete the picture 2/4" and "(2/3)". |
| `ArrayList` (add / remove / get / size) | `House.java:628` → `toSaveLines()` · `Room.java:72` → `removeObject()` | `toSaveLines` builds the whole save file by `add`ing one line per fact; `removeObject` uses `remove` to take the "???" off the wall when the light comes on. |
| Searching a list | `Room.java:62` → `findObject()` · `House.java:216` → `findObjective()` | Loop through the list and `return` the match as soon as it's found, or `null` if nothing matches. |
| Filtering into a new list | `House.java:180` → `getObjectives(String filter)` | Sorts objectives into three new lists (current, hidden, done), keeps only the ones that pass the All / Solved / Unsolved filter, then joins them so done ones sink to the bottom. |
| Arrays (1D) | `ShapeBoard.java:5` → `SHAPES` + `placed` · `WordPuzzle.java:85` → `colorLetters()` | `ShapeBoard` uses **parallel arrays**: `placed[i]` is true once `SHAPES[i]` is in its hole. `colorLetters` uses `char[]` arrays to score a guess green/yellow/gray. |
| Arrays (2D) | Not used | Nothing in the game is a grid of data, so 1D arrays and `ArrayList`s were enough. |
| `String` methods | `WordPuzzle.java:49` → `checkGuess()` · `WordPuzzlePanel.java:136` → DEL key | `checkGuess` uses `length()`, `charAt()` and `toUpperCase()`; the DEL key uses `substring(0, length - 1)` to remove the last typed letter. |
| `Scanner` / console input | Not used | The game is a Swing window, so the player clicks buttons instead of typing at the console. |
| Testing with JUnit | `test/WordPuzzleTest.java`, `test/HouseTest.java` | Tests call model methods and use `assertEquals` / `assertTrue` to check rules like word scoring, locked doors and the save/load round trip. |

## Beyond CSC110 (Claude wrote these; I can describe what they do)
| Topic | Where | What it does |
|---|---|---|
| `extends` (inheritance) | `GameWindow.java:9`, every `...Panel`, `MessageDialog.java:15` | Makes my classes "a kind of" `JFrame`, `JPanel` or `JDialog`, so they get all of Swing's window and panel behavior for free. |
| Swing screens & layouts | `GameWindow.java:52` (CardLayout), `StartPanel.java:16`, `RoomPanel.java:37` / `SidePanel.java:30` (JTabbedPane), `TabStyle.java` | CardLayout switches between start, story and game screens; tabbed panes show one tab at a time; `TabStyle` colors the tabs. |
| Custom drawing | `CanvasPanel.java:94`, `ShapeBoardPanel.java:90` | `paintComponent` draws the canvas painting and the shape board with a `Graphics` "pen" instead of using images. |
| Mouse and keyboard input | `CanvasPanel.java:28`, `ShapeBoardPanel.java:31`, `StoryPanel.java:34`, `WordPuzzlePanel.java:62` / `:80` | Mouse adapters react to clicks on the canvas, shape board and story screens; key bindings (with a small inner class) let the laptop keyboard type into the word puzzle. |
| Lambdas in listeners | `StartPanel.java:25`, `NavigationPanel.java:52`, `RoomPanel.java:169`, `MessageDialog.java:40` | `e -> ...` is a tiny method that runs when a button is clicked. |
| Swing Timer | `CanvasPanel.java:51`, `WordPuzzlePanel.java:157` | Waits 1.5 seconds before showing the next message, so the player sees the finished puzzle first. |
| File saving / loading | `SaveFile.java:19` (write), `SaveFile.java:32` (read) | Writes the lines from `House.toSaveLines()` to `data/save.txt` and reads them back. |
| `split` with a regular expression | `House.java:679` | `"\\|"` splits a save line on the `\|` character (a bare `\|` means something special in a regex). |
| Exceptions (`try/catch`) | `SaveFile.java:15`, `SaveFile.java:40`, `Main.java:15` | If the disk refuses or a save line is damaged, the game keeps running instead of crashing: a failed load just counts as "no save". |
| Event thread / look and feel | `Main.java:9`, `Main.java:21` | `invokeLater` starts the window on Swing's own thread; `UIManager` sets the default font. |

## My top 3 ⭐ and why they matter (in my words)
1. **Objects holding other objects:** It's important to keep certain objects in their own rooms, so that things stay connected and can only be used in the right room. For example, the shape board puzzle can't be used from a different room.
2. **`if / else` statements:** If/else statements are incredibly important here. If the door is locked and you don't have the key, the program needs a stopping point so it knows the player can't pass. Without if/else statements, the player could reach parts of the game they should only reach after finishing puzzles or inspecting objects.
3. **Booleans (`&&`):** And the booleans! I loved this idea before I even built the puzzle. The most important boolean is in the paint mixing: the player has to pick both correct colors to get anything, so an `&&` statement is necessary. Anything else wouldn't create the Green Paint I need to paint the canvas.
