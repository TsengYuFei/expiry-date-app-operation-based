package tw.expirybook

import android.os.Bundle
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.Switch

internal fun MainActivity.groupEditor(group: TagGroup?, draft: Bundle? = null) {
    opened = group?.id ?: 0L
    val body = start("groupEdit", if (group == null) "新增標籤群組" else "編輯標籤群組") {
        leaveGroupEditor()
    }
    val name = field("標籤群組名稱", draft?.getString("name") ?: group?.name.orEmpty())
    body.addView(name)
    val multiple = Switch(this).apply {
        text = "允許複選標籤"
        isChecked = draft?.getBoolean("multiple") ?: group?.allowsMultiple ?: true
        styleSwitch(this)
    }
    body.addView(multiple)
    section(body, "群組主色")
    val palette = column()
    body.addView(palette)
    var color = draft?.getInt("color") ?: group?.color ?: TagStyles.defaultGroupColor
    fun drawPalette() {
        colorOptions(palette, TagStyles.groupPalette(), color) { color = it; drawPalette() }
    }
    drawPalette()
    val delete = group?.let {
        iconButton("trash", "刪除", rust) {
            attempt {
                store.requireDeletableGroup(it.id)
                confirm("刪除「${it.name}」及其中所有標籤？", "刪除") {
                    attempt {
                        store.deleteTagGroup(it.id)
                        tagDraft = null
                        toast("刪除成功")
                        tagsPage()
                    }
                }
            }
        }
    }
    pinAction(if (group == null) "新增" else "儲存", delete) {
        attempt {
            store.saveTagGroup(group?.id, name.text.toString(), color, multiple.isChecked)
            toast(if (group == null) "成功新增標籤群組" else "修改成功")
            leaveGroupEditor()
        }
    }
    captureDraft = {
        Bundle().apply {
            putString("name", name.text.toString())
            putBoolean("multiple", multiple.isChecked)
            putInt("color", color)
        }
    }
}

internal fun MainActivity.leaveGroupEditor() {
    val groupId = managedGroupId
    if (groupId == null) tagsPage() else groupPage(groupId)
}

internal fun MainActivity.colorOptions(
    body: LinearLayout, options: List<Pair<String, Int>>, selected: Int, select: (Int) -> Unit
) {
    body.removeAllViews()
    for (choices in options.chunked(5)) {
        val row = row()
        for ((label, color) in choices) {
            val frame = FrameLayout(this)
            val swatch = iconButton("check", "顏色 $label", ink) { select(color) }.apply {
                setImageDrawable(if (selected == color) glyph("check", onColor(color), 20) else null)
                background = shape(color, 24, border)
                isSelected = selected == color
            }
            frame.addView(swatch, FrameLayout.LayoutParams(dp(48), dp(48), Gravity.CENTER))
            row.addView(frame, LinearLayout.LayoutParams(0, dp(60), 1f))
        }
        if (choices.size < 5) {
            row.addView(android.view.View(this), LinearLayout.LayoutParams(0, 1, (5 - choices.size).toFloat()))
        }
        body.addView(row)
    }
}
