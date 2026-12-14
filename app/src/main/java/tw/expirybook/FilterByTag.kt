package tw.expirybook

import android.graphics.Color
import android.widget.*

internal fun MainActivity.filterByTag(content: LinearLayout): List<Tag> {
    val allTags=store.tags(); if(filter.tag!=null && allTags.none { it.id==filter.tag }) filter=filter.copy(tag=null)
    val categories=row().apply { setPadding(0,dp(10),0,dp(8)) }
    val all=button("全部") { filter=filter.copy(tag=null); home() }.apply { background=shape(if(filter.tag==null) green else surface,8); setTextColor(if(filter.tag==null) Color.WHITE else ink); minWidth=0; minimumWidth=0 }
    categories.addView(all,LinearLayout.LayoutParams(-2,dp(44)).apply { rightMargin=dp(6) })
    allTags.forEach { tag -> categories.addView(tagChip(tag,filter.tag==tag.id) { filter=filter.copy(tag=if(filter.tag==tag.id) null else tag.id); home() }.apply { contentDescription="標籤 ${tag.name} ${if(filter.tag==tag.id) "已選取" else "未選取"}" },LinearLayout.LayoutParams(-2,dp(44)).apply { rightMargin=dp(6) }) }
    content.addView(HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled=false; addView(categories) },LinearLayout.LayoutParams(-1,-2))
    return allTags
}

internal fun matchesTag(it: Stuff, f: Filter) = f.tag == null || f.tag in it.tags
