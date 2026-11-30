package com.mrvisiontech.banglacalendar
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.LocalDate
class CalendarWidget: AppWidgetProvider(){
 companion object { fun refresh(context:Context){val manager=AppWidgetManager.getInstance(context);val ids=manager.getAppWidgetIds(android.content.ComponentName(context,CalendarWidget::class.java));if(ids.isNotEmpty())CalendarWidget().onUpdate(context,manager,ids)} }
 override fun onUpdate(context:Context, manager:AppWidgetManager, ids:IntArray){
  val d=LocalDate.now(); val y=if(d.isBefore(LocalDate.of(d.year,4,14)))d.year-1 else d.year
  var days=java.time.temporal.ChronoUnit.DAYS.between(LocalDate.of(y,4,14),d).toInt();val lengths=listOf(31,31,31,31,31,31,30,30,30,30,if(java.time.Year.isLeap((y+1).toLong()))30 else 29,30);var m=0;while(m<11 && days>=lengths[m]){days-=lengths[m];m++}
  val names=listOf("বৈশাখ","জ্যৈষ্ঠ","আষাঢ়","শ্রাবণ","ভাদ্র","আশ্বিন","কার্তিক","অগ্রহায়ণ","পৌষ","মাঘ","ফাল্গুন","চৈত্র")
  fun bn(n:Int)=n.toString().map{ "০১২৩৪৫৬৭৮৯"[it-'0'] }.joinToString("")
  val prefs=context.getSharedPreferences("calendar",Context.MODE_PRIVATE)
  val wb=prefs.getBoolean("west_bengal",true)
  val imported=runCatching{org.json.JSONObject(prefs.getString("panjika_import","{}") ?: "{}").optJSONObject(d.toString())?.optString("বাংলা তারিখ")}.getOrNull()
  val display=if(wb) imported?.takeIf{it.isNotBlank()} ?: BundledPanjika.entry(d)?.optString("বাংলা তারিখ") ?: "তথ্য নেই" else "${bn(days+1)} ${names[m]} ${bn(y-593)}"
  for(id in ids){val v=RemoteViews(context.packageName,R.layout.calendar_widget);v.setTextViewText(R.id.widget_date,display);v.setTextViewText(R.id.widget_sub,if(wb) "পশ্চিমবঙ্গ • PAC / আমদানিকৃত • $d" else "বাংলাদেশ • $d");v.setOnClickPendingIntent(R.id.widget_root,PendingIntent.getActivity(context,0,Intent(context,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT));manager.updateAppWidget(id,v)}
 }
}