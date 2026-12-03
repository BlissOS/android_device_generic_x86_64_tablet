# bliss_x86_64_tablet

Device tree for BlissOS x86_64 tablet products built with Mesa via GloDroid AOSPEXT.

## Building with blissify

Lunch choices use the Bliss release config token (`cp2a`), e.g. `bliss_x86_64_tablet-cp2a-userdebug`.

```bash
source build/envsetup.sh
blissify x86_64_tablet                              # iso_img → images/<name>/
blissify --ota --codename=DesktopAlpha x86_64_tablet  # ISO + OTA + SF Updater JSON
# x86_iso is an alias for x86_64_tablet
blissify --ota --codename=DesktopAlpha x86_iso
```

- This codename is on the blissify x86 allowlist: if `BLISS_BUILDTYPE` is unset, blissify exports `OFFICIAL`. Keeping OFFICIAL through the make key gate requires `vendor/bliss-priv` (private; sync via `.repo/local_manifests/bliss-priv.xml`).
- `--ota` defaults `bliss.updater.uri` / `uri2` to blissos-x86 **and** blissos-dev SourceForge check URLs via `sf.net` (`OTA/{channel}/{device}/{variant}/builds/download`, ≤91 bytes each — Android prop limit). BlissUpdater merges and tries each, logs misses, and fails gracefully. Override with `--ota-uri=…` / `BLISS_UPDATER_URI_2`.
- `--codename=NAME` (alias `--ota-channel`) sets `ro.bliss.ota.channel`, the `{channel}` path token, and adds the name to the ISO/zip filename.
- Boot cmdline `SET_CUSTOM_OTA_URI=…` (see `init.sh`) can still override at runtime.
- **Release ISOs are vanilla.** Do not ship `-g` / gapps images. Users flash an x86_64 MindTheGapps zip from [BlissOS/vendor_gapps releases](https://github.com/BlissOS/vendor_gapps/releases) in recovery. `blissify -g` remains for local/dev only.

## Host dependencies for Mesa (AOSPEXT)

Mesa configure runs host `rustc` / `cbindgen` from `~/.cargo/bin` (see `glodroid/aospext`). Missing tools show up as:

- `can't find crate for std` / `x86_64-linux-android target may not be installed`
- `Program 'cbindgen' not found or not executable` (`src/nouveau/nil/meson.build`)
- `mesa_clc: error while loading shared libraries: libxml2.so.2` (Ubuntu 26.04+)

### Install / verify

Use [rustup](https://www.rust-lang.org/tools/install). Do **not** rely on distro `rustc`/`cargo` packages.

```bash
# Install targets on the toolchain that `rustc` actually uses (per-toolchain, not global).
rustup default   # e.g. 1.93.1-x86_64-unknown-linux-gnu
rustup target add --toolchain "$(rustup default | awk '{print $1}')" \
    x86_64-linux-android \
    i686-linux-android \
    aarch64-linux-android \
    armv7-linux-androideabi

cargo install cbindgen
# or: sudo apt install cbindgen

# Sanity checks (what Mesa will see)
rustc --version
rustup target list --installed
rustc --target x86_64-linux-android --print target-libdir
command -v cbindgen && cbindgen --version
```

Required for this product:

| Tool / target | Why |
|---------------|-----|
| `x86_64-linux-android` | 64-bit Mesa (`obj/AOSPEXT/MESA3D`) |
| `i686-linux-android` | 32-bit Mesa (`obj_x86/AOSPEXT/MESA3D`) |
| `cbindgen` | Nouveau NIL Rust bindings during meson configure |

`aarch64-linux-android` and `armv7-linux-androideabi` are optional here but useful if the same host builds ARM products.

Also keep standard Mesa host packages available (`meson`, `glslang-tools`, `pkg-config`, etc.); see the platform manifest `README.mkdn` for the full apt list.

### Ubuntu 26.04+ and `libxml2.so.2`

Ubuntu 26.04 ships `libxml2.so.16` only. The `prebuilts/mesa-build-deps` `mesa_clc` binary still links LLVM against `libxml2.so.2`. Stage Noble compat libs into the prebuilt lib dir (no `sudo`):

```bash
prebuilts/mesa-build-deps/install-ubuntu26-compat-libs.sh
```

### Related scripts

- `download_toolchain.sh` — optional AOSP clang/rust prebuilts for kernel builds
- `build/tasks/kernel.mk` — `USE_LOCAL_RUSTUP=true` switches kernel Rust to `~/.cargo/bin`
- `prebuilts/mesa-build-deps/install-ubuntu26-compat-libs.sh` — `libxml2.so.2` + `libicu74` for Ubuntu 26.04 hosts
