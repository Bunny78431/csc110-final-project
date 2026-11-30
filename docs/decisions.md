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
