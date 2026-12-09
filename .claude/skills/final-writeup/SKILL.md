---
name: final-writeup
description: Final submission prep. First builds docs/concept-map.md, linking each CSC110 concept to the exact file and method in the student's code. Then helps the student write a ONE-PAGE docs/final-writeup.md in their own words, and polishes README.md. Use for "concept map", "connect class concepts to my code", "write-up", "README", or "get ready to submit".
---

# Final Write-up (includes the concept map)

Work in two parts. If the student only asked for the concept map, do Part 1 and stop.

## Part 1 — Concept map → `docs/concept-map.md`
Concept list: `docs/reference/csc110-concepts.md`.
1. Use cheap searches (Grep for `class `, `private `, `new ArrayList`, `for (`, `while (`, `if (`, `return `,
   `BEYOND CSC110`) instead of reading every file. Open files only to pick the best example.
2. For each concept used, pick the best example. Row: concept · `File.java:line` → `methodName()` · one plain-English
   sentence. For classes and objects, include a constructor, a `private` field and how it's read or changed, and an
   object that holds or uses another object.
3. Keep it short. List Swing, file handling, and other things beyond CSC110 in one line at the end.

## Part 2 — One-page write-up → `docs/final-writeup.md`
**One page at most (about 400 words).** If the file has older headings, replace them with these five:
1. **My app:** what it does and who it's for
2. **How I built it:** 2–3 steering moments: what Claude suggested, what I changed and why, what happened.
   No concept tie-in needed.
3. **Connecting it to class:** classes and objects, data, and anything else from class
4. **What I learned:** what surprised me, what I understand better now
5. **What's next:** what I'd do with one more week

**The student writes it.** Go through the five one at a time: ask a question or two, then put their answer in,
fixing grammar only. For section 2 you may remind them of moments in `docs/steering-log.md`. For sections 3 and 4,
**do not supply the connections or lessons for them**; they are graded on their own thinking. Never invent a
steering moment.

**README.md:** project name, one-line description, screenshot, how to run, features.

## Final checks (run them, report ✅/❌)
- app compiles and runs from a clean `out/`
- write-up fits on one page · concept map filled · steering log has real entries ·
  repo is public (`gh repo view --json visibility`)

End: suggest `/checkpoint` with tag `final`, then `/demo-prep`.
