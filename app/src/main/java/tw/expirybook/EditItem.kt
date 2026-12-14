package tw.expirybook

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase

internal fun updateItem(db: SQLiteDatabase, v: ContentValues, id: Long) {
    check(db.update("Stuff",v,"id=?",arrayOf(id.toString()))==1)
}
