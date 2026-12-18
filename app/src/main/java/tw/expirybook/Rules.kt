package tw.expirybook

import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone

sealed interface TagListEntry {
    val id: Long
    val name: String
    val icon: String
    val color: Int
}

data class Tag(
    override val id: Long, override val name: String, override val icon: String,
    override val color: Int, val order: Int, val groupId: Long
) : TagListEntry

data class TagGroup(
    override val id: Long, override val name: String, override val color: Int,
    val allowsMultiple: Boolean, val order: Int
) : TagListEntry {
    override val icon get() = "標籤"
}

data class Stuff(val id: Long = 0, val name: String, val expiry: String, val created: String,
    val status: Int = 0, val note: String = "", val reminder: Boolean = false,
    val days: Int = 3, val minute: Int = 540, val tags: Set<Long> = emptySet(), val delivered: String? = null)
data class Filter(val query: String = "", val tag: Long? = null, val status: Int = 0,
    val from: String? = null, val to: String? = null, val tagIds: Set<Long> = emptySet())

internal fun toggleItemTag(selected: MutableSet<Long>, id: Long, siblings: List<Tag>, allowsMultiple: Boolean) {
    if (selected.remove(id)) return
    if (!allowsMultiple) selected.removeAll(siblings.map { it.id }.toSet())
    selected.add(id)
}

internal fun allowedItemTags(selected: Set<Long>, tags: List<Tag>, groups: List<TagGroup>): Set<Long> {
    val byGroup = tags.filter { it.id in selected }.groupBy { it.groupId }
    return buildSet {
        for (group in groups) {
            val matches = byGroup[group.id].orEmpty()
            if (group.allowsMultiple) addAll(matches.map { it.id })
            else matches.minOfOrNull { it.id }?.let { add(it) }
        }
    }
}

object Rules {
    const val soonDays=7
    fun expiryPhase(expiry: String,today: String=today()): Int = remaining(expiry,today).let { when { it<0->2; it<=soonDays->1; else->0 } }
    fun attentionCount(items: List<Stuff>,today: String=today()) = items.count { it.status==0 && expiryPhase(it.expiry,today)!=0 }
    val offsets = listOf(0, 1, 2, 3, 5, 7, 14)
    val offsetNames = listOf("當天", "一天前", "兩天前", "三天前", "五天前", "一周前", "兩周前")
    val statuses = listOf("使用中", "已用完", "已丟棄")
    fun date(year: Int, month: Int, day: Int) = "%04d-%02d-%02d".format(java.util.Locale.US, year, month, day)
    fun today(): String = Calendar.getInstance().let { date(it.get(Calendar.YEAR), it.get(Calendar.MONTH) + 1, it.get(Calendar.DAY_OF_MONTH)) }
    fun calendar(value: String, zone: TimeZone = TimeZone.getDefault()): Calendar {
        val p = value.split('-').map(String::toInt)
        return GregorianCalendar(zone).apply { clear(); isLenient = false; set(p[0], p[1] - 1, p[2]); timeInMillis }
    }
    fun roc(value: String): String = value.split('-').let { "${it[0].toInt() - 1911}/${it[1]}/${it[2]}" }
    fun remaining(expiry: String, today: String = today()): Int =
        ((calendar(expiry, TimeZone.getTimeZone("UTC")).timeInMillis - calendar(today, TimeZone.getTimeZone("UTC")).timeInMillis) / 86400000).toInt()
    fun expiryText(expiry: String): String = remaining(expiry).let { when { it < 0 -> "已過期 ${-it} 天"; it == 0 -> "今天到期"; else -> "還有 $it 天到期" } }
    fun due(item: Stuff): Long = calendar(item.expiry).apply {
        add(Calendar.DAY_OF_MONTH, -item.days); set(Calendar.HOUR_OF_DAY, item.minute / 60); set(Calendar.MINUTE, item.minute % 60)
    }.timeInMillis
    fun token(item: Stuff) = "${item.expiry}/${item.days}/${item.minute}"
    fun attentionExport(items: List<Stuff>, today: String = today()): String = buildAttentionExport(items,today)
    fun filter(items: List<Stuff>, f: Filter) = applySearchFilters(items,f)
}
