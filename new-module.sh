#!/bin/bash
# Start a new module project from this template.
# Usage: ./new-module.sh [--publisher GMT] "Game Name" SHORT package [target folder]
#   --publisher GMT  a GMT game (docs/core-rules.md, "Licences"): the game's own code under the Fan Module Source
#                    Licence 1.0 (core files stay LGPL 2.1), GMT's three-line notice in the About box and module/LICENSE.txt
#   Game Name  the module name Vassal shows (module.json "name")
#   SHORT      short form for docs and chat, e.g. W1815 or RD
#   package    Java package for custom code: lower case letters and digits, e.g. w1815
#   target     default: ../<package>-vassal
# Copies the template, replaces the example names, renames the Java package folder and makes a git repo
# with one commit. Then: cd into it, ./build.sh, and start editing src/layout.py and src/build.py.
# project-kit/ is not copied: it sets up the Claude project, once per project, not once per module.
set -euo pipefail
PUBLISHER=""
if [ "${1:-}" = --publisher ]; then PUBLISHER=${2:-}; shift 2; fi
case "$PUBLISHER" in ""|GMT) ;; *) echo "--publisher: only GMT so far"; exit 2;; esac
[ $# -ge 3 ] || { sed -n '2,12p' "$0"; exit 2; }
NAME=$1; SHORT=$2; PKG=$3
[[ $PKG =~ ^[a-z][a-z0-9]*$ ]] || { echo "package must be lower case letters and digits, starting with a letter"; exit 2; }
SRC=$(cd "$(dirname "$0")" && pwd)
DEST=${4:-$SRC/../$PKG-vassal}
[ -e "$DEST" ] && { echo "$DEST already exists"; exit 1; }
mkdir -p "$DEST"
( cd "$SRC" && tar cf - --exclude=./out --exclude=./dist --exclude=./.git --exclude=./new-module.sh --exclude=./project-kit --exclude=./.core-version . ) | ( cd "$DEST" && tar xf - )
cd "$DEST"
mv java/src/examplegame "java/src/$PKG"
mv templates/CLAUDE.module.md CLAUDE.md   # the core's own notes stay in core
if [ "$PUBLISHER" = GMT ]; then
  # the game's own code under the Fan Module Source Licence; core files keep the LGPL (Mark, 2026-12-12)
  mv LICENSE LICENSE-LGPL-2.1.txt
  mv templates/fan-module/LICENSE templates/fan-module/LICENSE-FAN-MODULE.md .
  perl -pi -e "s/\bYEAR\b/$(date +%Y)/" LICENSE-FAN-MODULE.md
  cat > module/LICENSE.txt <<'EOT'
Example Game Vassal module

Vassal module produced under GMT Games' Fan Creation Policy (gmtgames.com/t-licensing.aspx).
All original game content for Example Game is copyright and TM GMT Games, LLC, and may be used only under that policy.
An unofficial community project; not an official GMT Games release.

The module's code: shared Vassal code under the GNU Lesser General Public License 2.1 (LICENSE-LGPL-2.1.txt); this
game's own code under the Fan Module Source Licence 1.0 (LICENSE-FAN-MODULE.md): only to play Example Game in Vassal
or CyberBoard, free of charge, no ports, no commercial use. At least one player should own the physical game.

Reusing this module
Thinking of reusing material from this module? GMT Games' content in it (the art, map, counters and cards, the
game's names, and any card or rules text) is copyright and TM GMT Games, LLC. You may reuse it only under GMT
Games' Fan Creation Policy, https://www.gmtgames.com/t-licensing.aspx; for anything that policy does not allow, ask
GMT Games (licensing@gmtgames.com). This module's code is under the licences set out in LICENSE.
EOT
  # the same statement in the README (Mark, 2026-12-12: "a statement referring to GMT's policy for anyone considering
  # reusing material sourced from the Vassal module")
  cat >> README.md <<'EOT'

## Reusing this module
Thinking of reusing material from this module? GMT Games' content in it (the art, map, counters and cards, the
game's names, and any card or rules text) is copyright and TM GMT Games, LLC. You may reuse it only under GMT
Games' Fan Creation Policy, https://www.gmtgames.com/t-licensing.aspx; for anything that policy does not allow, ask
GMT Games (licensing@gmtgames.com). This module's code is under the licences set out in LICENSE.
EOT
  # the About names GMT and links its policy (core-rules, "About")
  perl -pi -e 's/PUBLISHER = "";/PUBLISHER = "GMT Games";/; s/POLICY_URL = null;/POLICY_URL = "https:\/\/www.gmtgames.com\/t-licensing.aspx";/' "java/src/$PKG/GameAbout.java"
  # every game source file says which licence it is under (core files are LGPL and keep their own header)
  SPDX="SPDX-License-Identifier: LicenseRef-Fan-Module-1.0 (see LICENSE): Example Game game code, not LGPL."
  for f in java/src/$PKG/*.java test/*.java src/*.py; do
    grep -qx "$(printf '%s' "${f#./}")" core-files.txt && continue
    case "$f" in
      *.java) printf '// %s\n' "$SPDX" | cat - "$f" > "$f.tmp" && mv "$f.tmp" "$f";;
      *.py) if head -1 "$f" | grep -q '^#!'; then { head -1 "$f"; printf '# %s\n' "$SPDX"; tail -n +2 "$f"; } > "$f.tmp"
            else printf '# %s\n' "$SPDX" | cat - "$f" > "$f.tmp"; fi; mv "$f.tmp" "$f";;
    esac
  done
else
  # every module says how its publisher's content may be reused (docs/core-rules.md, "Licences"); fill in the
  # placeholders from docs/copyright.md, as in module/LICENSE.txt
  cat >> README.md <<'EOT'

## Reusing this module
Thinking of reusing material from this module? <Publisher>'s content in it (the art, map, counters and cards, the
game's names, and any rules text) belongs to <publisher or present rights holder>. <Either: You may reuse it only
under <its fan or electronic-module policy, with the link>; for anything that policy does not allow, ask <publisher,
contact>. Or, where the publisher has published no such terms: Ask <publisher, contact> before reusing any of it.>
This module's code is under the licence set out in LICENSE.
EOT
fi
rm -rf templates
RID=$(printf '%s' "$NAME" | tr -cd 'A-Za-z0-9'); export NAME SHORT PKG RID PUBLISHER
find . -type f \( -name LICENSE -o -name '*.py' -o -name '*.java' -o -name '*.md' -o -name '*.txt' -o -name '*.json' -o -name '*.html' -o -name '*.sh' -o -name '*.yml' \) -print0 |
  xargs -0 perl -pi -e 's/Example Game/$ENV{NAME}/g; s/\bEXG\b/$ENV{SHORT}/g; s/examplegame/$ENV{PKG}/g; s/\bExampleGame\b/$ENV{RID}/g'
python3 - <<'PY'
import json, os
p = 'module.json'; c = json.load(open(p))
c['description'] = os.environ['NAME']
# development builds go to iCloud Drive/Claude Vassal Development/<SHORT> (never Dropbox)
c['deliverDir'] = '~/Library/Mobile Documents/com~apple~CloudDocs/Claude Vassal Development/' + os.environ['SHORT']
# the module's id with the report service (docs/core-rules.md, "Reporting"); fill in vendor, designer, series, blurb
import re
c['report'] = {'id': re.sub(r'[^A-Za-z0-9]', '', os.environ['NAME']), 'vendor': '', 'designer': '', 'series': '', 'blurb': ''}
if os.environ.get('PUBLISHER') == 'GMT':
    # GMT's three-line Fan Creation Policy notice (Mark, 2026-12-12; art-gmt GMT-VASSAL-LICENCE.md): Vassal's About box
    c['notice'] = ["Vassal module produced under GMT Games' Fan Creation Policy (gmtgames.com/t-licensing.aspx).",
                   f"All original game content for {os.environ['NAME']} is copyright and TM GMT Games, LLC, and may be used only under that policy.",
                   "An unofficial community project; not an official GMT Games release."]
    c['report']['vendor'] = 'GMT Games'

json.dump(c, open(p, 'w'), indent=2); open(p, 'a').write('\n')
PY
# record which core this module starts from (tools/sync-core.sh keeps it up to date)
CORE_SHA=$(git -C "$SRC" rev-parse HEAD 2>/dev/null || true)
CORE_URL=$(git -C "$SRC" remote get-url origin 2>/dev/null || true)
python3 - "$CORE_URL" <<'PY2'
import json, sys
p = 'module.json'; c = json.load(open(p))
if sys.argv[1]:
    c.setdefault('core', {})['repo'] = sys.argv[1]
json.dump(c, open(p, 'w'), indent=2); open(p, 'a').write('\n')
PY2
if [ -n "$CORE_SHA" ]; then
  REF=$(python3 -c "import json; print((json.load(open('module.json')).get('core') or {}).get('ref','main'))")
  printf 'repo: %s\nref: %s\ncommit: %s\nsynced: %s\n' "$(python3 -c "import json; print(json.load(open('module.json'))['core']['repo'])")" "$REF" "$CORE_SHA" "$(date '+%Y-%m-%d %H:%M %Z')" > .core-version
  [ -z "$(git -C "$SRC" status --porcelain)" ] || echo "note: the core folder has uncommitted changes; .core-version names its last commit"
else
  echo "note: the core folder is not a git repo, so no .core-version: run tools/sync-core.sh once core is on GitHub"
fi
git init -q -b main 2>/dev/null || { git init -q; git checkout -q -b main; }
git add -A && git commit -qm "Start $NAME from the Vassal module template"
echo "Made $DEST. Next: cd \"$DEST\" && ./build.sh"
echo "Before the first delivery, register it for reports (no GitHub account needed by players):"
echo "  fill in \"report\" in module.json, then tools/register-reports.py <fairplay-service clone> <vassal-module-issues clone>,"
echo "  open a pull request in each, and give Mark the deploy commands (npm run deploy in his fairplay-service clone)."
