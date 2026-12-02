# Memory note pattern

How to write project memory so later threads don't need to re-ask. One file per subject; link related
notes with `[[slug]]`.

## Shape

```
---
name: <slug, same as the file name>
description: <one line: what's in it and when to read it, under 150 characters>
aliases: [<other names Mark uses for it>]
---
<The rule or decision in one or two sentences.>
- **Why:** <the reason, so edge cases can be judged without asking>
- **How to apply:** <what to do in practice: files, commands, checks>
- <date>: <ruling or change> (who decided, source)  [[related-note]]
```

## Example

```
---
name: no-overwrite-open-vmod
description: Never replace a .vmod Vassal has open; deliver.sh refuses, ask Mark to close it
aliases: [open vmod, deliver refused]
---
Never overwrite a .vmod that is open in Vassal.
- **Why:** Vassal keeps the module file open while loaded; replacing it can corrupt the game or the file.
- **How to apply:** deliver with tools/deliver.sh, which checks with lsof. If it refuses, ask Mark to close
  the module, then deliver again. Never copy around the check.
- 2026-12-02: rule carried into the template project kit. [[stubs-one-in-one-out]]
```

## Good habits
- Write the decision, not the discussion. Supersede, don't stack: "(previously: …)" on the changed line.
- Put the reason in **Why**: a rule without its reason gets re-asked.
- Game-specific notes go in the game's own file (`/areas/<game>-module.md`), not in the rules files.
- Rulings carry the date and the source (rule book page, FAQ link, Mark's decision).
- Record names Mark chooses (bots, releases, modules) exactly; never invent one.
