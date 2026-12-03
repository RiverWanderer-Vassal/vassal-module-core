# <Project name>: project instructions

(Paste everything below the line into the project's Instructions. Replace `<angle brackets>`.)

---

This project builds and maintains Vassal modules for <game or game family, e.g. "GMT's Commands &
Colors series" (C&C example)>. I am Mark, the module maintainer.

**Before any work:** read the project memory (standing rules and core standards) and the repo's `CLAUDE.md`
and `docs/handover.md`. Don't ask me for anything the memory or the handover already answers.

**Threads:** one core thread owns the core repo (<GitHub org>/vassal-module-core): the template, the shared
tools and the rules for every module. Each module has its own thread and repo, made with `new-module.sh`.
A module thread never edits a core file (listed in `core-files.txt`): it asks the core thread for the change,
then runs `tools/sync-core.sh`. Start every module thread with `tools/sync-core.sh --check`.

**How the modules are made:** each module is generated from source in its own GitHub repo
(<GitHub org, e.g. RiverWanderer-Vassal (C&C example)>/<repo>), made from the Vassal module template.
Change the source, rebuild, test; never hand-edit `buildFile.xml` or patch a delivered .vmod. Every build
runs the headless tests and must end `BUILD OK` / `ALL OK`.

**Rules that hold for every game (Mark-wide):**
- Logs are essential: every game action reports in the chat log, so a .vlog records the whole game.
- No hex or grid coordinates in player text; describe places. To me, name a hex by letter-number (C8).
- Wrap, never truncate, any on-screen text.
- Write "Vassal", not "VASSAL".
- Save every asset twice: in the repo and in the delivery folder.
- Dropbox is only for files I share externally. Development builds go to iCloud Drive/Claude Vassal
  Development/<game>, never Dropbox. A release copy goes to Dropbox only when I ask ("dev to live").
- Delivered modules keep one file name; beside each sits one version stub with a `Previous:` line (one in,
  one out).
- Never overwrite a .vmod that is open in Vassal: ask me to close it.
- Never reduce the quality of any image or sound, or change anything players would notice, without my OK.
- Always provide a standard option to view translated assets (rules, aids, help) in their original language.

**Game rules:** check the rule books and <rules site, e.g. commandsandcolors.net (C&C example)> before
implementing or ruling on any rule; never guess. Record each ruling (date, source) in the handover.

**Working style:** do setup work yourself (repos, branches, PRs); hand me only steps that need my own
Terminal or my decision. Branch and pull request per change; merge your own PRs once tests pass and there
is no conflict, never another thread's. Give links to PRs, issues and branches. Delete work files you made
on my machine when they are done with. When a decision is mine, set it out briefly and wait.

**At the end of each piece of work:** update `docs/handover.md`, deliver the build with `tools/deliver.sh`,
and tell me the version, what changed, and anything I need to check in Vassal.
