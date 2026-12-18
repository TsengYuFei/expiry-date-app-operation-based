package tw.expirybook

import android.app.*
import android.content.*
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.*
import android.view.*
import android.widget.*

class MainActivity : Activity() {
    internal lateinit var store: Store
    internal lateinit var root: LinearLayout
    internal var filter=Filter()
    private var page="home"
    internal var opened=0L
    internal var captureDraft: (() -> Bundle)?=null
    private var feedback: Toast?=null
    internal val green=AtelierPalette.sage
    internal val ink=AtelierPalette.ink
    internal val muted=AtelierPalette.muted
    internal val paper=AtelierPalette.paper
    internal val surface=AtelierPalette.surface
    internal val border=AtelierPalette.line
    internal val rust=AtelierPalette.rose
    internal var tagDraft: LongArray?=null
    internal var tagOrder: TagOrderView?=null
    internal var tagSavedIds=emptyList<Long>()
    internal lateinit var pageScroll: ScrollView
    internal lateinit var headerBar: LinearLayout
    internal val colors=TagStyles.colors
    internal val icons=TagStyles.icons
    private val handler=Handler(Looper.getMainLooper())
    private var shownDate=Rules.today()
    private val dateRefresh=object: Runnable { override fun run() { if(page=="home" && shownDate!=Rules.today()) { shownDate=Rules.today(); home() }; handler.postDelayed(this,60000) } }
    override fun onCreate(state: Bundle?) {
        super.onCreate(state); store=Store(this)
        if (state != null) {
            val tagIds = state.getLongArray("tagIds")?.toSet()
                ?: setOfNotNull(state.getLong("tag", -1).takeIf { it >= 0 })
            filter = Filter(
                query = state.getString("query", ""),
                tagIds = tagIds,
                status = state.getInt("status"),
                from = state.getString("from"),
                to = state.getString("to")
            )
        }
        if(Build.VERSION.SDK_INT>=33) onBackInvokedDispatcher.registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT) { navigateBack() }
        tagDraft=state?.getLongArray("tagDraft")
        home()
        if(state==null) openIntent(intent) else {
            val id=state.getLong("opened",0)
            when(state.getString("page")) {
                "detail" -> detail(id)
                "edit" -> edit(store.items().find { it.id==id },state.getBundle("draft"))
                "settings" -> settingsMenu()
                "notifications" -> notifications(state.getBundle("draft"))
                "tags" -> tagsPage()
                "tagEdit" -> tagEditor(store.tags().find { it.id==id },state.getBundle("draft"))
                "date" -> dateFilter()
            }
        }
    }
    override fun onResume() { super.onResume(); Reminders.refresh(this); handler.postDelayed(dateRefresh,60000) }
    override fun onPause() { super.onPause(); handler.removeCallbacks(dateRefresh) }
    override fun onDestroy() { store.close(); super.onDestroy() }
    override fun onSaveInstanceState(out: Bundle) {
        super.onSaveInstanceState(out)
        if (page == "tags") tagDraft = tagOrder?.orderedIds?.toLongArray()
        out.putLongArray("tagDraft", tagDraft)
        out.putString("query", filter.query)
        out.putLongArray("tagIds", filter.tagIds.toLongArray())
        out.putInt("status", filter.status)
        out.putString("from", filter.from)
        out.putString("to", filter.to)
        out.putString("page", page)
        out.putLong("opened", opened)
        out.putBundle("draft", captureDraft?.invoke())
    }
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); setIntent(intent); openIntent(intent) }
    private fun openIntent(intent: Intent) { val id=intent.getLongExtra("item",0); if(id!=0L && store.items().any { it.id==id }) detail(id) }
    // API 33+ uses the native OnBackInvokedDispatcher registered above; this handles API 24–32.
    @android.annotation.SuppressLint("GestureBackNavigation")
    @Deprecated("Platform back compatibility") override fun onBackPressed() { navigateBack() }
    internal fun navigateBack() {
        when(page) { "home" -> finish(); "edit" -> confirm("放棄尚未儲存的修改？") { if(opened==0L) home() else detail(opened) }; "tags" -> leaveTags(); "notifications" -> settingsMenu(); "tagEdit" -> confirm("放棄尚未儲存的修改？") { tagsPage() }; else -> home() }
    }
    internal fun dp(n: Int)=(n*resources.displayMetrics.density).toInt()
    internal fun text(value: String,size: Float=16f,bold: Boolean=false)=TextView(this).apply { text=value; textSize=size; setTextColor(ink); typeface=Typeface.create(if(bold) "sans-serif-medium" else "sans-serif",Typeface.NORMAL); setPadding(0,dp(5),0,dp(5)); includeFontPadding=false }
    internal fun shape(color: Int,radius: Int=10,stroke: Int?=null)=GradientDrawable().apply { setColor(color); cornerRadius=dp(radius).toFloat(); if(stroke!=null) setStroke(dp(1),stroke) }
    internal fun wash(color: Int,amount: Float=.2f)=AtelierPalette.tint(color,amount)
    internal fun pigment(color: Int)=AtelierPalette.pigment(color)
    private fun onColor(color: Int)=if(TagStyles.lightText(color)) Color.WHITE else ink
    internal fun panel(fill: Int=paper,edge: Int?=null)=GreenPanelDrawable(resources.displayMetrics.density,fill,edge)
    internal fun rule(body: LinearLayout) { body.addView(View(this).apply { background=GreenPanelDrawable(resources.displayMetrics.density,Color.TRANSPARENT,divider=true); importantForAccessibility=View.IMPORTANT_FOR_ACCESSIBILITY_NO },LinearLayout.LayoutParams(-1,dp(12))) }
    internal fun glyph(name: String,color: Int=ink,size: Int=22)=LineIcon(name,color,dp(size))
    internal fun iconButton(icon: String,label: String,color: Int=ink,action: ()->Unit)=ImageButton(this).apply {
        setImageDrawable(glyph(icon,color)); contentDescription=label; tooltipTextCompat(label)
        background=android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x188FA394),shape(Color.TRANSPARENT,24),null)
        setPadding(dp(12),dp(12),dp(12),dp(12)); minimumWidth=dp(48); minimumHeight=dp(48)
        layoutParams=LinearLayout.LayoutParams(dp(48),dp(48)); setOnClickListener { action() }
    }
    private fun View.tooltipTextCompat(label: String) { if(Build.VERSION.SDK_INT>=26) tooltipText=label }
    internal fun spacer(body: LinearLayout,height: Int=16) { body.addView(View(this),LinearLayout.LayoutParams(1,dp(height))) }
    internal fun section(body: LinearLayout,label: String) { spacer(body,12); body.addView(text(label,12f,true).apply { setTextColor(muted); setCompoundDrawablesRelativeWithIntrinsicBounds(glyph(when { label.contains("時間")->"clock"; (label.contains("日期") || label=="有效期限")->"calendar"; label=="物品名稱"->"日用品"; label=="分類"->"標籤"; label=="備註"->"edit"; else->"bell" },green,14),null,null,null); compoundDrawablePadding=dp(6) }); spacer(body,6) }
    internal fun button(value: String,action: ()->Unit)=Button(this).apply {
        text=value; contentDescription=value; isAllCaps=false; textSize=14f; typeface=Typeface.create("sans-serif-medium",Typeface.NORMAL)
        val primary=value in listOf("新增","儲存","套用","儲存排序","選擇")
        setTextColor(if(primary) Color.WHITE else if(value=="刪除") rust else ink)
        background=android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x188FA394),shape(if(primary) green else paper,8,if(primary) null else border),null)
        elevation=0f; stateListAnimator=null; minHeight=dp(48); minimumHeight=dp(48); minWidth=dp(72); setPadding(dp(18),dp(9),dp(18),dp(9))
        layoutParams=LinearLayout.LayoutParams(-2,-2).apply { topMargin=dp(5); bottomMargin=dp(5) }; setOnClickListener { action() }
    }
    internal fun pinAction(label: String,leading: View?=null,action: ()->Unit) {
        val footer=row().apply { setPadding(0,dp(8),0,dp(4)); setBackgroundColor(surface) }
        if(leading!=null) footer.addView(leading)
        footer.addView(View(this),LinearLayout.LayoutParams(0,1,1f))
        footer.addView(button(label,action),LinearLayout.LayoutParams(dp(132),dp(48))); root.addView(footer)
    }
    internal fun column()=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
    internal fun row()=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL }
    internal fun field(label: String,initial: String="",multi: Boolean=false)=EditText(this).apply {
        hint=label; contentDescription=label; setText(initial); textSize=if(label=="物品名稱" || label=="標籤名稱") 26f else 16f
        setTextColor(ink); setHintTextColor(muted); setSingleLine(!multi)
        inputType=if(multi) android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE else android.text.InputType.TYPE_CLASS_TEXT
        if(multi) minLines=2
        background=shape(paper,14,border)
        setPadding(dp(12),dp(12),dp(12),dp(12)); minHeight=dp(54)
        layoutParams=LinearLayout.LayoutParams(-1,-2).apply { topMargin=dp(6); bottomMargin=dp(12) }
    }
    internal fun styleSwitch(view: Switch) { view.setTextColor(ink); view.textSize=16f; view.background=shape(surface,14); view.setPadding(dp(4),dp(8),dp(4),dp(8)); view.minHeight=dp(52); view.layoutParams=LinearLayout.LayoutParams(-1,-2).apply { topMargin=dp(4); bottomMargin=dp(4) } }
    private fun menuRow(icon: String,label: String,action: ()->Unit): LinearLayout = row().apply {
        setPadding(0,dp(14),0,dp(14)); minimumHeight=dp(70)
        addView(ImageView(this@MainActivity).apply { setImageDrawable(glyph(icon,ink,21)); background=shape(surface,24); setPadding(dp(12),dp(12),dp(12),dp(12)) },LinearLayout.LayoutParams(dp(46),dp(46)))
        addView(text(label,16f).apply { setPadding(dp(14),0,0,0) },LinearLayout.LayoutParams(0,-2,1f))
        addView(ImageView(this@MainActivity).apply { setImageDrawable(glyph("arrow",muted,16)) },LinearLayout.LayoutParams(dp(26),dp(26)))
        isClickable=true; contentDescription=label; setOnClickListener { action() }; layoutParams=LinearLayout.LayoutParams(-1,-2)
    }
    internal fun enableTree(view: View,enabled: Boolean) { view.isEnabled=enabled; if(view is ViewGroup) for(index in 0 until view.childCount) enableTree(view.getChildAt(index),enabled) }
    internal fun start(name: String,title: String,back: ()->Unit={home()}): LinearLayout {
        page=name; captureDraft=null; setContentView(R.layout.activity_main); root=findViewById(R.id.root)
        root.setBackgroundColor(surface)
        root.setOnApplyWindowInsetsListener { v,insets -> val s=insets.systemWindowInsetTop; v.setPadding(dp(16),dp(6)+s,dp(16),dp(6)+insets.systemWindowInsetBottom); insets }
        root.requestApplyInsets()
        headerBar=row(); if(name!="home") headerBar.addView(iconButton("back","返回",action=back))
        if(name=="home") headerBar.addView(ImageView(this).apply { setImageDrawable(glyph("leaf",green,26)); importantForAccessibility=View.IMPORTANT_FOR_ACCESSIBILITY_NO },LinearLayout.LayoutParams(dp(28),dp(38)).apply { rightMargin=dp(10) })
        headerBar.addView(text(title,if(name=="home") 20f else 21f,false).apply { letterSpacing=.01f },LinearLayout.LayoutParams(0,-2,1f)); root.addView(headerBar)
        val body=column().apply { setPadding(0,dp(10),0,dp(12)) }; pageScroll=ScrollView(this); pageScroll.isFillViewport=true; pageScroll.isVerticalScrollBarEnabled=false; pageScroll.addView(body); root.addView(pageScroll,LinearLayout.LayoutParams(-1,0,1f)); return body
    }
    internal fun toast(s: String) { feedback?.cancel(); feedback=Toast.makeText(this,s,Toast.LENGTH_SHORT).also { it.show() } }
    internal fun attempt(block: ()->Unit) { try { block() } catch(e: IllegalArgumentException) { toast(e.message ?: "資料有誤") } }
    internal fun confirm(title: String,positive: String="確定",action: ()->Unit) { AlertDialog.Builder(this).setTitle(title).setNegativeButton("取消",null).setPositiveButton(positive) { _,_->action() }.show() }
    internal fun saveAction(block: ()->Unit) { attempt { block(); Reminders.refresh(this) } }
    private fun tagText(tag: Tag)=tag.name
    internal fun tagChip(tag: Tag,selected: Boolean=false,action: ()->Unit): Button = button(tag.name,action).apply {
        styleTagChip(this, tag, selected)
        accessibilityDelegate = object : View.AccessibilityDelegate() {
            override fun onInitializeAccessibilityNodeInfo(host: View, info: android.view.accessibility.AccessibilityNodeInfo) {
                super.onInitializeAccessibilityNodeInfo(host, info)
                info.isCheckable = true
                info.isChecked = host.isSelected
            }
        }
    }
    internal fun styleTagChip(chip: Button, tag: Tag, selected: Boolean) = chip.apply {
        val foreground=if(selected) Color.WHITE else ink
        setTextColor(foreground); textSize=12f; isSelected=selected
        setCompoundDrawablesRelativeWithIntrinsicBounds(glyph(tag.icon,if(selected) Color.WHITE else tag.color,16),null,glyph(if(selected) "check" else "plus",foreground,15),null); compoundDrawablePadding=dp(6)
        background=shape(if(selected) green else paper,12,if(selected) green else border)
        minHeight=dp(48); minimumHeight=dp(48); setPadding(dp(10),dp(7),dp(10),dp(7)); minWidth=0; minimumWidth=0
        contentDescription="標籤 ${tag.name} ${if(selected) "已選取" else "未選取"}"
    }
    internal fun chips(tags: List<Tag>, createChip: (Tag) -> Button): LinearLayout {
        val wrap=column()
        tags.chunked(2).forEach { group ->
            val row = row()
            group.forEach { tag ->
                row.addView(createChip(tag), LinearLayout.LayoutParams(0, -2, 1f).apply {
                    setMargins(0, dp(4), dp(6), dp(4))
                })
            }
            if (group.size == 1) row.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
            wrap.addView(row)
        }
        return wrap
    }
    @Deprecated("Platform Activity result compatibility")
    override fun onActivityResult(requestCode: Int,resultCode: Int,data: Intent?) {
        super.onActivityResult(requestCode,resultCode,data)
        exportMcpResult(requestCode,resultCode,data)
    }
    override fun onRequestPermissionsResult(requestCode: Int,permissions: Array<out String>,results: IntArray) { super.onRequestPermissionsResult(requestCode,permissions,results); Reminders.refresh(this) }
}
