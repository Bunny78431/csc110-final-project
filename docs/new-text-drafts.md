# New text to rewrite (Dec 17 build)

Bekah kept all her existing text. Everything below is **Claude's draft** text added with the Dec 17 features.
Rewrite any of it in your own words. Each line says which file and method holds it.

## The easter egg (`src/House.java`)
- `inkFamilyPainting()`: "The neon ink glows across the painting. Tiny handprints appear all around the dog." / "Under the date, glowing numbers appear: 05 08 89. It looks like a code." (Dec 22)
- `inkFamilyPainting()` clue: "Tiny glowing handprints around the dog on the family painting"
- `enterSafeCode()` (Dec 22): "Beep beep beep. Click! The safe door swings open." / "The keypad buzzes. Wrong code." / "Inside the safe: a birthday card, a cassette tape, and a folded letter."
- `inspect()`, open safe: "The safe door hangs open. Whatever was kept here was kept for you."
- `buildObjectives()`: secret objective 7 "Open the safe"
- `useCassette()` (Dec 22): "You slide the tape into the slot under the screen. The static fades, and a soft lullaby begins to play." / "Click. You press stop, and the tape pops back out."
- `buildRooms()`, Woman's painting (Dec 22): removed "wearing a birthday hat" (the hat is gone) and added "She holds up a tiny sonogram picture."
- `makeSecretItem()`: descriptions of the Birthday card, Cassette tape, Letter from Mom

## Hints (`src/HintBook.java`)
- Three hints for each step, from a nudge to the full answer.

## Difficulty and stats
- `src/StartPanel.java` `LEVEL_NOTES`: what Easy / Normal / Hard mean, plus the tagline "Every room holds a memory."
- `src/House.java` `getStatsRows()` and `getRating()`: the stats screen rows ("Not yet..." for the secret) and the titles
  (Keeper of Every Color, Sharp Eye, Memory Painter, Wandering Dreamer)
- `src/House.java` `OUT_OF_GUESSES`, and "No hints on Hard. You've got this." in `getHint()`
