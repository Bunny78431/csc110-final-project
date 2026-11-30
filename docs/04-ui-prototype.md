# UI Prototype
<!-- Filled with /ui-prototype on Nov 30. The clickable prototype is docs/prototype/index.html (open it in a browser). -->

**Open the prototype:** `docs/prototype/index.html`

## Screens
| Screen | What's on it | Requirements |
|---|---|---|
| Start (`StartPanel`) | New Game / Continue (only if a save exists) / Load sample (Room 5) | Save and reopen |
| Story (`StoryPanel`) | Click-to-continue text: intro backstory, "You have been shot on sight" + Try again, ending | Escape ending |
| Room panel → **In this room** tab (`RoomPanel`) | Room name + description, things to Inspect / Use (Search only during the photo hunt), items to Pick up, the room's puzzle | Room descriptions, collect & use items, enter puzzle answers |
| Room panel → **Navigation** tab | Door to the next room (Unlock → "Unlocked ✓"), front door in Room 1, exit buttons | Move between rooms, item unlocks access |
| Word puzzle (`WordPuzzlePanel`, Room 1) | Guess board, typing row, colored keyboard | Enter puzzle answers, clear feedback |
| Palette (`PalettePanel`, Room 3) | Black / Yellow / White / Red; pick two to mix; canvas progress | Puzzles, usable items |
| Shape sorter (`ShapeBoardPanel`, Room 4) | 6 shapes, 6 labeled holes | Puzzles, clear feedback |
| Side panel (`SidePanel`) | Tabs: **Objectives** (current bold on top, dark placeholders, done at bottom, All/Solved/Unsolved filter) · **Found clues** · **Inventory** (click an item to hold it) | Discovered clues, puzzle filter, progress summary |
| Pop-up (`JOptionPane`) | One message at a time, click to close | Clear feedback |

## Navigation flow
Start → [New Game] → Intro (click) → Room 1 · Start → [Continue] → last room · Start → [Load sample] → Room 5
Room → Navigation tab → [Unlock] / [Go to Room N →] / [← Back] · Room 1 front door → Shot screen → [Try again] → Room 1, or → Ending → Start

## Errors and messages
All messages are pop-ups that close on click. Main ones in the prototype (wording to be rewritten by me later):
- Word puzzle: "Your guess must be exactly 3 letters." · "\"XYZ\" isn't in my word list. Try another 3-letter word." · "You already know \"c\" isn't in the word."
- Doors: "This door is locked. You need a key." · "That door is locked." · "Front door status: Locked" · "The game begins" · "The Master Key opens the first lock, but there's a second lock. You need another key."
- Items: "Pick an item in your Inventory first." · "That key doesn't fit anything here." · "Nothing happened" · "No result" · "Completed"
- Puzzles: "Don't do that again. Don't ever do that again" · ":( Wrong Shape. Try Again." · "Click to paint (1/3)" · "I remember this!" · "We vacationed here growing up!" · "What a creative kid" · "A door appears!"

## Screenshots
![Room 1: word puzzle with the colored keyboard](images/Room1Screenshot.png)

![Room 3: the kitchen with the color palette](images/Room3Screenshot.png)

## What I found clicking through
Round 1 (my notes):
1. I want to rewrite the intro screen; the wording needs to be really specific. *(later)*
2. I want to rewrite most of the wording after the prototype, like how items are described. The curtains shouldn't hint that there's something there yet. → Search button now only appears during the photo hunt (D21).
3. The word puzzle was the biggest problem. Real words like "mom" said "I don't know this word". → Wordle-style keyboard with green/yellow/gray keys and a much bigger word list (D23).
4. Items in the room and the doors/exits were confusing to read together. → Separate **Navigation** tab (D22).
5. The door button should let me unlock the door, then show "Unlocked" instead of a clickable "Use". → Done (D22).
6. After "We vacationed here growing up!" there should be the same "a door appears" message as the other puzzles. → Done (D25).
7. In Room 4, the holes need to show their shapes too, so a square goes only in the square hole. → Holes are labeled.
8. In Room 5 the player shouldn't know about the cloth until the picture is done. → Nothing shows until 4/4, then a message says something fell in Room 5 (D24).
9. "Two keys... two locks" didn't make sense. → Now says the Heart Key matches the second lock on the front door.
10. The neon ink couldn't be used in Room 5. → The Family painting appears after the photo, and ink can be used on it (Easter egg placeholder, D24).
11. I want to rewrite the ending. *(later)*

Still open: manual test #3 in the plan uses "abc", which isn't a real word, so it gets rejected. The test needs real words (or the real-word rule changes).

Round 2 (my notes):
- The Wordle looks amazing now.
- Once the puzzle pieces objective comes up, "Search" should appear on every item, not just the ones we know have pieces. → Done (D21 updated). Wrong spots say "nothing here."
- A hint should be added later for each puzzle, like "Make sure to check every room for pieces of the picture!" (I'll write them). → Added to the plan's Could list.
- When the Heart Key is picked up it should say something like "This fell from the portrait!" → Done.
- More color later on. → Added to the plan's Could list.
