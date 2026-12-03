package com.mrvisiontech.banglacalendar

import android.app.*
import android.content.*
import android.os.Build
import java.time.*

/** Best-effort, opt-in reminders for cached times; no exact-alarm permission. */
class PrayerNotice : BroadcastReceiver() {
    companion object {
        private const val CODE = 440
        private const val ACTION = "com.mrvisiontech.banglacalendar.PRAYER_NOTICE"
        private fun pending(c: Context, target: PrayerCountdown.Target? = null): PendingIntent {
            val i = Intent(c, PrayerNotice::class.java).setAction(ACTION)
            if (target != null) i.putExtra("at", target.at.toInstant().toEpochMilli()).putExtra("name", target.name)
            return PendingIntent.getBroadcast(c, CODE, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
        fun schedule(c: Context) {
            val p = c.getSharedPreferences("calendar", Context.MODE_PRIVATE)
            val alarm = c.getSystemService(AlarmManager::class.java)
            alarm.cancel(pending(c))
            if (p.getString("calendar_mode", "")!="muslim" || !p.getBoolean("prayer_notice", false)) return
            if (Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) return
            if (!c.getSystemService(NotificationManager::class.java).areNotificationsEnabled()) return
            val enabledNames=PrayerCountdown.prayers.filter{p.getBoolean("notice_prayer_$it",true)}
            if(enabledNames.isEmpty()) return
            val target = PrayerCountdown.next(ZonedDateTime.now(PrayerCountdown.zone),enabledNames) { d ->
                GeoPrayerStore.text(p,d)
            } ?: return
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target.at.toInstant().toEpochMilli(), pending(c, target))
        }
    }
    override fun onReceive(c: Context, intent: Intent) {
        if (intent.action != ACTION) { schedule(c); return }
        val p = c.getSharedPreferences("calendar", Context.MODE_PRIVATE)
        val at = intent.getLongExtra("at", 0L)
        val name = intent.getStringExtra("name").orEmpty()
        val delay = System.currentTimeMillis() - at
        val scheduled=Instant.ofEpochMilli(at).atZone(PrayerCountdown.zone)
        val matches=PrayerCountdown.parse(GeoPrayerStore.text(p,scheduled.toLocalDate()))[name]==scheduled.toLocalTime()
        if (p.getString("calendar_mode", "")=="muslim" && p.getBoolean("prayer_notice", false) && name in PrayerCountdown.prayers && p.getBoolean("notice_prayer_$name",true) && matches && delay in 0L..600000L &&
            (Build.VERSION.SDK_INT < 33 || c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED)) {
            val nm = c.getSystemService(NotificationManager::class.java)
            fun tr(s:String)=if(p.getString("ui_language","bn")=="en")UiLanguage.translate(s) else s
            nm.createNotificationChannel(NotificationChannel("prayer_times", tr("নামাজের সময়"), NotificationManager.IMPORTANCE_DEFAULT))
            val open = PendingIntent.getActivity(c, CODE, Intent(c, MainActivity::class.java).putExtra("open_prayer", true), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val city = GeoPrayerStore.place(p)?.name ?: tr("লোকেশন")
            val time = Instant.ofEpochMilli(at).atZone(PrayerCountdown.zone).toLocalTime().toString()
            nm.notify(CODE, Notification.Builder(c, "prayer_times").setSmallIcon(R.drawable.ic_notice)
                .setContentTitle("${tr(name)} • ${tr("নামাজের সময়")}").setContentText("$city • $time IST • ${tr("স্থানীয় সময় যাচাই করুন")}").setContentIntent(open).setAutoCancel(true).build())
        }
        schedule(c)
    }
}
