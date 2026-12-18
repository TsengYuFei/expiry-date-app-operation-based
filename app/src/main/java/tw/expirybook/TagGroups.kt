package tw.expirybook

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase

internal fun Store.readTagGroups(): List<TagGroup> = readableDatabase.rawQuery(
    "SELECT id,name,color,allows_multiple,sort_order FROM Tag_Group ORDER BY sort_order,id", null
).use { cursor ->
    buildList {
        while (cursor.moveToNext()) {
            add(TagGroup(cursor.getLong(0), cursor.getString(1), cursor.getInt(2),
                cursor.getInt(3) == 1, cursor.getInt(4)))
        }
    }
}

internal fun Store.saveTagGroup(id: Long?, name: String, color: Int, allowsMultiple: Boolean) {
    val trimmed = name.trim()
    require(trimmed.isNotEmpty()) { "請輸入標籤群組名稱" }
    transaction { db ->
        val groups = tagGroups()
        require(groups.none { it.id != id && it.name == trimmed }) { "標籤名稱已存在" }
        val values = ContentValues().apply {
            put("name", trimmed)
            put("color", color)
            put("allows_multiple", if (allowsMultiple) 1 else 0)
        }
        if (id == null) {
            values.put("sort_order", (groups.maxOfOrNull { it.order } ?: -1) + 1)
            val groupId = db.insertOrThrow("Tag_Group", null, values)
            db.execSQL(
                "INSERT INTO Tag(name,icon,color,sort_order,group_id) VALUES('其他','標籤',?,0,?)",
                arrayOf<Any>(color, groupId)
            )
        } else {
            require(db.update("Tag_Group", values, "id=?", arrayOf(id.toString())) == 1)
            if (!allowsMultiple) retainFirstTagPerItem(db, id)
        }
    }
}

internal fun Store.requireDeletableGroup(id: Long) {
    require(tagGroups().any { it.id != id }) { "不可刪除唯一的群組" }
}

internal fun Store.deleteTagGroup(id: Long) {
    transaction { db ->
        requireDeletableGroup(id)
        db.delete("Tag_Group", "id=?", arrayOf(id.toString()))
    }
}

internal fun retainFirstTagPerItem(db: SQLiteDatabase, groupId: Long) {
    db.execSQL(
        """DELETE FROM Stuff_Tag
           WHERE tag IN (SELECT id FROM Tag WHERE group_id=?)
             AND EXISTS (
                 SELECT 1 FROM Stuff_Tag AS other JOIN Tag ON Tag.id=other.tag
                 WHERE other.stuff=Stuff_Tag.stuff AND Tag.group_id=? AND other.tag<Stuff_Tag.tag
             )""",
        arrayOf(groupId, groupId)
    )
}
