package tw.expirybook

internal fun Store.writeTagOrder(groupId: Long, ids: List<Long>) {
    transaction { db ->
        val expected = tags().filter { it.groupId == groupId }.map { it.id }
        require(ids.size == expected.size && ids.toSet() == expected.toSet())
        ids.forEachIndexed { index, id ->
            db.execSQL("UPDATE Tag SET sort_order=? WHERE id=?", arrayOf<Any>(index, id))
        }
    }
}

internal fun Store.writeGroupOrder(ids: List<Long>) {
    transaction { db ->
        val expected = tagGroups().map { it.id }
        require(ids.size == expected.size && ids.toSet() == expected.toSet())
        ids.forEachIndexed { index, id ->
            db.execSQL("UPDATE Tag_Group SET sort_order=? WHERE id=?", arrayOf<Any>(index, id))
        }
    }
}
