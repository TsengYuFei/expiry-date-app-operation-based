package tw.expirybook

import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout

internal fun MainActivity.detail(id: Long) {
    val item=store.items().find { it.id==id } ?: return home(); opened=id
    val body=start("detail","物品資訊")
    headerBar.addView(iconButton("edit","編輯",muted) { edit(item) }); headerBar.addView(iconButton("trash","刪除",rust) { deleteItem(item) })
    val tags=store.tags().filter { it.id in item.tags }; val color=(tags.firstOrNull { it.id!=1L } ?: tags.firstOrNull())?.color ?: green
    val date=item.expiry.split('-'); val days=Rules.remaining(item.expiry)
    val portrait=row().apply { gravity=Gravity.CENTER_VERTICAL; setPadding(0,dp(20),0,dp(24)) }
    val stamp=column().apply { gravity=Gravity.CENTER; background=panel(paper,border); setPadding(dp(10),dp(16),dp(10),dp(16)) }
    stamp.addView(text("${date[0].toInt()-1911} / ${date[1]}",11f).apply { gravity=Gravity.CENTER; setTextColor(muted) })
    stamp.addView(text(date[2],48f).apply { typeface=Typeface.create("serif",Typeface.NORMAL); gravity=Gravity.CENTER })
    portrait.addView(stamp,LinearLayout.LayoutParams(dp(104),-2).apply { rightMargin=dp(20) })
    val title=column(); title.addView(text(item.name,27f,false)); title.addView(text(Rules.expiryText(item.expiry),13f).apply { setTextColor(if(days<0) rust else muted) }); portrait.addView(title,LinearLayout.LayoutParams(0,-2,1f)); body.addView(portrait)
    body.addView(chips(tags) { tag ->
        button(tag.name) {
            filter = filter.withOnlyTag(tag.id)
            home()
        }.apply {
            styleTagChip(this, tag, false)
            setCompoundDrawablesRelativeWithIntrinsicBounds(
                glyph(tag.icon, tag.color, 16), null, glyph("search", ink, 15), null
            )
            contentDescription = "搜尋標籤 ${tag.name}"
        }
    })
    spacer(body,24); rule(body)
    val state=row(); state.addView(text("狀態",12f).apply { setTextColor(muted) },LinearLayout.LayoutParams(0,-2,1f)); state.addView(text(Rules.statuses[item.status],15f)); body.addView(state)
    val created=row(); created.addView(text("建立日期",12f).apply { setTextColor(muted) },LinearLayout.LayoutParams(0,-2,1f)); created.addView(text(Rules.roc(item.created),15f)); body.addView(created)
    val expiry=row(); expiry.addView(text("有效期限",12f).apply { setTextColor(muted) },LinearLayout.LayoutParams(0,-2,1f)); expiry.addView(text(Rules.roc(item.expiry),15f)); body.addView(expiry)
    spacer(body,14); rule(body)
    if(item.note.isNotBlank()) { section(body,"備註"); body.addView(text(item.note,17f).apply { setLineSpacing(dp(5).toFloat(),1f) }) }
    section(body,"提醒"); body.addView(text(if(item.reminder) "${Rules.offsetNames[Rules.offsets.indexOf(item.days)]} · ${time(item.minute)}" else "未開啟",16f))
    if(!store.enabled) body.addView(text("全域通知已暫停",12f).apply { setTextColor(muted) })
}
