package com.mrvisiontech.banglacalendar
import kotlin.math.*
object IslamicTools {
 fun delta(target:Double,heading:Double)=((target-heading+180)%360+360)%360-180
 fun distance(lat:Double,lon:Double):Double {val a=Math.toRadians(lat);val b=Math.toRadians(21.4225);val dl=Math.toRadians(39.8262-lon);val h=sin((b-a)/2).pow(2)+cos(a)*cos(b)*sin(dl/2).pow(2);return 6371.0088*2*asin(sqrt(h.coerceIn(0.0,1.0)))}
 fun increment(n:Int)=if(n>=Int.MAX_VALUE) Int.MAX_VALUE else n.coerceAtLeast(0)+1
 val duas=listOf(
 listOf("رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ","হে আমাদের রব, দুনিয়া ও আখিরাতে কল্যাণ দিন এবং আগুনের শাস্তি থেকে রক্ষা করুন।","Our Lord, grant us good in this world and the Hereafter, and protect us from the punishment of the Fire.","Quran 2:201"),
 listOf("رَبِّ زِدْنِي عِلْمًا","হে আমার রব, আমার জ্ঞান বৃদ্ধি করুন।","My Lord, increase me in knowledge.","Quran 20:114"),
 listOf("رَبِّ اشْرَحْ لِي صَدْرِي","হে আমার রব, আমার বক্ষ প্রশস্ত করুন।","My Lord, expand my breast for me.","Quran 20:25"))
}
