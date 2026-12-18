package tw.expirybook

import java.util.zip.GZIPInputStream

internal object TagNameOrder : Comparator<Tag> {
    private const val firstIdeograph = 0x3007
    // One byte per code point from U+3007, with zero for entries without a stroke count.
    // Unicode 17 Unihan kTotalStrokes, using kAlternateTotalStrokes when it specifies
    // a Taiwan (T) value. U+3007 follows the CLDR stroke index (one stroke).
    private val strokeCounts by lazy {
        val data = checkNotNull(TagNameOrder::class.java.getResourceAsStream("/han-strokes.bin.gz"))
        GZIPInputStream(data).use { it.readBytes() }
    }

    private fun strokes(codePoint: Int): Int =
        strokeCounts.getOrNull(codePoint - firstIdeograph)?.toInt() ?: 0

    override fun compare(first: Tag, second: Tag): Int {
        val byDefault = first.isDefault.compareTo(second.isDefault)
        if (byDefault != 0) return byDefault
        return compareNames(first.name, second.name)
    }

    private fun compareNames(first: String, second: String): Int {
        val firstStartsWithHan = first.isNotEmpty() && strokes(first.codePointAt(0)) > 0
        val secondStartsWithHan = second.isNotEmpty() && strokes(second.codePointAt(0)) > 0
        val byGroup = firstStartsWithHan.compareTo(secondStartsWithHan)
        if (byGroup != 0) return byGroup

        var index = 0
        while (index < first.length && index < second.length) {
            val left = first.codePointAt(index)
            val right = second.codePointAt(index)
            if (left != right) {
                if (firstStartsWithHan) {
                    val byStrokes = strokes(left).compareTo(strokes(right))
                    if (byStrokes != 0) return byStrokes
                }
                // Code point order matches SQLite's default BINARY name comparison in UTF-8.
                return left.compareTo(right)
            }
            index += Character.charCount(left)
        }
        return first.length.compareTo(second.length)
    }
}
