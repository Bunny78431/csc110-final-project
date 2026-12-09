# Deliverables, Dates & Rubrics

**100 points = 35% of your course grade.** Most points are for **understanding and process**: planning, steering
Claude, and explaining your work. Claude can write code fast, but it can't understand it for you.

## Dates
| Date | Due | In class |
|---|---|---|
| **Wed Nov 25** | **Pick your project** (Dealer's Choice: talk to me first) | Finish Claude Code + GitHub setup together; Claude planning walkthrough |
| **Mon Nov 30** | **Plan + Class Design + UI Prototype**: `docs/02`–`04` and a clickable HTML prototype (about 3–5 hours over the break) | Work time |
| Wed Dec 2 | — | What a good demo looks like |
| Mon Dec 7 | Goal: all *Must* features working ("feature freeze") | Work time |
| **Wed Dec 9** | **Final submission (before class) + Demo + Q&A** | Demos |

## How to turn things in
Everything lives in your **public GitHub repo**. Each Canvas assignment says what to submit. `/checkpoint` **tags** each
deliverable so I can see what you had on the due date:

| Tag | What's in it |
|---|---|
| `proposal` | `docs/01-proposal.md` |
| `plan-design-prototype` | `docs/02-project-plan.md`, `docs/03-class-design.md`, `docs/04-ui-prototype.md` + screenshots, `docs/prototype/index.html` |
| `final` | Working program, `README.md`, `docs/final-writeup.md`, `docs/concept-map.md`, `docs/steering-log.md`, sample data in `data/`, slides PDF in `docs/` |

**I grade your program by downloading your repo** and running `run.bat` / `bash run.sh`. If it doesn't compile from a
fresh download, it can't earn "working" points. Try it in a new folder before Dec 9.
JUnit tests are **not graded**. The skills write a few because they help Claude write correct code. Keep them.

## Points
| Part | Points | Focus |
|---|---|---|
| Proposal | 5 | Planning |
| Plan + Class Design + UI Prototype | 15 | Planning |
| Repo & process (steering log, commits, tags) | 15 | Process |
| Final write-up + concept map | 15 | Understanding |
| **Q&A** about your code and approach | **15** | Understanding |
| Working program | 20 | Product |
| Live demo | 10 | Communication |
| Slide deck | 5 | Communication |

## Rubrics
**What matters most:** how you steered Claude, and, separately, how your code connects to what you learned in
class, especially **classes and objects**.

### Working program (20 points)
| Points | What I'm looking for |
|---|---|
| 4 | Compiles and runs from a fresh download with `run.bat` / `bash run.sh`. |
| 12 | Your project's requirements work and can be reached from the window. |
| 4 | Bad input is rejected with a clear message, and saved data is still there after reopening. |

### Repo & process (15 points)
| Points | What I'm looking for |
|---|---|
| 9 | **Steering log:** specific, honest moments where you directed or corrected Claude. |
| 4 | **Commits:** saved in steps as you built, with clear messages. |
| 2 | **Tags** for your deliverables. |

### Final write-up + concept map (15 points)
| Points | What I'm looking for |
|---|---|
| 6 | **How I steered Claude:** 2–3 real moments in your own words: what Claude suggested, what you changed and why, and what changed in your app. |
| 5 | **Classes and objects:** you point to constructors, `private` fields, and objects working together in your code, and explain *why* they're built that way. |
| 2 | **Other concepts** are mapped to the right file and method. |
| 2 | Fits on one page, says what your app does, and what you learned. |

### Live demo (10 points)
| Points | What I'm looking for |
|---|---|
| 4 | **The app works live.** You run it from your repo and walk through a real story that hits every major requirement. |
| 3 | **The key moments.** One error case (it rejects bad input) and a summary or total changing. |
| 3 | **How you built it.** 2–3 real steering moments, then a few ties to class concepts, such as your classes and data. |

### Slide deck (5 points)
| Points | What I'm looking for |
|---|---|
| 2 | **How I built it:** 2–3 steering moments, each with what Claude suggested, what you changed, and what happened. |
| 2 | **Connecting it to class:** your own thinking about how your project ties to what we learned: the concept, how it works in your app, and why it matters. |
| 1 | **The rest:** features slide, what you learned, and the appendix (classes and data). PDF in `docs/` and on Canvas. |

### Q&A (15 points: 5 per area)
I'll ask about 3 questions, at least one per area. You can open your code and docs.

| Area | What I'll ask about |
|---|---|
| **Classes & objects** | Why your app has these classes. Which class owns which data. Where a rule lives and why there. Which class concepts you used and where. |
| **Your data** | Why you chose these fields and types. What gets saved, what gets calculated, and why. Why your save file looks the way it does. |
| **Steering** | Pick a moment from your steering log: what Claude suggested, what you changed, why, and how you checked that it worked. |

| Score (each area) | Looks like |
|---|---|
| 5 | Clear and correct, in your own words. You point to the real code or doc and explain *why*, not just *what*. |
| 4 | Mostly right. Small gaps, or needed one hint. |
| 3 | Describes what the code does but can't explain why it's built that way. |
| 1–2 | Vague, memorized, or only partly right. |
| 0 | Couldn't answer or couldn't find it in the code. |
