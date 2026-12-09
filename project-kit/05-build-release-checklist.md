# Build and release checklist

## Every build
- [ ] `tools/sync-core.sh --check`: up to date with core (sync first if not).
- [ ] Branch for the change; the issue or ruling it answers is linked.
- [ ] No core file edited here; a change needed in one goes to the core thread.
- [ ] Source changed (`src/build.py`, `src/layout.py`, `java/`), never the .vmod or `buildFile.xml`.
- [ ] Every new command has a Report Action and a `Check` test, including `Check.logged`.
- [ ] Player text: places described, no hex coordinates; text wraps, nothing truncated; "Vassal" spelling;
      the game's own terms.
- [ ] No image or sound lost quality; nothing players would notice changed without Mark's OK.
- [ ] Help > Report and the test report work (`CheckReports` passes); the module is registered with the report
      service before its first delivery (`tools/register-reports.py`).
- [ ] Version bumped in `module.json`; `module/CHANGELOG.txt` line added.
- [ ] `./build.sh` ends `BUILD OK` / `ALL OK`; `out/snapshot.png` looked at after layout changes.
- [ ] New or fixed assets in `assets/` (or `ART_DIR` plus its second copy).
- [ ] `tools/deliver.sh`: delivered, one stub with the right `Previous:`, assets copied. If it refused
      because the module is open, Mark closes it first.
- [ ] Pull request with the test results; merged once tests pass and there is no conflict.
- [ ] `docs/handover.md` updated (status, decisions with dates and sources, open items).
- [ ] Work files on Mark's machine deleted.

## Release (in addition)
- [ ] `docs/copyright.md` says the module may be published; `LICENSE.txt` and `CREDITS.txt` complete.
- [ ] Played by hand in the oldest supported Vassal (`vassalVersion`) and the newest 3.8.x, including online.
- [ ] Release PR has `Release: vX.Y.Z`; the tag and GitHub Release follow the merge.
- [ ] Release notes (<e.g. a PDF for the Vassal library page, so links work (C&C example)>).
- [ ] Release copy to Dropbox only if Mark asks ("dev to live"); then `tools/publish-release.sh` (GitHub release on
      vassal-module-issues). A test build for testers: `tools/publish-release.sh --dev` when he asks.
- [ ] Announce: <e.g. Vassal news, then BGG, then the active site thread (C&C example)>.
