package com.mrvisiontech.banglacalendar

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/** Independent approximate Bengal solar calendar. Civil day after sidereal ingress.
 * Official PAC 2026–27 month starts take priority; other dates are estimates.
 * Not a certified almanac; boundary times and dates may differ from printed panjikas.
 */
object SolarCalendar {
 val names=listOf("বৈশাখ","জ্যৈষ্ঠ","আষাঢ়","শ্রাবণ","ভাদ্র","আশ্বিন","কার্তিক","অগ্রহায়ণ","পৌষ","মাঘ","ফাল্গুন","চৈত্র")
 val signs=listOf("মেষ","বৃষ","মিথুন","কর্কট","সিংহ","কন্যা","তুলা","বৃশ্চিক","ধনু","মকর","কুম্ভ","মীন")
 private val pac=listOf("2026-04-15","2026-05-16","2026-06-16","2026-07-17","2026-08-18","2026-09-18","2026-10-18","2026-11-17","2026-12-16","2027-01-15","2027-02-14","2027-03-16").map{LocalDate.parse(it)}
 data class Ingress(val date:LocalDate,val minute:Int,val sign:Int)
 data class Start(val date:LocalDate,val month:Int,val year:Int)
 data class BengaliDate(val day:Int,val month:Int,val year:Int,val official:Boolean) {
  override fun toString()="${bn(day)} ${names[month]} ${bn(year)}"
 }
 private fun bn(n:Int)=n.toString().map{"০১২৩৪৫৬৭৮৯"[it-'0']}.joinToString("")
 private fun sign(d:LocalDate,m:Double)=(AstroPanjika.solarLongitude(d,m)/30).toInt()
 private val ingressCache=object:LinkedHashMap<YearMonth,Ingress>(48,0.75f,true){override fun removeEldestEntry(eldest:MutableMap.MutableEntry<YearMonth,Ingress>?)=size>48}
 @Synchronized fun ingress(ym:YearMonth):Ingress? {
  if(ym.year !in 1999..2051)return null
  ingressCache[ym]?.let{return it}
  for(day in 1..ym.lengthOfMonth()){
   val d=ym.atDay(day);val initial=sign(d,0.0);val final=sign(d,1440.0)
   if(initial!=final){var lo=0;var hi=1440
    while(hi-lo>1){val mid=(lo+hi)/2;if(sign(d,mid.toDouble())==initial)lo=mid else hi=mid}
    // Round down to minute of ingress so civil day assignment does not roll over.
    return Ingress(d,lo,final).also{ingressCache[ym]=it}
   }
  }
  return null
 }
 private val startCache=object:LinkedHashMap<YearMonth,Start>(48,0.75f,true){override fun removeEldestEntry(eldest:MutableMap.MutableEntry<YearMonth,Start>?)=size>48}
 @Synchronized private fun start(ym:YearMonth):Start? {
  startCache[ym]?.let{return it}
  val ing=ingress(ym) ?: return null
  val month=(ym.monthValue+8)%12
  val year=ym.year-(if(ym.monthValue>=4)593 else 594)
  val official=pac.firstOrNull{YearMonth.from(it)==ym}
  return Start(official ?: ing.date.plusDays(1),month,year).also{startCache[ym]=it}
 }
 fun date(d:LocalDate):BengaliDate? {
  if(d.year !in 2000..2050)return null
  val ym=YearMonth.from(d)
  val current=start(ym) ?: return null
  val st=if(d>=current.date)current else start(ym.minusMonths(1)) ?: return null
  val day=ChronoUnit.DAYS.between(st.date,d).toInt()+1
  return BengaliDate(day,st.month,st.year,d>=pac.first() && d<=LocalDate.of(2027,4,13))
 }
 fun summary(d:LocalDate,city:SolarTimes.City):List<String> {
  if(d.year !in 2000..2050)return listOf("গণনার সীমা: ২০০০–২০৫০")
  val rise=SolarTimes.sunriseMinutes(d,city) ?: return emptyList()
  val rashi=sign(d,rise.toDouble())
  val ym=YearMonth.from(d)
  val next=listOfNotNull(ingress(ym),ingress(ym.plusMonths(1))).firstOrNull{it.date>=d}
  val info=next?.let{"${it.date} • ${SolarTimes.clock(it.minute)} IST • ${signs[it.sign]} সংক্রান্তি"} ?: "—"
  return listOf("সূর্যরাশি (সূর্যোদয়): ${signs[rashi]}","পরবর্তী / আজকের সংক্রান্তি: $info","আনুমানিক সৌর গণনা; শুভমুহূর্ত নয়।")
 }
}
