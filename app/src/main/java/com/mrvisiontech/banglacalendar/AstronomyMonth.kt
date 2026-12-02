package com.mrvisiontech.banglacalendar

import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToInt

/** Estimates for local IST dates, using existing offline models. */
object AstronomyMonth {
 data class Day(val date:LocalDate,val phase:MoonTimes.Phase?,val sunRise:Int?,val sunSet:Int?,val moonRise:Int?,val moonSet:Int?,val tithi:Int?){
  val daylight:Int? get()=if(sunRise!=null && sunSet!=null && sunSet>sunRise) sunSet-sunRise else null
  val night:Int? get()=daylight?.let{1440-it}
  val illumination:Int? get()=phase?.let{(it.illuminated*100).roundToInt()}
  val ekadashi:Boolean get()=tithi==10 || tithi==25
 }
 fun day(d:LocalDate,c:SolarTimes.City):Day {val m=MoonTimes.events(d,c);return Day(d,MoonTimes.phase(d),SolarTimes.sunriseMinutes(d,c),SolarTimes.sunsetMinutes(d,c),m?.rise,m?.set,AstroPanjika.indices(d,c)?.tithi)}
 private data class Key(val month:YearMonth,val city:SolarTimes.City)
 private val cache=object:LinkedHashMap<Key,List<Day>>(6,0.75f,true){override fun removeEldestEntry(eldest:MutableMap.MutableEntry<Key,List<Day>>?)=size>6}
 @Synchronized fun days(month:YearMonth,c:SolarTimes.City):List<Day> {if(month.year !in 2000..2050)return emptyList();return cache.getOrPut(Key(month,c)){(1..month.lengthOfMonth()).map{day(month.atDay(it),c)}}}
 fun nextTithi(start:LocalDate,c:SolarTimes.City,tithi:Int):LocalDate?=(0..40).asSequence().map{start.plusDays(it.toLong())}.firstOrNull{AstroPanjika.indices(it,c)?.tithi==tithi}
 fun clock(m:Int?,en:Boolean):String=if(m==null) "—" else if(en) String.format(java.util.Locale.ROOT,"%02d:%02d",m/60,m%60) else SolarTimes.clock(m)
}
