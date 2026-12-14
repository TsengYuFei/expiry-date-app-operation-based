package tw.expirybook

internal fun MainActivity.changeStatus(item: Stuff,status: Int) { store.status(item.id,status); toast(when(status) {1->"用完${item.name}了";2->"丟掉${item.name}了";else->"${item.name}已復原"}); Reminders.refresh(this); home() }

internal fun Store.updateItemStatus(id: Long, status: Int) { require(status in 0..2); writableDatabase.execSQL("UPDATE Stuff SET status=? WHERE id=?",arrayOf<Any>(status,id)) }
