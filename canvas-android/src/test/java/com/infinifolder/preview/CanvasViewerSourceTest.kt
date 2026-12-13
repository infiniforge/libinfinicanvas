package com.infinifolder.preview

import io.github.gretchycat.infinistream.*
import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream

class CanvasViewerSourceTest {
    @Test fun ordinaryPngCanBeIdentifiedBeforeReadingItsFirstPixel() {
        assertTrue(PngAnimationDecoder.isStillPngPrefix(pngPrefix("IDAT").inputStream()))
    }

    @Test fun animatedAndIndeterminatePngKeepTheAnimationDecodePath() {
        assertFalse(PngAnimationDecoder.isStillPngPrefix(pngPrefix("acTL").inputStream()))
        assertFalse(PngAnimationDecoder.isStillPngPrefix(pngPrefix("tEXt").inputStream()))
        assertFalse(PngAnimationDecoder.isStillPngPrefix(pngPrefix("IDAT").dropLast(1).toByteArray().inputStream()))
    }

    private fun pngPrefix(firstChunkAfterHeader: String): ByteArray {
        val bytes = ByteArrayOutputStream()
        DataOutputStream(bytes).use { output ->
            output.write(byteArrayOf(137.toByte(), 80, 78, 71, 13, 10, 26, 10))
            output.writeInt(13)
            output.writeBytes("IHDR")
            output.write(ByteArray(13 + 4))
            output.writeInt(8)
            output.writeBytes(firstChunkAfterHeader)
        }
        return bytes.toByteArray()
    }

    @Test fun originalMatchingUriRetainsTheNativeDecodeRoute() {
        val input = StreamMetadata(provenance = Provenance(source = "content://images/original"))
        assertTrue(CanvasStreams.canUseNativeUri(input, "content://images/original"))
    }
    @Test fun unrelatedOrUnknownUriCannotReplaceTheCommonSource() {
        val input = StreamMetadata(provenance = Provenance(source = "content://images/original"))
        assertFalse(CanvasStreams.canUseNativeUri(input, "content://images/another"))
        assertFalse(CanvasStreams.canUseNativeUri(StreamMetadata(), "content://images/original"))
    }
    @Test fun transformedSourceMustDecodeItsOwnBytesDespiteAnOriginalUri() {
        val input = StreamMetadata(provenance = Provenance(source = "file:///original.jpg", transformations = listOf("image.transform")))
        assertFalse(CanvasStreams.canUseNativeUri(input, "file:///original.jpg"))
    }
}
