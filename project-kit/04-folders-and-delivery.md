# Folders and delivery

Create these folders, then approve them for the device link (in the Claude desktop app, "Add folder" from
the + menu) so Claude can reach them.

| Folder | What goes there | Notes |
|---|---|---|
| `iCloud Drive/Claude Vassal Development/` | iCloud Drive/Claude Vassal Development (on the Mac: `~/Library/Mobile Documents/com~apple~CloudDocs/Claude Vassal Development`) | Development builds. Never Dropbox. |
| `iCloud Drive/Claude Vassal Development/<SHORT>/` | `<Name>.vmod` + one stub `<Name>-v<version>.txt` | One per game; set as `deliverDir` in `module.json`. |
| `iCloud Drive/Claude Vassal Development/<SHORT>/assets/` | second copy of every asset | Filled by `tools/deliver.sh`. |
| `iCloud Drive/Claude Vassal Development/<SHORT>/src/` | source bundle, if one is wanted | Optional. |
| `<private art folder>` | publisher scans not to be committed | Used as `ART_DIR`; keep its second copy noted in the handover. |
| `<Dropbox>/<game>/` | the ready-to-share release .vmod only | Only when Mark asks ("dev to live"); release change log there if kept. |
| `Documents/Vassal Module Logs/<game>/` | the game logs players' modules save: one folder per game, holding its `.vlog` and `<name> chat.txt` | Default for every non-C&C module (Mark, 2026-12-03). On the player's own computer; never in iCloud or Dropbox. Tests point it under `out/`. |
| `<local clones>/` | the GitHub repos | Where Claude builds when working on the Mac. |

## Delivery, step by step
1. `./build.sh` ends `BUILD OK` / `ALL OK`.
2. `tools/deliver.sh` (reads `deliverDir`, or `DELIVER_DIR`, or the folder given):
   - refuses if `<Name>.vmod` is open (Vassal holds it while loaded): ask Mark to close it, then rerun;
   - refuses a Dropbox path unless `ALLOW_DROPBOX=1` (use only when Mark asked for a release copy);
   - replaces `<Name>.vmod` in place, writes `<Name>-v<version>.txt` (version, date, SHA-256,
     `Previous: <version>`, change-log entry) and removes the old stub;
   - copies `assets/` into `assets/` beside it.
3. Tell Mark the version, what changed and what to check.

## "Dev to live" (only when asked)
Copy the delivered `<Name>.vmod` to the Dropbox release folder (`ALLOW_DROPBOX=1 tools/deliver.sh
<Dropbox folder>`, or a plain copy plus the release change-log entry). Check first that the Dropbox copy is
not open in Vassal.
