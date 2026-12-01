package com.mrvisiontech.banglacalendar
import java.time.LocalDate
import org.json.JSONObject
object BundledPanjika {
 fun entry(d:LocalDate):JSONObject? {
  val date=SolarCalendar.date(d) ?: return null
  return JSONObject().put("বাংলা তারিখ",date.toString()).put("উৎস",if(date.official) "PAC Rashtriya Panchang 2026–27 • Bengal & Assam regional calendar" else "MR স্বাধীন আনুমানিক সৌর গণনা • সরকারি পঞ্জিকা নয়").put("bundled",true).put("estimated",!date.official)
 }
}
