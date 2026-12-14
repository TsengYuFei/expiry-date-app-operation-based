package tw.expirybook

import android.view.View
import android.widget.LinearLayout

internal fun MainActivity.tagsPage() {
    start("tags","標籤管理") { leaveTags() }
    root.removeView(pageScroll)
    headerBar.addView(iconButton("plus","新增標籤") { tagDraft=tagOrder?.orderedIds?.toLongArray(); tagEditor(null) })
    root.addView(text("長按拖曳 · 點選握把可逐格移動",12f).apply { setTextColor(muted); setPadding(dp(4),dp(14),0,dp(10)) })
    val saved=store.tags(); tagSavedIds=saved.map { it.id }
    val byId=saved.associateBy { it.id }
    val draft=(tagDraft?.toList() ?: tagSavedIds).filter { it in byId }.distinct()
    val ordered=(draft+tagSavedIds.filter { it !in draft }).map { byId.getValue(it) }
    val footer=row().apply { setPadding(0,dp(8),0,dp(4)) }
    val save=button("儲存排序") {
        reorderTags()
    }
    fun updateState() {
        val dirty=tagOrder?.orderedIds!=tagSavedIds
        save.isEnabled=dirty; save.alpha=if(dirty) 1f else .4f
    }
    val list=TagOrderView(this,ordered,{ tag -> tagDraft=tagOrder?.orderedIds?.toLongArray(); tagEditor(tag) }) {
        tagDraft=tagOrder?.orderedIds?.toLongArray(); updateState()
    }
    tagOrder=list; root.addView(list,LinearLayout.LayoutParams(-1,0,1f)); updateState()
    footer.addView(iconButton("restore","復原排序",muted) { tagDraft=null; tagsPage() })
    footer.addView(View(this),LinearLayout.LayoutParams(0,1,1f)); footer.addView(save,LinearLayout.LayoutParams(dp(132),dp(48))); root.addView(footer)
}

internal fun MainActivity.leaveTags() {
    if(tagOrder?.orderedIds!=tagSavedIds) confirm("放棄尚未儲存的排序？") { tagDraft=null; settingsMenu() }
    else { tagDraft=null; settingsMenu() }
}

internal fun Store.readTags(): List<Tag> = readableDatabase.rawQuery("SELECT id,name,icon,color,sort_order FROM Tag ORDER BY sort_order,id", null).use { c ->
    buildList { while(c.moveToNext()) add(Tag(c.getLong(0),c.getString(1),c.getString(2),c.getInt(3),c.getInt(4))) }
}
