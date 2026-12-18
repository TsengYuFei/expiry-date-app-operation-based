package tw.expirybook

import android.content.ContentValues

internal fun Store.insertTag(v: ContentValues) {
    // Existing databases require this legacy column.
    v.put("sort_order", 0)
    writableDatabase.insertOrThrow("Tag", null, v)
}
