# Source provenance

November 4, 2026 animation additions (`BitmapAnimation`, `FlicDecoder`,
`PngAnimationDecoder`, `AnimatedImages`) are original implementations. FLI/FLC
format facts come from https://www.compuphase.com/flic.htm; APNG follows
https://www.w3.org/TR/png-3/; the sequential MNG subset follows the PNG group's
https://www.libpng.org/pub/mng/spec/mng-1.0-20010209-pdg.html. No third-party
decoder source was copied. PNG decompression/filtering and GIF/WebP rendering
use Android's existing codecs. IFF cycling retains the existing BODY decoder.

Dynamic MNG wire-field facts (evNT events, masks, object IDs, palette index,
named segment) were checked against the original libmng public header and chunk
reader as mirrored in https://github.com/LuaDist/libmng. Those reference files
were read outside the repository; no libmng source is bundled or copied into the
new implementation. Pointer dispatch, bounded state composition and Android PNG
identity-palette mask decoding are original code.

