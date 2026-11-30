# Steering Log
<!-- How YOU directed Claude. /checkpoint drafts an entry at the end of each task and asks you to correct it.
Be honest and specific. The best entries show a moment you changed Claude's direction.
You'll use these in your write-up and slides. Template:

## <date> — <task>
- **Goal:**
- **What I asked for:**
- **How I steered / corrected Claude:** (rejected an idea, caught a bug, asked for simpler code, gave an example...)
- **What I learned:**
- **Next:**
-->

## Nov 29, 2026 — Finish proposal + write project plan
- **Goal:** Finish the Escape Room proposal and write the project plan (due Nov 30).
- **What I asked for:** Re-ask the proposal questions, then help turn my full paper notes (6 parts, room by room) into a proposal and plan.
- **How I steered / corrected Claude:**
  - Named the app "Hidden in the Colors" instead of Claude's suggested "Turn Right."
  - Changed the front door from three keys to two (Master Key + Heart Key), and made the family photo lead to the painting of her mom.
  - Dropped the slow rising title screen and the dimming lights to keep it simple; the intro and ending became "click to continue" screens and messages became click-to-close pop-ups.
  - Chose to plan every detail first and trim later, instead of Claude's suggestion to build simple versions first.
  - Changed the word puzzle to unlimited guesses with gray letters blocked, instead of Claude's 6-guess version.
  - Turned the clues list into tabs (Objectives, Found clues, Inventory) and picked a puzzle filter over inventory search.
  - Replaced Claude's "You already did that." with a "Completed" message for redone puzzles.
- **What I learned:** An inventory is just the list of collected items; the escape must need every puzzle solved; `&&` means both must be true; Java and JavaScript are different languages.
- **Next:** `/class-design` and the clickable HTML prototype (due Nov 30).

## Nov 30, 2026 — Class design
- **Goal:** Design the classes, rules, and save file for Hidden in the Colors (due Nov 30).
- **What I asked for:** Run /class-design from my project plan.
- **How I steered / corrected Claude:**
  - Picked my own 6 shapes (circle, square, star, heart, triangle, trapezoid) instead of Claude's diamond set.
  - Chose to save progress in the middle of a puzzle (guesses, placed shapes, canvas clicks) instead of
    Claude's idea to restart canvas clicks, because a player who saves and quits should keep their progress.
  - Came up with the "temp cache" rule: anything half-done (an unsubmitted guess, a first color pick) isn't saved.
  - Suggested "RoomItem" for things that stay in a room; after Claude's example of the name clash with Item,
    chose RoomObject because a dollhouse and a cabinet are both objects.
  - Asked to start with only two puzzle classes and change it later if it feels bad.
  - Asked that the Easter egg objective stay a dark placeholder until the player finds it.
- **What I learned:** Only House changes its own private fields; other classes ask House to do things.
  Each House action checks first (key? door status?) and then changes the world. One `else` catches
  every wrong color mix, so I don't have to list every combination.
- **Next:** /ui-prototype (clickable HTML prototype, due Nov 30).
