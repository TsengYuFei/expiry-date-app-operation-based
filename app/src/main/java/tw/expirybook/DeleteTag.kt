package tw.expirybook

internal fun MainActivity.deleteTag(tag: Tag) { confirm("刪除「${tag.name}」？沒有其他標籤的物品會改為「其他」。","刪除") { store.deleteTag(tag.id); toast("刪除成功"); tagsPage() } }

internal fun Store.removeTag(id: Long) { require(id!=1L); transaction { db ->
    db.delete("Tag","id=?",arrayOf(id.toString()))
    db.execSQL("INSERT INTO Stuff_Tag(stuff,tag) SELECT id,1 FROM Stuff WHERE NOT EXISTS(SELECT 1 FROM Stuff_Tag WHERE stuff=Stuff.id)")
} }
