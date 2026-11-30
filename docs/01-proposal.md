# Project Proposal

**Name:** Bekah Esquivel
**Project:** Escape Room Adventure
**App name:** Hidden in the Colors
**Repo link:** https://github.com/Bunny78431/csc110-final-project

## My idea in two sentences
Anyone who likes puzzles can play an escape room set in a dark house full of small puzzles and odd paintings on the walls.
The player has to find keys and clues and solve puzzles to get through the house, because if they don't get through, they don't get to go home.

## My twist / theme
I love to paint and do puzzles, so my escape room is art-related: a dark house with odd paintings on the wall and small puzzles in each room.

Before the escape room begins, a backstory displays on the screen to set the scene. A woman is in a rideshare with a man. She asks a few
questions, but he doesn't respond. After a few minutes, he pipes up in a low hum voice: "Have you ever wanted to be a millionaire?"
She laughs with a bit of uneasiness and says of course. Silence for another few minutes, until they arrive at a stop sign and the man
says, "Turn left and you can go home. Turn right, and you can find out if you're the lucky one." The woman says, "Let's go right, I'm intrigued."

The year is 2014. The house has five rooms, and each room's puzzle is a memory from her childhood. An objectives list shows
the player what to do next: each objective starts hidden, appears when it's unlocked, and moves to the bottom once it's done.

- **Room 1 (playful):** bookshelves, knick knacks, a safe and silky pink curtains. The player solves a 3-letter word puzzle (answer: "key")
  to find the Master Key, which opens every door. Until room 2 opens, the player can leave through the front door, but then they are
  "shot on sight" and have to try again.
- **Room 2 (trapped):** opening it locks the front door ("Front door status: Locked"). A tall room full of paintings. Using the neon
  ink on the painting of a blonde woman in a birthday hat reveals the date 1989 and the door to room 3.
- **Room 3 (kitchen):** the player mixes yellow and black from the palette to make green and finishes a canvas of a place the
  family vacationed.
- **Room 4 (child's room):** the player sorts 6 shapes into the right holes on a board.
- **Room 5 (familiar living room):** the player finds 4 torn pieces of a family photo (behind the pink curtains, in the kitchen
  sink and cabinet, and in the dollhouse). Completing it reveals a painting of the same family dated May 10th, 1989, and a heart key.

The way out is back through the front door, which needs the Master Key and the Heart Key. When she escapes, an ending message reveals
that the house is about her mother, who died of a quick-acting cancer after her 4th birthday. Her mother left her money to her daughter,
knowing she would be smart enough to find her way out and deserve it.

Wrong actions get clear, sometimes funny messages (like "Don't do that again. Don't ever do that again"). The intro and the ending
are simple screens that say "click to continue." My full notes are in `docs/game-details.md`.

## Requirements checklist
- [ ] Five connected rooms (my game has exactly 5)
- [ ] At least three usable items
- [ ] At least three puzzles
- [ ] Show room descriptions, available exits, and discovered clues
- [ ] Collect items and use items
- [ ] Move between rooms
- [ ] Enter puzzle answers
- [ ] At least one item unlocks access (the key from room one opens room two)
- [ ] At least one puzzle depends on an earlier discovery
- [ ] Clear feedback for invalid moves, unavailable items, and incorrect actions
- [ ] A solved puzzle cannot award the same reward again
- [ ] Inventory search by name, or a puzzle filter by solved status
- [ ] Progress summary based on actual discoveries
- [ ] A reachable escape ending that requires all three puzzles to be solved
- [ ] Save and reopen the current room, inventory, puzzle states, and changes to the world

## The 60-second demo I imagine
The intro screen appears and I click past it. Then I'm in the house, with instructions at the top ("play the game" or something
like that) and a clue to find the key to room 2. Room 2 opens up, and a message pops up saying the front door just slammed shut.
I click it away, and I have to find the next clue to the next room.
Then I load a saved game that's near the end, unlock the front door, and escape. The demo shows that you can enter the rooms,
make progress, save, and leave.

## One stretch goal (if time allows)
A hint button that gives the player a hint for the room they're in.
Easter egg: using the ink on the family painting in room 5 unlocks a key to the safe, which holds memorabilia.

## My biggest worry
Not having enough time to hash out the details. My plan: I prefer to work by overstating and fleshing out the details first,
then trimming them down after.
