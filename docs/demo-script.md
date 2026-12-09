# Demo Script
<!-- Drafted with /demo-prep on Dec 9. About 3 minutes. Say it in your own words; the "Say" column is a guide, not a script to read. -->

**The story:** Maya loves puzzle games and painting. She's got a few minutes and wants a spooky escape room she can
actually finish. Let's follow her from the front door to the way out.
*(Maya is a stand-in player. Swap in any name you like.)*

**Reset before demo (same start every time):**
1. Open a terminal in the project folder and run `run.bat` (or `bash run.sh`).
2. **New Game** always starts fresh, so part 1 is the same every time.
3. For part 2, close the window, run `run.bat` again, and click **Load sample (Room 5)**. It loads `data/sample-save.txt`:
   Room 5, every puzzle done, 4/4 photo pieces, light still off.
4. Before class: play through this whole script once so you know it works on the class computer.

## Part 1: The start (about 1.5 min)
| # | Click / do | Say (one sentence) | Shows |
|---|---|---|---|
| 1 | Start screen → **New Game** | "Maya's rideshare drops her at a strange house, and she goes inside." | Start screen, intro |
| 2 | Click the intro screen | "She's in The Library. The room description is on the left and her goal is in the Objectives tab: Solve the Wordle." | Room description, objectives |
| 3 | **Room Puzzle** tab → type `cat` + Enter | "The Wordle colors each letter, and gray means that letter isn't in the word." | Entering puzzle answers |
| 4 | Type `cat` + Enter again | "If she tries a gray letter again, the game stops her and says which letter is blocked." | **Mistake handled** |
| 5 | Type `key` + Enter | "Solved! A door appears with the Master Key hanging above the lock." | Puzzle solved, door appears |
| 6 | **In this room** → **Pick up** the Master Key → open the **Inventory** tab | "The key goes into her inventory." | Collecting items (**something changes**) |
| 7 | Navigation → **Leave** (front door) | "Maya tries to leave early... and gets shot on sight. Sorry Maya." | Funny death, back to start screen |
| 8 | Start screen → **Continue** | "The game auto-saves after every action, so Continue puts her right back, Master Key and all." | **Save and reopen** |
| 9 | Navigation → **Unlock** on room 2 | "The Master Key opens door 2, but the front door locks behind her. Now the game really begins." | An item unlocks access; door status changes |

## Part 2: Jump to the end (about 1.5 min)
| # | Click / do | Say (one sentence) | Shows |
|---|---|---|---|
| 10 | Close the window, run `run.bat` again → **Load sample (Room 5)** | "To save time, I'll jump ahead with a sample save: Maya has solved all five rooms and found all 4 photo pieces." | Sample data |
| 11 | **Objectives** tab → filter **Solved** | "The filter shows only the puzzles she's solved, so you can see her progress." | Puzzle filter, progress |
| 12 | Light switch → **Flip** | "She heard something fall in here, and when she turns on the lamp, a family painting appears." | World changes |
| 13 | Family painting → **Inspect** | "The painting has a date in the corner, and a little heart-shaped key hangs from the frame." | Hidden clue, Heart Key |
| 14 | **Pick up** the Heart Key | "Now she has both keys, and a new objective appears: Escape the house." | Inventory + objectives update |
| 15 | Navigation → **Go** to Room 1 → **Leave** | "She goes straight back to the front door, and both keys open it." | Escape needs every puzzle |
| 16 | Click through the ending | "And she finds out why this house felt so familiar." | Ending screen |

## Backup plan
- **Screenshots in the slides:** `docs/images/Room1Screenshot.png` and `Room3Screenshot.png`. Take 2 more before class:
  the Wordle with colored letters, and Room 5 with the Family painting and Heart Key.
- **If the app won't start:** show the screenshots and talk through the same story.
- **If something breaks mid-demo:** close the window, run `run.bat` again, and click **Load sample (Room 5)** to jump to Part 2.
- **If you're running long:** skip steps 7–8 (the death and Continue). Step 10 still shows saving and loading.
