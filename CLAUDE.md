# Vassal module core: notes for Claude (the core thread)

This repo is the **core** for Mark's Vassal modules. It is also the template a new module starts from, and its
example module ("Example Game") is the core's own test bed: `./build.sh` here must always end `BUILD OK`.

## What the core owns
- The files in `core-files.txt`: build script, tools, `src/seq.py`, `src/vmod.py`, `test/VassalTest.java`,
  `docs/core-rules.md` (the rules for every module), workflows and PR template. Module repos get them
  through `tools/sync-core.sh`; a module thread never edits them.
- The template a new module copies (everything else, with the example names), and `new-module.sh`.
  `templates/CLAUDE.module.md` becomes the new module's `CLAUDE.md`.
- `project-kit/`: setting up the Claude project (instructions, standing rules, standards, folders,
  checklist, memory notes). Keep it in step with `docs/core-rules.md`.

## Working on core
- Read `docs/core-rules.md`: it holds here too.
- Branch and pull request per change; merge your own once the build passes and there is no conflict.
- A change to a core file reaches modules only when each runs `tools/sync-core.sh`: say in the PR which
  modules need it and whether it changes their behaviour (a new check that may fail, a new rule).
- Keep core changes backwards compatible where you can: a module's own `Check.java` and `build.py` call the
  shared helpers, so don't rename or remove a helper without updating every module.
- Raise the current Vassal (`WANT` in `tools/vassal-lib.sh`) when a new 3.8.x is released; the oldest
  supported (`vassalVersion`, 3.8.0) moves only when Mark decides.

## Modules made from this core
| Module | Repo | Core version |
|---|---|---|
| <game> | <org/repo> | <commit> |
