package tw.expirybook

internal fun MainActivity.deleteTag(tag: Tag) = attempt {
    requireOtherTagInGroup(tag, store.tags())
    confirm("刪除「${tag.name}」？也會移除此標籤與物品的關聯。", "刪除") {
        attempt {
            store.deleteTag(tag.id)
            toast("刪除成功")
            groupPage(tag.groupId)
        }
    }
}

internal fun requireOtherTagInGroup(tag: Tag, tags: List<Tag>) {
    require(tags.any { it.groupId == tag.groupId && it.id != tag.id }) { "不可刪除群組中唯一的標籤" }
}

internal fun Store.removeTag(id: Long) {
    transaction { db ->
        val tags = tags()
        val tag = tags.find { it.id == id } ?: return@transaction
        requireOtherTagInGroup(tag, tags)
        db.delete("Tag", "id=?", arrayOf(id.toString()))
    }
}
