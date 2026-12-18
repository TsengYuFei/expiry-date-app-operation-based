package tw.expirybook

import android.widget.ImageView
import android.widget.LinearLayout

internal fun MainActivity.tagsPage() {
    val body = start("tags", "標籤管理") { settingsMenu() }
    headerBar.addView(iconButton("plus", "新增標籤") { tagEditor(null) })

    for (tag in store.tags()) {
        val entry = row().apply {
            background = shape(paper, 18)
            setPadding(dp(12), dp(8), dp(4), dp(8))
            minimumHeight = dp(64)
        }
        val symbol = ImageView(this).apply {
            background = shape(wash(tag.color, .45f), 20)
            setImageDrawable(glyph(tag.icon, ink, 22))
            importantForAccessibility = ImageView.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        entry.addView(symbol, LinearLayout.LayoutParams(dp(36), dp(40)))
        entry.addView(text(tag.name).apply {
            setPadding(dp(10), dp(5), dp(4), dp(5))
        }, LinearLayout.LayoutParams(0, -2, 1f))
        if (!tag.isDefault) entry.addView(iconButton("edit", "編輯") { tagEditor(tag) })
        body.addView(entry, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
    }
}
