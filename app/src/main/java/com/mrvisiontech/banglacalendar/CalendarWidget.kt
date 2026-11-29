package com.mrvisiontech.banglacalendar
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.LocalDate
class CalendarWidget: AppWidgetProvider(){
 override fun onUpdate(context:Context, manager:AppWidgetManager, ids:IntArray){
  val d=LocalDate.now(); val y=if(d.isBefore(LocalDate.of(d.year,4,14)))d.year-1 else d.year
  var days=java.time.temporal.ChronoUnit.DAYS.between(LocalDate.of(y,4,14),d).toInt();val lengths=listOf(31,31,31,31,31,31,30,30,30,30,if(java.time.Year.isLeap((y+1).toLong()))30 else 29,30);var m=0;while(m<11 && days>=lengths[m]){days-=lengths[m];m++}
  val names=listOf("বৈশাখ","জ্যৈষ্ঠ","আষাঢ়","শ্রাবণ","ভাদ্র","আশ্বিন","কার্তিক","অগ্রহায়ণ","পৌষ","মাঘ","ফাল্গুন","চৈত্র")
  fun bn(n:Int)=n.toString().map{ "০১২৩৪৫৬৭৮৯"[it-'0'] }.joinToString("")
  for(id in ids){val v=RemoteViews(context.packageName,R.layout.calendar_widget);v.setTextViewText(R.id.widget_date,"${bn(days+1)} ${names[m]} ${bn(y-593)}");v.setTextViewText(R.id.widget_sub,"বাংলাদেশ • $d");v.setOnClickPendingIntent(R.id.widget_root,PendingIntent.getActivity(context,0,Intent(context,MainActivity::class.java),PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT));manager.updateAppWidget(id,v)}
 }
}