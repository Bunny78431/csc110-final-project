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

## Nov 30, 2026 — Clickable UI prototype
- **Goal:** Build and click through the HTML prototype of Hidden in the Colors (due Nov 30).
- **What I asked for:** Build the whole game as a prototype first, then find errors as we go; the intro is a backstory you click to get rid of.
- **How I steered / corrected Claude:**
  - Hid the Search button until the photo hunt starts so the curtains don't give the secret away, then had it appear on every object, not just the 4 spots with pieces.
  - Found the word puzzle confusing (real words like "mom" rejected) and asked for a Wordle-style colored keyboard.
  - Asked to split doors and exits into their own Navigation tab, with an Unlock button that turns into a non-clickable "Unlocked" label.
  - Asked for the same "a door appears" message after every puzzle, including after "We vacationed here growing up!"
  - Asked for labeled holes in the shape sorter so a square only goes in the square hole.
  - Hid the cloth/painting in Room 5 until the photo is done, and asked for it to be usable with the neon ink.
  - Questioned the confusing "Two keys... two locks" message, and asked for "This fell from the portrait!" on the Heart Key.
  - Kept the intro, ending, and item wording to rewrite myself later; added per-puzzle hints and more color to the Could list.
- **What I learned:** A prototype is a cheap rough draft for finding problems before writing Java; some prototype fixes changed the real design (new `House.unlockDoor` method, the family painting is added at 4/4).
- **Next:** Fix manual test #3 ("abc" isn't a real word), then `/build-feature` to build the real Swing window.

## Nov 30, 2026 — Model skeleton (House, Room, Item, Objective)
- **Goal:** Build the first model classes so the game has rooms, doors, items, and objectives.
- **What I asked for:** Show me my next steps, then start /build-feature on the model classes.
- **How I steered / corrected Claude:**
  - Approved the mini-plan (model only, no window yet) and kept "Escape the house" as objective 6's wording for now.
  - Asked whether to add an "Enter the house" button; agreed to skip it because the intro story screen already does that job.
- **What I learned:** You can always walk back a room because you came in through that door, which is already open.
  Going forward needs a check because the next door must be solved and then unlocked with the Master Key.
  The front door is different: it gets its own method later.
- **Next:** /build-feature for the Swing window (room panel, inspect, pick up, move, pop-ups).
  Still to fix: manual test #3 ("abc" isn't a real word).

## Dec 2, 2026 — First Swing window (start screen, intro, room, navigation)
- **Goal:** Build the first playable window: start screen, intro story, room panel with Inspect / Pick up, and navigation.
- **What I asked for:** Start /build-feature on the next item in the plan, then run the app and give notes on what looked wrong.
- **How I steered / corrected Claude:**
  - Replaced the Navigation tab with a "Room Puzzle" tab and moved navigation to the right side, always visible.
  - After running it, asked for the room puzzle and the items in the room to be two separate tabs.
  - Reported black lines showing under the 1st, 3rd and 5th Inspect buttons, and that the text was too tiny.
  - Changed the intro hint to "Click the screen to enter the house" and asked for it to be bigger.
  - Turned down all three of Claude's navigation layouts as they were and mixed my own: B's map with all rooms
    listed but hidden ("???"), A's Leave / Unlock buttons, and bold for the current room instead of a "(here)" label.
  - Decided the front door shows no status until it locks, then reads "Front Door: Locked".
  - Asked Claude to show the layout questions again as text, because I couldn't give notes in the pop-up question box.
- **What I learned:** The panels don't remember the game. After every click they redraw everything from House,
  so the screen always matches the game. Swing's UIManager changes every font at once, but only before the window is built.
- **Next:** Check the new map, bigger text, and black-line fix in the app, then /build-feature the word puzzle (Room 1).
  Still to fix: manual test #3 ("abc" isn't a real word).

## Dec 2, 2026 — Word puzzle (Room 1) + click-through pop-ups
- **Goal:** Build Puzzle 1 (the 3-letter word puzzle) and make pop-ups easier to click through.
- **What I asked for:** /build-feature on the next item. Before starting, asked what to submit for the `plan-design-prototype` tag (I submitted the tag link).
- **How I steered / corrected Claude:**
  - After running the app, said the spacing was odd and asked for the keyboard to sit right under the tiles.
  - Asked to type with my laptop keyboard, not only the on-screen keys.
  - Asked for "Solved!" to show for a moment before the "A door appears" pop-up.
  - Asked for multi-part messages (Unlocked! / Front door locked / The game begins) to be one pop-up you click through instead of three separate pop-ups (D27).
  - Noticed a text cursor showing in the pop-up; decided it's not important to fix now.
- **What I learned:** Only gray letters get blocked, not yellow ones (I first thought `elk` would be rejected after `eke`, but `e` was yellow there, so it's allowed).
  With `pageNumber <= pages.length` the code would try to read one page past the end of the array, which doesn't exist.
- **Next:** Re-check typing on the laptop keyboard. Then /build-feature for the front door ("shot on sight" early exit + Try again).
  Still to fix: manual test #3 ("abc" isn't in the word list, so that step needs a real word like "bat").

## Dec 2, 2026 — Neon ink (Room 2) + Use button
- **Goal:** Build Puzzle 2 (neon ink on the woman's painting) and a way to Use an item on things in a room.
- **What I asked for:** /build-feature on the next item, then ran the app with `bash run.sh`.
- **How I steered / corrected Claude:**
  - Agreed to a temporary "Holding:" drop-down (D28) until the Inventory tab exists, and asked Claude to remind me
    it's temporary if I try to change it.
  - Asked whether we were still doing the front door from last session's plan. Claude said it's the next feature (one feature per chat).
  - Ran the app and checked it: everything looked right, no changes needed.
- **What I learned:** In `useNeonInk`, the `womanPaintingDone` check has to come before `foundClues.add("1989")`.
  I first thought swapping them would show the clue too early, but really the second use would add "1989" again
  (a double reward). Check whether it's done before changing anything.
- **Next:** /build-feature for the front door ("shot on sight" early exit + Try again, and the "second lock" message).
  Still to fix: manual test #3 ("abc" isn't in the word list).

## Dec 3, 2026 — Front door (shot on sight + escape)
- **Goal:** Build the front door: leaving early gets you shot, a locked door needs the Master Key and Heart Key, escaping shows the ending.
- **What I asked for:** /build-feature. Claude picked Puzzle 3 (color mixing).
- **How I steered / corrected Claude:**
  - Pointed out that two sessions in a row Claude said the front door was next, but /build-feature kept picking the next puzzle.
    Asked to do the front door now and Room 3 next session.
  - Said yes to Claude drafting the ending text from my notes (I'll rewrite it in my own words) and to going back to the start screen after the ending.
  - After running the app: asked for "shot on sight" to be a pop-up like door unlocking instead of a full screen (D29).
  - Then asked that closing that pop-up go back to the start screen, so the player has to click New Game.
  - Asked Claude not to tell me when the game window closes, only when there's an error.
- **What I learned:** (not filled in: I didn't answer the check-yourself question about the order of the checks in `useFrontDoor()`)
- **Next:** /build-feature Puzzle 3 (color mixing + click to paint). Already decided: block a second Green Paint, and say "Completed" for mixing after the canvas is done.
  Still to do: rewrite the ending text in my own words. Still to fix: manual test #3 ("abc" isn't in the word list).

## Dec 3, 2026 — Puzzle 3 (color mixing + clickable canvas) and eating the Green Paint
- **Goal:** Build Room 3's puzzle: mix yellow + black into Green Paint, then paint the canvas to reveal door 4.
- **What I asked for:** /build-feature for Puzzle 3, as planned last session.
- **How I steered / corrected Claude:**
  - Added a new idea before Claude started: an **Eat** option for the Green Paint that kills you, and a **Continue** button
    so players pick up where they left off (D30).
  - Decided the paint stays in the inventory after Continue, and Continue works after **both** deaths, without changing how the front door works.
  - After running the app: changed it so **only Continue** shows "This house gives me a weird fuzzy feeling", and New Game is a clean start.
  - Rewrote the messages: "MMMmm.. Yummy" → "You died" (first tried "You have died from paint poisoning", then shortened it).
    The memory pop-up became "I remember this! We vacationed here growing up!" → "A door appears!" on 2 pages.
  - Asked for the canvas to be a real picture. Then said "Click to paint" pop-ups felt like "hit X and do it again",
    so the shapes are now clicked directly (D31). Changed Claude's "needs Green Paint" wording to "You can't use this here".
  - Asked for a pause after the last spot turns green before the memory pop-up, like the word puzzle.
  - Asked for notes for later: picking up an item shouldn't change what you're holding (Inventory tab), and more detail in the painting (Could).
- **What I learned:** (not filled in: I didn't answer the check-yourself questions about `canvasClicks++`, `spot < paintedSpots`, or counting down in `findSpotAt`)
- **Next:** /build-feature Puzzle 4 (shape sorting). Still to do: rewrite the ending text. Still to fix: manual test #3 ("abc" isn't in the word list).

## Dec 3, 2026 — Puzzle 4 (shape sorting) + click-anywhere pop-ups
- **Goal:** Build Room 4's shape sorter: click a shape, then a hole; all 6 placed → "What a creative kid" and door 5.
- **What I asked for:** /build-feature. Claude picked Puzzle 4 (next unchecked Must).
- **How I steered / corrected Claude:**
  - Chose drawn shapes and a board with holes in a mixed-up order (option A) over plain name buttons.
  - After running the app: said the board sat too far below the shapes (same problem the Wordle board had), so it now sits right under them.
  - Asked for every pop-up to close/advance when clicking anywhere in it, not just OK or X.
- **What I learned:** (not filled in: I didn't answer the check-yourself questions about the order of checks in `House.placeShape` or sharing one `MouseAdapter`)
- **Next:** /build-feature Puzzle 5 (family photo pieces 0/4 → painting, light switch, Heart Key). Still to do: rewrite the ending text. Still to fix: manual test #3 ("abc" isn't in the word list).

## Dec 4, 2026 — Puzzle 5 (photo hunt, light switch, Heart Key) + fixes
- **Goal:** Build Room 5's puzzle: search the house for 4 photo pieces, which leads to the Family painting and the Heart Key.
- **What I asked for:** /build-feature. Claude picked Puzzle 5 (next unchecked Must). After running the app I also asked for:
  "You died" after being shot, Delete/Backspace in the Wordle, the canvas counter showing 3/3, and Space to close pop-ups.
- **How I steered / corrected Claude:**
  - Found 3 bugs by playing: Backspace/Delete didn't work in the Wordle, the canvas stayed at "2/3 painted", and
    "shot on sight" had no "You died" like the paint death.
  - Changed how the Heart Key appears (D32). Claude first put it in Room 5 at 4/4, then suggested "Search the painting".
    I came up with my own idea: the room only shows "???" until you flip the light switch, which reveals the painting.
  - Removed hint lines Claude wrote ("If only there were more light", "...for now") because they gave too much away.
  - Changed it again after playing: Flip only says the lamp turns on, and the key and date appear only when you **Inspect**
    the painting. I chose this over Claude's pick (Search), knowing it breaks the "Inspect never changes the game" rule, to see how it plays.
  - Said clicking every pop-up felt unnatural. Picked "short replies in a message line" for later (Should list) and
    asked for Space to close pop-ups now, keeping Enter (D33).
  - Also in this commit: my change so clicking a finished shape board says "Completed" (made before this chat).
- **What I learned:** (not filled in: I didn't answer the check-yourself questions about piece numbering,
  the order of checks in `flipLightSwitch()`, or deleting `paintingInspected = true`)
- **Next:** /build-feature: Go buttons for every open room (jump straight to Room 1) + "In this room" as the default tab
  when entering a room (D34, plan already agreed). Then: short replies in a message line.
  Still to do: rewrite the ending text. Still to fix: manual test #3 ("abc" isn't in the word list).

## Dec 4, 2026 — Go to any open room (D34) + 2-page Wordle message
- **Goal:** Make moving through rooms easier before building the tabs.
- **What I asked for:** Claude proposed the tabs feature next; I asked to first fix moving between rooms
  (the D34 plan from last session): Go buttons for every open room, and "In this room" as the default tab.
- **How I steered / corrected Claude:**
  - Put the tabs feature on hold to do the room-movement fix first.
  - Asked for a "A key is revealed" message after the Wordle. Claude added a line under the board; after running
    it I found the board grew oddly and decided I didn't want text there. I realized what I really wanted was the
    existing "A door appears! A key hangs above the lock" pop-up split into 2 click pages, so Claude removed the line and split it.
- **What I learned:** (not filled in: I didn't answer the check-yourself questions about `canReach` starting at door 2,
  or why splitting the pop-up only needed a String change)
- **Next:** /build-feature tabs (Objectives with filter, Found clues, Inventory). Open questions: move Holding + Eat into
  the Inventory tab or not; do hidden puzzles count as Unsolved. Later: short replies in a message line (Go still shows a pop-up).
  Still to do: rewrite the ending text. Still to fix: manual test #3 ("abc" isn't in the word list).

## Dec 4, 2026 — Tabs: Objectives, Found clues, Inventory (D35)
- **Goal:** Build the side tabs, the last big UI piece before saving.
- **What I asked for:** The tabs feature. I picked option A: move Holding + Eat into the Inventory tab, with Hold/Look buttons for each item.
- **How I steered / corrected Claude:**
  - After the first run, I said the objectives looked odd. "Solve the Wordle" looked like a title, so I asked for a marker on the
    current objective (now ▶ with a gold box). I asked for more color so you can see which tab is open. I had the "Show puzzles" and
    "Things you've noticed so far" labels removed, and "Holding: nothing…" removed from the room tab because it was redundant.
    I kept the check marks and the Inventory Holding line.
  - Asked for more descriptive clues, and renamed objective 2 from "Find your way out" to "Use the ink".
  - Found that the tabs wrapped onto 2 rows and jumped around when clicked, so they now stay in one fixed row. Asked to widen
    the side panel, and to make the Holding line a highlighted bar (later both Holding bars match).
  - Asked for "This room has no puzzle." in room 2, and a new objective "Investigate the noise" that is checked off by the light switch.
  - Noticed that only the Neon Ink is really held and used, and added a Could item to rework items. Asked that Green Paint must
    be held to paint or eat it, and that the error match the others ("You can't use this here").
- **What I learned:** (not filled in: I didn't answer the check-yourself questions)
- **Next:** Auto-save + Continue + sample save file (last Must item, feature freeze Dec 7). Still to do: rewrite the ending text
  and the clue wording (Claude drafts). Still to fix: manual test #3.

## Dec 6, 2026 — Auto-save + Continue + sample save (D36)
- **Goal:** Build the last Must feature before the Dec 7 feature freeze.
- **What I asked for:** Auto-save, Continue that loads the save, and a Load sample button with a sample save for the demo.
- **How I steered / corrected Claude:**
  - Claude suggested deleting the save after escaping (so Continue is greyed out). I chose to keep it: Continue after
    the ending puts the player back in the house so they can look back through the rooms.
  - Claude suggested the sample save could start in Room 1, one click from escaping, if the demo was short. I said my demo
    is longer than 60 seconds and chose Room 5 so I can show more of the game (light switch, painting, Heart Key, escape).
  - Ran the app 3 times: Continue after closing, death → Continue, sample → escape → Continue. All worked;
    ticked manual tests #5, #11b, #16.
  - Ticked "Use an item on a thing" and changed manual test #3 from "abc" to "cat" (fixes the old "abc isn't a word" problem).
- **What I learned:** (not filled in: I didn't answer the check-yourself question about clearItems() in applySaveLines)
- **Next:** Change game text (descriptions, labels, messages) one room at a time or as one list (docs/game-text.md);
  rewrite the ending text. Feature freeze Dec 7. Then run the full manual test checklist, write-up, slides, demo practice.

## Dec 8, 2026 — Rewrite game text, intro and ending
- **Goal:** Replace the game's descriptions, names and messages with my own wording before the feature freeze.
- **What I asked for:** To reword almost all the descriptions and items. I asked for an easier way to do it that clearly
  showed which renames were high risk, so Claude made a fill-in worksheet (`docs/text-rewrite.md`) with 🟢/🟡/🔴 risk labels.
- **How I steered / corrected Claude:**
  - Decided to reword only and not rename any 🔴 names. I renamed only 🟢 safe ones (Child's drawing, White bed frame, three room names).
  - Asked for name ideas for the child's room. Claude's pick was "The Little Bedroom", but I chose **The Playroom**.
  - Changed "You don't see that here." and "You don't know what you're looking for yet." to "No result".
  - Noticed the intro and outro weren't in the worksheet, and gave my own versions. They replaced Claude's draft ending.
  - Ran the game and checked that the new text looks right.
- **What I learned:** (not filled in: I didn't answer the check-yourself questions about `useNeonInk()` or `\"` in Strings)
- **Next:** Upload my teacher's file. Then run the full manual test checklist, write-up, slides, and demo practice.

## Dec 8, 2026 — Full manual test checklist
- **Goal:** Check that every Must feature works before the Dec 9 submission.
- **What I asked for:** Asked Claude to run the manual checklist or show it to me. Claude can't click the app, so it ran the
  34 JUnit tests (all pass) and gave me the checklist in playthrough order.
- **How I steered / corrected Claude:**
  - Played one full New Game and all 14 remaining tests passed. All 17 are now ticked.
  - Found that one clue in the Found clues tab is long enough to need a scroll bar, and the scroll is very slow. I decided it's
    not important with the time left, so it stays a known small issue (Claude found the cause: the default scroll speed in `SidePanel`).
- **What I learned:** The JUnit tests only check the model rules. The Swing screens can only be checked by playing the game.
  `/final-writeup` makes the write-up and concept map, and `/demo-prep` makes the presentation, so the write-up comes first.
- **Next:** /final-writeup (concept map + write-up), then /demo-prep (demo script, slide content, practice Q&A),
  slides PDF, and a fresh-download test before class.

## Dec 8–9, 2026 — Concept map + final write-up
- **Goal:** Finish the concept map and the final write-up (due Dec 9), and polish the README.
- **What I asked for:** /final-writeup. Asked Claude to draft its sections overnight so I could sleep and
  write my own sections in the morning.
- **How I steered / corrected Claude:**
  - Picked my own top 3 (objects holding objects, if/else, booleans) instead of Claude's suggestions
    (filtering, if/else, parallel arrays), and asked to approve the grammar fixes before anything was written.
  - Removed the rideshare detail from Claude's overview.
  - Kept my own wording for section 8 #3, and asked for "transition" instead of Claude's "move" in #2.
  - Asked Claude to teach me more about classes; chose if/else as the concept I understand better instead.
  - Decided the text cursor in pop-ups stays a known small issue.
- **What I learned:** if/else checks in `checkGuess` catch each kind of bad input before a guess is accepted;
  `mixColors` uses `&&` (both colors right) and `||` (order doesn't matter); items are what you carry,
  objects stay in a room.
- **Next:** /demo-prep (demo script, slides content, practice Q&A), slides PDF, and a fresh-download test before class.

## Dec 9, 2026 — Demo prep: demo script, slides, PDF
- **Goal:** Get the demo script and slide deck ready for today's presentation.
- **What I asked for:** /demo-prep. Then, short on time, asked Claude to fill in most of it and build the slide deck, open the PDF, and push.
- **How I steered / corrected Claude:**
  - Picked the Heart Key + light switch as my steering moment and explained why in my own words: hiding the key behind the
    painting forces the player into the story and the mystery of how the woman is connected to the house.
  - Picked the Eat-the-paint death as my second moment, because of Chris and because it shows a player can reload the game.
  - Had Claude build the deck because of time. Slides 5 and 6 use my own words from the concept map and write-up.
- **What I learned:** (not filled in: I skipped the practice Q&A because of time)
- **Next:** Swap in a real game screenshot on slide 2, practice the demo out loud with a timer, upload `docs/slides.pdf` to Canvas.

## Dec 17, 2026 — The big upgrade: room pictures, sound, difficulty, hints, the easter egg
- **Goal:** Turn the game into something amazing, all in one go.
- **What I asked for:** To "go crazy" and build everything at once. When Claude asked which upgrades, I picked all four:
  the easter egg + safe, illustrated rooms, sound and music, and difficulty + hints + stats.
- **How I steered / corrected Claude:**
  - Told Claude to keep my existing text (descriptions, intro, ending, messages) exactly as-is. All new text is Claude's
    draft, listed in `docs/new-text-drafts.md` for me to rewrite.
  - Told Claude to build everything first and said I'd review every button and look for bugs myself afterward,
    instead of approving each feature one at a time.
- **What I learned:** (not filled in yet)
- **Next:** Play through every button (Easy, Normal, Hard, Hint, the pictures, Music/Sound, the safe), report bugs,
  and rewrite the draft text in my own words.

## Dec 19, 2026 — Room 1 polish, round by round
- **Goal:** Go through every button in Room 1 and make it look, sound and play the way I want, before moving on to Room 2.
- **What I asked for:** Three rounds of written notes (13, then 7, then 3 items) covering sounds, the click menu,
  the tabs, the word puzzle and the Library art. I had Claude do each batch in rounds, one commit per round, and test the game myself at the end.
- **How I steered / corrected Claude:**
  - Switched from "one round at a time" to "all rounds at once" once I knew the tradeoffs (one commit per round so any round can be undone).
  - Chose the answers on unclear notes: shotgun pump only when shot, REVEAL as a 6-letter answer, Found clues tab first, then changed it
    to a plain Room Items list and dropped the big story clues.
  - Rejected art that didn't look right: the tall church window (made it smaller, then a half-circle on a short strip),
    the fairy (looked like someone face-down on a lily pad, so I replaced it with a silver constellation), the bench pillow, and the extra painting.
  - Caught missing words (RATION) and had Claude switch to a real public-domain dictionary instead of a hand-written list.
  - Rewrote hint 2 of the word puzzle ("contains R and V") and the safe's description in my own words.
- **What I learned:** (not filled in yet)
- **Next:** Any last Room 1 notes, then Room 2 (the Gallery), the same way.

## Dec 20, 2026 — Rooms 2, 3 and 4 polish
- **Goal:** Polish Room 2 (Gallery) and Room 3 (Kitchen) together since Room 2 was simple, then move on to Room 4 (Playroom).
- **What I asked for:** Four rounds of notes covering the paintings, a Kitchen hint, the floor, sink and cabinets, a much more
  detailed canvas and palette, the wrong-mix replies, the closet, bed, dollhouse and fairy lights, the shape sorter, and puzzle
  backgrounds that match each room. I also asked for two Room 1 fixes: a "Click!" lock sound instead of the shotgun-like one,
  and New Game opening on Objectives.
- **How I steered / corrected Claude:**
  - Kept sending back art that didn't look right, round after round:
    - The 3D sink became a flat sink with no countertop, and then a thin bar countertop with only the faucet.
    - The cabinets were too pale, then too dark, and ended up a light dusty rose between the wall and the backsplash.
    - The round bushes became hedges lining the cottage, and the unpainted hedges became coloring-book outlines.
    - The painting spilled outside its border until I pointed it out.
    - The bed lost the second pillow and the heart, and now has one pillow leaning on one arm.
  - Caught a covered-up painting in the Gallery, and asked for the Kitchen wallpaper to be light yellow and the floor silver.
  - Answered Claude's questions about Room 4: the TOYS box is just decoration, the cabinets are dusty rose, and the shape sorter
    went side by side first. Later I changed it to a play mat stacked over the board.
  - Wrote the wrong-mix escalation myself ("Don't do that again…" → "C'mon man." → "Dude.", plus "You've already tried that.").
  - Renamed the bed to "Gray bed frame" once it turned gray.
- **What I learned:** (not filled in yet)
- **Next:** Room 5 (the Family Room), polished the same way.

## Dec 22, 2026 — Room 5 polish, the safe keypad, and the story dates
- **Goal:** Polish Room 5 (the Family Room), plus a few game-wide fixes.
- **What I asked for:** The paint-death sound to wait for the "You Died :(" page; a visible night stand and bench in the dark,
  a more worn couch, a moodier layout, a draped cloth, a detailed birthday painting, wall texture and a rug; a centered, bubbly
  "Your Stats:" screen without mistakes; and a way to type a code into the safe (050889, May 8th). Then: the cassette playable
  in the TV, a heart lamp base, a brown frame, a cuter rug, more spacing, the girl looking 4, Mom matching Room 2, no party hat
  in Room 2, and a better ultrasound.
- **How I steered / corrected Claude:**
  - Redesigned the Room 5 layout myself: door, switch, a different-colored couch, then the TV and lamp together on a night
    stand with a door, and a darker room.
  - Caught a random box on the couch.
  - Pointed out the safe had no way to type a code. Agreed with dropping the Silver Key.
  - Sorted out the ages: she's 4 in every memory and 25 in 2014. I picked "born May 8th, 1989, party in 1993."
  - Added my own idea: Mom holding a sonogram in the Gallery painting.
  - Caught that the girl looked too old, and that Mom's hair didn't match Room 2 and covered her body.
  - Asked to remove the Gallery party hat.
- **What I learned:** (not filled in yet)
- **Next:** Rewrite the draft text in `docs/new-text-drafts.md` in my own words. Play through the whole game once more.
