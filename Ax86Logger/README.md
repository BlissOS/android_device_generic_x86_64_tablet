# Ax86 Logger

Rolling logcat capture for field diagnostics. Enabled via `persist.ax86.logging.enabled`.

## Build

```bash
./build.sh --logger --btnmgr ...
```

Use `--logging-enabled` to also start capture by default (sets
`persist.ax86.logging.enabled=true` in the image). It implies `--logger`.

```bash
./build.sh --logging-enabled ...
```

## Properties (`persist.ax86.logging.*`)

| Property | Default | Description |
|----------|---------|-------------|
| `enabled` | `false` | Start/stop capture service |
| `level` | `E` | logcat filter: E, W, I, D, V |
| `max_bytes` | `10485760` | Max size per active file (10 MiB) |
| `max_files` | `10` | FIFO retention count |
| `dir` | `/data/misc/logs` | Output directory |

Log files are named `ax86-{sessionTag}.log` where `{sessionTag}` is the UTC time the capture session started (`yyyyMMdd'T'HHmmss'Z'`, e.g. `ax86-20260702T213400Z.log`). The tag is computed once at capture start and cached, so a later NTP correction or timezone change cannot shift it. When a file exceeds `max_bytes`, it rotates to `.log.1`, `.log.2`, … oldest files are deleted beyond `max_files`.

## Commands

```bash
setprop persist.ax86.logging.enabled true
cmd ax86_logger status
cmd ax86_logger list
cmd ax86_logger dump      # copy logs to USB
cmd ax86_logger disable
```

## Dump to USB

Any of:

- `cmd ax86_logger dump`
- `/vendor/bin/ax86_logger_dump.sh`
- Broadcast `com.ax86.logger.action.DUMP_LOGS`
- Activity intent `com.ax86.logger.action.DUMP_LOGS` → `DumpActivity`

Map a programmable key (Button Manager) to a **broadcast** action with intent `com.ax86.logger.action.DUMP_LOGS`.

Exports land under `{USB}/ax86-logs/{timestamp}/`.
