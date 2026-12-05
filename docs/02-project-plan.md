# Project Plan — Hidden in the Colors
<!-- Filled with /project-plan on Nov 29. Due Mon Nov 30. Full story notes: docs/game-details.md -->

## Requirements → features
| Requirement (official) | Feature(s) | Priority |
|---|---|---|
| At least 5 connected rooms | Rooms 1–5 with doors; players can walk back to earlier rooms | Must |
| At least 3 usable items | Master Key, neon ink + brush, green paint, shapes, photo pieces 1–4, Heart Key | Must |
| At least 3 puzzles | Word puzzle (R1), neon ink painting (R2), color mixing (R3), shape sorting (R4), family photo (R5) | Must |
| Show room descriptions, exits, discovered clues | Room panel (description + list of exits); **Found clues** tab | Must |
| Collect and use items | Pick up items into the **Inventory** tab; "Use" an item on a thing in the room | Must |
| Move between rooms | Exit buttons for every open door | Must |
| Enter puzzle answers | Type guesses into the word puzzle; pick colors; place shapes | Must |
| An item unlocks access | Master Key opens doors 2–5; Master + Heart Key open the front door | Must |
| A puzzle depends on an earlier discovery | Photo pieces hide in places that open only after the room 5 objective appears (curtains R1, sink + cabinet R3, dollhouse R4) | Must |
| Clear feedback for wrong actions | Pop-up messages for locked doors, missing items, wrong answers (see Rules) | Must |
| Solved puzzles can't reward twice | Every puzzle remembers it is solved; trying again just shows "Completed" and gives nothing | Must |
| Inventory search **or** puzzle filter | **Puzzle filter** button on the Objectives tab: All / Solved / Unsolved | Must |
| Progress summary from real discoveries | **Objectives** tab + "Complete the picture 0/4" counter | Must |
| Escape needs all puzzles solved | Heart Key appears only after the photo (room 5), which needs every earlier puzzle | Must |
| Save and reopen room, inventory, puzzles, world | Auto-save after every action except inspecting; **Continue** on the start screen | Must |

## Rules I decided
- **Year and setting:** 2014. The intro and ending are "click to continue" screens.
- **Word puzzle (Room 1):** answer is "key". **Unlimited guesses.** Each letter turns **green** (right letter, right spot), **yellow**
  (in the word, wrong spot), or **gray** (not in the word). Gray letters can't be used again (unless that letter was also green or yellow somewhere, like the 2nd "k" in "kek"): a guess with one is rejected with a
  message naming the letter. A guess that isn't exactly 3 letters, or isn't a real word from a small word list, is also rejected. Solving it reveals the door and the **Master Key**.
- **Doors:** a door appears only after that room's puzzle is solved. The Master Key opens doors 2–5.
- **Front door:** until door 2 is opened, the player can leave → "You have been shot on sight" pop-up → OK → start screen → New Game starts a brand
  new game, or Continue goes back with "This house gives me a weird fuzzy feeling" (D30). Opening door 2 locks the front door ("Front door status: Locked").
  After that it needs the **Master Key and the Heart Key**.
- **Neon ink (Room 2):** the ink and brush are picked up together. Painting the woman's painting reveals "1989" and door 3 (one time
  only). Other paintings → "Nothing happened". Things that aren't paintings → "No result".
- **Color mixing (Room 3):** the player picks 2 colors from black, yellow, white, red. Yellow + black = green. Any other mix →
  "Don't do that again. Don't ever do that again". Using green on the canvas: click each of its 3 white spots to paint it (D31), the only action
  that repeats. Finished → "I remember this!", then "We vacationed here growing up!", and door 4 appears.
- **Eating the Green Paint (D30):** an Eat button kills the player → start screen. **Continue** (after any death) puts them back where
  they were, paint still in hand, with the pop-up "This house gives me a weird fuzzy feeling". New Game is always a clean start (no pop-up).
- **Shape sorting (Room 4):** 6 shapes, 6 holes. Click a shape, then click a hole. Wrong hole → ":( Wrong Shape. Try Again."
  All 6 placed → "What a creative kid" and door 5 appears. Shapes: circle, square, star, heart, triangle, trapezoid (D16).
- **Family photo (Room 5):** when "Complete the picture 0/4" appears, the pink curtains (R1), sink and cabinet (R3) and dollhouse (R4)
  get a **Search** button (on every object, not just the 4 spots; not there before, D21). Each gives one numbered piece, once. At 4/4 a message says something fell in Room 5, but there it only shows as a dark **"???"**. Flipping the
  **light switch** turns the lamp on and the "???" becomes the **Family painting**. Inspecting the painting the first time shows the date
  (May 10th, 1989) and the Heart Key hanging from the frame, ready to pick up (D32).
- **Objectives tab:** hidden objectives show as dark placeholders ("Room 2 puzzle"). The current one is bold at the top. Done ones
  move to the bottom. The Easter egg objective stays blank and is not needed to win.
- **Items are infinite use.** Inspecting things never changes the game, except the first look at the Family painting (D32).
- **Saving:** the game auto-saves to `data/save.txt` after every action except inspecting. The start screen offers **New Game** and
  **Continue**. A sample save in room 5 ships in `data/sample-save.txt` for the demo and the instructor.

## Features by priority
### Must (needed for requirements)
- [ ] Start screen (New Game / Continue / Load sample) and intro story screen — New Game + intro done; Continue / Load sample wait for saving
- [x] Room panel: description, things to inspect, exit buttons (exits are the Navigation map, D26)
- [x] Inspect anything → short description
- [x] Pick up items → Inventory tab (Hold + Look per item, D35)
- [ ] Use an item on a thing (keys on doors, ink on paintings, paint on canvas) — Use button + Holding box done; keys use Unlock (D26); paint on canvas comes with Puzzle 3
- [x] Pop-up messages that close on click (story moments + errors) — one pop-up with pages (D27)
- [x] Puzzle 1: word puzzle with green/yellow/gray letters, blocked gray letters, real 3-letter words only (laptop typing: re-check)
- [x] Puzzle 2: neon ink on the woman's painting
- [x] Puzzle 3: color mixing + click to paint (clickable canvas spots, D31; plus Eat the paint + Continue, D30)
- [x] Puzzle 4: shape sorting (drawn shapes + board with holes in a mixed order)
- [x] Puzzle 5: family photo pieces 0/4 → painting, light switch, Heart Key
- [x] Front door: early exit ("shot on sight" + Try again) and final escape (escape checked by tests until the Heart Key exists)
- [ ] Ending screen (the inheritance story) — screen works; text is a Claude draft for Bekah to rewrite
- [x] Tabs: Objectives (with the puzzle filter), Found clues, Inventory (D35)
  - Note (Dec 3): picking up a new item must NOT change what you're holding. Done: only Hold changes it.
- [ ] Auto-save + Continue; sample save file
### Should (makes it good)
- [ ] Short replies ("Nothing here.", "You picked up X", inspect text, photo pieces) show in a message line under the room description instead of a pop-up; pop-ups stay for story moments, new doors and deaths (Bekah, Dec 4: clicking a pop-up for every search felt unnatural)
- [ ] Funny, specific error messages for each kind of mistake
### Could (stretch)
- [ ] Difficulty choice on New Game (replaces the plain hint button idea): **Guided** = very step-by-step objectives (easiest); **Hints** = a Hint button that gives one hint at a time (wording by me, e.g. photo hunt: "Make sure to check every room for pieces of the picture!"); **No hints** = hardest. The chosen mode must be saved too.
- [ ] More color in the UI
- [ ] More detail in the Room 3 canvas painting (keep the 3 clickable spots, D31)
- [ ] Easter egg: ink on the family painting → safe key → memorabilia, plus the hidden last objective
- [ ] Rework picking up and using items: right now only the Neon Ink and Green Paint must be held to use (Green Paint since Dec 4). The other items (Master Key, photo pieces, Heart Key) work straight from the inventory without being held (Bekah, Dec 4)

## Build order
| When | Build | Done? |
|---|---|---|
| by Mon Nov 30 | Plan, class design, clickable HTML prototype | ☐ |
| Nov 30 – Dec 2 | Model classes (house, rooms, items, objectives) + window with room panel, inspect, pick up, move, pop-ups. Rooms 1–2: word puzzle, Master Key, front door rules, neon ink | ☐ |
| Dec 2 – Dec 4 | Rooms 3–5: color mixing, shape sorting, family photo, Heart Key, escape + ending screen | ☐ |
| Dec 4 – Dec 7 | Auto-save + Continue + sample save; tabs (Objectives with filter, Found clues, Inventory). **Dec 7: feature freeze** | ☐ |
| Dec 7 – Dec 9 | Bug fixes, write-up, slides, demo practice. Could features only if everything Must works | ☐ |

## Risks
| Risk | What I'll do about it |
|---|---|
| Five puzzles is a lot for the time | Build them in room order; a simple working version first, details after (D2 trimming) |
| The word puzzle's colors are tricky | Write the letter check as its own small model method with tests |
| Save/load misses a world change (sink, curtains, doors) | Keep every world change as a true/false field in one manager class; test a save/load round trip |
| Swing is new to me | Claude builds the UI in small steps and marks it `// BEYOND CSC110:`; I run the app after each step |
| Running out of time to "hash out the details" | Feature freeze Dec 7; hint button and Easter egg only after that |

## Manual test checklist
| # | Do this | Expect this | Pass? |
|---|---|---|---|
| 1 | New Game, click past the intro | Room 1 with description, things to inspect, objective "Solve the Wordle" | ☐ |
| 2 | Inspect the pink curtains | A short description; nothing else changes | ☐ |
| 3 | Guess "abc", then "ke", then "cat" | Gray letters for "abc"; "ke" rejected (not 3 letters); "cat" rejected because "a" and "c" are gray | ☐ |
| 4 | Guess "key" | Door appears with the Master Key; objective checks off | ☐ |
| 5 | Leave by the front door before opening door 2 | "Shot on sight" pop-up → OK → start screen → New Game → fresh Room 1, no pop-up (Continue instead → same game + "weird fuzzy feeling") | ☐ |
| 6 | Use the Master Key on door 2 | "Front door status: Locked", "The game begins", objective "Find your way out" | ☐ |
| 7 | Try the front door now | Message that a second lock needs a key | ☐ |
| 8 | Paint the Christmas tree, then the bookshelf | "Nothing happened", then "No result" | ☐ |
| 9 | Paint the woman's painting twice | 1989 + door 3 the first time; "Completed" the second, no new reward | ☐ |
| 10 | Mix red + white and paint the canvas | "Don't do that again. Don't ever do that again" | ☐ |
| 11 | Mix yellow + black, click the 3 white spots on the canvas | Each spot turns green (no pop-up); then the memory pop-up and door 4 | ☐ |
| 11b | Hold Green Paint, click Eat, then Continue | "MMMmm.. Yummy" → "You died" → start screen → Continue → same room, paint still there, "weird fuzzy feeling" | ☐ |
| 12 | Put a shape in the wrong hole | ":( Wrong Shape. Try Again." | ☐ |
| 13 | Find the 4 photo pieces | Counter goes 0/4 → 4/4; painting, light switch, Heart Key | ☐ |
| 14 | Use both keys on the front door | Ending screen | ☐ |
| 15 | Check the tabs; set the filter to Solved | Found clues and Inventory are right; filter shows only solved puzzles | ☐ |
| 16 | Close the app mid-room, reopen, Continue | Same room, same items, same puzzles and opened places | ☐ |
