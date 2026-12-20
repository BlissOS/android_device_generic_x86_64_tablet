#!/vendor/bin/sh
# Export Ax86 Logger files to the first writable USB volume.
# Also invoked via: cmd ax86_logger dump, broadcast, or DumpActivity.

set -euo pipefail

TAG="Ax86LoggerDump"
LOG_DIR="$(getprop persist.ax86.logging.dir /data/misc/logs)"

log_msg() {
    log -p i -t "$TAG" "$1"
    echo "$TAG: $1" > /dev/kmsg
}

if [ -x /system/bin/cmd ]; then
    if /system/bin/cmd ax86_logger dump 2>&1; then
        exit 0
    fi
fi

# Fallback when the Java service is not running.
src="$LOG_DIR"
[ -d "$src" ] || { log_msg "No log dir $src"; exit 1; }

usb=""
for base in /mnt/media_rw /storage; do
    [ -d "$base" ] || continue
    for vol in "$base"/*; do
        [ -d "$vol" ] || continue
        case "$(basename "$vol")" in
            emulated|self) continue ;;
        esac
        if [ -w "$vol" ]; then
            usb="$vol"
            break 2
        fi
    done
done

[ -n "$usb" ] || { log_msg "No USB mount found"; exit 1; }

dest="$usb/ax86-logs/$(date +%Y%m%d%H%M%S)"
mkdir -p "$dest"
count=0
for f in "$src"/ax86-*; do
    [ -f "$f" ] || continue
    cp "$f" "$dest/"
    count=$((count + 1))
done

log_msg "Exported $count file(s) to $dest"
echo "Exported $count file(s) to $dest"
