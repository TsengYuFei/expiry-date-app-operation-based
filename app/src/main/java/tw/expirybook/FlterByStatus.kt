package tw.expirybook

import android.graphics.Color
import android.view.Gravity
import android.widget.*

internal fun MainActivity.filterByStatus(content: LinearLayout) {
    val bar=row()
    val status=button(Rules.statuses[filter.status]) {}.apply {
        contentDescription="狀態篩選"; background=shape(Color.TRANSPARENT,0); setPadding(0,0,dp(8),0); gravity=Gravity.CENTER_VERTICAL or Gravity.START; textSize=13f
        setCompoundDrawablesRelativeWithIntrinsicBounds(glyph("filter",green,16),null,glyph("down",muted,14),null); compoundDrawablePadding=dp(6)
        setOnClickListener { PopupMenu(this@filterByStatus,this).apply { Rules.statuses.forEachIndexed { i,label -> menu.add(0,i,0,label) }; setOnMenuItemClickListener { filter=filter.copy(status=it.itemId); home(); true }; show() } }
    }; bar.addView(status,LinearLayout.LayoutParams(-2,dp(44)))
    content.addView(bar)
}

internal fun matchesStatus(it: Stuff, f: Filter) = it.status == f.status
