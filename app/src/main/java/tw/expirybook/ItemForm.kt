package tw.expirybook

import android.app.Dialog
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import android.content.ContentValues

internal fun MainActivity.pickDate(initial: String, done: (String)->Unit) {
    val cal=Rules.calendar(initial)
    val dialog=Dialog(this); val box=column().apply { setPadding(dp(20),dp(16),dp(20),dp(16)) }
    box.addView(text("選擇日期",20f,true))
    val r=row()
    val year=NumberPicker(this).apply { minValue=1; maxValue=289; value=cal.get(java.util.Calendar.YEAR)-1911; wrapSelectorWheel=false }
    val month=NumberPicker(this).apply { minValue=1; maxValue=12; value=cal.get(java.util.Calendar.MONTH)+1 }
    val day=NumberPicker(this).apply { minValue=1; maxValue=31; value=cal.get(java.util.Calendar.DAY_OF_MONTH) }
    fun updateDays() { val c=java.util.GregorianCalendar(year.value+1911,month.value-1,1); day.maxValue=c.getActualMaximum(java.util.Calendar.DAY_OF_MONTH) }
    year.setOnValueChangedListener { _,_,_->updateDays() }; month.setOnValueChangedListener { _,_,_->updateDays() }; updateDays()
    listOf(year to "年",month to "月",day to "日").forEach { (picker,label) -> val c=column(); c.addView(text(label,12f).apply { setTextColor(muted); gravity=Gravity.CENTER }); c.addView(picker); r.addView(c,LinearLayout.LayoutParams(0,-2,1f)) }; box.addView(r)
    val actions=row(); actions.addView(button("取消") { dialog.dismiss() },LinearLayout.LayoutParams(0,dp(48),1f).apply { rightMargin=dp(12) })
    actions.addView(button("選擇") { year.clearFocus(); month.clearFocus(); day.clearFocus(); done(Rules.date(year.value+1911,month.value,day.value)); dialog.dismiss() },LinearLayout.LayoutParams(0,dp(48),1f)); box.addView(actions)
    dialog.setContentView(box); dialog.show(); dialog.window?.apply { setBackgroundDrawable(shape(paper,32)); setGravity(Gravity.CENTER); setLayout(dp(minOf(360,resources.configuration.screenWidthDp-32)),-2); setDimAmount(.25f) }
}

internal fun MainActivity.edit(item: Stuff?,draft: Bundle?=null) {
    opened=item?.id ?: 0
    val body=start("edit",if(item==null) "新增物品" else "編輯物品") { navigateBack() }
    section(body,"物品名稱"); val name=field("物品名稱",draft?.getString("name") ?: item?.name ?: "").apply { textSize=20f }; body.addView(name)
    var expiry=draft?.getString("expiry") ?: item?.expiry ?: Rules.today()
    section(body,"有效期限")
    val date=button(Rules.roc(expiry)) {}.apply { contentDescription="有效期限"; textSize=20f; background=shape(surface,8,border); setCompoundDrawablesRelativeWithIntrinsicBounds(glyph("calendar",ink,20),null,null,null); compoundDrawablePadding=dp(18); gravity=Gravity.CENTER_VERTICAL or Gravity.START; layoutParams=LinearLayout.LayoutParams(-1,dp(64)).apply { topMargin=dp(8); bottomMargin=dp(12) } }
    date.setOnClickListener { pickDate(expiry) { expiry=it; date.text=Rules.roc(it) } }; body.addView(date)
    section(body,"分類")
    val groups = store.tagGroups()
    val tags = store.tags()
    val byGroup = tags.groupBy { it.groupId }
    val selected = allowedItemTags(draft?.getLongArray("tags")?.toSet() ?: item?.tags.orEmpty(), tags, groups).toMutableSet()
    val expandedGroups = draft?.getLongArray("expandedGroups")?.toMutableSet() ?: mutableSetOf()
    val tagArea=column(); body.addView(tagArea)
    fun drawTags() {
        tagArea.removeAllViews()
        for (group in groups) {
            val siblings = byGroup[group.id].orEmpty()
            val selectedCount = siblings.count { it.id in selected }
            val isExpanded = group.id in expandedGroups
            val label = if (selectedCount == 0) group.name else "${group.name}（$selectedCount）"
            tagArea.addView(button(label) {
                if (!expandedGroups.add(group.id)) expandedGroups.remove(group.id)
                drawTags()
            }.apply {
                gravity = Gravity.CENTER_VERTICAL or Gravity.START
                background = shape(if (selectedCount > 0) wash(group.color) else paper, 12, border)
                contentDescription = "${group.name}，${if (isExpanded) "收合標籤" else "展開標籤"}，已選 $selectedCount 個"
                val arrow = if (isExpanded) null else glyph("arrow", muted, 16)
                setCompoundDrawablesRelativeWithIntrinsicBounds(glyph(group.icon, group.color, 18), null, arrow, null)
                compoundDrawablePadding = dp(8)
            }, LinearLayout.LayoutParams(-1, dp(48)).apply { bottomMargin = dp(5) })
            if (isExpanded) {
                tagArea.addView(chips(siblings, selected) { id ->
                    toggleItemTag(selected, id, siblings, group.allowsMultiple)
                    drawTags()
                })
            }
        }
    }
    drawTags()
    section(body,"備註"); val note=field("備註",draft?.getString("note") ?: item?.note ?: "",true); body.addView(note)
    val enabled=itemReminderSwitch(body,item,draft)
    var days=draft?.getInt("days") ?: item?.days ?: store.setting("days").toInt()
    // Time is immutable in an item form. Existing items retain their snapshot;
    // a new item inherits the app default without exposing a time control.
    val minute=item?.minute ?: draft?.getInt("minute") ?: store.setting("minute").toInt()
    val dates=offsetPicker(days) { days=it }; body.addView(dates)
    bindItemReminder(body,dates,enabled)
    pinAction(if(item==null) "新增" else "儲存",if(item!=null) iconButton("trash","刪除",rust) { deleteItem(item) } else null) { saveAction {
        require(name.text.isNotBlank()) { "請輸入物品名稱" }
        val next=Stuff(item?.id ?: 0,name.text.toString(),expiry,item?.created ?: Rules.today(),item?.status ?: 0,note.text.toString(),enabled.isChecked,days,minute,selected)
        val id=store.save(next); toast(if(item==null) "成功新增物品" else "修改成功")
        if(enabled.isChecked && store.enabled) requestNotifications(); detail(id)
    } }
    captureDraft={ Bundle().apply { putString("name",name.text.toString()); putString("expiry",expiry); putString("note",note.text.toString()); putBoolean("reminder",enabled.isChecked); putInt("days",days); putInt("minute",minute); putLongArray("tags",selected.toLongArray()); putLongArray("expandedGroups", expandedGroups.toLongArray()) } }
}

internal fun Store.saveItem(item: Stuff): Long {
    require(item.name.isNotBlank()) { "請輸入物品名稱" }
    Rules.calendar(item.expiry)
    require(item.days in Rules.offsets && item.minute in 0..1439)
    var id = item.id
    transaction { db ->
        val old = if(id == 0L) null else items().find { it.id == id }
        val v = ContentValues().apply {
            put("name",item.name.trim()); put("expiryDate",item.expiry); put("createDate",old?.created ?: item.created)
            put("status",item.status); put("note",item.note); put("reminder",if(item.reminder) 1 else 0)
            put("reminder_days",item.days); put("reminder_minute",item.minute)
            put("delivered", if(old != null && Rules.token(old)==Rules.token(item)) old.delivered else null)
        }
        if(id==0L) id=insertItem(db,v) else updateItem(db,v,id)
        db.delete("Stuff_Tag","stuff=?",arrayOf(id.toString()))
        allowedItemTags(item.tags, tags(), tagGroups()).forEach { tag ->
            db.execSQL("INSERT INTO Stuff_Tag(stuff,tag) VALUES(?,?)", arrayOf(id, tag))
        }
    }
    return id
}
