package tw.expirybook

import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*

internal fun MainActivity.home() {
    start("home","有效期限簿")
    root.removeView(pageScroll)
    val content=column()
    val homeScroll=ScrollView(this).apply { isVerticalScrollBarEnabled=false; addView(content) }
    headerBar.addView(iconButton("settings","設定",green) { settingsMenu() })
    val inventory=store.items(); val today=Rules.today()
    val active=inventory.count { it.status==0 }; val attention=Rules.attentionCount(inventory,today)
    val amber=Color.rgb(133,69,8); val amberFill=Color.rgb(247,193,86); val expired=Color.rgb(151,38,48)
    val summary=row().apply { gravity=Gravity.CENTER_VERTICAL; background=panel(green); setPadding(dp(14),dp(10),dp(14),dp(10)) }
    fun metric(label: String,value: Int,icon: String,description: String): LinearLayout {
        val block=column()
        block.addView(text(label,11f).apply { setTextColor(Color.WHITE); setCompoundDrawablesRelativeWithIntrinsicBounds(glyph(icon,Color.WHITE,15),null,null,null); compoundDrawablePadding=dp(6) })
        block.addView(text(value.toString(),30f,true).apply { setTextColor(Color.WHITE); contentDescription=description })
        return block
    }
    summary.addView(metric("使用中",active,"leaf","使用中的物品 $active 件"),LinearLayout.LayoutParams(0,-2,1f))
    summary.addView(View(this).apply { setBackgroundColor(0x558CD3AB) },LinearLayout.LayoutParams(dp(1),dp(40)).apply { leftMargin=dp(12); rightMargin=dp(16) })
    val urgency=metric("即將＋已過期",attention,"clock","即將及已過期的使用中物品 $attention 件"); val urgentNumber=urgency.getChildAt(1); urgency.removeView(urgentNumber); val urgentActions=row(); urgentActions.addView(urgentNumber,LinearLayout.LayoutParams(0,-2,1f)); urgentActions.addView(iconButton("export","匯出快過期物品",Color.WHITE) { exportExpired() },LinearLayout.LayoutParams(dp(44),dp(44))); urgency.addView(urgentActions); summary.addView(urgency,LinearLayout.LayoutParams(0,-2,1f)); content.addView(summary,LinearLayout.LayoutParams(-1,-2).apply { topMargin=dp(6); bottomMargin=dp(10) })
    val searchRow=row()
    val search=field("搜尋名稱或備註",filter.query).apply { textSize=14f; setPadding(dp(12),dp(10),dp(12),dp(10)); background=shape(paper,14,border); minHeight=dp(48); setCompoundDrawablesRelativeWithIntrinsicBounds(glyph("search",green,18),null,null,null); compoundDrawablePadding=dp(8) }
    searchRow.addView(search,LinearLayout.LayoutParams(0,dp(48),1f).apply { rightMargin=dp(6) }); searchRow.addView(iconButton("calendar","日期篩選",green) { dateFilter() }); content.addView(searchRow)
    val allTags = store.tags()
    val list = column()
    fun render() {
        list.removeAllViews(); val items=Rules.filter(store.items(),filter)
        if(items.isEmpty()) { list.addView(ImageView(this).apply { setImageResource(R.drawable.illustration_garden); importantForAccessibility=View.IMPORTANT_FOR_ACCESSIBILITY_NO },LinearLayout.LayoutParams(-1,dp(120))); list.addView(text("這裡空空的QQ",14f).apply { setTextColor(muted); gravity=Gravity.CENTER }) }
        items.forEach { item ->
            val days=Rules.remaining(item.expiry,today); val phase=Rules.expiryPhase(item.expiry,today)
            val stateColor=when(phase) { 2->expired; 1->amber; else->green }
            val stateFill=when(phase) { 2->Color.rgb(183,48,60); 1->amberFill; else->Color.rgb(237,246,239) }
            val fg=stateColor
            val entry=column().apply { background=panel(paper,border); setPadding(dp(12),dp(10),dp(12),dp(2)); isClickable=true; setOnClickListener { detail(item.id) }; contentDescription="${item.name}，${Rules.expiryText(item.expiry)}，查看資訊" }
            val main=row().apply { gravity=Gravity.TOP; isBaselineAligned=false }
            val tags=allTags.filter { it.id in item.tags }; val cover=tags.firstOrNull { it.id!=1L } ?: tags.firstOrNull()
            main.addView(ImageView(this).apply { background=shape(wash(cover?.color ?: green,.15f),12); setImageDrawable(glyph(cover?.icon ?: "日用品",cover?.color ?: green,23)); setPadding(dp(10),dp(10),dp(10),dp(10)); importantForAccessibility=View.IMPORTANT_FOR_ACCESSIBILITY_NO },LinearLayout.LayoutParams(dp(44),dp(44)).apply { rightMargin=dp(10); topMargin=dp(3) })
            val info=column()
            info.addView(text(item.name,16f,true).apply { setPadding(0,0,0,dp(5)) })
            info.addView(text(Rules.roc(item.expiry),10f).apply { setTextColor(muted); setCompoundDrawablesRelativeWithIntrinsicBounds(glyph("calendar",muted,12),null,null,null); compoundDrawablePadding=dp(4) })
            main.addView(info,LinearLayout.LayoutParams(0,-2,1f))
            val badgeColor=if(phase==2) Color.WHITE else stateColor
            val badge=column().apply { gravity=Gravity.CENTER; background=shape(stateFill,12); setPadding(dp(5),dp(5),dp(5),dp(5)); contentDescription=when(phase) { 2->"已過期"; 1->"即將過期"; else->"未過期" } }
            badge.addView(text(when(phase) { 2->"已過期"; 1->"即將過期"; else->"未過期" },9f).apply { setTextColor(badgeColor); gravity=Gravity.CENTER; setCompoundDrawablesRelativeWithIntrinsicBounds(glyph(when(phase) { 2->"alert"; 1->"clock"; else->"leaf" },badgeColor,11),null,null,null); compoundDrawablePadding=dp(3); setPadding(0,0,0,0) })
            badge.addView(text(if(days==0) "今" else kotlin.math.abs(days).toString(),if(kotlin.math.abs(days).toString().length>3) 18f else 27f).apply { setTextColor(badgeColor); gravity=Gravity.CENTER; setPadding(0,dp(2),0,0) })
            badge.addView(text(if(days<0) "天已過期" else if(days==0) "天到期" else "天後到期",9f).apply { setTextColor(badgeColor); gravity=Gravity.CENTER; setPadding(0,0,0,0) })
            main.addView(badge,LinearLayout.LayoutParams(dp(74),-2).apply { leftMargin=dp(8) }); entry.addView(main)
            val tagRow=row().apply { setPadding(0,dp(5),0,dp(5)) }
            tags.forEach { tag -> tagRow.addView(text(tag.name,10f).apply { setTextColor(ink); background=shape(wash(tag.color,.12f),6); setPadding(dp(6),dp(3),dp(6),dp(3)); setCompoundDrawablesRelativeWithIntrinsicBounds(glyph(tag.icon,tag.color,12),null,null,null); compoundDrawablePadding=dp(4) },LinearLayout.LayoutParams(-2,-2).apply { rightMargin=dp(5) }) }
            entry.addView(HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled=false; addView(tagRow) },LinearLayout.LayoutParams(-1,-2)); rule(entry)
            val actions=row()
            fun action(label: String,icon: String,color: Int,status: Int) { actions.addView(button(label) { changeStatus(item,status) }.apply { background=shape(paper,0); setTextColor(color); textSize=12f; minWidth=0; minimumWidth=0; setPadding(dp(4),dp(8),dp(4),dp(8)); setCompoundDrawablesRelativeWithIntrinsicBounds(glyph(icon,color,17),null,null,null); compoundDrawablePadding=dp(5) },LinearLayout.LayoutParams(0,dp(44),1f)) }
            if(item.status==0) { action("用完ㄌ","check",green,1); actions.addView(View(this).apply { setBackgroundColor(border) },LinearLayout.LayoutParams(dp(1),dp(16))); action("丟掉ㄌ","trash",expired,2) } else action("復原","restore",green,0)
            entry.addView(actions); list.addView(entry,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=dp(8) })
        }
    }
    filterByTag(content, allTags, ::render)
    filterByStatus(content)
    val cards=column()
    if(filter.from!=null || filter.to!=null) cards.addView(text("${filter.from?.let(Rules::roc) ?: "不限"} — ${filter.to?.let(Rules::roc) ?: "不限"}",11f).apply { setTextColor(muted) })
    cards.addView(list)
    content.addView(cards)
    root.addView(homeScroll,LinearLayout.LayoutParams(-1,0,1f))
    searchByText(search,::render)
    val nav=row().apply { setPadding(0,dp(8),0,0); gravity=Gravity.CENTER }
    nav.addView(button("新增物品") { edit(null) }.apply { setTextColor(Color.WHITE); background=shape(green,14); setCompoundDrawablesRelativeWithIntrinsicBounds(glyph("plus",Color.WHITE,20),null,null,null); compoundDrawablePadding=dp(8) },LinearLayout.LayoutParams(-1,dp(48))); root.addView(nav)
}

internal fun Store.readItems(): List<Stuff> {
    val links = mutableMapOf<Long,MutableSet<Long>>()
    readableDatabase.rawQuery("SELECT stuff,tag FROM Stuff_Tag", null).use { c -> while(c.moveToNext()) links.getOrPut(c.getLong(0)){mutableSetOf()}.add(c.getLong(1)) }
    return readableDatabase.rawQuery("SELECT id,name,expiryDate,createDate,status,note,reminder,reminder_days,reminder_minute,delivered FROM Stuff",null).use { c ->
        buildList { while(c.moveToNext()) add(Stuff(c.getLong(0),c.getString(1),c.getString(2),c.getString(3),c.getInt(4),c.getString(5),c.getInt(6)==1,c.getInt(7),c.getInt(8),links[c.getLong(0)]?.toSet() ?: setOf(1L),c.getString(9))) }
    }
}
