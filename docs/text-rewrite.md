# Text Rewrite Worksheet

How to use this:
- Type your new wording after `New:`. **Leave `New:` empty to keep the current text.**
- Rough notes are fine. Claude will tidy spelling and put it in the code.
- When you're done, tell Claude: "apply docs/text-rewrite.md".

Risk labels (only matter for **names**; descriptions are always safe):
- 🟢 **SAFE**: only shown to the player. Change freely.
- 🟡 **MEDIUM**: a test checks this exact text. Fine to change; Claude updates the test too.
- 🔴 **HIGH**: the game's rules look for this exact name (and tests, the save file, sometimes the UI).
  Renaming works, but Claude must change it everywhere at once. Old saves with this name won't load right.
  If you're unsure, **keep the name and just reword the description.**

---

## Part 1: Rooms

### Room 1
- 🟢 Name now: The Living Library
  New: The Library
- Description now: Bookshelves, books, knick knacks, a safe and silky pink curtains. This home was lived in.
  New: Bookshelves tower over you, holding knick knacks and aged books; There is a safe in the corner and silky pink curtains covering a window. This home looks lived in. 

### Room 2
- 🟢 Name now: The Gallery
  New:
- Description now: A tall room. Paintings cover every wall. One shelf hangs on the wall.
  New: A tall room, covered in handmade paintings. One shelf hangs on the wall. 

### Room 3
- 🟢 Name now: The Kitchen  *(also appears in the message "The palette is in the Kitchen.", which Claude will update to match)*
  New:
- Description now: Sparkly pink backsplash, tan countertops, flower and lace patterns everywhere. On the dining table: a color palette and an unfinished canvas.
  New: There are tan countertops accented with sparkly pink backsplash - flower and lace patterns surround you. On the dining table there is a color palette and an unfinished canvas.

### Room 4
- 🟢 Name now: The Child's Room  *(also in "The shape sorter is in the Child's Room.")*
  New: The Playroom
- Description now: A dollhouse, a white framed bed, and a closet full of children's clothes. A shape-sorter board sits on the floor.
  New: There is an old dollhouse, a white bed frame, and a closet full of children's clothes. A shape-sorter sits on the floor. 

### Room 5
- 🟢 Name now: The Familiar Room  *(also in "The light switch is in the Familiar Room.")*
  New: The Family Room
- Description now: A very familiar room: a worn couch, a TV, a night stand with a pretty lamp, the only light.
  New: A very familiar room; You see a worn couch, a TV, and a night stand with a pretty lamp. It emits a dim glow.

---

## Part 2: Objects in rooms (things you Inspect / Search / Use on)

### Room 1: The Living Library
- 🟢 Name: Bookshelves
  New name:
  Description now: Tall shelves, packed tight. Some books lean like they're tired.
  New: Tall wooden shelves with engravings along the sides. The books seem loved, yet forgotten.
- 🟢 Name: Books
  New name:
  Description now: Old spines, cracked from being read over and over.
  New: Covered in dust, they have worn spines with crease lines from repetitive use.
- 🟢 Name: Knick knacks
  New name:
  Description now: Tiny ceramic animals. One cat is missing an ear.
  New: Little ceramic pieces. One of a fairy laying on a bed of grass, another of a cat missing an ear.
- 🟢 Name: Safe
  New name:
  Description now: A heavy safe with a keyhole. It doesn't open.
  New: A heavy safe with a keypad. A lace cloth sits on top, failing to conceal it.
- 🔴 Name: Pink curtains  *(Search here gives a photo piece)*
  New name:
  Description now: Silky pink curtains. They sway a little, but there's no window draft.
  New: Silky pink curtains. They look like something from a memory.

### Room 2: The Gallery
- 🔴 Name: Woman's painting  *(the Neon Ink puzzle checks this name)*
  New name:
  Description now: A blonde woman wearing a birthday hat. She's smiling at you.
  New:
- 🟢 Name: Stick figure painting
  New name: Child's drawing
  Description now: Three people and a dog, drawn by a little kid.
  New: Three stick figures and a dog, drawn in crayon by a little kid.
- 🟢 Name: Ferris wheel painting
  New name:
  Description now: A ferris wheel at sunset.
  New: A ferris wheel at sunset. The lights have a nostalgic hue to them. 
- 🟡 Name: Christmas tree painting
  New name:
  Description now: A Christmas tree with too many ornaments.
  New: A Christmas tree with a ton of ornaments. Everything sits slightly uneven. 
- 🟡 Name: Shelf
  New name:
  Description now: A small wall shelf.
  New:

### Room 3: The Kitchen
- 🟢 Name: Backsplash
  New name:
  Description now: Pink tiles that sparkle when you move.
  New:
- 🟢 Name: Countertops
  New name:
  Description now: Tan and spotless.
  New:
- 🔴 Name: Canvas  *(the Green Paint puzzle checks this name)*
  New name:
  Description now: A landscape with blank spots where grass and shrubs should be.
  New: A landscape that's missing some color.
- 🔴 Name: Sink  *(Search here gives a photo piece)*
  New name:
  Description now: A deep farmhouse sink.
  New: A bronze sink that looks untouched.
- 🔴 Name: Cabinet  *(Search here gives a photo piece)*
  New name:
  Description now: A cabinet under the sink, painted with lace flowers.
  New: A cabinet that has flowers glued to the corner and lace lining the bottom.

### Room 4: The Child's Room
- 🔴 Name: Dollhouse  *(Search here gives a photo piece)*
  New name:
  Description now: A dollhouse with a tiny front door.
  New:
- 🟢 Name: White framed bed
  New name: White bed frame
  Description now: A small bed with a white frame, neatly made.
  New: A small bed with a white frame and a handmade blanket.
- 🟢 Name: Closet
  New name:
  Description now: Little dresses and tiny shoes.
  New: Children's clothes and small shoes.

### Room 5: The Familiar Room
- 🟢 Name: Worn couch
  New name:
  Description now: The cushions sag in exactly the right places.
  New:
- 🟢 Name: TV
  New name:
  Description now: An old TV. Your reflection looks back.
  New: An old TV that sits on a small table.
- 🟢 Name: Lamp
  New name:
  Description now: The only light in the room.
  New: The lamp shade is lined with lace and a soft white fabric. The light has almost burned out.
- 🔴 Name: Light switch  *(the UI shows a Flip button only for this name)*
  New name:
  Description now: A light switch on the wall.
  New:
- 🔴 Name: ???  *(the dark thing on the wall; please keep the name "???")*
  Description now: Something hangs on the wall, but it's too dark to see.
  New:
- 🔴 Name: Family painting  *(Inspecting it the first time drops the Heart Key)*
  New name:
  Description now: It's a family painting. In the corner: May 10th, 1989.
  New: A painting of a woman, your dad, a child and a dog. There are birthday hats stickered onto the painting. In the corner, a date- May 10th, 1989.
  Extra line on first look now: A little heart-shaped key hangs from the frame.
  New:

---

## Part 3: Items (things in your inventory)

**All item names are 🔴 HIGH.** They're used by the rules, the UI, the save file and lots of tests.

- 🔴 Name: Master Key
  New name:
  Description now: A heavy brass key. It opens every inside door.
  New:
- 🔴 Name: Neon Ink and Brush
  New name:
  Description now: A jar of glowing neon ink and a small brush.
  New:
- 🔴 Name: Green Paint
  New name:
  Description now: A little pot of green paint. It smells like lime.
  New:
- 🔴 Name: Heart Key
  New name:
  Description now: A small gold key shaped like a heart.
  New:
- 🔴 Name: Photo Piece 1–4  *(the number is added by the code)*
  New name:
  Description now: A torn piece of an old family photo.
  New:

---

## Part 4: Objectives (the Objectives tab)

- 🟢 1 now: Solve the Wordle
  New:
- 🟢 2 now: Use the ink
  New:
- 🟢 3 now: Mix mix mix
  New:
- 🟢 4 now: Sort the blocks
  New:
- 🟡 5 now: Complete the picture 0/4  *(the counter "0/4" is added by the code, so keep it at the end)*
  New:
- 🟢 Hidden one now: Investigate the noise
  New:
- 🟢 6 now: Escape the house
  New:

---

## Part 5: Messages (pop-ups the player sees)

`##` = "next page" in the pop-up. Keep it where you want the page break.

### Story moments
- 🟢 Solving the word puzzle: A door appears!##A key hangs above the lock: "Master Key"
  New:
- 🟢 Unlocking door 2: Unlocked!##Front door status: Locked.##The game begins.
  New:
- 🟢 Neon ink on the woman's painting: The neon ink glows. A date appears: 1989##A door appears!
  New: The neon ink reveals a date: 1989##A door appears!
- 🟢 Mixing yellow + black: Yellow and black make... green! Green Paint added to your inventory.
  New: Success! Green Paint has been added to your inventory.
- 🟢 Mixing the wrong colors: Don't do that again. Don't ever do that again
  New: 
- 🟢 Finishing the canvas: I remember this! We vacationed here growing up!##A door appears!
  New:
- 🟢 Finishing the shape sorter: What a creative kid##A door appears!
  New:
- 🟢 Finding a photo piece: You found a photo piece! (1/4)  *(number added by code)*
  New:
- 🟢 Last photo piece: You hear something fall in Room 5.
  New:
- 🟢 Flipping the light on: Click! The lamp flickers on.
  New:
- 🟢 Flipping before the puzzle is done: Click. Nothing happens.
  New:

### Deaths and doors
- 🟢 Front door too early: You have been shot on sight.##You died
  New:
- 🟢 Eating the Green Paint: MMMmm.. Yummy##You died
  New:
- 🟢 Front door with only one key: The Master Key turns, but there's a second lock. It has a little heart around the keyhole.
  New:
- 🟢 Locked door with no key: The door is locked. You need a key.
  New:

### Small "nope" messages
- 🟡 Neon ink on another painting: Nothing happened
  New:
- 🟡 Using an item on the wrong thing: No result
  New:
- 🟡 Wrong shape: :( Wrong Shape. Try Again.
  New:
- 🟡 Mixing green twice: You already have Green Paint.
  New:
- 🟡 Redoing a finished puzzle: Completed
  New:
- 🟢 Search with nothing there: Nothing here.
  New:
- 🟢 Search too early: You don't know what you're looking for yet.
  New: No result
- 🟢 Nothing in your hands: Your hands are empty. Press Hold next to an item in the Inventory tab first.
  New:
- 🟢 Eating something else: You can't eat that.
  New:
- 🟢 Not in this room: You don't see that here.
  New: No result
- 🟢 Using paint in the wrong place: You can't use this here
  New:
