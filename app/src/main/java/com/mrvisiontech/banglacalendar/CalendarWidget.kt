package com.mrvisiontech.banglacalendar
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.LocalDate
class CalendarWidget: AppWidgetProvider(){
 companion object {
  private data class Snapshot(val day:LocalDate,val wb:Boolean,val city:Int,val geo:String?,val imported:String?,val options:List<Boolean>,val appearance:List<Any?>)
  private var lastSnapshot:Snapshot?=null
  fun refreshIfChanged(context:Context){
   val manager=AppWidgetManager.getInstance(context)
   if(manager.getAppWidgetIds(android.content.ComponentName(context,CalendarWidget::class.java)).isEmpty()){lastSnapshot=null;return}
   val prefs=context.getSharedPreferences("calendar",Context.MODE_PRIVATE)
   val snapshot=Snapshot(LocalDate.now(PrayerCountdown.zone),prefs.getBoolean("west_bengal",true),prefs.getInt("panjika_city",0),if(prefs.getBoolean("panjika_use_prayer_geo",false))GeoPrayerStore.place(prefs)?.let{"${it.name}:${it.lat}:${it.lon}"} else null,prefs.getString("panjika_import","{}"),DisplayOptions.widget.map{prefs.getBoolean(it.first,true)},prefs.all.filterKeys{it.startsWith("widget_") || it.startsWith("prayer_") || it in setOf("calendar_mode","hijri_offset","ui_language")}.toSortedMap().entries.map{it.key to it.value})
   if(snapshot!=lastSnapshot){refresh(context);lastSnapshot=snapshot}
  }
  fun refresh(context:Context){val manager=AppWidgetManager.getInstance(context);val ids=manager.getAppWidgetIds(android.content.ComponentName(context,CalendarWidget::class.java));if(ids.isNotEmpty())CalendarWidget().onUpdate(context,manager,ids)} }
 override fun onAppWidgetOptionsChanged(context:Context,manager:AppWidgetManager,id:Int,newOptions:android.os.Bundle){onUpdate(context,manager,intArrayOf(id))}
 override fun onUpdate(context:Context, manager:AppWidgetManager, ids:IntArray){
  if(ids.isEmpty())return
  val d=LocalDate.now(PrayerCountdown.zone); val y=if(d.isBefore(LocalDate.of(d.year,4,14)))d.year-1 else d.year
  var days=java.time.temporal.ChronoUnit.DAYS.between(LocalDate.of(y,4,14),d).toInt();val lengths=listOf(31,31,31,31,31,31,30,30,30,30,if(java.time.Year.isLeap((y+1).toLong()))30 else 29,30);var m=0;while(m<11 && days>=lengths[m]){days-=lengths[m];m++}
  val names=listOf("বৈশাখ","জ্যৈষ্ঠ","আষাঢ়","শ্রাবণ","ভাদ্র","আশ্বিন","কার্তিক","অগ্রহায়ণ","পৌষ","মাঘ","ফাল্গুন","চৈত্র")
  fun bn(n:Int)=n.toString().map{ if(it in '0'..'9') "০১২৩৪৫৬৭৮৯"[it-'0'] else it }.joinToString("")
  val prefs=context.getSharedPreferences("calendar",Context.MODE_PRIVATE)
  val wb=prefs.getBoolean("west_bengal",true)
  val imported=runCatching{org.json.JSONObject(prefs.getString("panjika_import","{}") ?: "{}").optJSONObject(d.toString())?.optString("বাংলা তারিখ")}.getOrNull()
  val display=if(wb) imported?.takeIf{it.isNotBlank()} ?: BundledPanjika.entry(d)?.optString("বাংলা তারিখ") ?: "তথ্য নেই" else "${bn(days+1)} ${names[m]} ${bn(y-593)}"
  val city=if(prefs.getBoolean("panjika_use_prayer_geo",false))GeoPrayerStore.place(prefs)?.let{SolarTimes.City(it.name,it.lat,it.lon)} ?: SolarTimes.cities[0] else SolarTimes.cities[prefs.getInt("panjika_city",0).coerceIn(0,SolarTimes.cities.lastIndex)]
  val showTithi=prefs.getBoolean("widget_tithi",true);val showStar=prefs.getBoolean("widget_star",true);val showEnd=prefs.getBoolean("widget_end",true)
  val heights=ids.associateWith{manager.getAppWidgetOptions(it).getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,0)}
  val style=prefs.getInt("widget_style",0).coerceIn(0,3)
  val muslim=prefs.getString("calendar_mode", "")=="muslim"
  val english=prefs.getString("ui_language","bn")=="en"
  val now=java.time.ZonedDateTime.now(PrayerCountdown.zone)
  val target=if(style==3 && muslim) PrayerCountdown.next(now){GeoPrayerStore.text(prefs,it)} else null
  val hijri=if(muslim && (style==2 || style==3)) runCatching{val h=java.time.chrono.HijrahDate.from(d.plusDays(prefs.getInt("hijri_offset",0).toLong()));val months=if(english) listOf("Muharram","Safar","Rabi I","Rabi II","Jumada I","Jumada II","Rajab","Shaban","Ramadan","Shawwal","Dhul Qadah","Dhul Hijjah") else listOf("মহরম","সফর","রবিউল আউয়াল","রবিউস সানি","জমাদিউল আউয়াল","জমাদিউস সানি","রজব","শাবান","রমজান","শাওয়াল","জিলকদ","জিলহজ");val f=java.time.temporal.ChronoField.DAY_OF_MONTH;val y=h.get(java.time.temporal.ChronoField.YEAR);val day=h.get(f);"${if(english) day.toString() else bn(day)} ${months[h.get(java.time.temporal.ChronoField.MONTH_OF_YEAR)-1]} ${if(english) y.toString()+" AH" else bn(y)+" হিজরি"}"}.getOrDefault("") else ""
  val details=if(style==0 && ((showTithi && heights.values.any{it>=95}) || (showStar && heights.values.any{it>=165})))AstroPanjika.summary(d,city) else emptyList()
  val astro=details.firstOrNull{it.startsWith("তিথি:")} ?: "তিথির তথ্য নেই"
  val star=details.firstOrNull{it.startsWith("নক্ষত্র:")}.orEmpty()
  val end=if(style==0 && showEnd && heights.values.any{it>=165}) AstroPanjika.changeSummary(d,city).firstOrNull().orEmpty() else ""
  for(id in ids){val v=RemoteViews(context.packageName,R.layout.calendar_widget);v.setTextViewText(R.id.widget_date,display);v.setTextViewText(R.id.widget_sub,if(wb) (if(!imported.isNullOrBlank()) "পশ্চিমবঙ্গ • আমদানিকৃত • $d" else if(SolarCalendar.date(d)?.official==true) "পশ্চিমবঙ্গ • PAC • $d" else "পশ্চিমবঙ্গ • আনুমানিক • $d") else "বাংলাদেশ • $d");val lines=DisplayOptions.widgetLines(heights[id] ?: 0,showTithi,showStar,showEnd,"$astro • ${city.name} (আনু.)",star,end);v.setTextViewText(R.id.widget_astro,lines.joinToString("\n"));v.setViewVisibility(R.id.widget_astro,if(lines.isEmpty()) android.view.View.GONE else android.view.View.VISIBLE);val bg=if(prefs.getBoolean("widget_transparent",false)) R.drawable.widget_transparent else listOf(R.drawable.widget_background,R.drawable.widget_blue,R.drawable.widget_dark,R.drawable.widget_gold)[prefs.getInt("widget_color",0).coerceIn(0,3)];v.setInt(R.id.widget_root,"setBackgroundResource",bg);v.setTextViewTextSize(R.id.widget_date,android.util.TypedValue.COMPLEX_UNIT_SP,listOf(17f,21f,25f)[prefs.getInt("widget_text_size",1).coerceIn(0,2)]);if(style!=0){val sub=if(style==2 || style==3) listOf(d.toString(),hijri).filter{it.isNotBlank()}.joinToString(" • ") else d.toString();v.setTextViewText(R.id.widget_sub,sub);v.setViewVisibility(R.id.widget_astro,android.view.View.GONE)};if(style==3 && muslim){val name=target?.name?.let{if(english) mapOf("ফজর" to "Fajr","যোহর" to "Dhuhr","আসর" to "Asr","মাগরিব" to "Maghrib","ইশা" to "Isha")[it] ?: it else it};v.setTextViewText(R.id.widget_prayer,if(target!=null) "$name • ${target.at.toLocalTime()} IST" else if(english) "Prayer time unavailable" else "নামাজের সময় উপলব্ধ নয়");v.setViewVisibility(R.id.widget_prayer,android.view.View.VISIBLE);if(target!=null){v.setChronometer(R.id.widget_countdown,android.os.SystemClock.elapsedRealtime()+java.time.Duration.between(now,target.at).toMillis(),null,true);v.setBoolean(R.id.widget_countdown,"setCountDown",true);v.setViewVisibility(R.id.widget_countdown,android.view.View.VISIBLE)}else v.setViewVisibility(R.id.widget_countdown,android.view.View.GONE)}else{v.setViewVisibility(R.id.widget_prayer,android.view.View.GONE);v.setViewVisibility(R.id.widget_countdown,android.view.View.GONE)};v.setOnClickPendingIntent(R.id.widget_root,PendingIntent.getActivity(context,0,Intent(context,MainActivity::class.java).putExtra("open_panjika",style==0).putExtra("open_prayer",style==3 && muslim),PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT));manager.updateAppWidget(id,v)}
 }
}