---
name: update-kit
description: Update this project's CSC110 kit files (Claude's skills and the reference docs) to the instructor's latest version, without touching the student's code or work. Use for "update kit", "update my skills", "get the latest demo-prep", or when the instructor announces a kit update.
---

# Update Kit

Downloads the latest kit from the instructor's public repo and replaces ONLY kit files. The student's work
(`src/`, `test/`, `data/`, and their own docs) is never changed.

1. **Check first:** run `git status --short`. If there are uncommitted changes, suggest `/checkpoint` first
   (so the update is its own commit). Continue if the student says so.
2. **Download** the kit into a temporary folder OUTSIDE the project (do not use `git clone` inside the project):
   `git clone --depth 1 https://github.com/cassmbautista/csc110-kit.git <temp folder>`
   (use the system temp folder; on Windows `%TEMP%\csc110-kit`, on Mac/Linux `/tmp/csc110-kit`; delete an old copy first).
3. **Read** `<temp>/MANIFEST.md`. It lists exactly which folders/files to copy and where. Copy only those:
   - `<temp>/skills/<name>/` → `.claude/skills/<name>/` (replace each skill folder listed)
   - `<temp>/reference/<file>` → `docs/reference/<file>`
   Never copy into `src/`, `test/`, `data/`, or the student's own docs (`docs/01-…` through `docs/final-writeup.md`,
   `docs/steering-log.md`, `docs/decisions.md`, `docs/concept-map.md`, `docs/demo-script.md`).
4. **Show what changed:** `git status --short` and `git diff --stat`. Summarize in plain words which skills or docs
   were updated, using the "What's new" section of `MANIFEST.md`.
5. **Commit:** `git add .claude/skills docs/reference` then `git commit -m "Update CSC110 kit to <version from MANIFEST.md>"`
   and `git push`. Don't add a steering-log entry for this.
6. Delete the temp folder. Tell the student: "Kit updated ✅. Type `/clear` so the new skills load in a fresh chat."
