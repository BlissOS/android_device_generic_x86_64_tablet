# Licensing

This Bliss OS device tree (`device/generic/x86_64_tablet`) is dual-licensed by
Navotpala Tech (Bliss Co-Labs Inc.):

- **GNU Affero General Public License v3.0** (`LICENSE`). Free for everyone who meets its terms,
  which is the normal case for open-source ROMs and projects: if you distribute this tree, or a
  build that contains Bliss-authored parts of it, you provide the complete corresponding source
  code under the same license.
- **Commercial license** (`LICENSE_COMMERCIAL`). For companies that want to ship Bliss OS device
  support without the AGPL's obligations, for example in devices or distributions whose source
  they don't publish. Contact info@navotpala.tech.

SPDX: `AGPL-3.0-only OR LicenseRef-Navotpala-Commercial`.

This matches the licensing of **dual-shade** and **retro-style**, which this product inherits.

## What the dual license covers

Everything Navotpala Tech / Bliss OS authored or substantially modified in this tree: Bliss product
makefiles, Bliss-specific init and recovery helpers, documentation, and integration of Dual Shade /
retro-style / blissify.

## What stays under the Apache License 2.0

Files and material from the Android Open Source Project and Android-x86 (see `NOTICE`) remain under
the Apache License 2.0. Each such file keeps its Apache header; Bliss changes to those files are
under the dual license above.

## Building it into a ROM

A ROM that includes this tree under the AGPL must offer the complete corresponding source of what
it ships, including dual-shade and retro-style when those are inherited. Publishing the ROM's
source trees (as open-source ROMs do) satisfies this.

## Contributing

This tree can only stay dual-licensed if Navotpala Tech may offer every Bliss-authored part under
both licenses. By submitting a contribution you agree that it may be distributed under the GNU
Affero General Public License v3.0 and under Navotpala Tech's commercial license.
