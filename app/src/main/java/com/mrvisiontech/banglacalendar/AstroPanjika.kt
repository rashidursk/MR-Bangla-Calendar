package com.mrvisiontech.banglacalendar

import java.time.LocalDate
import kotlin.math.*

/** Independent low-precision geocentric Sun/Moon model, approximate Lahiri ayanamsa.
 * Reference: Paul Schlyter, https://stjarnhimlen.se/comp/ppcomp.html (orbital elements and perturbations).
 * Civil date at approximate selected-city sunrise (IST); not a certified religious almanac.
 */
object AstroPanjika {
 private fun norm(x:Double)=((x%360)+360)%360
 private fun s(x:Double)=sin(Math.toRadians(x))
 private fun c(x:Double)=cos(Math.toRadians(x))
 private fun anomaly(m:Double,e:Double):Double {
  val mr=Math.toRadians(norm(m)); var a=mr
  repeat(6){a-=(a-e*sin(a)-mr)/(1-e*cos(a))}
  return Math.toDegrees(atan2(sqrt(1-e*e)*sin(a),cos(a)-e))
 }
 /** Approximate sidereal solar longitude, IST minute of civil date. */
 fun solarLongitude(date:LocalDate,mins:Double):Double {
  val d=date.toEpochDay()-LocalDate.of(1999,12,31).toEpochDay()+(mins-330)/1440.0+69.0/86400
  val ms=norm(356.0470+0.9856002585*d)
  val ws=norm(282.9404+4.70935e-5*d)
  val sun=norm(anomaly(ms,0.016709-1.151e-9*d)+ws)
  val ayan=23.85709+(d-1.5)*50.29/(365.25*3600.0)
  return norm(sun-ayan)
 }
 data class Day(val tithi:Int,val nakshatra:Int,val yoga:Int,val karana:Int,val rashi:Int)
 fun indices(date:LocalDate,city:SolarTimes.City=SolarTimes.cities[0]):Day? {
  if(date.year !in 2000..2050)return null
  val mins=SolarTimes.sunriseMinutes(date,city) ?: return null
  return atMinute(date,mins.toDouble())
 }
 private fun atMinute(date:LocalDate,mins:Double):Day {
  // Day zero is 1999-12-31 00:00 UTC; approximate TT correction.
  val d=date.toEpochDay()-LocalDate.of(1999,12,31).toEpochDay()+(mins-330)/1440.0+69.0/86400
  val ms=norm(356.0470+0.9856002585*d)
  val ws=norm(282.9404+4.70935e-5*d)
  val ls=norm(ms+ws)
  val sun=norm(anomaly(ms,0.016709-1.151e-9*d)+ws)
  val node=norm(125.1228-0.0529538083*d)
  val wm=norm(318.0634+0.1643573223*d)
  val mm=norm(115.3654+13.0649929509*d)
  val lm=norm(node+wm+mm)
  val elong=norm(lm-ls); val f=norm(lm-node)
  val u=anomaly(mm,0.054900)+wm
  val lunarBase=node+Math.toDegrees(atan2(s(u)*c(5.1454),c(u)))
  val moon=norm(lunarBase-1.274*s(mm-2*elong)+0.658*s(2*elong)-0.186*s(ms)-0.059*s(2*mm-2*elong)-0.057*s(mm-2*elong+ms)+0.053*s(mm+2*elong)+0.046*s(2*elong-ms)+0.041*s(mm-ms)-0.035*s(elong)-0.031*s(mm+ms)-0.015*s(2*f-2*elong)+0.011*s(mm-4*elong))
  val ayan=23.85709+(d-1.5)*50.29/(365.25*3600.0)
  val moonSid=norm(moon-ayan); val sunSid=norm(sun-ayan)
  val phase=norm(moon-sun)
  return Day((phase/12).toInt(),(moonSid*27/360).toInt(),(norm(moonSid+sunSid)*27/360).toInt(),(phase/6).toInt(),(moonSid/30).toInt())
 }
 /** Compact calendar cell label; full names remain on the selected-day card. */
 fun tithiShort(date:LocalDate,city:SolarTimes.City):String {
  val t=indices(date,city)?.tithi ?: return "—"
  if(t==14)return "পূ"
  if(t==29)return "অ"
  val day=(t%15+1).toString().map{"০১২৩৪৫৬৭৮৯"[it-'0']}.joinToString("")
  return (if(t<15) "শু" else "কৃ")+day
 }
 private val tithis=listOf("প্রতিপদ","দ্বিতীয়া","তৃতীয়া","চতুর্থী","পঞ্চমী","ষষ্ঠী","সপ্তমী","অষ্টমী","নবমী","দশমী","একাদশী","দ্বাদশী","ত্রয়োদশী","চতুর্দশী")
 private val stars=listOf("অশ্বিনী","ভরণী","কৃত্তিকা","রোহিণী","মৃগশিরা","আর্দ্রা","পুনর্বসু","পুষ্যা","অশ্লেষা","মঘা","পূর্বফাল্গুনী","উত্তরফাল্গুনী","হস্তা","চিত্রা","স্বাতী","বিশাখা","অনুরাধা","জ্যেষ্ঠা","মূলা","পূর্বাষাঢ়া","উত্তরাষাঢ়া","শ্রবণা","ধনিষ্ঠা","শতভিষা","পূর্বভাদ্রপদ","উত্তরভাদ্রপদ","রেবতী")
 private val yogas=listOf("বিষ্কম্ভ","প্রীতি","আয়ুষ্মান","সৌভাগ্য","শোভন","অতিগণ্ড","সুকর্মা","ধৃতি","শূল","গণ্ড","বৃদ্ধি","ধ্রুব","ব্যাঘাত","হর্ষণ","বজ্র","সিদ্ধি","ব্যতীপাত","বরীয়ান","পরিঘ","শিব","সিদ্ধ","সাধ্য","শুভ","শুক্ল","ব্রহ্ম","ইন্দ্র","বৈধৃতি")
 private val repeating=listOf("বব","বালব","কৌলব","তৈতিল","গর","বণিজ","বিষ্টি")
 private val rashis=listOf("মেষ","বৃষ","মিথুন","কর্কট","সিংহ","কন্যা","তুলা","বৃশ্চিক","ধনু","মকর","কুম্ভ","মীন")
 fun summary(date:LocalDate,city:SolarTimes.City=SolarTimes.cities[0]):List<String> {
  val p=indices(date,city) ?: return listOf("গণনার সীমা: ২০০০–২০৫০ সাল")
  val t=when(p.tithi){14->"পূর্ণিমা";29->"অমাবস্যা";else->tithis[p.tithi%15]}
  val k=when(p.karana){0->"কিংস্তুঘ্ন";57->"শকুনি";58->"চতুষ্পদ";59->"নাগ";else->repeating[(p.karana-1)%7]}
  return listOf("পক্ষ: ${if(p.tithi<15) "শুক্ল" else "কৃষ্ণ"}","তিথি: $t","নক্ষত্র: ${stars[p.nakshatra]}","যোগ: ${yogas[p.yoga]}","করণ: $k","চন্দ্ররাশি: ${rashis[p.rashi]}")
 }
 /** First change of the sunrise value, searching up to 48h after sunrise. */
 data class Change(val name:String,val minute:Int?)
 fun changes(date:LocalDate,city:SolarTimes.City):List<Change> {
  val first=indices(date,city) ?: return emptyList()
  val start=SolarTimes.sunriseMinutes(date,city) ?: return emptyList()
  val fields=listOf<Pair<String,(Day)->Int>>("তিথি" to {it.tithi},"নক্ষত্র" to {it.nakshatra},"যোগ" to {it.yoga},"করণ" to {it.karana})
  return fields.map{(name,field)->
   val initial=field(first);var lo=start;var hi=start+5
   while(hi<=start+2880 && field(atMinute(date,hi.toDouble()))==initial){lo=hi;hi+=5}
   if(hi>start+2880) Change(name,null) else {
    while(hi-lo>1){val mid=(hi+lo)/2;if(field(atMinute(date,mid.toDouble()))==initial)lo=mid else hi=mid}
    Change(name,hi)
   }
  }
 }
 /** Beginning of the tithi present at local sunrise, in IST minutes relative to date. */
 fun tithiStart(date:LocalDate,city:SolarTimes.City):Int? {
  val initial=indices(date,city)?.tithi ?: return null
  val rise=SolarTimes.sunriseMinutes(date,city) ?: return null
  var hi=rise;var lo=hi-5
  while(lo>=rise-2880 && atMinute(date,lo.toDouble()).tithi==initial){hi=lo;lo-=5}
  if(lo<rise-2880)return null
  while(hi-lo>1){val mid=(hi+lo)/2;if(atMinute(date,mid.toDouble()).tithi==initial)hi=mid else lo=mid}
  return hi
 }
 fun changeSummary(date:LocalDate,city:SolarTimes.City):List<String> = changes(date,city).map{c->
  val minute=c.minute
  val whenText=if(minute==null) "৪৮ ঘণ্টার মধ্যে পাওয়া যায়নি" else {
   val day=minute/1440;val suffix=when(day){0->"";1->" (পরের দিন)";else->" ($day দিন পরে)"}
   SolarTimes.clock(minute)+suffix
  }
  "${c.name} শেষ: $whenText"
 }
 /** Sunrise tithi list only; not a fasting or festival observance calendar. */
 fun lunarDays(year:Int,city:SolarTimes.City):List<Pair<LocalDate,String>> {
  if(year !in 2000..2050)return emptyList()
  val start=LocalDate.of(year,1,1)
  return (0 until start.lengthOfYear()).mapNotNull{i->val d=start.plusDays(i.toLong());val t=indices(d,city)?.tithi
   val name=when(t){10->"শুক্ল একাদশী";25->"কৃষ্ণ একাদশী";14->"পূর্ণিমা";29->"অমাবস্যা";else->null}
   name?.let{d to it}
  }
 }
}
