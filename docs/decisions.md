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

## D21: The Search button appears only when the photo hunt starts
**Decided:** No object shows a Search button until "Complete the picture 0/4" is revealed. Then **every** room object gets one (updated in round 2). Only the curtains, sink, cabinet and dollhouse have pieces; everything else says "You search the ... nothing here." and changes nothing.
**Why:** (from clicking the prototype) A "nothing here... yet" message gave the secret away early, and Search only on the 4 right spots would give away where the pieces are.
**Other options:** Always show Search with a "not yet" message.

## D22: Doors have an Unlock button on a Navigation tab
**Decided:** The room panel has two tabs: **In this room** (things, items, puzzle) and **Navigation** (doors and exits). A door shows **Unlock**, which works if the Master Key is in the inventory, and then changes to a plain "Unlocked ✓" label that can't be clicked. New method `House.unlockDoor(int)`.
**Why:** (from clicking the prototype) Mixing things to inspect with doors and exits was confusing, and selecting the key and pressing "Use" on a door was clunky.
**Other options:** Keep doors in the room list and use "select item + Use".

## D23: Word puzzle gets a colored on-screen keyboard and a bigger word list
**Decided:** Wordle-style: a row of empty tiles for the guess being typed, plus a QWERTY keyboard whose keys turn green / yellow / gray. The word list grows to ~380 common 3-letter words (updates D18's "about 150"). Unknown words say "isn't in my word list".
**Why:** (from clicking the prototype) Real words like "mom" were rejected, and you couldn't tell which letters were used up.
**Other options:** Drop the real-word rule.

## D24: The family painting doesn't exist until the photo is complete
**Decided:** No cloth or covered frame is shown in Room 5 before. At 4/4 a pop-up says something fell in Room 5, and a **Family painting** object is added to Room 5. It is a painting, so the neon ink can be used on it (that is where the Easter egg will go).
**Why:** (from clicking the prototype) The player shouldn't know about it early, and the ink needs something to be used on.
**Other options:** A covered frame that's visible from the start.

## D25: Every "door appears" moment uses the same message
**Decided:** Each puzzle that reveals a door ends with the pop-up "A door appears!" (after its own story messages, e.g. "We vacationed here growing up!").
**Why:** (from clicking the prototype) Consistent feedback, so the player always knows a new way forward opened.

## D26: Navigation moves to the right side; the room gets a Room Puzzle box
**Decided:** Updates D22. Navigation is its own box on the right of the game screen, always visible above the Objectives / Found clues / Inventory tabs. It is a small map: the front door, then rooms 1–5. A room shows "???" until its door is open, then its name. The room you're in is **bold** (no "here" label). Rows get a **Leave** (front door), **Unlock** (locked door next to you) or **Go** (open room next to you) button. The front door shows no status until it locks, then reads "Front Door: Locked"; "locked tight, needs two keys" is the pop-up when you try it. This replaces D22's "Unlocked ✓" label. Where the Navigation tab used to be, the room side now has a **Room Puzzle** tab (name may change), next to the **In this room** tab (things to inspect, items to pick up). The room name and description stay above both tabs.
**Why:** (from building the first Swing window) Moving between rooms is done all the time, so it shouldn't be hidden behind a tab click.
**Other options:** Navigation as a 4th tab on the right; tabs on the left side (Room | Room Puzzle).

## D27: Pop-ups are one window with pages you click through
**Decided:** Messages that come in several parts (like "Unlocked!" → "Front door status: Locked." → "The game begins.") show in **one** pop-up. Each click (or Enter) shows the next page, and the last click closes it. `House` still returns one `String` and marks page breaks with `House.NEXT_PAGE` (`"##"`); the new `MessageDialog` class splits it into pages. The word puzzle also shows "Solved!" for 1.5 seconds before its pop-up.
**Why:** (from running the app) Three separate pop-ups meant clicking to close three times, and the "Solved!" moment was skipped straight past.
**Other options:** Keep one long message per pop-up; return an `ArrayList<String>` of pages from House.

## D28: A "Holding:" drop-down picks the item to Use (for now)
**Decided:** (Dec 2) The "In this room" tab has a **Holding:** drop-down listing the inventory, and each room object gets a **Use** button that uses the held item on it.
**Why:** The prototype picks the held item in the Inventory tab, but that tab isn't built until Dec 4–7. Neon ink needed a way to Use items now. When the Inventory tab is built, it should choose the same held item.

## D29: "Shot on sight" is a pop-up, not a full screen
**Decided:** (Dec 2) Leaving early shows "You have been shot on sight." in the normal pop-up. Clicking OK goes back to the start screen. After New Game and the intro, Room 1 opens with the pop-up "This house gives me a weird fuzzy feeling" (only after being shot). The story screen is now only for the intro and the ending.
**Why:** (from running the app) Bekah preferred it to look like the other pop-ups, such as door unlocking, and wanted the player to click New Game to start over.
**Other options:** A full story screen with "Click to try again" (built first, replaced).

## D30: Eating the Green Paint is a second way to die, and Continue works after any death
**Decided:** (Dec 3) An **Eat** button next to the Holding box. Eating the Green Paint shows "MMMmm.. Yummy" then "You died" and goes to the start screen (other items: "You can't eat that."). After **any** death (shot or paint), the start screen's **Continue** puts the player back exactly where they were, Green Paint still in hand. Only Continue shows "This house gives me a weird fuzzy feeling" (after every death); New Game is always a clean start with no pop-up. This replaces the pop-up part of D29. The front door rules don't change.
**Why:** Bekah wanted another funny death, and wanted players to pick up where they left off so dying isn't annoying. One rule ("any death → start screen → Continue resumes") is simpler than treating the two deaths differently, and it will still work once auto-save exists.
**Temporary:** Until auto-save is built, Continue keeps the game only while the app is open. Later it loads `data/save.txt`. The Eat button moves to the Inventory tab with the Holding box (D28).
**Other options:** Paint is gone after Continue (rejected: Bekah wants it still there); Continue only after the paint death (rejected); New Game also shows the fuzzy feeling (built first, then changed after Bekah ran the app).

## D31: The canvas is a clickable picture
**Decided:** (Dec 3) Room 3's Room Puzzle tab shows the palette and, below it, a very basic drawn landscape with 3 white blank spots (0 = grass, 1 = left shrub, 2 = right shrub). Clicking a white spot while holding Green Paint paints **that** spot green with no pop-up; spots can be painted in any order. Clicking the sky, the path or a green spot does nothing. Painting the last spot shows "I remember this! We vacationed here growing up!" then "A door appears!". Clicking without Green Paint says "You can't use this here". The Use button on the Canvas row paints the first blank spot and says "You painted a spot (1/3)".
**Why:** (from running the app) Bekah wanted painting to be visual, and then wanted to click the shapes themselves instead of "Click to paint" pop-ups. So `House` now remembers **which** spots are painted (`boolean[] canvasPainted`) instead of a click count.
**Other options:** Each click fills the next spot, with a "Click to paint (1/3)" pop-up (built first, replaced: it felt like "hit X and do it again").

## D32: Turn on Room 5's light, then look at the Family painting to find the Heart Key
**Decided:** (Dec 4) At 4/4 photo pieces, the "You hear something fall in Room 5" message stays, but in Room 5 the new thing only shows as **"???"** (inspect: "Something hangs on the wall, but it's too dark to see."). The light switch has a **Flip** button. Before 4/4 it says "Click. Nothing happens." After 4/4 it says only "Click! The lamp flickers on." and the "???" becomes the **Family painting**. The **first Inspect** of the painting shows "It's a family painting. In the corner: May 10th, 1989." then "A little heart-shaped key hangs from the frame.", and the **Heart Key** appears to pick up (the date clue is added then too). Later inspects just show the first line. This is the **one exception** to "Inspecting never changes the game", so auto-save must save after that inspect. "Light on" and "painting inspected" are saved.
**Why:** Bekah wanted the key hidden behind actually looking at the painting, and liked the light switch doing something. She wants to see how it plays before deciding if it stays. The "???" tells the player something is there without giving the answer away; Bekah removed hint lines ("If only there were more light", "...for now") because they gave too much away.
**Other options:** The key appears when the light comes on (built first; Bekah wanted it behind the painting); Search on the painting drops the key, keeping the inspect rule (Claude's pick, not chosen); neon ink on the painting (already planned for the Easter egg).

## D33: Space also closes pop-ups
**Decided:** (Dec 4) Space now works like Enter and clicking: next page / close. Enter stays for now.
**Why:** Bekah found clicking every pop-up rough; a key is quicker. A bigger fix (short replies in a message line instead of pop-ups) is on the Should list.

## D34: Go to any open room, and arriving opens "In this room"
**Decided:** (Dec 4, built Dec 4) The Navigation map shows a **Go** button on every room you can reach (every door on the way is open), not just the rooms next to you, so you can jump from Room 5 straight back to Room 1. The front door's Leave/Unlock button still shows only in Room 1. Walking into a different room always switches the left side to the **In this room** tab. Staying in the same room keeps whatever tab you had open.
**Why:** The photo hunt sends the player back to Rooms 1, 3 and 4, and clicking Go one room at a time (and then switching tabs every time) was slow.
**Other options:** Only next-door rooms (the old rule); always reset to In this room after every action (rejected: it would kick you out of a puzzle mid-solve).

## D35: The Inventory tab picks the held item (the Holding drop-down is gone)
**Decided:** (Dec 4, built Dec 4) Each item in the Inventory tab has **Hold** (make it the item you're holding) and **Look** (read its description) buttons. The Inventory tab also has the **Holding:** line and the **Eat** button. The "In this room" tab now just shows "Holding: X". Picking up a new item never changes what you're holding. The held item lives in `GameWindow`, not `House`, because it's a screen choice, not a game rule.
**Why:** The Holding drop-down was a stand-in from Dec 2 until the Inventory tab existed. Bekah picked option A: move it, matching the prototype.
**Other options:** Keep the drop-down and have Hold set it too (B); keep only the drop-down and make the Inventory tab a plain list (C).

## D36: Auto-save in showResult, Continue after the ending, sample save in Room 5
**Decided:** (Dec 6) The game saves to `data/save.txt` every time `GameWindow.showResult` runs (every button), and on New Game and Load sample. **Continue** shows whenever a save exists. After a death it loads the save and shows "weird fuzzy feeling" (D30). After the ending, Continue puts the player back in the house to look around (`revive()` also works on `ESCAPED`). **Load sample** opens `data/sample-save.txt`: Room 5, every puzzle done, 4/4 photo pieces, light still off, so the demo can flip the switch, find the Heart Key and escape. Playing the sample saves over `data/save.txt`. `data/save.txt` is not committed to Git.
**Why:** Saving in the one place every action passes through is less code and can't be forgotten on a new button. It also covers the one inspect that changes the game (D32), which replaces "save after every action except inspecting" (D10). Saving after a plain inspect costs nothing. Bekah wanted players to be able to look back through the rooms after finishing, and wanted the sample in Room 5 so the demo can show more of the game.
**Other options:** Delete the save after escaping (Continue greyed out); sample in Room 1, one click from escaping.

## D37: Keep building after the class, in Java, with more Java concepts
**Decided:** (Dec 13) The class is over; the graded version is the `final` tag. Bekah keeps building the game for fun, starting with the plan's message line, more color, difficulty modes and the easter egg. The code may now use Java beyond CSC110. Bekah offered any language; Claude recommended staying in Java + Swing and Bekah said go ahead.
**Why:** A new language means rebuilding all 21 classes before any new feature. Staying in Java lets new concepts show up inside code Bekah already knows.
**Other options:** Rewrite in another language (e.g. a web game); keep the CSC110-only rules.

## D38: Short replies show in a toast; big moments keep the pop-up
**Decided:** (Dec 13) Short replies ("Nothing here.", "You picked up X", inspect text, photo pieces 1-3, errors) show in a small Xbox-style toast: a dark rounded box at the bottom center of the window that slides up, stays about 3 seconds (4.5 for long text), then fades away. Clicks pass through it. Pop-ups stay for big moments. `House.needsPopUp(message)` decides: any message with more than one page (`##`: new doors, deaths, the 4th photo piece, the Heart Key), plus a few one-page story lines (door unlocked, the second lock, the lamp turning on, "Don't do that again", the weird fuzzy feeling).
**Why:** Bekah (Dec 4): clicking a pop-up for every search felt unnatural. A message line under the room description was tried first (Dec 13); Bekah wanted a classic console-style notification instead. The rule lives in House so it can be tested.
**Other options:** The message line (tried, replaced); a toast for every message, story included (can't pause to read); let each button decide (more code, easy to forget on a new button); a flag House sets during each action (breaks with the 1.5 s delayed pop-ups).

## D39: One warm theme for the whole game
**Decided:** (Dec 13) Every screen uses one warm, nostalgic theme: cream backgrounds, dark cocoa text, dusty rose titles and borders, deep teal for the open tab and the main buttons (New Game, Next/OK), gold behind the current objective. `Theme` holds the colors and sets them as Swing's defaults at start-up; `ThemedButtonUI` draws every button rounded, lighter on hover and darker when pressed. Puzzle colors (Wordle letters, the canvas, the shape blocks, the paint palette) stay as they are.
**Why:** Bekah wanted more color and picked one calm theme over a color per room or a dark mode. Putting the colors in one class means a later change is one line.
**Other options:** A different color per room; dark mode; only the game screen.

## D40: Room pictures you can click ("Look around" tab)
**Decided:** (Dec 17) Every room is drawn as a picture (`RoomArt`) in a new first tab, **Look around** (`RoomScene`). It changes with the game: the curtains pull back, the neon "1989" glows, the canvas turns green, the shapes fill the sorter, the Family Room is dark until the light switch. Clicking an item picks it up, clicking a door uses it, clicking the letter board / palette / shape sorter opens the Room Puzzle tab, and clicking anything else opens a small menu with the same buttons as the list. Entering a room now opens Look around (replaces D34's "In this room" first). The list tab stays for anyone who prefers it.
**Why:** Bekah asked to go all out; the picture makes the house feel like a place. The picture only *reads* the House, so no rule moved out of the model.
**Other options:** Replace the list with the picture (rejected: the list is the reliable fallback); image files (rejected: no assets to draw them, and drawn art can change with the game state).

## D41: Difficulty: Easy, Normal, Hard
**Decided:** (Dec 17) Picked on the start screen and saved (`DIFF|`). Easy: every clickable thing glows, hints go all the way to the answer. Normal: things glow when you point at them, hints stop one short of the answer. Hard: no glow, no hints, and the Wordle clears after 6 wrong guesses. Old saves load as Normal.
**Why:** From the D37 wishlist ("difficulty modes").

## D42: A Hint button that reads the game, not the objective list
**Decided:** (Dec 17) `House.getHintStep()` works out what you should do next from the game state (Wordle not solved, key not picked up, a door still locked...), and `HintBook` holds 3 hints per step. Each press gives the next, clearer hint up to the difficulty's limit. Hint step and level are saved.
**Why:** Between puzzles (for example, right after the Wordle) no objective is "current", so objective-based hints would have nothing to say.

## D43: Stats and a stats screen after the ending
**Decided:** (Dec 17) House counts moves (every reply through `showResult`), mistakes (replies listed in `House.isMistake`), hints used, and play time (a 1-second clock on the game screen only). After the ending, a click shows the stats and a title. Saved as `STATS|`.

## D44: Sound effects and music made in code
**Decided:** (Dec 17) `SoundPlayer` builds every sound from sine waves (no audio files): a soft music-box waltz loops, and each reply plays a sound picked by `House.soundFor` (chime for discoveries, "nope" for mistakes, click for the light, and so on). The cassette tape from the safe switches the music to a lullaby. Music and Sound switches are saved in `data/settings.txt` (not committed). No sound device means the game just stays quiet.
**Why:** No external libraries are allowed, and Java's built-in `javax.sound` can play generated sound.

## D45: The easter egg: neon ink on the Family painting, the Silver Key and the safe
**Decided:** (Dec 17) From game details Part 6. Using the Neon Ink and Brush on the Family painting makes handprints glow and drops a **Silver Key**, and reveals the secret objective (id 7, "Open the safe"). The Silver Key used on the Safe in Room 1 opens it once: a Birthday card, a Cassette tape and a Letter from Mom appear to pick up. Not needed to escape. The keepsakes and all new text are **Claude's drafts** for Bekah to rewrite (see `docs/new-text-drafts.md`).

## D46: The word puzzle answer is REVEAL (6 letters)
**Decided:** (Dec 19) The Room 1 word puzzle changes from KEY (3 letters) to REVEAL (6 letters), with about 590 accepted 6-letter guesses. `WordPuzzle.LENGTH` drives the tiles, keyboard limit and picture. Old saves skip their 3-letter guesses, and a save where the puzzle was already solved stays solved.
**Why:** Bekah's notes: the floating key reward stays, but the word itself should be "reveal".

## D47: "In this room" tab replaced by a Found clues glossary
**Decided:** (Dec 19) The room's list tab is gone: you play by clicking the picture, and each thing opens a bubble menu (bold title, teal/pink buttons; "Inspect" is now "Look closer"). Every thing you look closer at is added once to a glossary in the Found clues tab, saved as `SEEN|name`. This lets rooms have decorations that can't be clicked (the window seat and little paintings in the Library).
**Why:** Bekah's notes: the picture already shows what's in the room, and a list would give away which things are clickable.

## D48: Room Items, Hints tab and How to play (replaces the glossary from D47)
**Decided:** (Dec 19) The Found clues tab becomes **Room Items**: just the names of everything in the current room, listed automatically. The glossary (`SEEN|`) and the big story clues (`CLUE|`) are removed; old saves still load and skip those lines. A **Hints** tab on every mode has "Get a hint" and the hints you've had for your current step (Hard says no hints). The top bar's Hint button becomes **How to play**, which shows the rules in a pop-up.
**Why:** Bekah's notes: listing the names is easier to scan, the big clues were dropped by choice, and the rules should always be one click away.

## D49: Word puzzle guesses come from data/words.txt (ENABLE list)
**Decided:** (Dec 19) The accepted guesses are the ~15,000 six-letter words of ENABLE, a free public-domain word-game dictionary, plus the earlier hand-written words. A small blocklist removes slurs and crude words. `WordPuzzle` reads `data/words.txt` once at start; if the file is missing, any 6 letters count as a word, so the puzzle still works.
**Why:** Everyday words like RATION were being rejected, and a hand-written list would always miss some. The list is too big for a Java String constant, so it lives in a plain text file, like the save files.

## D50: The safe opens with a keypad code (050889), not a Silver Key
**Decided:** (Dec 22) Bekah's notes: there was no way to type a code into the safe, and the code should be **050889**, for May 8th, 1989. The Family painting's date changed from May 10th to **May 8th, 1989**. The Silver Key is gone. Neon ink on the Family painting still reveals the secret objective, and now the date glows as "05 08 89". The Safe's click menu has an **Enter code** button that opens a keypad pop-up (`SafeKeypadDialog`); `House.enterSafeCode` checks the code. A wrong code is a mistake. The right code works even before the ink, and it reveals and completes objective 7. Old saves that list the Silver Key skip it when loading.
**Why:** A code typed on the keypad the safe already shows makes more sense than a hidden keyhole, and it ties the secret to the painting's date.

## D51: Story dates, and the cassette plays in the TV
**Decided:** (Dec 22) Bekah: the daughter is **4** in every painting and memory, and **25 in 2014**. So she was **born May 8th, 1989**: the safe code 050889 is her birthday, and Room 2's neon ink "1989" is the year she was born. The Woman's painting now shows Mom holding up a little **sonogram** (she's expecting her). The Family painting is her **4th birthday party, dated May 8th, 1993**. Mom looks the same in both paintings (blonde hair, blue top).
The **Cassette tape** from the safe no longer changes the music just by being carried. Hold it and **Use** it on Room 5's TV: the lullaby plays and the screen shows music notes. Using it again stops it. The tape stays in the inventory, and "playing" is saved.
**Why:** The ages didn't add up (a May 1989 party would be the day she was born), and a tape you play in the old TV is a nicer moment than music changing on its own.
