package tw.expirybook

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase

internal fun updateTag(db: SQLiteDatabase, id: Long, values: ContentValues) {
    check(db.update("Tag", values, "id=?", arrayOf(id.toString())) == 1)
}

internal fun Store.writeTag(id: Long?, name: String, icon: String, color: Int, groupId: Long?) {
    val trimmed = name.trim()
    require(trimmed.isNotEmpty()) { "請輸入標籤名稱" }
    transaction { db ->
        val tags = tags()
        val current = id?.let { tagId -> tags.first { it.id == tagId } }
        val groups = tagGroups()
        val group = groups.first { it.id == (groupId ?: current?.groupId ?: groups.first().id) }
        val siblings = tags.filter { it.groupId == group.id }
        require(siblings.none { it.id != id && it.name == trimmed }) { "標籤名稱已存在" }
        if (current != null && current.groupId != group.id) {
            requireOtherTagInGroup(current, tags)
        }
        val values = ContentValues().apply {
            put("name", trimmed)
            put("icon", icon)
            put("color", color)
            put("group_id", group.id)
            if (current?.groupId != group.id) {
                put("sort_order", (siblings.maxOfOrNull { it.order } ?: -1) + 1)
            }
        }
        if (id == null) insertTag(db, values) else updateTag(db, id, values)
        if (current != null && current.groupId != group.id && !group.allowsMultiple) {
            retainFirstTagPerItem(db, group.id)
        }
    }
}
