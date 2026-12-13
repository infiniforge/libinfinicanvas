package com.infinifolder.preview

import android.graphics.Bitmap
import net.sf.recoil.RECOIL
import java.util.Locale

/** RECOIL decoder adapter. The format suffix catalog comes from its pinned upstream metadata. */
internal object RecoilImageFallback {
    private val localIffAliases = setOf("16", "24", "fcy", "ntsc", "pic")

    val extensions: Set<String> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        RecoilFormatCatalog.extensions + AmigaRecoilFallback.extensions
    }

    fun decode(bytes: ByteArray, targetPixels: Int, extension: String = ""): Bitmap? {
        if (bytes.isEmpty()) return null
        val hinted = extension.lowercase(Locale.ROOT).trimStart('.')
        val isFcy = hinted == "fcy" || ascii(bytes, 0) == "FCY!"
        val recoilBytes = if (isFcy)
            AmigaRecoilFallback.firstFcyFrame(bytes, bytes.size.toLong(), requireComplete = true) ?: return null
        else bytes
        val isIff = recoilBytes.size >= 12 && ascii(recoilBytes, 0) == "FORM"
        val requested = hinted.takeIf {
            it in extensions && it !in localIffAliases && RECOIL.isOurFile("image.$it")
        }
        if (requested == null && !isIff) return null
        val candidates = listOfNotNull(requested, if (isIff) "iff" else null).distinct()
        for (recoilExtension in candidates) {
            val decoded = try {
                RECOIL().takeIf { it.decode("image.$recoilExtension", recoilBytes, recoilBytes.size) }
            } catch (_: Exception) { null } ?: continue
            val width = decoded.width
            val height = decoded.height
            val pixelCount = width.toLong() * height
            val pixels = decoded.pixels
            if (width <= 0 || height <= 0 || pixelCount > pixels.size || pixelCount > Int.MAX_VALUE) continue
            for (index in 0 until pixelCount.toInt()) pixels[index] = pixels[index] or 0xff000000.toInt()
            return ImageDecodeUtils.createScaledBitmap(pixels, width, height, targetPixels)
        }
        return null
    }

    private fun ascii(bytes: ByteArray, offset: Int): String =
        if (offset < 0 || offset + 4 > bytes.size) "" else String(bytes, offset, 4, Charsets.US_ASCII)
}
