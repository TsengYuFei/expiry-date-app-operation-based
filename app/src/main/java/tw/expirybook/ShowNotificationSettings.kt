package tw.expirybook

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.Gravity
import android.widget.*

internal fun MainActivity.notifications(draft: Bundle?=null) {
    val body=start("notifications","通知管理") { settingsMenu() }
    val enabled=Switch(this).apply { text="允許通知"; isChecked=draft?.getBoolean("enabled") ?: store.enabled }; styleSwitch(enabled); body.addView(enabled); rule(body)
    var days=draft?.getInt("days") ?: store.setting("days").toInt(); var minute=draft?.getInt("minute") ?: store.setting("minute").toInt()
    section(body,"預設通知時間")
    val clock=button(time(minute)) {}.apply { contentDescription="預設提醒時間"; textSize=34f; background=shape(AtelierPalette.mint,14); setPadding(0,dp(8),0,dp(8)); layoutParams=LinearLayout.LayoutParams(-1,dp(72)); gravity=Gravity.CENTER }
    clock.setOnClickListener { TimePickerDialog(this,{_,h,m -> minute=h*60+m; clock.text=time(minute)},minute/60,minute%60,true).show() }; body.addView(clock); rule(body)
    section(body,"預設通知日期")
    val dates=offsetPicker(days) { days=it }; body.addView(dates)
    body.addView(text("套用於新增物品",12f).apply { setTextColor(muted); setPadding(0,dp(16),0,0) })
    fun update() { enableTree(dates,enabled.isChecked); clock.isEnabled=enabled.isChecked; dates.alpha=if(enabled.isChecked) 1f else .4f; clock.alpha=dates.alpha }; update(); enabled.setOnCheckedChangeListener { _,_->update() }
    pinAction("儲存") { setReminderDefaults(enabled.isChecked,days,minute) }
    captureDraft={ Bundle().apply { putBoolean("enabled",enabled.isChecked); putInt("days",days); putInt("minute",minute) } }
}
