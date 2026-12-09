# Final Write-up
<!-- Assembled with /final-writeup. Due Wed Dec 9. Sections 1–7 drafted by Claude from my docs and code (I checked them).
Sections marked (YOU) are in my own words. -->

**Name:** Bekah Esquivel · **Project:** Escape Room Adventure: *Hidden in the Colors* · **Repo:** https://github.com/Bunny78431/csc110-final-project

## 1. Overview
*Hidden in the Colors* is a Java Swing escape-room game for anyone who likes puzzles. After a short backstory, the player is locked in a dark house with five rooms: The Library, The Gallery, The Kitchen,
The Playroom and The Family Room. Each room holds an art-themed puzzle tied to a childhood memory: a 3-letter word puzzle,
neon ink on a painting, mixing paint for a canvas, a shape sorter, and a torn family photo. Solving all five earns the Heart Key, and
the Master Key + Heart Key open the front door to the ending. The game auto-saves after every action, so the player can close it and Continue later.

## 2. Requirements and how I met them
"Test #" = the manual checklist in [`docs/02-project-plan.md`](02-project-plan.md). Test names in `code` are JUnit tests.

| Requirement | How it's met | How to test it |
|---|---|---|
| 5 connected rooms | 5 `Room` objects in `House`; doors 2–5 lead forward, and Go buttons jump to any open room | Play through; `canJumpToAnyOpenRoomButNotAHiddenOne` |
| 3+ usable items | Master Key, Neon Ink and Brush, Green Paint, Photo Pieces 1–4, Heart Key | Test #6, #9, #11, #14 |
| 3+ puzzles | 5 puzzles: word puzzle, neon ink, color mixing + canvas, shape sorter, photo hunt | Test #3–4, #9, #11, #12, #13 |
| Show descriptions, exits, clues | Room panel shows the description; Navigation map shows exits; **Found clues** tab | Test #1, #15 |
| Collect and use items | Pick up → Inventory tab; Hold + Use on room objects; Unlock for doors | Test #6, #9, #11 |
| Move between rooms | `House.moveTo` only through `OPEN` doors | Test #6; `cannotWalkThroughADoorThatIsNotOpen` |
| Enter puzzle answers | Typing guesses, picking colors, clicking canvas spots and shape holes | Test #3, #10–12 |
| An item unlocks access | Master Key opens doors 2–5; Master + Heart Key open the front door | Test #6, #14; `unlockingDoorTwoNeedsMasterKeyAndLocksFrontDoor`, `bothKeysLetYouEscape` |
| A puzzle depends on an earlier discovery | Photo pieces can only be searched after objective 5 appears; the canvas needs the Green Paint from mixing | Test #13; `searchGivesNothingBeforeThePhotoHuntStarts` |
| Clear feedback for bad actions | Every `House` action returns a message: "That door isn't open.", "You need a key.", "Don't do that again…", ":( Wrong Shape. Try Again." | Test #3, #7, #8, #10, #12 |
| Solved puzzles can't reward twice | Each action checks its solved flag first and returns "Completed" | Test #9; `neonInkOnWomansPaintingOnlyRewardsOnce`, `finishedCanvasCannotRewardTwice`, `sortingAllShapesRevealsDoorFiveOnlyOnce`, `eachPhotoPieceIsGivenOnlyOnce` |
| Search **or** filter | **Puzzle filter** (All / Solved / Unsolved) on the Objectives tab, `House.getObjectives` | Test #15; `solvedAndUnsolvedFiltersOnlyShowRevealedPuzzles` |
| Progress summary from real discoveries | Objectives tab (current / hidden / done) and the "Complete the picture n/4" counter | Test #13, #15; `objectivesListPutsCurrentFirstThenHiddenThenDone` |
| Escape needs all puzzles solved | The Heart Key only appears after the photo, and each room is reached only by solving the one before | Test #7, #14; `lockedFrontDoorNeedsTheHeartKeyToo` |
| Save and reopen everything | Auto-save to `data/save.txt` after every action; **Continue** reloads room, inventory, puzzles (even half-done) and world flags | Test #16; `saveKeepsAGameStoppedInTheMiddleOfRoomThree`, `saveKeepsRoomFiveProgressAndSearchedSpots` |

## 3. Architecture
Full design: [`docs/03-class-design.md`](03-class-design.md). `House` is the manager: it owns the 5 `Room`s, the inventory
(`Item`s), the `Objective`s, the found clues, the `WordPuzzle` and the `ShapeBoard`, and it checks every rule. Each `Room` holds its own
`RoomObject`s and `Item`s. The Swing classes (`GameWindow` and the `...Panel`s) never change the game: a button calls one `House` method,
shows the message it returns, and `SaveFile` saves. Model classes never import Swing, so all rules can be tested with JUnit.

**Changes from the first design (Nov 30), all logged in [`docs/decisions.md`](decisions.md):** navigation moved to an always-visible map on the
right with an Unlock button (D22, D26); pop-ups became one window with pages (D27); eating the Green Paint became a second way to die,
with Continue (D30); the canvas became a clickable picture (D31); the Heart Key now comes from a light switch + inspecting the Family
painting (D32); Go buttons jump to any open room (D34); the Holding drop-down moved into the Inventory tab (D35). Tonight I added the
missing `inspect` and `flipLightSwitch` methods to the class diagram so it matches the code.

## 4. How to run
Requires Java 21+.
- **Windows:** double-click `run.bat` (or `bash run.sh` in Git Bash)
- **Mac:** open Terminal in this folder → `bash run.sh`
- **Tests:** `test.bat` or `bash test.sh`
- **Sample data:** `data/sample-save.txt`. On the start screen click **Load sample**: you start in Room 5 with all 4 photo pieces.
  Flip the light switch, Inspect the Family painting, pick up the Heart Key, go to Room 1 and use the front door to see the ending.

## 5. Testing
**JUnit: 34 tests, all passing** (Dec 9, `bash test.sh`). They test model rules only, never Swing:
- `WordPuzzleTest` (3): letter coloring with repeated letters; rejecting short words, non-words and blocked letters; solving gives the door and key once.
- `ShapeBoardTest` (2): wrong hole is rejected; the board is complete only after all 6 shapes.
- `HouseTest` (28): doors and movement, Master Key + front door rules, neon ink, color mixing and the canvas, eating the paint,
  the shape sorter, the photo hunt + light switch + Heart Key, the objectives order and filter, and 3 save/load round trips.
- `SetupCheckTest` (1): JUnit is set up correctly.

**Manual checklist: 17 / 17 pass** (full New Game playthrough on Dec 8, plus save/Continue runs on Dec 6). See the checklist in `docs/02-project-plan.md`.

## 6. Known issues / not finished
- **Slow scrolling:** one long clue in the Found clues tab needs a scroll bar, and it scrolls very slowly (default scroll speed in `SidePanel`). Left as-is for time.
- **Text cursor** shows inside pop-ups (noticed Dec 2, still there Dec 9; small, so not fixed).
- **Not built (Should / Could list):** short replies in a message line instead of pop-ups; difficulty / hint modes; the Easter egg
  (ink on the family painting → safe key), so objective 7 always stays a dark "???"; more detail in the canvas painting.
- **Items:** only the Neon Ink and Green Paint must be *held* to use. The keys and photo pieces work straight from the inventory (a planned rework).
- **Inspect rule exception:** inspecting never changes the game, *except* the first look at the Family painting, which reveals the Heart Key (my choice, D32).

## 7. Concept connections
My top 3 (full answers in my own words in [`docs/concept-map.md`](concept-map.md)):
1. ⭐ **Objects holding other objects:** `House` holds the rooms and the puzzles, and each `Room` holds its own objects and items, so things are only usable in the right room.
2. ⭐ **`if / else` validation:** `House.unlockDoor()` checks the door and the Master Key before anything changes, which is what keeps the player from skipping ahead.
3. ⭐ **Boolean logic:** `House.mixColors()` uses `&&` so only yellow and black make Green Paint (and `||` so the order doesn't matter).

## 8. How I steered Claude (YOU)
1. Claude wanted to put a Search button only on the places that had photo pieces, once the player reached Room 5. I changed it so the Search button appears on every object, so it doesn't give away where the photo pieces are hidden.
2. Claude originally made the font small and put a vague "Click to continue" message at the bottom of the intro screen. I changed it to a bigger, easier-to-read size and changed the message to "Click the screen to enter the house." This made the game easier for the player, and it made the transition into the house easier to understand.
3. Claude wrote the objectives tab where the current objectives looked like a title, rather than an option on a list. I made a change for that to be a clear distinction, as well as adding more color to the page so the user has an easier time seeing objectives, tabs, and what they are holding.

## 9. What I learned (YOU)
I learned that it takes a lot of code to make a program. Some of my methods are reusable, like the check for whether you can move to a room. Others are very specific, like the one that remembers whether you've inspected the Family painting.

A concept I understand better now is if/else statements, since Claude used them for most of my code. In the method `checkGuess`, a for loop with a nested if statement comes after other if statements, essentially using if statements to catch the exceptions to a valid input.

Working with AI made the whole process seamless, but it felt artificial. I learned that working with Claude can make everything easier and help turn my ideas into code.

## 10. With one more week I would... (YOU)
With one more week, I would add the difficulty modes. I find that the escape room has gaps in its objectives, where the player could use more guidance to complete it.
