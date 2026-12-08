# Core standards (seed for project memory)

Technical and design standards. Suggested path for each: `/standards/<slug>.md`. Part A holds for any game;
Part B shows the C&C pattern — rewrite it for the new game or drop it.

---

## Part A: any game

### generated-modules
Modules are generated from source (the template's `src/build.py`, `src/layout.py`), one repo per module.
- **How to apply:** change source and rebuild. Open a .vmod in the Vassal editor only to learn an encoding,
  then copy it into `seq.py` / `vmod.py`.

### tests-every-build
`./build.sh` runs the headless `Check` against real Vassal; it must end `BUILD OK` / `ALL OK`.
- **How to apply:** a new key command or behaviour gets a check, including `Check.logged` for its chat line.

### vassal-version
Build (compile custom code) against the oldest Vassal players may use, `vassalVersion` in `module.json`
(<3.8.0>); run the tests on that version and on the current release (<3.8.4>).

### custom-code
Standard Java and Vassal's public API only (no `sun.*`, `jdk.internal.*`, `com.sun.*`); nothing Vassal marks
deprecated. The module must load and play by hand without the custom code (`./build.sh --plain`).
<Say here if a module family allows no custom code at all, e.g. "the v4 modules: no Java" (C&C example).>

### vassal-fixes
Where Vassal falls short of a standard and a fix is proposed to Vassal, core carries it as isolated module code
(vassal-base `vbase.vassalfix`, copied into core `java/src/vbase/`, marked "VASSAL FIX, TO BE REMOVED") until a Vassal release has it: first, one
About for the module where the system puts it, an About box that follows the system, and the module's own Mac
Dock icon (Vassal PRs 15381 and 15385). Every game calls `VassalFix.install` in its `addTo`. See core-rules,
"Vassal fixes", for how to remove it.

### versions-and-changelog
Every delivered build bumps the version and adds a `module/CHANGELOG.txt` line. Version format:
<e.g. 0.1.74 for development, 4.0.6a17 for alphas (C&C example)>.

### copyright-and-licence
<Publisher> material is credited under <publisher's terms, e.g. GMT's FAQ terms (C&C example)>.
Licence tiers: <e.g. community modules CC BY-SA 4.0; rules-enforced (UE) modules all rights reserved
(C&C example)>. `docs/copyright.md` must say a module may be published before it is.

### rules-sources
Before implementing or ruling on a rule: <rule books>, then <rules site / FAQ>. Never guess. Where sources
differ, <which wins, e.g. "the site's scenario page over the old module" (C&C example)>.

### repos-and-workflow
<GitHub org>/<repo per game>; branch + PR per change; release PRs carry `Release: vX.Y.Z`; release names
carry <prefix, e.g. "CCN" (C&C example)>. Bug reports: <issues repo>.

### announcements
<e.g. Vassal news first, then BGG and the active <site> thread (C&C example)>.

---

## Part B: C&C specific (examples only)

### (C&C example) true-scale-blocks-and-figures
Blocks and figures are drawn at true scale against the hex, from the physical game's sizes; never scaled to
fit a picture. <Record the new game's counter and map scale here.>

### (C&C example) gmt-dice-and-hex-sizes
Dice faces and hex size follow the GMT components: <hex size in px, die size, symbol set>. Every map,
overlay and piece is laid out from these numbers in `layout.py`.

### (C&C example) leaders-of-honor
Leaders of Honor use the v5.1 short names (e.g. Dupont, Joseph, Orange, Barclay; "Dokhturov") and sit
under Special › Unofficial › Leaders of Honor, not on the Units & Leaders top row.
<Pattern: a fixed naming list and a fixed palette location for optional or unofficial pieces.>

### (C&C example) victory-banners
Banner objectives held at set-up count from the start of the game; two banners in one Victory Banner slot
never occur in a set-up (if found, delete one). <Pattern: write down the game's scoring rules the module
enforces, with the source of each.>

### (C&C example) film-maker
Training videos are filmed from the modules (video-core; English only; narrator voice
<voice>). <Pattern: any tool that drives the module for output — video, images — and its settings.>

### (C&C example) bot-names
Computer opponents have punning names fixed per game and level (CCN: OrangeBot standard, BernaBot
stronger; CCA: VarRobot standard, HanniBot strong). Credit the bot's sources in the module's credits.
<Pattern: names chosen by Mark, recorded here, never invented by Claude.>
