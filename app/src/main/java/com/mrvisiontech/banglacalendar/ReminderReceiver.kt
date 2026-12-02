package com.mrvisiontech.banglacalendar

import android.app.*
import android.content.*
import android.os.Build
import java.time.*
import org.json.JSONArray

class ReminderReceiver : BroadcastReceiver() {
    companion object {
        fun schedule(c: Context) {
            val p=c.getSharedPreferences("calendar",Context.MODE_PRIVATE)
            val alarm=c.getSystemService(AlarmManager::class.java)
            val pi=PendingIntent.getBroadcast(c,22,Intent(c,ReminderReceiver::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            alarm.cancel(pi)
            if(!p.getBoolean("daily_notice",false)) return
            val now=ZonedDateTime.now()
            var next=now.toLocalDate().atTime(8,0).atZone(now.zone)
            if(!next.isAfter(now)) next=next.plusDays(1)
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next.toInstant().toEpochMilli(),pi)
        }
    }
    override fun onReceive(c: Context, intent: Intent) {
        schedule(c)
        if(intent.action!=null) return
        val p=c.getSharedPreferences("calendar",Context.MODE_PRIVATE)
        if(!p.getBoolean("daily_notice",false)) return
        if(Build.VERSION.SDK_INT>=33 && c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED) return
        val today=LocalDate.now()
        val events=mutableListOf<String>()
        if(p.getString("calendar_mode", "")=="muslim")p.getString("hijri_reminder_$today",null)?.let{events.add(it)}
        for((key,value) in p.all) {
            if(!key.startsWith("event_") || value !is String) continue
            val date=runCatching{LocalDate.parse(key.removePrefix("event_"))}.getOrNull() ?: continue
            if(date!=today && !(p.getBoolean("annual_notice",false) && date.isBefore(today) && MonthDay.from(date)==MonthDay.from(today))) continue
            runCatching { val a=JSONArray(value); for(i in 0 until a.length()) events.add(a.getString(i)) }
        }
        for((key,value) in p.all){
            if(key.startsWith("annual_bengali_") && value is String){val e=BengaliAnnual.decode(value);if(e!=null && e.matches(today))events.add("${e.kind}: ${e.title}")}
        }
        val english=p.getString("ui_language","bn")=="en"
        fun tr(s:String)=if(english)UiLanguage.translate(s) else s
        val nm=c.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("daily_calendar",tr("দৈনিক ক্যালেন্ডার"),NotificationManager.IMPORTANCE_DEFAULT))
        val open=PendingIntent.getActivity(c,22,Intent(c,MainActivity::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val date=today.format(java.time.format.DateTimeFormatter.ofPattern("d MMMM yyyy",if(english) java.util.Locale.ENGLISH else java.util.Locale("bn","IN")))
        val body=if(events.isEmpty()) date else date+"\n"+events.distinct().joinToString("\n")
        nm.notify(22,Notification.Builder(c,"daily_calendar").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("${tr("আজকের দিন")} • MR Calendar").setContentText(body).setStyle(Notification.BigTextStyle().bigText(body)).setContentIntent(open).setAutoCancel(true).build())
    }
}
