package com.mrvisiontech.banglacalendar

import java.time.LocalDate
import kotlin.math.*

/** Approximate NOAA-style solar calculation for Kolkata, fixed IST. */
object SolarTimes {
 private fun rad(x:Double)=Math.toRadians(x)
 private fun deg(x:Double)=Math.toDegrees(x)
 private fun norm(x:Double,m:Double)=((x%m)+m)%m
 private fun time(d:LocalDate,rise:Boolean):String {
  val lat=22.5726; val lon=88.3639; val lh=lon/15
  val t=d.dayOfYear+((if(rise)6.0 else 18.0)-lh)/24
  val m=0.9856*t-3.289
  val l=norm(m+1.916*sin(rad(m))+0.020*sin(rad(2*m))+282.634,360.0)
  var ra=norm(deg(atan(0.91764*tan(rad(l)))),360.0)
  ra=(ra+floor(l/90)*90-floor(ra/90)*90)/15
  val sd=0.39782*sin(rad(l)); val cd=cos(asin(sd))
  val ch=(cos(rad(90.833))-sd*sin(rad(lat)))/(cd*cos(rad(lat)))
  if(ch !in -1.0..1.0)return "—"
  val h=(if(rise)360-deg(acos(ch)) else deg(acos(ch)))/15
  val minutes=(norm(h+ra-0.06571*t-6.622-lh+5.5,24.0)*60).roundToInt()%1440
  return String.format(java.util.Locale.US,"%02d:%02d",minutes/60,minutes%60).map{if(it in '0'..'9') "০১২৩৪৫৬৭৮৯"[it-'0'] else it}.joinToString("")
 }
 fun summary(d:LocalDate)="সূর্যোদয়: ${time(d,true)}\nসূর্যাস্ত: ${time(d,false)}"
}
