package tw.expirybook

internal fun MainActivity.reorderTags() {
    tagOrder?.let { store.reorder(it.orderedIds) }; tagDraft=null; toast("排序已儲存"); tagsPage()
}

internal fun Store.writeTagOrder(ids: List<Long>) { require(ids.toSet()==tags().map { it.id }.toSet() && ids.distinct().size==ids.size); transaction { db -> ids.forEachIndexed { n,id -> db.execSQL("UPDATE Tag SET sort_order=? WHERE id=?",arrayOf<Any>(n,id)) } } }
