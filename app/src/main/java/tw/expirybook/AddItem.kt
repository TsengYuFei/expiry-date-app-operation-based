package tw.expirybook

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase

internal fun insertItem(db: SQLiteDatabase, v: ContentValues): Long = db.insertOrThrow("Stuff",null,v)
