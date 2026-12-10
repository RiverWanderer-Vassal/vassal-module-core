#!/bin/bash
# Start a new module project from this template.
# Usage: ./new-module.sh "Game Name" SHORT package [target folder]
#   Game Name  the module name Vassal shows (module.json "name")
#   SHORT      short form for docs and chat, e.g. W1815 or RD
#   package    Java package for custom code: lower case letters and digits, e.g. w1815
#   target     default: ../<package>-vassal
# Copies the template, replaces the example names, renames the Java package folder and makes a git repo
# with one commit. Then: cd into it, ./build.sh, and start editing src/layout.py and src/build.py.
# project-kit/ is not copied: it sets up the Claude project, once per project, not once per module.
set -euo pipefail
[ $# -ge 3 ] || { sed -n '2,9p' "$0"; exit 2; }
NAME=$1; SHORT=$2; PKG=$3
[[ $PKG =~ ^[a-z][a-z0-9]*$ ]] || { echo "package must be lower case letters and digits, starting with a letter"; exit 2; }
SRC=$(cd "$(dirname "$0")" && pwd)
DEST=${4:-$SRC/../$PKG-vassal}
[ -e "$DEST" ] && { echo "$DEST already exists"; exit 1; }
mkdir -p "$DEST"
( cd "$SRC" && tar cf - --exclude=./out --exclude=./dist --exclude=./.git --exclude=./new-module.sh --exclude=./project-kit --exclude=./.core-version . ) | ( cd "$DEST" && tar xf - )
cd "$DEST"
mv java/src/examplegame "java/src/$PKG"
mv templates/CLAUDE.module.md CLAUDE.md && rmdir templates 2>/dev/null || true   # the core's own notes stay in core
RID=$(printf '%s' "$NAME" | tr -cd 'A-Za-z0-9'); export NAME SHORT PKG RID
find . -type f \( -name '*.py' -o -name '*.java' -o -name '*.md' -o -name '*.txt' -o -name '*.json' -o -name '*.html' -o -name '*.sh' -o -name '*.yml' \) -print0 |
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
echo "  For the test reports' game files: Actions secrets RELAY_ADMIN_TOKEN and ISSUES_TOKEN on the new repo (docs/core-rules.md)."
