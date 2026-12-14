package tw.expirybook

import android.app.NotificationManager

internal fun MainActivity.deleteItem(item: Stuff) { confirm("確定刪除「${item.name}」？此操作無法復原。","刪除") {
    store.deleteItem(item.id); getSystemService(NotificationManager::class.java).cancel(item.id.toInt()); Reminders.refresh(this); toast("刪除成功"); home()
} }

internal fun Store.removeItem(id: Long) { writableDatabase.delete("Stuff","id=?",arrayOf(id.toString())) }
