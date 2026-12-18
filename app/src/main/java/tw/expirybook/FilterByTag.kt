package tw.expirybook

import android.view.View
import android.widget.HorizontalScrollView
import android.widget.LinearLayout

internal fun MainActivity.filterByTag(content: LinearLayout): List<Tag> {
    val tags = store.tags()
    val groups = store.tagGroups()
    val byGroup = tags.groupBy { it.groupId }
    val groupIds = groups.map { it.id }.toSet()
    focusedFilterGroup = focusedFilterGroup?.takeIf { it in groupIds }
    expandedFilterGroup = expandedFilterGroup?.takeIf { it == focusedFilterGroup }
    wholeFilterGroup = wholeFilterGroup?.takeIf { it in groupIds }
    val tagIds = tags.map { it.id }.toSet()
    selectedFilterTags.retainAll(tagIds)
    val wholeGroupTags = byGroup[wholeFilterGroup].orEmpty().map { it.id }
    filter = filter.copy(tagIds = selectedFilterTags + wholeGroupTags)

    val categories = row().apply { setPadding(0, dp(10), 0, dp(8)) }
    categories.addView(filterChip("全部", green, filter.tagIds.isEmpty()) {
        selectedFilterTags.clear()
        wholeFilterGroup = null
        focusedFilterGroup = null
        expandedFilterGroup = null
        home()
    }, filterChipLayout())
    var focused: View? = null
    for (group in groups) {
        val groupTags = byGroup[group.id].orEmpty()
        val hasSelectedTags = groupTags.any { it.id in selectedFilterTags }
        val active = wholeFilterGroup == group.id || hasSelectedTags
        val chip = filterChip(group.name, group.color, active) {
            if (focusedFilterGroup == group.id) {
                if (expandedFilterGroup == group.id && !hasSelectedTags) wholeFilterGroup = group.id
                expandedFilterGroup = group.id
            } else {
                focusedFilterGroup = group.id
                expandedFilterGroup = null
                wholeFilterGroup = group.id.takeUnless { hasSelectedTags }
            }
            home()
        }
        chip.contentDescription = "標籤群組 ${group.name}，${if (active) "已選取" else "未選取"}"
        if (focusedFilterGroup == group.id) focused = chip
        categories.addView(chip, filterChipLayout())
    }
    val scroll = HorizontalScrollView(this).apply {
        isHorizontalScrollBarEnabled = false
        addView(categories)
    }
    content.addView(scroll)
    focused?.let { chip -> scroll.post { scroll.scrollTo(chip.right - scroll.width, 0) } }

    val expanded = byGroup[expandedFilterGroup]
    if (expanded != null) {
        content.addView(chips(expanded, selectedFilterTags) { id ->
            if (!selectedFilterTags.add(id)) selectedFilterTags.remove(id)
            wholeFilterGroup = null
            home()
        })
    }
    return tags
}

private fun MainActivity.filterChipLayout() =
    LinearLayout.LayoutParams(-2, dp(48)).apply { rightMargin = dp(6) }

private fun MainActivity.filterChip(label: String, color: Int, active: Boolean, action: () -> Unit) =
    button(label, action).apply {
        background = shape(if (active) color else paper, 12, if (active) color else border)
        val foreground = if (active) onColor(color) else ink
        setTextColor(foreground)
        setCompoundDrawablesRelativeWithIntrinsicBounds(glyph("標籤", if (active) foreground else color, 16), null, null, null)
        compoundDrawablePadding = dp(6)
        minWidth = 0
        minimumWidth = 0
        isSelected = active
    }

internal fun matchesTag(item: Stuff, filter: Filter): Boolean =
    (filter.tag == null || filter.tag in item.tags) &&
        (filter.tagIds.isEmpty() || item.tags.any { it in filter.tagIds })
