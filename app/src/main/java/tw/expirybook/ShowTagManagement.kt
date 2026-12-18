package tw.expirybook

import android.view.View
import android.widget.LinearLayout

internal fun MainActivity.tagsPage() {
    managedGroupId = null
    start("tags", "標籤管理") { leaveTags() }
    headerBar.addView(iconButton("plus", "新增標籤群組") { groupEditor(null) })
    showTagOrder(store.tagGroups(), groupOrderDraft, ::tagsPage) { entry ->
        tagDraft = null
        groupPage(entry.id)
    }
}

internal fun MainActivity.groupPage(groupId: Long) {
    val group = store.tagGroups().find { it.id == groupId } ?: return tagsPage()
    managedGroupId = groupId
    start("tagGroup", group.name) { leaveTags() }
    headerBar.addView(iconButton("edit", "編輯群組") { groupEditor(group) })
    headerBar.addView(iconButton("plus", "新增標籤") { tagEditor(null) })
    showTagOrder(store.tags().filter { it.groupId == groupId }, tagDraft, { groupPage(groupId) }) { entry ->
        tagEditor(entry as Tag)
    }
}

private fun MainActivity.showTagOrder(
    saved: List<TagListEntry>, draft: LongArray?, refresh: () -> Unit, open: (TagListEntry) -> Unit
) {
    root.removeView(pageScroll)
    root.addView(text("長按握把拖曳排序，或點選握把移動", 12f).apply {
        setTextColor(muted)
        setPadding(dp(4), dp(14), 0, dp(10))
    })
    val savedIds = saved.map { it.id }
    val byId = saved.associateBy { it.id }
    val draftIds = draft?.toList().orEmpty().filter { it in byId }.distinct()
    val ordered = (draftIds + savedIds.filter { it !in draftIds }).map(byId::getValue)
    val groupId = managedGroupId
    val save = button("儲存排序") {
        val ids = tagOrder!!.orderedIds
        if (groupId == null) store.writeGroupOrder(ids) else store.reorder(ids, groupId)
        setOrderDraft(null)
        toast("排序已儲存")
        refresh()
    }
    fun updateState() {
        val dirty = tagOrder?.orderedIds != savedIds
        save.isEnabled = dirty
        save.alpha = if (dirty) 1f else .4f
    }
    val list = TagOrderView(this, ordered, open) {
        setOrderDraft(tagOrder!!.orderedIds.toLongArray())
        updateState()
    }
    list.contentDescription = if (groupId == null) "標籤群組排序清單" else "標籤排序清單"
    tagOrder = list
    savedOrderIds = savedIds
    root.addView(list, LinearLayout.LayoutParams(-1, 0, 1f))
    updateState()
    val footer = row().apply { setPadding(0, dp(8), 0, dp(4)) }
    footer.addView(iconButton("restore", "復原排序", muted) { setOrderDraft(null); refresh() })
    footer.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
    footer.addView(save, LinearLayout.LayoutParams(dp(132), dp(48)))
    root.addView(footer)
}

private fun MainActivity.setOrderDraft(ids: LongArray?) {
    if (managedGroupId == null) groupOrderDraft = ids else tagDraft = ids
}

internal fun MainActivity.leaveTags() {
    fun leave() {
        setOrderDraft(null)
        if (managedGroupId == null) settingsMenu() else tagsPage()
    }
    if (tagOrder?.orderedIds != savedOrderIds) confirm("放棄尚未儲存的排序？") { leave() } else leave()
}

internal fun Store.readTags(): List<Tag> = readableDatabase.rawQuery(
    """SELECT Tag.id,Tag.name,Tag.icon,Tag.color,Tag.sort_order,Tag.group_id
       FROM Tag JOIN Tag_Group ON Tag.group_id=Tag_Group.id
       ORDER BY Tag_Group.sort_order,Tag_Group.id,Tag.sort_order,Tag.id""", null
).use { cursor ->
    buildList {
        while (cursor.moveToNext()) {
            add(Tag(cursor.getLong(0), cursor.getString(1), cursor.getString(2),
                cursor.getInt(3), cursor.getInt(4), cursor.getLong(5)))
        }
    }
}
