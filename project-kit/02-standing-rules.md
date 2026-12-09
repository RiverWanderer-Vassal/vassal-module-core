# Standing rules (seed for project memory)

One memory file per rule, written as `06-memory-note-pattern.md` shows. Suggested path for each:
`/rules/<slug>.md`. All rules here are **Mark-wide**: keep them for any game.

---

## logs-essential: logs are essential
Every game action writes a line to the chat log (a Report Action on every key command).
- **Why:** players replay and check games from .vlog files, and Mark analyses logs for rules checks, dice
  and bugs. An action with no log line can't be checked or replayed.
- **How to apply:** add `seq.report(...)` to every command in `build.py` and a `Check.logged(...)` test for
  it. A command without a report line is unfinished. Logs from players are evidence: keep them, never
  "tidy" them.

## reports-no-account: test reports, no GitHub account
Every module has Help > Report an issue or request, and asks for a test report when a game that saw play is
closed or crashes (summary box, optional email); on Send it goes at once as one issue per game, with
everything logged, to the public vassal-module-issues. Once one player has sent a game's report, nobody is
asked again for that game.
- **Why:** Mark (2026-12-06): "no github account required is the requirement"; "give the player a one stop
  shop"; "once one player reports, stop prompting (per game)". Testers never quote versions or attach logs.
- **How to apply:** core's vmcore code (docs/core-rules.md, "Reporting"); the game supplies only its
  `GameReports` host. Register each new module with tools/register-reports.py; Mark deploys the service.

## no-coordinates: no hex coordinates in player text
Chat reports, captions, help pages, notes and video narration describe places ("a French Left redoubt",
"the Eliminated box"), never by hex or grid coordinate.
- **Why:** coordinates mean nothing to players and aren't printed on the board.
- **How to apply:** never use `$location$` in a report format except for debugging. `Check.logged` fails a
  log line with a coordinate. When talking to Mark, it's the other way round: name a hex by its
  letter-number coordinate (e.g. C8, the module's own scheme), never an internal col,row pair.

## wrap-never-truncate: wrap, never truncate
On-screen text (windows, labels, tooltips, chart cells, buttons) wraps or its box grows; it is never cut
off with "…" or clipped.
- **Why:** truncated rules text or unit names mislead players.
- **How to apply:** size boxes from their content; check the longest real string, not the example; look at
  `out/snapshot.png` after layout changes.

## vassal-spelling: "Vassal", not "VASSAL"
- **Why:** Mark's house style for all prose.
- **How to apply:** prose, docs, help, change logs, announcements: "Vassal". Code identifiers
  (`VASSAL.build...`, `VASSAL_LIB`, `VASSAL-3.8.4` folders) stay as they are.

## assets-twice: assets saved twice
Every asset Claude makes or fixes (art, sounds, chart images, player aids) is saved in two places: the repo
(`assets/`, or `ART_DIR` for art that may not be committed) and the delivery folder.
- **Why:** work files get cleaned up and sessions end; an asset in one place only is eventually lost.
- **How to apply:** `tools/deliver.sh` copies `assets/` to `<delivery folder>/assets/`; for `ART_DIR` art,
  copy it to its second place by hand and say where in the handover.

## dropbox-external-only: Dropbox is only for external sharing
- **Why:** Dropbox space is limited; it is reserved for files Mark shares with others.
- **How to apply:** development builds, source bundles and work files go to the delivery folder
  (`04-folders-and-delivery.md`), never Dropbox. The ready-to-share release copy goes to Dropbox only when
  Mark asks ("dev to live"); never unasked. `deliver.sh` refuses a Dropbox path unless told.

## releases-on-issues-repo: releases go through the public issues repo
- **Why:** Mark, 2026-12-09: "pushing all public releases via the public issues repo ... should be a general
  rule"; "we do also need a way to publish dev releases".
- **How to apply:** `tools/publish-release.sh` makes a GitHub release on RiverWanderer-Vassal/vassal-module-issues
  (tag `<key>-v<version>`; a test build `--dev`, pre-release `<key>-v<version>-dev`) and updates
  `releases/versions.json`. Only when Mark asks; see `docs/core-rules.md`, Workflow.

## stubs-one-in-one-out: one-in-one-out stubs with Previous
A delivered .vmod keeps the same file name every time (replaced in place). Beside it is one stub,
`<Name>-v<version>.txt`, holding the version, date, checksum, a `Previous: <version>` line and the
change-log entry. When a new stub is written, the old one is removed.
- **Why:** Vassal's library and players' shortcuts keep working with one file name; the stub shows at a
  glance which version is there and what it replaced.
- **How to apply:** always deliver with `tools/deliver.sh`, which does all of this.

## no-overwrite-open-vmod: never overwrite an open .vmod
- **Why:** Vassal keeps the module file open while it is loaded; replacing it under Vassal can corrupt the
  running game or the delivered file.
- **How to apply:** `deliver.sh` checks with `lsof` and refuses; then ask Mark to close the module in
  Vassal, and deliver again. Never work around it.

## no-quality-loss: no loss of quality without OK
- **Why:** any end-user impact is a red flag.
- **How to apply:** no lossy re-saves, no resizing or compacting of images or sounds, no dropped art from an
  existing module unless better art replaces it, without Mark's OK.

## original-language: original-language assets always available
Whenever a module carries a translated asset (rule book, player aid, help page, chart), it also offers the
original-language version through a standard option.
- **Why:** Mark's rule (2026-12-03): players must always be able to check the original.
- **How to apply:** the Help menu lists every version the module carries, each labelled with its language,
  the player's language first. A translation never hides or replaces anything in the original.

## game-terms: the game's own spellings and terms
- **Why:** players know the game's words.
- **How to apply:** on-screen text uses the game's own spellings and terms (fall back to the publisher's
  usual spelling only where the game's is an outright error).
