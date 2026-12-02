package com.mrvisiontech.banglacalendar
import java.time.*
object PrayerUiMath {
 fun fraction(elapsed:Long,total:Long):Float=if(total<=0)0f else (elapsed.toDouble()/total).coerceIn(0.0,1.0).toFloat()
 fun extraTimes(previous:Map<String,LocalTime>,current:String?,date:LocalDate):Pair<LocalTime?,LocalTime?> {
  val fajr=PrayerCountdown.parse(current)["ফজর"]
  val sunset=previous["মাগরিব"]
  val start=sunset?.let{date.minusDays(1).atTime(it)}
  val end=fajr?.let{date.atTime(it)}
  val third=if(start!=null&&end!=null&&end.isAfter(start))end.minusSeconds(Duration.between(start,end).seconds/3).toLocalTime() else null
  val rise=current?.lineSequence()?.firstOrNull{it.substringBefore(':').trim()=="সূর্যোদয়"}?.substringAfter(':')?.trim()?.let{runCatching{LocalTime.parse(it)}.getOrNull()}
  return third to rise?.plusMinutes(20)
 }
}
