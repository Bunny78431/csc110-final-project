# Glossary
<!-- Your project's own words, agreed once so you and Claude mean the same thing. Claude adds terms
during /grill-me. Format:

**Term**: one or two sentences saying what it IS.
_Avoid_: other words that mean the same thing (so we always use one name).
-->

**Intro story**: The text scene shown before the game starts (the rideshare ride and the stop sign choice). It is not a room.
_Avoid_: cutscene, prologue.

**Room**: One place in the house the player can be in. It has a description, exits to other rooms, and may hold items, clues, or a puzzle.
_Avoid_: area, level, scene.

**Room object**: Something that stays in a room and can't be carried: the sink, the pink curtains, a painting, the dollhouse, the canvas. In code it is the `RoomObject` class.
_Avoid_: room item, thing, fixture (an **Item** is only something you carry).

**Option line**: One choice the player can pick on a room object (for example "Look in the sink"). It shows as a button: Inspect, Search, or Use an item on it. Picking it may give a clue, an item, or nothing new.
_Avoid_: action, command, dialogue choice.

**Item**: Something the player carries in the Inventory (Master Key, Neon Ink and Brush, Green Paint, Photo Piece 1–4, Heart Key). Items are infinite use.
_Avoid_: object, tool.

**Front door key**: The Master Key and the Heart Key. Both are needed to unlock the front door and escape.
_Avoid_: exit key, door key.

**Family photo**: The torn photo of the family the player puts back together, piece by piece (0/4). Completing it points to the painting of her mom.
_Avoid_: torn painting, picture puzzle.

**Inspect**: Looking closer at something in a room to read its short description. It never changes the game and is never saved.
_Avoid_: examine, look at, search.

**Found clues**: The tab listing the memories the player has discovered (like "1989" or "We vacationed here growing up!"). They help piece the story together.
_Avoid_: hints, notes, journal.

**Master Key**: The key from the room 1 word puzzle. It opens every door between rooms and the first lock on the front door.
_Avoid_: room key, skeleton key.

**Heart Key**: The key revealed in room 5 after completing the family photo. It opens the second lock on the front door.
_Avoid_: final key, exit key.
