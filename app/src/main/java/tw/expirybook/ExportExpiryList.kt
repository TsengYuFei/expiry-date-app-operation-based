package tw.expirybook

import android.app.AlertDialog
import android.content.ClipData
import android.view.Gravity
import android.widget.*

internal fun MainActivity.exportExpired() {
    val exported=Rules.attentionExport(store.items())
    val body=column().apply { setPadding(dp(24),dp(18),dp(24),dp(8)); setBackgroundColor(paper) }
    val header=row()
    header.addView(text("快過期ㄉ東東",21f,true),LinearLayout.LayoutParams(0,-2,1f))
    header.addView(iconButton("copy","複製快過期物列表",green) {
            getSystemService(android.content.ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("快過期ㄉ東東",exported))
            toast("已複製快過期物列表")
    }.apply { isEnabled=exported.isNotEmpty(); alpha=if(isEnabled) 1f else .4f })
    body.addView(header)
    val list=text(exported.ifEmpty { "目前沒有即將或已過期物品" },14f).apply { setTextIsSelectable(true); setLineSpacing(dp(8).toFloat(),1f) }
    body.addView(ScrollView(this).apply { addView(list) },LinearLayout.LayoutParams(-1,dp(minOf((exported.lines().size*48).coerceIn(80,300),resources.configuration.screenHeightDp/2))))
    AlertDialog.Builder(this).setView(body).setPositiveButton("關閉",null).show().window?.apply { setBackgroundDrawable(shape(paper,32)); setGravity(Gravity.BOTTOM); setLayout(-1,-2); setDimAmount(.2f) }
}

internal fun buildAttentionExport(items: List<Stuff>, today: String = Rules.today()): String = items
    .filter { it.status == 0 && Rules.expiryPhase(it.expiry,today) != 0 }
    .sortedWith(compareBy<Stuff> { it.expiry }.thenBy { it.id })
    .joinToString("\n") { item ->
        fun singleLine(value: String) = value.replace(Regex("[\\r\\n]+"), " ")
        "${singleLine(item.name)}-${Rules.roc(item.expiry)}-${singleLine(item.note)}"
    }
