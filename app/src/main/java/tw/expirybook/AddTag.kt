package tw.expirybook

import android.content.ContentValues

internal fun Store.insertTag(v: ContentValues) {
    v.put("sort_order", (tags().maxOfOrNull { it.order } ?: -1)+1); writableDatabase.insertOrThrow("Tag",null,v)
}
