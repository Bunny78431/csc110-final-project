# Slides Content — Hidden in the Colors
<!-- Drafted with /demo-prep on Dec 9. Build the deck in Google Slides / PowerPoint / Canva, export to docs/slides.pdf,
and upload it to Canvas. Short bullets on the slide; say the rest out loud. About 5 minutes total with the demo. -->

## 1. The app and who it's for
- **Hidden in the Colors**: an escape-room game in a Java Swing window
- For: people who like puzzles, art, and a little mystery
- The problem: you're trapped in a strange house full of paintings, and the only way out is to solve every room
- Bekah · CSC110 Final Project · Dec 2026
- *Image:* the start screen (title + New Game / Continue / Load sample)

## 2. Features
- 5 connected rooms, 5 different puzzles: Wordle, neon ink, color mixing, shape sorting, photo hunt
- Pick up items, hold them, and use them on things in a room
- Navigation map: rooms stay "???" until you open their door
- Objectives with an All / Solved / Unsolved filter, a Found clues tab, and an Inventory tab
- Two funny ways to die, and **Continue** puts you right back where you were
- Auto-saves after every click
- *Image:* `docs/images/Room1Screenshot.png` (or the Wordle with colored letters)
- **→ Switch to the live demo (about 3 minutes, see `docs/demo-script.md`)**

## 3. How I built it: the Heart Key
- **Claude suggested:** at 4/4 photo pieces, just put the Heart Key in Room 5. Then: "Search the painting" to drop the key.
- **I changed:** Room 5 shows a dark "???" until you flip the light switch. Then you have to *Inspect* the family painting
  to find the date and the key. I also cut Claude's hint lines ("If only there were more light") because they gave too much away.
- **Why (my words):** "I wanted the key hidden behind the painting to force you into the story, showing you how the woman
  is connected to the house. If they only searched the painting, you wouldn't have mystery or interest in why the painting is hidden."
- **So now:** the last key is the moment the story clicks. *(This is demo steps 12–13.)*
- *Snippet:* `House.java` lines 563–569, from [`inspectFamilyPainting`](https://github.com/Bunny78431/csc110-final-project/blob/main/src/House.java#L562-L570)
  ```java
        if (paintingInspected) {
            return painting.getDescription();
        }
        paintingInspected = true;
        getRoom(5).addItem(makeItem("Heart Key"));
        foundClues.add("May 10th, 1989: the date on the family painting");
        return painting.getDescription() + NEXT_PAGE + "A little heart-shaped key hangs from the frame.";
  ```
  Highlight `if (paintingInspected)`: the key only appears the first time.

## 4. How I built it: eating the Green Paint
- **My idea (before Claude started Room 3):** an **Eat** button for the Green Paint that kills you, plus a **Continue** button.
- **I picked this because of Chris**, and because it shows a player can reload the game.
- **Claude built it first so that** New Game *and* Continue both showed "This house gives me a weird fuzzy feeling."
- **I changed:** only **Continue** shows it, so New Game is a clean start. The paint stays in your inventory after Continue.
  I also shortened Claude's "MMMmm.. Yummy" ending to "You died."
- **So now:** dying is funny instead of annoying, and it shows off the save. *(This is demo steps 7–8, with the front door death.)*
- *Snippet:* `GameWindow.java` lines 110–116, from [`continueGame`](https://github.com/Bunny78431/csc110-final-project/blob/main/src/GameWindow.java#L104-L117)
  ```java
        boolean died = saved.isDead();
        saved.revive();
        house = saved;
        showGame();
        if (died) {
            showResult("This house gives me a weird fuzzy feeling");
        }
  ```
  Highlight `if (died)`: the fuzzy feeling only shows after a death.

## 5. Connecting it to class
Booleans (`&&`, `||`) in `House.mixColors()`. Uses your own ⭐ #3 answer from `docs/concept-map.md` (trimmed, not reworded). See `slides.html`.

## 6. What I learned
Your own words from `docs/final-writeup.md` section 9 (trimmed, not reworded). See `slides.html`.

## 7. Questions?
- "Questions?" · Hidden in the Colors · GitHub link: https://github.com/Bunny78431/csc110-final-project

---

## Appendix A1: My classes
Model (game rules, no Swing):

| Class | What it does |
|---|---|
| [House](https://github.com/Bunny78431/csc110-final-project/blob/main/src/House.java) | The manager: owns the rooms, inventory and objectives, checks every rule, and returns the message to show |
| [Room](https://github.com/Bunny78431/csc110-final-project/blob/main/src/Room.java) | One room: description, objects, items lying there, and the status of the door into it |
| [RoomObject](https://github.com/Bunny78431/csc110-final-project/blob/main/src/RoomObject.java) | Something that stays in a room (curtains, paintings, sink, light switch) |
| [Item](https://github.com/Bunny78431/csc110-final-project/blob/main/src/Item.java) | Something you carry, like the Master Key or a photo piece |
| [Objective](https://github.com/Bunny78431/csc110-final-project/blob/main/src/Objective.java) | One line on the Objectives tab: hidden → revealed → done |
| [WordPuzzle](https://github.com/Bunny78431/csc110-final-project/blob/main/src/WordPuzzle.java) | Room 1's Wordle: checks guesses, colors letters, blocks gray letters |
| [ShapeBoard](https://github.com/Bunny78431/csc110-final-project/blob/main/src/ShapeBoard.java) | Room 4's shape sorter: 6 shapes, 6 holes, remembers which are placed |
| [SaveFile](https://github.com/Bunny78431/csc110-final-project/blob/main/src/SaveFile.java) | Writes and reads the save file's lines |

Screens (Swing, beyond CSC110):

| Class | What it does |
|---|---|
| [Main](https://github.com/Bunny78431/csc110-final-project/blob/main/src/Main.java) | Starts the game window |
| [GameWindow](https://github.com/Bunny78431/csc110-final-project/blob/main/src/GameWindow.java) | The main window: holds the House, switches screens, saves after every click |
| [StartPanel](https://github.com/Bunny78431/csc110-final-project/blob/main/src/StartPanel.java) | Title screen: New Game / Continue / Load sample |
| [StoryPanel](https://github.com/Bunny78431/csc110-final-project/blob/main/src/StoryPanel.java) | Click-to-continue screen for the intro and the ending |
| [RoomPanel](https://github.com/Bunny78431/csc110-final-project/blob/main/src/RoomPanel.java) | Left side: room description, "In this room" and "Room Puzzle" tabs |
| [NavigationPanel](https://github.com/Bunny78431/csc110-final-project/blob/main/src/NavigationPanel.java) | The map with Leave / Unlock / Go buttons |
| [SidePanel](https://github.com/Bunny78431/csc110-final-project/blob/main/src/SidePanel.java) | Objectives (with filter), Found clues, Inventory tabs |
| [TabStyle](https://github.com/Bunny78431/csc110-final-project/blob/main/src/TabStyle.java) | The teal tab colors and Holding bars |
| [MessageDialog](https://github.com/Bunny78431/csc110-final-project/blob/main/src/MessageDialog.java) | The pop-up you click through page by page |
| [WordPuzzlePanel](https://github.com/Bunny78431/csc110-final-project/blob/main/src/WordPuzzlePanel.java) | The Wordle board and colored keyboard |
| [PalettePanel](https://github.com/Bunny78431/csc110-final-project/blob/main/src/PalettePanel.java) | Room 3's color palette (pick two to mix) |
| [CanvasPanel](https://github.com/Bunny78431/csc110-final-project/blob/main/src/CanvasPanel.java) | Room 3's drawn canvas with 3 spots to paint |
| [ShapeBoardPanel](https://github.com/Bunny78431/csc110-final-project/blob/main/src/ShapeBoardPanel.java) | Room 4's drawn shapes and wooden board |

## Appendix A2: My data
Saved in `data/save.txt`, one fact per line, fields split by `|`.

| Field (in `House`) | Type | Saved or calculated? |
|---|---|---|
| `currentRoom` | `int` | Saved (`ROOM|5`) |
| `gameState` | `String` (Playing / Shot / Poisoned / Escaped) | Saved (`STATE|Playing`) |
| `inventory` | `ArrayList<Item>` | Saved by item name (`INV|Master Key`) |
| each room's `doorStatus` | `String` (Hidden / Locked / Open) | Saved (`DOOR|2|Open`) |
| `frontDoorLocked`, `lightOn`, `paintingInspected`, ... | `boolean` | Saved (`FLAG|lightOn|false`) |
| `canvasPainted` | `boolean[3]` | Saved (`CANVAS|true|true|true`) |
| Wordle guesses | `ArrayList<String>` | Saved (`GUESS|key`); blocked letters are **calculated** from them |
| Photo counter "n/4" | — | **Calculated** by counting Photo Pieces in the inventory |

Real lines from `data/sample-save.txt`:
```
ROOM|5
DOOR|5|Open
INV|Photo Piece 4
GUESS|key
FLAG|lightOn|false
```

---
## Re-export the PDF
The deck itself is `docs/slides.html` (open it in Chrome to look at it). After changing it, run this in Git Bash from the project folder:
```
"/c/Program Files/Google/Chrome/Application/chrome.exe" --headless=new --no-pdf-header-footer --print-to-pdf="$(pwd -W)/docs/slides.pdf" "file:///$(pwd -W)/docs/slides.html"
```
**Real screenshot for slide 2:** run the game, press Win+Shift+S, and save the picture as `docs/images/game-screenshot.png`.
Until that file exists, slide 2 falls back to the old prototype screenshot.
