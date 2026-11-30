package com.mrvisiontech.banglacalendar
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import org.json.JSONObject
object BundledPanjika {
 private val starts=listOf("2026-04-15","2026-05-16","2026-06-16","2026-07-17","2026-08-18","2026-09-18","2026-10-18","2026-11-17","2026-12-16","2027-01-15","2027-02-14","2027-03-16").map{LocalDate.parse(it)}
 private val names=listOf("বৈশাখ","জ্যৈষ্ঠ","আষাঢ়","শ্রাবণ","ভাদ্র","আশ্বিন","কার্তিক","অগ্রহায়ণ","পৌষ","মাঘ","ফাল্গুন","চৈত্র")
 private fun bn(n:Int)=n.toString().map{"০১২৩৪৫৬৭৮৯"[it-'0']}.joinToString("")
 fun entry(d:LocalDate):JSONObject? {
  if(d.isBefore(starts.first()) || d.isAfter(LocalDate.of(2027,4,13))) return null
  val i=starts.indexOfLast{!d.isBefore(it)}
  return JSONObject().put("বাংলা তারিখ","${bn(ChronoUnit.DAYS.between(starts[i],d).toInt()+1)} ${names[i]} ১৪৩৩").put("উৎস","PAC Rashtriya Panchang 2026–27 • Bengal & Assam regional calendar").put("bundled",true)
 }
}
