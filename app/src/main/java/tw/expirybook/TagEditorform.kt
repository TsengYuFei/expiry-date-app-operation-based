package tw.expirybook

import android.content.ContentValues
import android.graphics.Color
import android.os.Bundle
import android.text.*
import android.view.*
import android.widget.*

internal fun MainActivity.tagEditor(tag: Tag?,draft: Bundle?=null) {
    opened=tag?.id ?: 0
    val body=start("tagEdit",if(tag==null) "新增標籤" else "編輯標籤") { tagsPage() }
    val name=field("標籤名稱",draft?.getString("name") ?: tag?.name ?: ""); body.addView(name)
    var icon=draft?.getString("icon") ?: tag?.icon ?: "標籤"; var color=draft?.getInt("color") ?: tag?.color ?: Color.parseColor(colors[0].second)
    val preview=row().apply { setPadding(0,dp(20),0,dp(24)) }
    val mark=ImageView(this); preview.addView(mark,LinearLayout.LayoutParams(dp(76),dp(76)).apply { rightMargin=dp(18) })
    val sample=text("",23f); preview.addView(sample,LinearLayout.LayoutParams(0,-2,1f)); body.addView(preview)
    fun updatePreview() { sample.text=name.text.toString().ifBlank { "標籤" }; mark.background=shape(wash(color,.55f),38); mark.setPadding(dp(21),dp(21),dp(21),dp(21)); mark.setImageDrawable(glyph(icon,ink,34)) }
    val tabs=row(); body.addView(tabs)
    val iconArea=column(); val swatches=column(); body.addView(iconArea); body.addView(swatches)
    val colorTab=button("顏色 · 25") {}; val iconTab=button("圖示 · 25") {}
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
        swatches.removeAllViews(); spacer(swatches,14)
        colors.chunked(5).forEach { group -> val r=row(); group.forEach { (label,hex) -> val c=Color.parseColor(hex)
            cell(r,iconButton("check","顏色 $label",ink) { color=c; updatePreview(); drawColors(); drawIcons() }.apply { setImageDrawable(if(color==c) glyph("check",if(TagStyles.lightText(c)) Color.WHITE else ink,20) else null); background=shape(c,24,border); isSelected=color==c })
        }; swatches.addView(r) }
    }; drawColors(); updatePreview(); selectTab(false)
    name.addTextChangedListener(object: TextWatcher { override fun beforeTextChanged(s: CharSequence?,start: Int,count: Int,after: Int) {}; override fun onTextChanged(s: CharSequence?,start: Int,before: Int,count: Int) { updatePreview() }; override fun afterTextChanged(s: Editable?) {} })
    pinAction(if(tag==null) "新增" else "儲存",if(tag!=null) iconButton("trash","刪除",rust) { deleteTag(tag) } else null) {
        attempt { store.saveTag(tag?.id,name.text.toString(),icon,color); toast(if(tag==null) "成功新增標籤" else "修改成功"); tagsPage() }
    }
    captureDraft={ Bundle().apply { putString("name",name.text.toString()); putString("icon",icon); putInt("color",color) } }
}

internal fun Store.writeTag(id: Long?, name: String, icon: String, color: Int) {
    require(name.isNotBlank()) { "請輸入標籤名稱" }; require(id != 1L) { "不可編輯預設標籤" }
    require(tags().none { it.id != id && it.name == name.trim() }) { "標籤名稱已存在" }
    val v = ContentValues().apply { put("name",name.trim()); put("icon",icon); put("color",color) }
    if(id==null) insertTag(v) else updateTag(id,v)
}
