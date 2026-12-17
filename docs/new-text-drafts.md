# New text to rewrite (Dec 17 build)

Bekah kept all her existing text. Everything below is **Claude's draft** text added with the Dec 17 features.
Rewrite any of it in your own words. Each line says which file and method holds it.

## The easter egg (`src/House.java`)
- `inkFamilyPainting()`: "The neon ink glows across the painting. Tiny handprints appear all around the dog." / "Something was taped behind the frame. A little silver key drops to the floor."
- `inkFamilyPainting()` clue: "Tiny glowing handprints around the dog on the family painting"
- `useSilverKey()`: "The silver key slides into a tiny keyhole under the keypad. Click!" / "Inside the safe: a birthday card, a cassette tape, and a folded letter."
- `inspect()`, open safe: "The safe door hangs open. Whatever was kept here was kept for you."
- `buildObjectives()`: secret objective 7 "Open the safe"
- `makeSecretItem()`: descriptions of the Silver Key, Birthday card, Cassette tape, Letter from Mom

## Hints (`src/HintBook.java`)
- Three hints for each step, from a nudge to the full answer.

## Difficulty and stats
- `src/StartPanel.java` `LEVEL_NOTES`: what Easy / Normal / Hard mean, plus the tagline "Every room holds a memory."
- `src/House.java` `getStatsSummary()` and `getRating()`: the stats screen and the titles
  (Keeper of Every Color, Sharp Eye, Memory Painter, Wandering Dreamer)
- `src/House.java` `OUT_OF_GUESSES`, and "No hints on Hard. You've got this." in `getHint()`
