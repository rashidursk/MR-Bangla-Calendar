package com.mrvisiontech.banglacalendar
object HomeFestivalText {
 private val names=mapOf("বড়দিন" to "Christmas Day", "ইংরেজি নববর্ষ" to "New Year's Day", "স্বামী বিবেকানন্দের জন্মদিন" to "Swami Vivekananda Jayanti", "নেতাজির জন্মদিন" to "Netaji Jayanti", "প্রজাতন্ত্র দিবস" to "Republic Day", "ড. বি. আর. আম্বেদকরের জন্মদিন" to "Dr. B. R. Ambedkar Jayanti", "মে দিবস" to "May Day")
 fun english(name:String):String {
  val base=name.substringBefore(" (")
  val translated=names[base] ?: UiLanguage.translate(base)
  return translated+if(name.contains("স্থির বিশেষ দিন; সরকারি ছুটি যাচাই হয়নি")) " (Fixed special day; official holiday not verified)" else name.removePrefix(base)
 }
}
