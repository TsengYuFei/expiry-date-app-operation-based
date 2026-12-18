package tw.expirybook

import android.graphics.Color
import android.widget.HorizontalScrollView
import android.widget.LinearLayout

internal fun MainActivity.filterByTag(content: LinearLayout, tags: List<Tag>, render: () -> Unit) {
    filter = filter.copy(tagIds = filter.tagIds.intersect(tags.map { it.id }))
    val categories = row().apply { setPadding(0, dp(10), 0, dp(8)) }
    fun chipLayout() = LinearLayout.LayoutParams(-2, dp(44)).apply { rightMargin = dp(6) }

    val all = button("全部") {}.apply {
        minWidth = 0
        minimumWidth = 0
    }
    categories.addView(all, chipLayout())
    val chips = tags.map { tag ->
        val chip = tagChip(tag, tag.id in filter.tagIds) {}
        categories.addView(chip, chipLayout())
        tag to chip
    }

    fun updateAllChip() {
        val selected = filter.tagIds.isEmpty()
        all.isSelected = selected
        all.background = shape(if (selected) green else surface, 8)
        all.setTextColor(if (selected) Color.WHITE else ink)
    }

    updateAllChip()
    all.setOnClickListener {
        filter = filter.copy(tagIds = emptySet())
        chips.forEach { (tag, chip) ->
            if (chip.isSelected) styleTagChip(chip, tag, false)
        }
        updateAllChip()
        render()
    }
    chips.forEach { (tag, chip) ->
        chip.setOnClickListener {
            filter = filter.toggleTag(tag.id)
            styleTagChip(chip, tag, tag.id in filter.tagIds)
            updateAllChip()
            render()
        }
    }
    content.addView(HorizontalScrollView(this).apply {
        isHorizontalScrollBarEnabled = false
        addView(categories)
    }, LinearLayout.LayoutParams(-1, -2))
}

internal fun matchesTag(item: Stuff, filter: Filter) = item.tags.containsAll(filter.tagIds)
