# Hidden in the Colors

An art-themed escape room: solve five puzzles, each a childhood memory, to find your way out of a dark house full of odd paintings.

![Screenshot of Room 1](docs/images/Room1Screenshot.png)

## How to run
Requires Java 21 or newer.
- **Windows:** double-click `run.bat`
- **Mac / Linux:** `bash run.sh`
- **Tests:** `test.bat` or `bash test.sh`
- **Sample save:** click **Load sample** on the start screen to start in Room 5, near the end (`data/sample-save.txt`).

## Features
- Five connected rooms (The Library, The Gallery, The Kitchen, The Playroom, The Family Room) with a map to unlock doors and move between them
- Five puzzles: a 3-letter word puzzle with a colored keyboard, neon ink on a painting, mixing paint for a clickable canvas, a shape sorter, and a hunt for 4 photo pieces
- Items to pick up, hold and use: Master Key, Neon Ink and Brush, Green Paint, Photo Pieces, Heart Key
- Objectives tab with an All / Solved / Unsolved puzzle filter, a Found clues tab, and an Inventory tab
- Clear (and sometimes funny) messages for wrong moves; solved puzzles never reward twice
- Two ways to die (leaving too early, or eating the paint), with Continue to try again
- Auto-save after every action; Continue picks up exactly where you left off

### Added after the class (Dec 2026)
- **Look around:** every room drawn as a clickable picture that changes as you play (curtains, neon ink, the dark Family Room)
- **Easy / Normal / Hard** difficulty, a **Hint** button that gets clearer each press, and a **stats screen** after the ending
- **Music and sound** made entirely in code: a music-box waltz, and a sound for every discovery, mistake and unlock
- **A secret:** try the neon ink somewhere you haven't yet...

## Project documents
- [Proposal](docs/01-proposal.md) · [Plan](docs/02-project-plan.md) · [Class design](docs/03-class-design.md) · [UI prototype](docs/04-ui-prototype.md)
- [Final write-up](docs/final-writeup.md) · [Concept map](docs/concept-map.md) · [Steering log](docs/steering-log.md)

Built for CSC110 with Claude Code as a pair programmer.
