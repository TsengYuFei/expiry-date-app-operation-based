package tw.expirybook

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase

internal fun MainActivity.time(minute: Int)="%02d:%02d".format(minute/60,minute%60)

internal fun MainActivity.setReminderDefaults(enabled: Boolean, days: Int, minute: Int) {
    store.settings(enabled,days,minute); Reminders.refresh(this); if(enabled) requestNotifications(); toast("設定已儲存"); settingsMenu()
}

internal fun Store.writeReminderDefaults(enabled: Boolean, days: Int, minute: Int) = transaction { db ->
    mapOf("enabled" to enabled.toString(), "days" to days.toString(), "minute" to minute.toString()).forEach { (k,v) ->
        db.insertWithOnConflict("Setting", null, ContentValues().apply { put("setting_key",k); put("setting_value",v); put("updated_at",System.currentTimeMillis()) }, SQLiteDatabase.CONFLICT_REPLACE)
    }
}
