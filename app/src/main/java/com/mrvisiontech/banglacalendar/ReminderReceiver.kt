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
            if(!p.getBoolean("daily_notice",false) && !p.getBoolean("festival_notice",false) && !(p.getString("calendar_mode", "")=="muslim" && p.getBoolean("islamic_day_notice",false))) return
            if (Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) return
            if (!c.getSystemService(NotificationManager::class.java).areNotificationsEnabled()) return
            val now=ZonedDateTime.now()
            var next=now.toLocalDate().atTime(p.getInt("notice_hour",8).coerceIn(0,23),p.getInt("notice_minute",0).coerceIn(0,59)).atZone(now.zone)
            if(!next.isAfter(now)) next=next.plusDays(1)
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next.toInstant().toEpochMilli(),pi)
        }
    }
    override fun onReceive(c: Context, intent: Intent) {
        schedule(c)
        if(intent.action!=null) return
        val p=c.getSharedPreferences("calendar",Context.MODE_PRIVATE)
        if(!p.getBoolean("daily_notice",false) && !p.getBoolean("festival_notice",false) && !(p.getString("calendar_mode", "")=="muslim" && p.getBoolean("islamic_day_notice",false))) return
        if(Build.VERSION.SDK_INT>=33 && c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED) return
        val today=LocalDate.now()
        val events=mutableListOf<String>()
        p.getString("astro_reminder_$today",null)?.let{events.add(it)}
        if(p.getString("calendar_mode", "")=="muslim")p.getString("hijri_reminder_$today",null)?.let{events.add(it)}
        val stored = if (p.getBoolean("daily_notice",false)) p.all else emptyMap<String,Any?>()
        for((key,value) in stored) {
            if(!key.startsWith("event_") || value !is String) continue
            val date=runCatching{LocalDate.parse(key.removePrefix("event_"))}.getOrNull() ?: continue
            if(date!=today && !(p.getBoolean("annual_notice",false) && date.isBefore(today) && MonthDay.from(date)==MonthDay.from(today))) continue
            runCatching { val a=JSONArray(value); for(i in 0 until a.length()) events.add(a.getString(i)) }
        }
        for((key,value) in stored){
            if(key.startsWith("annual_bengali_") && value is String){val e=BengaliAnnual.decode(value);if(e!=null && e.matches(today))events.add("${e.kind}: ${e.title}")}
        }
        val english=p.getString("ui_language","bn")=="en"
        fun tr(s:String)=if(english)UiLanguage.translate(s) else s
        val nm=c.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("daily_calendar",tr("দৈনিক ক্যালেন্ডার"),NotificationManager.IMPORTANCE_DEFAULT))
        val open=PendingIntent.getActivity(c,22,Intent(c,MainActivity::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val date=today.format(java.time.format.DateTimeFormatter.ofPattern("d MMMM yyyy",if(english) java.util.Locale.ENGLISH else java.util.Locale("bn","IN")))
        val lines=mutableListOf<String>()
        if(p.getBoolean("daily_notice",false)) {
            lines.add(date)
            if(p.getBoolean("notice_bangla_date",true) && p.getBoolean("west_bengal",true)) SolarCalendar.date(today)?.let{lines.add(it.toString())}
            lines.addAll(events.distinct())
        }
        val lead=p.getInt("festival_notice_lead",1).coerceIn(0,7)
        val target=today.plusDays(lead.toLong())
        val prefix=if(lead==0) tr("আজকের দিন") else if(english) "$lead days ahead" else "$lead দিন বাকি"
        if(p.getBoolean("festival_notice",false)) WbHolidays.on(target).filter{WbHolidays.festival(it.second)}.forEach{lines.add("$prefix • ${it.second}")}
        if(p.getString("calendar_mode", "")=="muslim" && p.getBoolean("islamic_day_notice",false)) {
            runCatching { java.time.chrono.HijrahDate.from(target.plusDays(p.getInt("hijri_offset",0).toLong())) }.getOrNull()?.let{h->
                IslamicDays.names(h.get(java.time.temporal.ChronoField.MONTH_OF_YEAR),h.get(java.time.temporal.ChronoField.DAY_OF_MONTH)).forEach{lines.add("$prefix • $it (${if(english) "estimated" else "গণনাভিত্তিক"})")}
            }
        }
        if(lines.isEmpty()) return
        val body=lines.distinct().joinToString("\n")
        nm.notify(22,Notification.Builder(c,"daily_calendar").setSmallIcon(R.drawable.ic_notice).setContentTitle("${tr("আজকের দিন")} • MR Calendar").setContentText(body).setStyle(Notification.BigTextStyle().bigText(body)).setContentIntent(open).setAutoCancel(true).build())
    }
}
