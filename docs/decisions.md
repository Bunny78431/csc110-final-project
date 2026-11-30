# Decisions
<!-- Claude adds entries during /grill-me and planning. Only the "why did you do it that way?" decisions.
Newest at the bottom. Template:

## D<number>: <short title>
**Decided:** what we chose.
**Why:** the reason, in 1-2 sentences.
**Other options:** what we didn't pick (optional).
-->

## D1: Escape Room Adventure, set in a dark house with odd paintings
**Decided:** Build the Escape Room Adventure with an art theme, starting with an intro story (the rideshare and the "turn left or turn right" stop sign).
**Why:** I love painting and puzzles. The intro is only text on a screen, so it sets the mood without adding much code.
**Other options:** Arcade Game (sounded fun but too hard for my coding level right now); an art-history time-travel setting.

## D2: Plan the details first, trim later
**Decided:** Write out the rooms, puzzles and option lines in full detail first, then cut them down to what fits before the deadline.
**Why:** I work best by overstating and fleshing out details, then trimming. Planning everything first also helps with my worry about not having time to work out the details.
**Other options:** Build all five rooms with simple puzzles first and make them clever later.

## D3: Stretch goal is a hint button
**Decided:** If there's time, add a hint button that gives a hint for the current room.
**Why:** It helps players who get stuck, and the game still works fine without it if time runs out.
**Other options:** Paintings shown as pictures in each room; a countdown timer (needs Java well beyond CSC110).

## D4: Two keys unlock the front door
**Decided:** The front door locks automatically when room 2 opens. To escape, the player needs the Master Key (from the room 1 word puzzle) and the Heart Key (revealed in room 5 after completing the family photo). The Heart Key can only be reached after every puzzle is solved. _(Updated Nov 29: was three front door keys.)_
**Why:** The official rules say the escape must require all puzzles to be solved. The rooms unlock in order, so the Heart Key in room 5 can only be reached after every puzzle. It also fits the story: the way home is back through the front door.
**Other options:** Front door opens after any two clues (breaks the requirement); the photo of her mom as only an ending, not a puzzle.

## D5: Intro and ending are simple "click to continue" screens
**Decided:** The intro story and the ending message are plain screens with no animation. The player clicks to move past them.
**Why:** It keeps the mood without extra code, and makes them skippable for the demo.
**Other options:** A slow rising title screen (needs a Swing Timer, beyond CSC110).

## D6: The demo loads a saved game to show the ending
**Decided:** In the 60-second demo, play the opening live, then load a saved game near the end and escape.
**Why:** Playing all five rooms live won't fit in 60 seconds. Loading a save shows the ending and proves save/load works.

## D7: Story messages are pop-ups the player clicks away
**Decided:** Story moments (like "the front door just slammed shut") appear as pop-up messages that close when the player clicks. No dimming lights.
**Why:** Simpler to build and easy to see in a demo. A pop-up is one line of Java, while a message that fades on its own needs a Swing Timer.
**Other options:** A message at the top center that disappears after a few seconds; dimming the lights when room 2 opens.

## D8: Side panel with three tabs
**Decided:** A tabbed side panel: Objectives, Found clues, and Inventory (the items picked up).
**Why:** It shows discovered clues and progress, which the rules require, without crowding the room view. The "clues" are memories that help the player piece the story together.

## D9: Puzzle filter instead of inventory search
**Decided:** The Objectives tab has a filter for All / Solved / Unsolved puzzles. Unrevealed puzzles show as "Room 2 puzzle", "Room 3 puzzle", etc.
**Why:** The rules ask for inventory search or a puzzle filter. The objectives list already tracks what's solved, so a filter is a small addition.
**Other options:** A search box to find inventory items by name.

## D10: Auto-save after every action except inspecting
**Decided:** The game saves to data/save.txt after every action except inspecting, and the start screen offers Continue. A sample save near the end ships in data/sample-save.txt.
**Why:** The player can quit anytime and come back to the same spot. Inspecting never changes the game, so it doesn't need a save. The sample save lets the demo and the instructor jump to the ending.
**Other options:** A manual Save button.

## D11: Place shapes by clicking
**Decided:** Click a shape, then click the hole it goes in.
**Why:** Feels like placing blocks without drag-and-drop, which is far beyond CSC110.
**Other options:** A drop-down menu on each hole.

## D12: "Try again" starts a brand new game
**Decided:** After being shot on sight, Try again restarts from scratch and shows "This house gives me a weird fuzzy feeling".
**Why:** The player may or may not have the Master Key at that point, and the front door only locks once that key is used on door 2. A fresh start is simpler and matches "back to the beginning room".
**Other options:** Keep progress like the Master Key.

## D13: Word puzzle has unlimited guesses, and gray letters are blocked
**Decided:** The player can guess as many times as they need. Green/yellow/gray work like Wordle, but a letter that turned gray can't be used in later guesses.
**Why:** An escape room shouldn't trap the player on the very first puzzle. Blocking gray letters guides them toward the answer, so the puzzle always gets solved.
**Other options:** 6 guesses, and the board clears when they run out (closer to real Wordle).

## D14: Door status is a String on each Room
**Decided:** Each room keeps a `doorStatus` of `Hidden`, `Locked`, or `Open` (String constants) for the door that leads into it. No separate Door class.
**Why:** Every door leads to the next room, so a Door class would hold just one field. It's less code to build and to save.
**Other options:** A `Door` class (we can switch if it starts to feel crowded).

## D15: Only two puzzles get their own class (try it, change if it feels bad)
**Decided:** `WordPuzzle` and `ShapeBoard` are classes. The neon ink, color mixing, and family photo are a few fields and methods inside `House`. We'll revisit this if `House` gets too long.
**Why:** Those three are one `if`, a `yellow && black` check, and a 0–4 counter. Their own classes would be nearly empty.
**Other options:** A class for each of the five puzzles; one generic Puzzle class.

## D16: Shapes are circle, square, star, heart, triangle, trapezoid
**Decided:** The shape board uses those six shapes, one hole each.
**Why:** They are easy to tell apart and easy to draw, and the heart hints at the Heart Key.

## D17: Save keeps progress in the middle of a puzzle
**Decided:** Continue brings back everything, including word guesses (and the blocked gray letters), placed shapes, and canvas clicks (like 1/3).
**Why:** If a player saves and quits, they should get back exactly the progress they had.
**Other options:** Restart canvas clicks at 0/3; only save solved puzzles.

## D18: Real-word list is built into WordPuzzle
**Decided:** About 150 common 3-letter words in a `String[]` inside `WordPuzzle`. We can add more later.
**Why:** No file reading in a model class, and it's easy to test.
**Other options:** A `data/words.txt` file read at startup.

## D19: Mixing yellow + black gives a Green Paint item
**Decided:** The right mix adds **Green Paint** to the Inventory, and the player uses it on the canvas. Only one combination is checked (yellow + black, in either order). Every other pair falls into one `else` with the error message.
**Why:** It matches the "use an item on a thing" pattern (like the ink) and counts as another usable item.
**Other options:** No item; mixing right just unlocks the canvas.

## D20: Half-done actions are never saved
**Decided:** Anything the player hasn't finished, like a guess typed without pressing Enter or a first color picked without a second, is temporary. It is forgotten when they leave the room or quit.
**Why:** Simpler to build and save. Redoing one click or retyping three letters costs the player almost nothing.
