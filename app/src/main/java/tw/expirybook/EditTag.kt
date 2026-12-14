package tw.expirybook

import android.content.ContentValues

internal fun Store.updateTag(id: Long, v: ContentValues) {
    writableDatabase.update("Tag",v,"id=?",arrayOf(id.toString()))
}
