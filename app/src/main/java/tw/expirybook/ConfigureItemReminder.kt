package tw.expirybook

import android.os.Bundle
import android.view.View
import android.widget.*

internal fun MainActivity.offsetPicker(initial: Int,change: (Int)->Unit): LinearLayout {
    val area=column(); var selected=initial
    fun draw() {
        area.removeAllViews()
        Rules.offsets.indices.toList().chunked(4).forEach { group -> val r=row(); group.forEach { index ->
            val value=Rules.offsets[index]
            r.addView(button(Rules.offsetNames[index]) { selected=value; change(value); draw() }.apply {
                background=shape(if(value==selected) AtelierPalette.mint else surface,24); setTextColor(if(value==selected) green else ink); textSize=12f; minWidth=0; minimumWidth=0; setPadding(dp(3),dp(8),dp(3),dp(8)); isSelected=value==selected; contentDescription="通知日期 ${Rules.offsetNames[index]}"
            },LinearLayout.LayoutParams(0,dp(48),1f).apply { setMargins(0,dp(4),dp(5),dp(4)) })
        }; if(group.size<4) r.addView(View(this),LinearLayout.LayoutParams(0,1,(4-group.size).toFloat())); area.addView(r) }
    }; draw(); return area
}

internal fun MainActivity.itemReminderSwitch(body: LinearLayout, item: Stuff?, draft: Bundle?): Switch {
    val enabled=Switch(this).apply { text="到期提醒"; contentDescription="開啟此物品提醒"; isChecked=draft?.getBoolean("reminder") ?: item?.reminder ?: false; isEnabled=store.enabled }; styleSwitch(enabled); body.addView(enabled)
    return enabled
}

internal fun MainActivity.bindItemReminder(body: LinearLayout, dates: LinearLayout, enabled: Switch) {
    fun enabledUi() { val active=store.enabled && enabled.isChecked; enableTree(dates,active); dates.alpha=if(active) 1f else .4f }
    enabled.setOnCheckedChangeListener { _,_->enabledUi() }; enabledUi()
    if(!store.enabled) body.addView(text("全域通知已暫停",12f).apply { setTextColor(muted) })
}
