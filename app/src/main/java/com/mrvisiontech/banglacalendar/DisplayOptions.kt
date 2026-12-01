package com.mrvisiontech.banglacalendar

object DisplayOptions {
 val home=listOf("home_hijri" to "হিজরি তারিখ", "home_tithi" to "আজকের তিথি", "home_quick" to "প্রয়োজনীয় পরিষেবা", "home_prayer" to "নামাজের লাইভ কাউন্টডাউন", "home_festivals" to "আসন্ন উৎসব", "home_personal" to "জন্মদিন ও বার্ষিকী")
 val widget=listOf("widget_tithi" to "তিথি ও শহর", "widget_star" to "নক্ষত্র (বড় উইজেট)", "widget_end" to "তিথি শেষের সময় (বড় উইজেট)")
 fun matches(value:String,query:String):Boolean {val q=query.trim();return q.isNotEmpty() && value.contains(q,ignoreCase=true)}
 fun widgetLines(height:Int,tithi:Boolean,star:Boolean,end:Boolean,astro:String,nakshatra:String,transition:String):List<String> = if(height<95) emptyList() else listOf(if(tithi)astro else "",if(height>=165 && star)nakshatra else "",if(height>=165 && end)transition else "").filter{it.isNotBlank()}
}
