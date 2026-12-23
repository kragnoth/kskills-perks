#!/usr/bin/env bash
# Boots the client on a hidden display and photographs the skill trees and ore outlines into run/client/shots.
# Needs kwin_wayland, and the pack's mods, config and kubejs copied to run/client.
cd "$(dirname "$0")/.."
mkdir -p run/client/shots
printf '#!/usr/bin/env bash\nexec ./gradlew runClientShots --console=plain\n' > run/client/run.sh
chmod +x run/client/run.sh
timeout "${SHOTS_TIMEOUT:-170}" dbus-run-session kwin_wayland --virtual --width 1280 --height 960 --no-lockscreen --xwayland \
    -s "wayland-kskills-$$" --exit-with-session "$PWD/run/client/run.sh" > run/client/run.log 2>&1
grep -E "\[shots\]" run/client/logs/latest.log
