package com.infinifolder.preview

import android.graphics.Bitmap
import net.sf.recoil.RECOIL
import java.util.Locale

/** RECOIL's pure-Java decoder, used when Canvas's native Amiga paths cannot render the file. */
internal object AmigaRecoilFallback {
    val extensions: Set<String> = setOf(
        "abk", "acbm", "beam", "dct", "dctv", "deep", "dhr", "dr", "flf",
        "ham", "ham6", "ham8", "iff", "ilbm", "info", "lbm", "mp",
        "rgb8", "rgbn", "sham", "256",
        // IFF files in the local Amiga corpus also use these arbitrary aliases.
        "16", "24", "pic", "ntsc"
    )

    private val specialIffExtensions = setOf("beam", "dct", "dctv", "deep", "dhr", "dr", "flf", "mp", "sham")
    private val specialIffChunks = setOf("DCTV", "SHAM", "PCHG", "CTBL", "DYCP", "MPCT", "PLTP")

    /** These IFF extensions/chunks require the fallback's richer scanline or signal renderer. */
    fun prefersRecoil(bytes: ByteArray, extension: String = ""): Boolean =
        extension.lowercase(Locale.ROOT) in specialIffExtensions || containsSpecialIffChunk(bytes)

    fun decode(bytes: ByteArray, targetPixels: Int, extension: String = ""): Bitmap? {
        if (bytes.isEmpty()) return null
        val hinted = extension.lowercase(Locale.ROOT).trimStart('.')
        val requested = if (hinted in extensions && RECOIL.isOurFile("image.$hinted")) hinted else null
        val iff = bytes.size >= 12 && ascii(bytes, 0) == "FORM"
        if (requested == null && !iff) return null
        val recoilExtension = requested ?: "iff"
        val recoil = try {
            RECOIL().takeIf { it.decode("image.$recoilExtension", bytes, bytes.size) }
        } catch (_: Exception) {
            null
        } ?: return null

        val width = recoil.width
        val height = recoil.height
        val pixelCount = width.toLong() * height
        val pixels = recoil.pixels
        if (width <= 0 || height <= 0 || pixelCount > pixels.size || pixelCount > Int.MAX_VALUE) return null
        for (index in 0 until pixelCount.toInt()) pixels[index] = pixels[index] or 0xff000000.toInt()
        return ImageDecodeUtils.createScaledBitmap(pixels, width, height, targetPixels)
    }

    private fun containsSpecialIffChunk(bytes: ByteArray): Boolean {
        if (bytes.size < 12 || ascii(bytes, 0) != "FORM") return false
        val declaredEnd = ImageDecodeUtils.u32be(bytes, 4) + 8
        if (declaredEnd !in 12L..bytes.size.toLong()) return false
        val end = declaredEnd.toInt()
        var offset = 12
        while (offset + 8 <= end) {
            val size = ImageDecodeUtils.u32be(bytes, offset + 4)
            if (size > end - offset - 8) return false
            if (ascii(bytes, offset) in specialIffChunks) return true
            val next = offset.toLong() + 8 + size + (size and 1L)
            if (next > end) return false
            offset = next.toInt()
        }
        return false
    }

    private fun ascii(bytes: ByteArray, offset: Int): String =
        String(bytes, offset, 4, Charsets.US_ASCII)
}
