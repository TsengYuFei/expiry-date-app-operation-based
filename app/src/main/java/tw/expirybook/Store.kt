package tw.expirybook

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** Local SQLite schema follows Stuff / Tag / Stuff_Tag / Setting in the supplied ERD. */
class Store(context: Context, name: String = "expiry-book.db") : SQLiteOpenHelper(context.applicationContext, name, null, 1) {
    override fun onConfigure(db: SQLiteDatabase) { db.setForeignKeyConstraintsEnabled(true) }
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE Tag(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE, icon TEXT NOT NULL, color INTEGER NOT NULL, sort_order INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE Stuff(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, status INTEGER NOT NULL CHECK(status BETWEEN 0 AND 2), note TEXT NOT NULL, expiryDate TEXT NOT NULL, createDate TEXT NOT NULL, reminder INTEGER NOT NULL, reminder_days INTEGER NOT NULL, reminder_minute INTEGER NOT NULL, delivered TEXT)")
        db.execSQL("CREATE TABLE Stuff_Tag(stuff INTEGER NOT NULL REFERENCES Stuff(id) ON DELETE CASCADE, tag INTEGER NOT NULL REFERENCES Tag(id) ON DELETE CASCADE, PRIMARY KEY(stuff,tag))")
        db.execSQL("CREATE TABLE Setting(setting_key TEXT PRIMARY KEY, setting_value TEXT NOT NULL, description TEXT NOT NULL DEFAULT '', updated_at INTEGER NOT NULL)")
        db.execSQL("INSERT INTO Tag(id,name,icon,color,sort_order) VALUES(1,'其他','標籤',-10053242,0)")
        db.execSQL("INSERT INTO Setting(setting_key,setting_value,updated_at) VALUES('enabled','true',0),('days','3',0),('minute','540',0)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) { error("Missing database migration $oldVersion → $newVersion") }
    fun setting(key: String): String = readableDatabase.rawQuery("SELECT setting_value FROM Setting WHERE setting_key=?", arrayOf(key)).use { check(it.moveToFirst()); it.getString(0) }
    val enabled get() = setting("enabled").toBoolean()
    fun settings(enabled: Boolean, days: Int, minute: Int) = writeReminderDefaults(enabled,days,minute)
    fun tags(): List<Tag> = readableDatabase.rawQuery("SELECT id,name,icon,color FROM Tag", null).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(Tag(cursor.getLong(0), cursor.getString(1), cursor.getString(2), cursor.getInt(3)))
            }
        }.sortedWith(TagNameOrder)
    }
    fun items(): List<Stuff> = readItems()
    fun save(item: Stuff): Long = saveItem(item)
    fun status(id: Long, status: Int) = updateItemStatus(id,status)
    fun deleteItem(id: Long) = removeItem(id)
    fun delivered(item: Stuff) = markReminderDelivered(item)
    fun saveTag(id: Long?, name: String, icon: String, color: Int) = writeTag(id,name,icon,color)
    fun deleteTag(id: Long) = removeTag(id)
    internal fun transaction(block: (SQLiteDatabase)->Unit) { val db=writableDatabase; db.beginTransaction(); try { block(db); db.setTransactionSuccessful() } finally { db.endTransaction() } }
}
