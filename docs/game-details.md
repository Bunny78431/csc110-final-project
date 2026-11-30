# Game Details — Hidden in the Colors
<!-- Bekah's full notes on the escape room, written from her paper notes (Nov 29, 2026).
Kept in her words. These feed the proposal, project plan, and class design. -->

## Part 1 — Intro, objectives list, Room 1

The escape room is called "Hidden in the Colors". The intro plays first as a text screen that the user can exit out of, that is
only for backstory and not vital to the escape room. Keep the same backstory as before, but add in that the year is 2014.

Create an objectives list. For example, the list will have 10 objectives. Objective one is in bold, at the top, and waiting to be
checked off automatically. All 10 objectives first appear as dark placeholders until the next one is revealed, and an old objective
is still shown, yet shot to the bottom of the list.

For room one, the first objective reveals as "Solve the Wordle". We will have to create a wordle that solves to the word "key".
The room is filled with bookshelves, books, knick knacks, a safe and silky pink curtains. The user can look closer at each of those
items, and a description of the item will display when looked at. This home was lived in.

When the wordle is solved, a door is revealed and a key hangs above the lock that says "Master Key". The user will use this key for
every room. When they use the key to open door to room 2, a message pops to the top of the screen that says "Front door status: Locked".
The user has the option to go to the door and use the master key to open it, but there is a second lock that is missing a key.

Once door 2 is open, a message on the top of the screen says "The game begins" and a new objective on the list is uncovered,
"Find your way out".

## Answers to open questions (after Part 1)

The escape will require all puzzles to be solved to escape. The front door only has two locks now: Master key + Heart key.
And yes, a three letter wordle, preferably as close to the way a real wordle works as possible.

## Part 2 — Room 2

"Find your way out". This room is taller, but only filled with paintings, all along the walls, but the user can inspect a few
paintings. One is of a blonde woman wearing a birthday hat. Another shows a stick figure painting with three people and a dog,
looks like it was drawn by a little kid. Another is a ferris wheel, and one more of a christmas tree.

In the room, there is one shelf on the wall holding a paint brush and neon ink. The user will be able to use the ink, once picked up,
to paint any of the inspectable paintings. Painting the woman's painting reveals a date, 1989, and reveals the door to room 3.
An error message reads for the other three paintings when painted, saying "Nothing happened".

Each item that is inspectable, anywhere in the game, will have a short description when viewed. All held items, so far, are
infinite use. Painting unpaintable things throws error "No result". Objectives update with each room unlocked.

## Part 3 — Room 3

Objective is revealed: "Mix mix mix". This room is a kitchen, with beautiful sparkly pink backsplash and tan countertops. There are
flower and lace patterns everywhere. On the dining table, there is a color palette and an unfinished canvas. The color palette is
black, yellow, white, and red. The canvas has blank spots where there should be grass and shrubbery. I assume using a
(Yellow && Black) statement, I will be able to pull off the yellow and black mixture being used for that green paint.

When the color combo is created and used on the canvas, a pop up message at the top says "I remember this!" and a separate one
appears saying "We vacationed here growing up!". The user can look at the pretty details, but not be able to look in the sink and
cabinet until later.

Room 4 is revealed once the painting is filled in. It can have a "Click to paint" where the user has to click a few times to
update the photo.

For wrong color mixtures or attempts, the error message will read "Don't do that again. Don't ever do that again" (or something
funny like that).

## Part 4 — Room 4

Objectives update: "Sort the blocks". Possibly a switch and an if statement here. There will be 6 shapes, and a board that has
only one shape per block. Putting the wrong block in the wrong hole errors a message ":( Wrong Shape. Try Again."

The room description is a child's room: there is a dollhouse, a white framed bed, a closet with children's clothes. The dollhouse
will be openable at a later point.

When the shapes are all in the right holes, display "What a creative kid" on the top of the screen. Then to room 5.

For the 6 shapes: not sure what they are yet. I just want the user to be able to put the shapes in the right place and still show
the error message when wrong.

## Part 5 — Room 5 (final room) and the ending

Objectives list updates; this will be the second to last objective to be revealed. (The 10 item list is just a placeholder, because
I can't count the objectives I've listed.) Room 5's objective reads "Complete the picture 0/4", and updates as pieces are found.
Each piece is labeled 1, 2, 3 or 4.

The room description: a very familiar room, a worn couch, a tv, a night stand with a pretty lamp that appears as the only light source.

The user will have to go back to room 2 to find two pieces, one in the cabinet and one in the sink. One piece will be in room one,
behind the pink curtains when pulled back. The last will be found in the dollhouse.

Once the objective is completed and all four pieces are found, a cloth drops to the floor and reveals a painting that is the same
image as the photo the user just put together. The user can now use the light switch next to the painting to view it, and can
clearly see the same date on the painting, May 10th, 1989. It's a painting of the woman, her mother (same woman from room 2), her
Dad, and her dog.

She also sees a heart key (which the user can use to open the door to room one and let the user leave). Once they leave the house,
it triggers the ending scene, describing how the woman won the money, which was her mother's, who died from a quick acting cancer
after her 4th birthday.

## Part 6 — Extra details

**Easter egg (if we have time):** the ink from room 2 can be used on the family portrait in room 5. It will unlock another type of
key, which can be used to unlock the safe. The safe carries memorabilia in it, which we can talk about if we ever get to it.

**Leaving early:** in Room 1, the front door does not lock until Room 2 is opened. Until that point, the user has the option to leave
the house. If they do leave the house, the game ends with a screen message saying "You have been shot on sight" with a "try again"
option to lead them back to the beginning room. If they are shot and try again, a message at the top will display "This house gives
me a weird fuzzy feeling".

**Answers:** the sink and cabinet pieces are in Room 3, the kitchen. "The door to room one" means the front door, and the heart key
is for the front door.

**Final objective:** stays hidden until the user uses the ink on the painting in room 5 (the Easter egg). It will just be blank until
that point, and it is not required for completion.
