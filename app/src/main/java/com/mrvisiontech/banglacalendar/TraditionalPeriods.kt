package com.mrvisiontech.banglacalendar

import java.time.LocalDate
import kotlin.math.roundToInt

/** Weekday eighths: https://cs.rkmvu.ac.in/~tamal/jyotisha/barbela.html
 * Uses existing upper-limb sunrise/sunset, unlike the cited panjika's solar-centre convention.
 * Traditional time bands, not certified auspicious dates.
 */
object TraditionalPeriods {
 data class Band(val name:String,val start:Int,val end:Int)
 private val dayParts=listOf(intArrayOf(2,7),intArrayOf(2,6),intArrayOf(3,5),intArrayOf(7,8),intArrayOf(3,4),intArrayOf(1,6,8),intArrayOf(4,5))
 private val nightParts=listOf(intArrayOf(4),intArrayOf(2),intArrayOf(7),intArrayOf(5),intArrayOf(3),intArrayOf(1,8),intArrayOf(6))
 fun bands(date:LocalDate,city:SolarTimes.City):List<Band> {
  if(date.year !in 2000..2050)return emptyList()
  val rise=SolarTimes.sunriseMinutes(date,city) ?: return emptyList()
  val set=SolarTimes.sunsetMinutes(date,city) ?: return emptyList()
  val next=(SolarTimes.sunriseMinutes(date.plusDays(1),city) ?: return emptyList())+1440
  if(set<=rise || next<=set)return emptyList()
  val index=date.dayOfWeek.value-1
  fun part(name:String,from:Int,to:Int,n:Int):Band {
   val step=(to-from)/8.0
   return Band(name,(from+(n-1)*step).roundToInt(),(from+n*step).roundToInt())
  }
  return dayParts[index].map{part("বারবেলা / কালবেলা",rise,set,it)}+nightParts[index].map{part("কালরাত্রি",set,next,it)}
 }
 private fun clock(minute:Int)=SolarTimes.clock(minute)+if(minute>=1440) " (পরের দিন)" else ""
 fun summary(date:LocalDate,city:SolarTimes.City)=bands(date,city).map{"${it.name}: ${clock(it.start)} – ${clock(it.end)}"}
}
