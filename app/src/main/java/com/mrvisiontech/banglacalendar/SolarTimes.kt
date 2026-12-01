package com.mrvisiontech.banglacalendar

import java.time.LocalDate
import kotlin.math.*

/** Approximate NOAA-style solar calculation for selected Indian city, fixed IST. */
object SolarTimes {
 private fun rad(x:Double)=Math.toRadians(x)
 private fun deg(x:Double)=Math.toDegrees(x)
 private fun norm(x:Double,m:Double)=((x%m)+m)%m
 data class City(val name:String,val lat:Double,val lon:Double)
 val cities=listOf(City("কলকাতা",22.5726,88.3639),City("বর্ধমান",23.2324,87.8615),City("আসানসোল",23.6739,86.9524),City("দুর্গাপুর",23.5204,87.3119),City("শিলিগুড়ি",26.7271,88.3953),City("সিউড়ি",23.9081,87.5277),City("মালদা",25.0108,88.1411),City("বহরমপুর",24.0988,88.2679),City("মেদিনীপুর",22.425,87.319),City("কোচবিহার",26.3242,89.451))
 private fun minutes(d:LocalDate,rise:Boolean,city:City):Int? {
  val lat=city.lat; val lon=city.lon; val lh=lon/15
  val t=d.dayOfYear+((if(rise)6.0 else 18.0)-lh)/24
  val m=0.9856*t-3.289
  val l=norm(m+1.916*sin(rad(m))+0.020*sin(rad(2*m))+282.634,360.0)
  var ra=norm(deg(atan(0.91764*tan(rad(l)))),360.0)
  ra=(ra+floor(l/90)*90-floor(ra/90)*90)/15
  val sd=0.39782*sin(rad(l)); val cd=cos(asin(sd))
  val ch=(cos(rad(90.833))-sd*sin(rad(lat)))/(cd*cos(rad(lat)))
  if(ch !in -1.0..1.0)return null
  val h=(if(rise)360-deg(acos(ch)) else deg(acos(ch)))/15
  val minutes=(norm(h+ra-0.06571*t-6.622-lh+5.5,24.0)*60).roundToInt()%1440
  return minutes
 }
 fun sunriseMinutes(d:LocalDate,city:City=cities[0]):Int? = minutes(d,true,city)
 fun sunsetMinutes(d:LocalDate,city:City=cities[0]):Int? = minutes(d,false,city)
 fun clock(minutes:Int):String {
  val m=Math.floorMod(minutes,1440)
  return String.format(java.util.Locale.US,"%02d:%02d",m/60,m%60).map{if(it in '0'..'9') "০১২৩৪৫৬৭৮৯"[it-'0'] else it}.joinToString("")
 }
 fun summary(d:LocalDate,city:City=cities[0])="সূর্যোদয়: ${sunriseMinutes(d,city)?.let{clock(it)} ?: "—"}\nসূর্যাস্ত: ${sunsetMinutes(d,city)?.let{clock(it)} ?: "—"}"
 fun daylightPeriods(d:LocalDate,city:City):List<String> {
  val rise=sunriseMinutes(d,city) ?: return emptyList()
  val set=sunsetMinutes(d,city) ?: return emptyList()
  if(set<=rise)return emptyList()
  val span=(set-rise)/8.0
  val i=d.dayOfWeek.value-1
  val parts=listOf("রাহুকাল" to intArrayOf(2,7,5,6,4,3,8),"যমগণ্ড" to intArrayOf(4,3,2,1,7,6,5),"গুলিককাল" to intArrayOf(6,5,4,3,2,1,7))
  return parts.map{(name,arr)->val n=arr[i]; "$name: ${clock((rise+(n-1)*span).roundToInt())} – ${clock((rise+n*span).roundToInt())}"}
 }
}
