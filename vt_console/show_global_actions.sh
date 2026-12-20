#!/system/bin/sh
# Show the power / Global Actions menu for Ctrl+Alt+Delete.
#
# Do not inject POWER while Ctrl/Alt are still held — that often becomes a
# short press and sleeps the panel. Wait for the chord to release, then ask
# init to long-press POWER (vendor domains cannot exec /system/bin/input).
#
# init.x86.rc starts this for both the left and right chord on one press;
# debounce so the second invocation does not dismiss the dialog.

LOCK=/dev/.x86_global_actions_lock
if [ -e "$LOCK" ]; then
    exit 0
fi
echo $$ >"$LOCK" 2>/dev/null || true

sleep 0.4
setprop vendor.x86.show_global_actions 1

sleep 1.2
rm -f "$LOCK" 2>/dev/null || true
