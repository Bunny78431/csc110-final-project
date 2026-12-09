---
name: demo-prep
description: Prepare the Dec 9 presentation - practice notes for the live demo (docs/demo-script.md), slide-by-slide content (docs/slides-content.md) with an appendix for classes and data, then a practice Q&A. Use for "demo", "presentation", "slides", "appendix", "practice", or "get ready to present".
---

# Demo Prep

The presentation goes: the app → live demo → **how I built it** (how the student steered Claude) →
**connecting it to class** → what I learned. Steering moments do **not** need to be tied to a class concept;
those are two separate parts. Write in plain words the student can say.

Inputs (read these, not the whole repo): `docs/reference/slide-deck-outline.md`, `docs/reference/deliverables.md`
(rubrics), `docs/02-project-plan.md` (manual test checklist), `docs/03-class-design.md`, `docs/concept-map.md`,
`docs/steering-log.md`, `docs/decisions.md`, and the data file in `data/` if there is one. Open a `src/` file only to
copy a real snippet. If the student only asks for the appendix, do just that part of step 3.

1. **Practice notes for the live demo** → `docs/demo-script.md`: a ~3 minute story (a named person with a goal, not a
   tour of buttons). Show the main thing the app does, something changing (a total, count, or status), and one
   mistake the app handles. Table: step · what to click · what to say (1 sentence). Start with how to get the same
   sample data each time.

2. **Pick 2–3 steering moments, with the student.** From `docs/steering-log.md` and `docs/decisions.md`, list moments
   where the student changed Claude's direction. Ask them to pick 2–3 and confirm each in their own words.
   **Never invent a moment that isn't in the log.** If there are fewer than 2, say so and help them find real ones
   from their commits and decisions.

3. **Slide content** → `docs/slides-content.md`. Short bullets, plus what image or snippet goes on each slide.
   1. **The app and who it's for**
   2. **Features:** a screenshot and a list of features, or what makes theirs different. Then the live demo.
   3. **How I built it** (1–2 slides): Claude suggested → I changed → so now. No concept tie-in needed.
   4. **Connecting it to class:** **the student does the thinking. Do not write this slide for them.** Ask: "What in
      your app connects to something we learned? How does it work there, and why does it matter?" Ask follow-up
      questions, then put their answer on the slide, fixing grammar only.
   5. **What I learned:** the student's own words. Ask; don't write it for them.
   6. **Questions?** a simple slide that separates the talk from the appendix.
   - **Appendix (you generate these):**
     - **My classes:** every class in `src/`, one line each, linked to its file on GitHub
       (`git remote get-url origin`, then `<repo>/blob/main/src/<File>.java`).
     - **My data:** the main fields and their types, and 3–5 real lines of the data file if the app saves one.
   - **Snippets:** copy real code (8 lines or fewer) from the current file. Never paraphrase code.
   The student builds the deck in Google Slides / PowerPoint / Canva and exports `docs/slides.pdf`.

4. **Practice Q&A (worth 15 points).** Ask 6 questions (2 per area), ONE at a time, about their real code:
   - **Classes and objects:** why these classes; which class owns which list; why a rule lives there; which class
     concepts they used and where.
   - **Your data:** why a field has its type; what is stored and what is calculated.
   - **Steering:** what Claude suggested, what they changed, why, and how they checked it worked.
   Score each 0–5 (5 = clear, correct, own words, explains *why*; 3 = says *what* but not *why*; 0 = couldn't
   answer), with one tip. For any score under 4, suggest `/explain-it`.

5. Remind them to practice out loud with a timer (about 5 minutes before Q&A) and keep screenshots as a backup.
   Then suggest `/checkpoint`.
