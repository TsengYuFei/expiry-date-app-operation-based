package tw.expirybook

import android.widget.*

internal fun MainActivity.settingsMenu() {
    val body=start("settings","設定")
    fun entry(label: String,detail: String,icon: String,action: ()->Unit) {
        val line=row().apply { background=panel(paper,border); setPadding(dp(14),dp(14),dp(12),dp(14)); contentDescription=label; isClickable=true; setOnClickListener { action() } }
        line.addView(ImageView(this).apply { background=shape(AtelierPalette.mint,12); setImageDrawable(glyph(icon,green,24)); setPadding(dp(11),dp(11),dp(11),dp(11)) },LinearLayout.LayoutParams(dp(46),dp(46)))
        val words=column(); words.addView(text(label,16f,true)); words.addView(text(detail,11f).apply { setTextColor(muted) }); line.addView(words,LinearLayout.LayoutParams(0,-2,1f).apply { leftMargin=dp(12) }); line.addView(ImageView(this).apply { setImageDrawable(glyph("arrow",green,18)) },LinearLayout.LayoutParams(dp(24),dp(36)))
        body.addView(line,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=dp(10) })
    }
    entry("標籤管理","${store.tags().size} 個標籤","標籤") { openTagManagement() }; entry("通知管理",if(store.enabled) "通知已開啟" else "通知已暫停","bell") { notifications() }
    entry("匯出 MCP 資料","全部物品與標籤 · JSON","export") { exportMcpData() }
}
