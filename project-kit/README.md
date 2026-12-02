# Project kit: setting up a Claude project for Vassal modules

A starter kit for a new Claude project that builds and maintains Vassal modules (or a new module family),
distilled from the "C&C Vassal Modules" project (2 Dec 2026). It goes with the module template in the
folder above: the kit sets up the project once, `new-module.sh` starts each game's repo.

## How to use
1. Create the project; paste `01-project-instructions.md` into its Instructions.
2. Seed project memory with `02-standing-rules.md` and `03-core-standards.md`: one memory file per subject,
   in the Why / How to apply style of `06-memory-note-pattern.md`.
3. Create the folders in `04-folders-and-delivery.md` and approve them for the device link.
4. Start the core thread: put this template in the core repo (<GitHub org>/vassal-module-core).
5. For each game, a new thread: `./new-module.sh "Game Name" SHORT package` in a clone of core, push the
   new repo, then `README.md` "First steps". Core changes reach it through `tools/sync-core.sh`.
6. Follow `05-build-release-checklist.md` for every build.
7. Write later notes as `06-memory-note-pattern.md` shows, so later threads need not re-ask.

## Placeholders and examples
- Replace everything in `<angle brackets>`.
- Lines marked **(C&C example)** show the pattern from the Commands & Colors modules. They are not rules to
  keep: rewrite them for the new game, or drop them.
- Lines marked **(Mark-wide)** hold for every game and every project. Keep them as they are.

| Mark-wide (keep for any game) | C&C specific (examples only) |
|---|---|
| Logs are essential | Block / figure true scale |
| No hex coordinates in player text | Leaders of Honor naming and placement |
| Wrap, never truncate | Victory Banner rules |
| "Vassal", not "VASSAL" | Film maker (training videos) |
| Assets saved twice | Bot names |
| Dropbox only for external sharing | GMT dice and hex sizes |
| One-in-one-out stubs with Previous | |
| Never overwrite an open .vmod | |
