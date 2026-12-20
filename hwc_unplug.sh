#!/vendor/bin/sh
#
# Primary display unplug/replug. Default: stay awake and wait for reconnect.
# persist.vendor.hwc.drm.headless_stay_awake=0 sleeps on unplug and wakes on
# replug. Init holds the kernel wake_lock so HDMI HPD can still wake from
# display-off (S3 often cannot).

export PATH=/system/bin:/system/xbin:/vendor/bin:$PATH

log_msg() {
    log -p i -t hwc_unplug "$1"
    echo "hwc_unplug: $1" > /dev/kmsg
}

headless_stay_awake() {
    [ "$(getprop persist.vendor.hwc.drm.headless_stay_awake)" != "0" ]
}

case "$1" in
    display_suspend)
        if [ "$(getprop sys.boot_completed)" != "1" ]; then
            log_msg "display_suspend: boot not complete; skip"
            echo hwc_display_suspend > /sys/power/wake_unlock 2>/dev/null || true
            setprop vendor.hwc.drm.display_suspend_wakelock 0
            setprop vendor.hwc.drm.display_suspended 0
            exit 0
        fi
        if headless_stay_awake; then
            log_msg "display_suspend: headless_stay_awake; skip power sleep"
            echo hwc_display_suspend > /sys/power/wake_unlock 2>/dev/null || true
            setprop vendor.hwc.drm.display_suspend_wakelock 0
            setprop vendor.hwc.drm.display_suspended 0
            exit 0
        fi
        log_msg "display_suspend: power sleep with init wake_lock"
        if ! cmd power sleep >/dev/null 2>&1; then
            input keyevent KEYCODE_SLEEP >/dev/null 2>&1 || true
        fi
        setprop vendor.hwc.drm.display_suspended 0
        exit 0
        ;;
    reattach_ui)
        echo 0 > /sys/class/vtconsole/vtcon1/bind 2>/dev/null || true
        connected=0
        for s in /sys/class/drm/card*-*/status; do
            [ -f "$s" ] || continue
            if [ "$(cat "$s" 2>/dev/null)" = "connected" ]; then
                connected=1
                break
            fi
        done
        if [ "$connected" != 1 ]; then
            log_msg "reattach_ui: no connected DRM connector; skip resume"
            setprop vendor.hwc.drm.reattach_ui 0
            exit 0
        fi
        if headless_stay_awake; then
            log_msg "reattach_ui: DRM connected + vtcon unbound; stay_awake"
        else
            log_msg "reattach_ui: DRM connected + vtcon unbound; waking display"
            cmd power wakeup >/dev/null 2>&1 || true
            input keyevent KEYCODE_WAKEUP >/dev/null 2>&1 || true
        fi
        if command -v cmd >/dev/null 2>&1; then
            cur=$(cmd display get-brightness 2>/dev/null | head -1 | tr -d '\r')
            if [ -n "$cur" ]; then
                cmd display set-brightness 0.99 >/dev/null 2>&1 || true
                cmd display set-brightness "$cur" >/dev/null 2>&1 || true
            fi
        fi
        echo hwc_display_suspend > /sys/power/wake_unlock 2>/dev/null || true
        setprop vendor.hwc.drm.display_suspend_wakelock 0
        if [ "$(getprop persist.vendor.hwc.drm.reattach_force_sf)" = "1" ]; then
            log_msg "reattach_ui: reattach_force_sf=1 -> ctl.restart surfaceflinger"
            setprop ctl.restart surfaceflinger
        fi
        setprop vendor.hwc.drm.reattach_ui 0
        exit 0
        ;;
esac

log_msg "usage: hwc_unplug.sh display_suspend|reattach_ui"
exit 1
