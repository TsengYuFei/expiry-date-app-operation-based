package tw.expirybook

import android.app.AlertDialog
import android.view.View
import android.widget.*

internal fun MainActivity.dateFilter() {
    var from=filter.from; var to=filter.to
    val body=column().apply { setPadding(dp(20),dp(16),dp(20),dp(12)) }
    val heading=text("日期篩選",20f,true).apply { setCompoundDrawablesRelativeWithIntrinsicBounds(glyph("calendar",green,22),null,null,null); compoundDrawablePadding=dp(10) }; body.addView(heading)
    val a=button("") {}.apply { contentDescription="篩選起日"; background=shape(surface,12,border); textSize=17f }
    val b=button("") {}.apply { contentDescription="篩選迄日"; background=shape(surface,12,border); textSize=17f }
    fun labels() { a.text=from?.let(Rules::roc) ?: "不限"; b.text=to?.let(Rules::roc) ?: "不限" }
    fun dateRow(label: String,view: Button,clear: ()->Unit) { val r=row(); r.addView(text(label,12f).apply { setTextColor(muted) },LinearLayout.LayoutParams(dp(28),-2)); r.addView(view,LinearLayout.LayoutParams(0,dp(52),1f)); r.addView(iconButton("close","清除${if(label=="從") "起日" else "迄日"}",muted,clear)); body.addView(r,LinearLayout.LayoutParams(-1,-2).apply { topMargin=dp(10) }) }
    a.setOnClickListener { pickDate(from ?: Rules.today()) { from=it; labels() } }; b.setOnClickListener { pickDate(to ?: Rules.today()) { to=it; labels() } }
    dateRow("從",a) { from=null; labels() }; dateRow("至",b) { to=null; labels() }; labels()
    val error=text("",12f).apply { setTextColor(rust); visibility=View.GONE }; body.addView(error)
    val dialog=AlertDialog.Builder(this).setView(body).setNegativeButton("取消",null).setNeutralButton("清除") { _,_->filter=filter.copy(from=null,to=null); home() }.setPositiveButton("套用",null).create()
    dialog.setOnShowListener { dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
        if(from!=null && to!=null && from!!>to!!) { error.text="起日不可晚於迄日"; error.visibility=View.VISIBLE }
        else { filter=filter.copy(from=from,to=to); dialog.dismiss(); home() }
    } }
    dialog.show(); dialog.window?.apply { setBackgroundDrawable(shape(paper,20)); setLayout(dp(minOf(360,resources.configuration.screenWidthDp-32)),-2); setDimAmount(.25f) }
}

internal fun matchesExpiryRange(it: Stuff, f: Filter) = (f.from == null || it.expiry >= f.from) && (f.to == null || it.expiry <= f.to)
