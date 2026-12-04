package com.mrvisiontech.banglacalendar

import java.time.LocalDate
import java.time.Year
import java.time.temporal.ChronoUnit

/** Built-in calendar recurrence, independent of imported date overrides. */
object BengaliAnnual {
 data class Day(val day:Int,val month:Int,val year:Int)
 data class Event(val title:String,val kind:String,val west:Boolean,val day:Int,val month:Int,val start:LocalDate){
  fun matches(date:LocalDate):Boolean = date>=start && BengaliAnnual.date(date,west)?.let{it.day==day && it.month==month}==true
  fun next(from:LocalDate):LocalDate? {
   var d=maxOf(from,start)
   // A missing day (e.g. a leap day) is skipped, never moved to another Bengali day.
   while(d.year<=2050) {if(matches(d))return d;d=d.plusDays(1)}
   return null
  }
  fun encode()=listOf(if(west) "WB" else "BD",day.toString(),month.toString(),start.toString(),kind,title).joinToString("|")
 }
 fun decode(raw:String):Event?=runCatching {
  val p=raw.split('|',limit=6);require(p.size==6 && p[0] in listOf("WB","BD"));val day=p[1].toInt();val month=p[2].toInt();val start=LocalDate.parse(p[3]);require(day in 1..32 && month in 0..11 && p[4] in listOf("জন্মদিন","বার্ষিকী","অন্যান্য") && p[5].isNotBlank() && p[5].length<=160);require(date(start,p[0]=="WB")?.let{it.day==day && it.month==month}==true);Event(p[5],p[4],p[0]=="WB",day,month,start)
 }.getOrNull()
 fun date(d:LocalDate,west:Boolean):Day? {
  if(d.year !in 1900..2100)return null
  if(west)return SolarCalendar.date(d)?.let{Day(it.day,it.month,it.year)}
  val year=if(d<LocalDate.of(d.year,4,14))d.year-1 else d.year
  var offset=ChronoUnit.DAYS.between(LocalDate.of(year,4,14),d).toInt()
  val lengths=listOf(31,31,31,31,31,31,30,30,30,30,if(Year.isLeap((year+1).toLong()))30 else 29,30)
  var m=0;while(m<11 && offset>=lengths[m]){offset-=lengths[m];m++}
  return Day(offset+1,m,year-593)
 }
 fun create(title:String,kind:String,west:Boolean,start:LocalDate):Event?=date(start,west)?.let{decode(Event(title.trim(),kind,west,it.day,it.month,start).encode())}
}
