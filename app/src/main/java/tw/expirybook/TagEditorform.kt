package tw.expirybook

import android.app.AlertDialog
import android.os.Bundle
import android.text.*
import android.view.*
import android.widget.*

internal fun MainActivity.tagEditor(tag: Tag?,draft: Bundle?=null) {
    opened=tag?.id ?: 0
    val origin = managedGroupId ?: return tagsPage()
    val groups = store.tagGroups()
    val initialGroup = draft?.getLong("group") ?: tag?.groupId ?: origin
    var selectedGroup = groups.find { it.id == initialGroup } ?: return groupPage(origin)
    val body=start("tagEdit",if(tag==null) "新增標籤" else "編輯標籤") { groupPage(origin) }
    val name=field("標籤名稱",draft?.getString("name") ?: tag?.name ?: ""); body.addView(name)
    var icon=draft?.getString("icon") ?: tag?.icon ?: "標籤"
    var color=draft?.getInt("color") ?: tag?.color ?: selectedGroup.color
    val groupButton = button(selectedGroup.name) {}
    groupButton.contentDescription = "所屬群組 ${selectedGroup.name}"
    body.addView(groupButton)
    val preview=row().apply { setPadding(0,dp(20),0,dp(24)) }
    val mark=ImageView(this); preview.addView(mark,LinearLayout.LayoutParams(dp(76),dp(76)).apply { rightMargin=dp(18) })
    val sample=text("",23f); preview.addView(sample,LinearLayout.LayoutParams(0,-2,1f)); body.addView(preview)
    fun updatePreview() { sample.text=name.text.toString().ifBlank { "標籤" }; mark.background=shape(wash(color,.55f),38); mark.setPadding(dp(21),dp(21),dp(21),dp(21)); mark.setImageDrawable(glyph(icon,ink,34)) }
    val tabs=row(); body.addView(tabs)
    val iconArea=column(); val swatches=column(); body.addView(iconArea); body.addView(swatches)
    val colorTab=button("顏色") {}; val iconTab=button("圖示") {}
    fun selectTab(showIcons: Boolean) {
        iconArea.visibility=if(showIcons) View.VISIBLE else View.GONE; swatches.visibility=if(showIcons) View.GONE else View.VISIBLE
        listOf(colorTab to !showIcons,iconTab to showIcons).forEach { (view,selected) ->
            view.background=android.graphics.drawable.LayerDrawable(arrayOf(shape(paper,0),shape(if(selected) green else border,0))).apply { setLayerHeight(1,dp(if(selected) 2 else 1)); setLayerGravity(1,Gravity.BOTTOM) }
            view.setTextColor(if(selected) ink else muted); view.isSelected=selected
        }
    }
    colorTab.setOnClickListener { selectTab(false) }; iconTab.setOnClickListener { selectTab(true) }
    tabs.addView(colorTab,LinearLayout.LayoutParams(0,dp(48),1f).apply { rightMargin=dp(12) }); tabs.addView(iconTab,LinearLayout.LayoutParams(0,dp(48),1f))
    fun cell(r: LinearLayout,view: View) { val frame=FrameLayout(this); frame.addView(view,FrameLayout.LayoutParams(dp(48),dp(48),Gravity.CENTER)); r.addView(frame,LinearLayout.LayoutParams(0,dp(60),1f)) }
    fun drawIcons() {
        iconArea.removeAllViews(); spacer(iconArea,14)
        icons.chunked(5).forEach { group -> val r=row(); group.forEach { choice -> cell(r,iconButton(choice,"圖示 $choice",ink) { icon=choice; updatePreview(); drawIcons() }.apply { background=shape(if(icon==choice) wash(color,.5f) else paper,24,if(icon==choice) pigment(color) else border); isSelected=icon==choice }) }; iconArea.addView(r) }
    }; drawIcons()
    fun drawColors() {
        val options = TagStyles.shades(selectedGroup.color)
        val original = tag?.takeIf { it.groupId == selectedGroup.id }?.color
        val palette = if (original != null && options.none { it.second == original }) {
            options + ("原有顏色" to original)
        } else options
        colorOptions(swatches, palette, color) { color = it; updatePreview(); drawColors(); drawIcons() }
    }
    groupButton.setOnClickListener {
        AlertDialog.Builder(this).setTitle("所屬群組")
            .setSingleChoiceItems(groups.map { it.name }.toTypedArray(), groups.indexOf(selectedGroup)) { dialog, index ->
                val next = groups[index]
                attempt {
                    if (tag != null && next.id != tag.groupId) requireOtherTagInGroup(tag, store.tags())
                    if (next != selectedGroup) {
                        selectedGroup = next
                        color = next.color
                        groupButton.text = next.name
                        groupButton.contentDescription = "所屬群組 ${next.name}"
                        updatePreview()
                        drawColors()
                        drawIcons()
                    }
                    dialog.dismiss()
                }
            }.setNegativeButton("取消", null).show()
    }
    drawColors(); updatePreview(); selectTab(false)
    name.addTextChangedListener(object: TextWatcher { override fun beforeTextChanged(s: CharSequence?,start: Int,count: Int,after: Int) {}; override fun onTextChanged(s: CharSequence?,start: Int,before: Int,count: Int) { updatePreview() }; override fun afterTextChanged(s: Editable?) {} })
    pinAction(if(tag==null) "新增" else "儲存",if(tag!=null) iconButton("trash","刪除",rust) { deleteTag(tag) } else null) {
        attempt {
            store.saveTag(tag?.id, name.text.toString(), icon, color, selectedGroup.id)
            toast(if (tag == null) "成功新增標籤" else "修改成功")
            groupPage(origin)
        }
    }
    captureDraft={ Bundle().apply { putString("name",name.text.toString()); putString("icon",icon); putInt("color",color); putLong("group", selectedGroup.id) } }
}
