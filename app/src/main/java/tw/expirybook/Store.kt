package tw.expirybook

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class Store(context: Context, name: String = "expiry-book.db") : SQLiteOpenHelper(context.applicationContext, name, null, 2) {
    override fun onConfigure(db: SQLiteDatabase) { db.setForeignKeyConstraintsEnabled(true) }
    override fun onCreate(db: SQLiteDatabase) {
        createTagGroups(db)
        createTags(db)
        db.execSQL("CREATE TABLE Stuff(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, status INTEGER NOT NULL CHECK(status BETWEEN 0 AND 2), note TEXT NOT NULL, expiryDate TEXT NOT NULL, createDate TEXT NOT NULL, reminder INTEGER NOT NULL, reminder_days INTEGER NOT NULL, reminder_minute INTEGER NOT NULL, delivered TEXT)")
        createTagLinks(db)
        db.execSQL("CREATE TABLE Setting(setting_key TEXT PRIMARY KEY, setting_value TEXT NOT NULL, description TEXT NOT NULL DEFAULT '', updated_at INTEGER NOT NULL)")
        db.execSQL("INSERT INTO Tag(name,icon,color,sort_order,group_id) VALUES('其他','標籤',?,0,1)", arrayOf(TagStyles.defaultGroupColor))
        db.execSQL("INSERT INTO Setting(setting_key,setting_value,updated_at) VALUES('enabled','true',0),('days','3',0),('minute','540',0)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        check(oldVersion == 1 && newVersion == 2)
        createTagGroups(db)
        db.execSQL("CREATE TEMP TABLE SavedTagLinks AS SELECT stuff,tag FROM Stuff_Tag")
        db.execSQL("DROP TABLE Stuff_Tag")
        db.execSQL("ALTER TABLE Tag RENAME TO LegacyTag")
        createTags(db)
        db.execSQL("INSERT INTO Tag(id,name,icon,color,sort_order,group_id) SELECT id,name,icon,color,sort_order,1 FROM LegacyTag")
        db.execSQL("UPDATE sqlite_sequence SET seq=MAX(seq,(SELECT seq FROM sqlite_sequence WHERE name='LegacyTag')) WHERE name='Tag'")
        createTagLinks(db)
        db.execSQL("INSERT INTO Stuff_Tag(stuff,tag) SELECT stuff,tag FROM SavedTagLinks")
        db.execSQL("DROP TABLE SavedTagLinks")
        db.execSQL("DROP TABLE LegacyTag")
    }

    private fun createTagGroups(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE Tag_Group(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE, color INTEGER NOT NULL, allows_multiple INTEGER NOT NULL CHECK(allows_multiple IN (0,1)), sort_order INTEGER NOT NULL)")
        db.execSQL("INSERT INTO Tag_Group(name,color,allows_multiple,sort_order) VALUES('其他',?,1,0)", arrayOf(TagStyles.defaultGroupColor))
    }

    private fun createTags(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE Tag(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, icon TEXT NOT NULL, color INTEGER NOT NULL, sort_order INTEGER NOT NULL, group_id INTEGER NOT NULL REFERENCES Tag_Group(id) ON DELETE CASCADE, UNIQUE(group_id,name))")
    }

    private fun createTagLinks(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE Stuff_Tag(stuff INTEGER NOT NULL REFERENCES Stuff(id) ON DELETE CASCADE, tag INTEGER NOT NULL REFERENCES Tag(id) ON DELETE CASCADE, PRIMARY KEY(stuff,tag))")
        db.execSQL("CREATE INDEX Stuff_Tag_by_tag ON Stuff_Tag(tag)")
    }
    fun setting(key: String): String = readableDatabase.rawQuery("SELECT setting_value FROM Setting WHERE setting_key=?", arrayOf(key)).use { check(it.moveToFirst()); it.getString(0) }
    val enabled get() = setting("enabled").toBoolean()
    fun settings(enabled: Boolean, days: Int, minute: Int) = writeReminderDefaults(enabled,days,minute)
    fun tags(): List<Tag> = readTags()
    fun tagGroups(): List<TagGroup> = readTagGroups()
    fun items(): List<Stuff> = readItems()
    fun save(item: Stuff): Long = saveItem(item)
    fun status(id: Long, status: Int) = updateItemStatus(id,status)
    fun deleteItem(id: Long) = removeItem(id)
    fun delivered(item: Stuff) = markReminderDelivered(item)
    fun saveTag(id: Long?, name: String, icon: String, color: Int, groupId: Long? = null) = writeTag(id,name,icon,color,groupId)
    fun deleteTag(id: Long) = removeTag(id)
    fun reorder(ids: List<Long>, groupId: Long) = writeTagOrder(groupId,ids)
    internal fun transaction(block: (SQLiteDatabase)->Unit) { val db=writableDatabase; db.beginTransaction(); try { block(db); db.setTransactionSuccessful() } finally { db.endTransaction() } }
}
