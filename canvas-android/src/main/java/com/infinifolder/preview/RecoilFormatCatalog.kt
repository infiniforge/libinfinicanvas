package com.infinifolder.preview

import net.sf.recoil.RECOIL
import java.nio.charset.StandardCharsets
import java.util.Locale

/** Extension catalog is read from RECOIL's pinned upstream format metadata and
 * filtered through the generated decoder's own extension predicate. */
internal object RecoilFormatCatalog {
    val extensions: Set<String> by lazy(LazyThreadSafetyMode.PUBLICATION) {
        val xml = RecoilFormatCatalog::class.java.getResourceAsStream("/net/sf/recoil/formats.xml")
            ?.use { String(it.readBytes(), StandardCharsets.UTF_8) }
            ?: return@lazy emptySet()
        Regex("<ext(?:\\s+[^>]*)?>([A-Za-z0-9]{1,4})</ext>", RegexOption.IGNORE_CASE)
            .findAll(xml)
            .map { it.groupValues[1].lowercase(Locale.ROOT) }
            .filter { RECOIL.isOurFile("image.$it") }
            .toSortedSet()
    }

    fun supports(extension: String): Boolean = extension.lowercase(Locale.ROOT).trimStart('.') in extensions
}
