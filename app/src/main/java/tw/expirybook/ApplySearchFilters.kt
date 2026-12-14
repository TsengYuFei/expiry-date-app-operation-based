package tw.expirybook

internal fun applySearchFilters(items: List<Stuff>, f: Filter) = items.filter {
    matchesStatus(it,f) && matchesTag(it,f) && matchesText(it,f) && matchesExpiryRange(it,f)
}.sortedWith(compareBy<Stuff> { it.expiry }.thenBy { it.id })
