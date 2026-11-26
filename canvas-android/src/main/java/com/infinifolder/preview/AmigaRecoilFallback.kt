package com.infinifolder.preview

import android.graphics.Bitmap
import net.sf.recoil.RECOIL
import java.util.Locale

/** RECOIL's pure-Java decoder for Amiga formats and display modes beyond Canvas's native subset. */
internal object AmigaRecoilFallback {
    val extensions: Set<String> = setOf(
        "abk", "acbm", "beam", "dct", "dctv", "deep", "dhr", "dr", "flf", "tvpp",
        "ham", "ham6", "ham8", "iff", "ilbm", "info", "lbm", "mp",
        "rgb8", "rgbn", "sham", "256", "fcy",
        // Local IFF images also use these corpus aliases and Blitter-library suffixes.
        "16", "24", "bl1", "bl2", "bl3", "pic", "ntsc"
    )

    private val specialIffExtensions = setOf(
        "beam", "dct", "dctv", "deep", "dhr", "dr", "fcy", "flf", "ham", "ham6", "ham8", "mp", "sham"
    )
    private val nonstandardAliases = setOf("16", "24", "fcy", "ntsc", "pic")
    private val supportedIffForms = setOf("ILBM", "PBM ", "ACBM", "RGB8", "RGBN", "DEEP", "TVPP", "FLF")
    private val specialIffChunks = setOf("DCTV", "SHAM", "PCHG", "CTBL", "DYCP", "MPCT", "PLTP")

    /** These modes need RECOIL's richer scanline or signal renderer. */
    fun prefersRecoil(bytes: ByteArray, extension: String = ""): Boolean =
        extension.lowercase(Locale.ROOT) in specialIffExtensions || containsSpecialIffMode(bytes)

    fun decode(bytes: ByteArray, targetPixels: Int, extension: String = ""): Bitmap? {
        if (bytes.isEmpty()) return null
        val hinted = extension.lowercase(Locale.ROOT).trimStart('.')
        val frameBytes = if (hinted == "fcy" || ascii(bytes, 0) == "FCY!")
            firstFcyFrame(bytes, bytes.size.toLong(), requireComplete = true) ?: return null
        else bytes
        val requested = if (hinted in extensions && hinted !in nonstandardAliases &&
            RECOIL.isOurFile("image.$hinted")) hinted else null
        val iff = frameBytes.size >= 12 && ascii(frameBytes, 0) == "FORM"
        if (requested == null && !iff) return null
        val recoilExtension = requested ?: "iff"
        val recoil = try {
            RECOIL().takeIf { it.decode("image.$recoilExtension", frameBytes, frameBytes.size) }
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

    /** FCY! stores each frame as a length followed by an IFF form payload without its FORM header. */
    internal fun firstFcyFrame(bytes: ByteArray, sourceLength: Long, requireComplete: Boolean = false): ByteArray? {
        if (bytes.size < 20 || ascii(bytes, 0) != "FCY!") return null
        val payloadLength = ImageDecodeUtils.u32be(bytes, 4)
        if (payloadLength !in 12L..(Int.MAX_VALUE - 8L) || payloadLength + 8 > sourceLength) return null
        val available = minOf(bytes.size - 8, payloadLength.toInt())
        if (available < 12 || (requireComplete && available != payloadLength.toInt())) return null
        if (ascii(bytes, 8) !in supportedIffForms) return null
        return ByteArray(8 + available).also { frame ->
            frame[0] = 'F'.code.toByte(); frame[1] = 'O'.code.toByte()
            frame[2] = 'R'.code.toByte(); frame[3] = 'M'.code.toByte()
            System.arraycopy(bytes, 4, frame, 4, 4)
            System.arraycopy(bytes, 8, frame, 8, available)
        }
    }

    private fun containsSpecialIffMode(bytes: ByteArray): Boolean {
        if (bytes.size < 12 || ascii(bytes, 0) != "FORM") return false
        val declaredEnd = ImageDecodeUtils.u32be(bytes, 4) + 8
        if (declaredEnd < 12L) return false
        // Some real samples have a reversed or slightly oversized FORM length. Chunk
        // bounds still come from the available byte array, so inspect that bounded form.
        val end = minOf(declaredEnd, bytes.size.toLong()).toInt()
        var offset = 12
        var bitplanes = 0
        var camg = 0L
        while (offset + 8 <= end) {
            val id = ascii(bytes, offset)
            if (id in specialIffChunks) return true
            val size = ImageDecodeUtils.u32be(bytes, offset + 4)
            if (size > end - offset - 8) return false
            if (id == "BMHD" && size >= 20) bitplanes = bytes[offset + 16].toInt() and 0xff
            if (id == "CAMG" && size >= 4) camg = ImageDecodeUtils.u32be(bytes, offset + 8)
            val next = offset.toLong() + 8 + size + (size and 1L)
            if (next > end) return false
            offset = next.toInt()
        }
        return (camg and 0x800L) != 0L && bitplanes in setOf(6, 8)
    }

    private fun ascii(bytes: ByteArray, offset: Int): String =
        String(bytes, offset, 4, Charsets.US_ASCII)
}
