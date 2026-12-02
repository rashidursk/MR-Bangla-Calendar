package com.mrvisiontech.banglacalendar

object FestivalCenter {
 fun category(kind:Int,name:String):Int = when {
  kind==1 -> 1
  listOf("ঈদ","মহরম","শবে","ফাতেহা","রমজান","আশুরা","আরাফা","হজ").any{name.contains(it)} -> 3
  listOf("পূজা","পূজার","দোল","হোলি","রামনবমী","রথযাত্রা","রাখি","জন্মাষ্টমী","মহালয়া","ভাইফোঁটা","ভ্রাতৃদ্বিতীয়া","মহাশিবরাত্রি").any{name.contains(it)} -> 2
  else -> 4
 }
 fun matches(filter:Int,kind:Int,name:String):Boolean = when(filter){0->true;1,2,3,4->category(kind,name)==filter;5->kind==1||kind==3;6->WbHolidays.festival(name);else->false}
}
