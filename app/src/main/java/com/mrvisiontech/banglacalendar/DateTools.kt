package com.mrvisiontech.banglacalendar
import java.time.LocalDate
import java.time.YearMonth
object DateTools {
 fun normalize(s:String)=s.map{if(it in '০'..'৯') ('0'+(it-'০')) else it}.joinToString("")
 fun parse(s:String):LocalDate?=runCatching{LocalDate.parse(normalize(s.trim()))}.getOrNull()?.takeIf{it.year in 1900..2100}
 fun matches(s:String,q:String)=q.isNotBlank() && normalize(s).contains(normalize(q.trim()),true)
 fun nextBirthday(birth:LocalDate,today:LocalDate):LocalDate {
  fun at(y:Int)=YearMonth.of(y,birth.monthValue).let{it.atDay(birth.dayOfMonth.coerceAtMost(it.lengthOfMonth()))}
  val d=at(today.year);return if(d>=today)d else at(today.year+1)
 }
 fun fromHijri(day:Int,month:Int,year:Int,offset:Int):LocalDate?=runCatching{LocalDate.from(java.time.chrono.HijrahDate.of(year,month,day)).minusDays(offset.toLong())}.getOrNull()?.takeIf{it.year in 1900..2100}
 fun fromBengali(day:Int,month:Int,year:Int,west:Boolean):LocalDate? {
  if(day !in 1..32 || month !in 1..12 || year !in 1306..1507)return null
  val start=LocalDate.of(year+593,4,1)
  return (0L..395L).asSequence().map{start.plusDays(it)}.filter{it.year in 1900..2100}.firstOrNull{BengaliAnnual.date(it,west)?.let{b->b.day==day && b.month==month-1 && b.year==year}==true}
 }
}
