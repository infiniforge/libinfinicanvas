# RECOIL source and attribution

This directory records the upstream source snapshot used by Canvas's retro image
fallback. It contains the upstream `recoil.fu`, `formats.xml`, and MIT `LICENSE`.
The generated Java implementation is shipped under
`canvas-android/src/main/java/net/sf/recoil`; its palette/font resources are in
`canvas-android/src/main/resources/net/sf/recoil`.

- Project: [RECOIL — Retro Computer Image Library](https://recoil.sourceforge.net/)
- Upstream repository: <https://github.com/pfusik/recoil>
- Version: 7.0.0
- Pinned upstream commit: `df1349f85b0f612391a3f690467ffdc2dd3d5f5c`
- Copyright: Piotr Fusik, 2009–2026
- License: MIT; see `LICENSE`

The source is translated to Java with the Fusion compiler (`fut`). The checked-in
Java output makes the Android library build independent of Fusion. `FuResource`
embeds the six palette/font tables so Android AAR consumers can load them through
the generated decoder without relying on Java classpath resources. The original binary tables remain beside the pinned source files in `third_party/recoil`.
To regenerate the Java decoder from this source snapshot and those resources, run
`fut -l java -n net.sf.recoil -o <output-directory> -I <recoil-source-directory> recoil.fu`.
The generated source and accompanying resources retain RECOIL's MIT attribution.

Canvas uses RECOIL as its generic retro-image fallback and prefers it for Amiga
IFF signal/scanline-palette variants such as DCTV, SHAM/PCHG and multipalette
images. The runtime extension catalog is derived from this pinned formats.xml
and filtered through generated RECOIL.isOurFile; each candidate still has to
decode successfully. Canvas also reconstructs the first IFF form
from an FCY frame header before passing it to RECOIL for still previews; FCY
animation playback is outside this fallback. Decoded pixels are still raster-only;
this fallback does not add source-format writing or indexed palette preservation.

The Android AAR also embeds the MIT text as `META-INF/LICENSE-RECOIL.txt`, so
applications can retain the attribution in their packaged third-party notices.
