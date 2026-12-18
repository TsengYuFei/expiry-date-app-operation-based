package tw.expirybook

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase

internal fun insertTag(db: SQLiteDatabase, values: ContentValues) {
    db.insertOrThrow("Tag", null, values)
}
