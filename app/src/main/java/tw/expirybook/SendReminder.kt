package tw.expirybook

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build

internal fun Store.markReminderDelivered(item: Stuff) { writableDatabase.execSQL("UPDATE Stuff SET delivered=? WHERE id=?",arrayOf<Any>(Rules.token(item),item.id)) }

internal fun sendReminder(context: Context, manager: NotificationManager, store: Store, item: Stuff) {
    val open=PendingIntent.getActivity(context,item.id.toInt(),Intent(context,MainActivity::class.java).putExtra("item",item.id).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    val builder=if(Build.VERSION.SDK_INT>=26) Notification.Builder(context,"expiry") else @Suppress("DEPRECATION") Notification.Builder(context)
    manager.notify(item.id.toInt(),builder.setSmallIcon(R.drawable.ic_book).setContentTitle("${item.name}即將過期")
        .setContentText("${Rules.roc(item.expiry)}・${Rules.expiryText(item.expiry)}").setContentIntent(open).setAutoCancel(true).build())
    store.delivered(item)
}
