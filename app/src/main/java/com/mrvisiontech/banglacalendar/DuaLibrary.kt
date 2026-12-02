package com.mrvisiontech.banglacalendar
object DuaLibrary {
 data class Dua(val id:String,val category:String,val arabic:String,val bn:String,val en:String,val pronunciation:String)
 val entries=listOf(
 Dua("2:201","general",IslamicTools.duas[0][0],IslamicTools.duas[0][1],IslamicTools.duas[0][2],"রব্বানা আতিনা ফিদ্দুনিয়া হাসানাতাও ওয়া ফিল আখিরাতি হাসানাতাও ওয়া কিনা আজাবান নার"),
 Dua("20:114","knowledge",IslamicTools.duas[1][0],IslamicTools.duas[1][1],IslamicTools.duas[1][2],"রব্বি জিদনি ইলমা"),
 Dua("20:25","knowledge",IslamicTools.duas[2][0],IslamicTools.duas[2][1],IslamicTools.duas[2][2],"রব্বিশরাহ লি সদরি"),
 Dua("21:87","forgiveness","لَا إِلَٰهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ","আপনি ছাড়া কোনো উপাস্য নেই। আপনি পবিত্র। নিশ্চয়ই আমি জালিমদের অন্তর্ভুক্ত ছিলাম।","There is no deity except You; glory be to You. Indeed, I was among the wrongdoers.","লা ইলাহা ইল্লা আনতা সুবহানাকা ইন্নি কুনতু মিনাজ জালিমিন"),
 Dua("23:118","forgiveness","رَبِّ اغْفِرْ وَارْحَمْ وَأَنْتَ خَيْرُ الرَّاحِمِينَ","হে আমার রব, ক্ষমা করুন ও দয়া করুন; আপনি সর্বোত্তম দয়ালু।","My Lord, forgive and have mercy; You are the best of the merciful.","রব্বিগফির ওয়ারহাম ওয়া আনতা খাইরুর রাহিমিন"),
 Dua("17:24","family","رَبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا","হে আমার রব, তাদের প্রতি দয়া করুন, যেমন তারা শৈশবে আমাকে লালন করেছেন।","My Lord, have mercy on them as they raised me when I was small.","রব্বির হামহুমা কামা রব্বায়ানি সাগিরা"),
 Dua("25:74","family","رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا","হে আমাদের রব, আমাদের স্ত্রী ও সন্তানদের আমাদের চোখের প্রশান্তি করুন এবং আমাদের মুত্তাকিদের নেতা করুন।","Our Lord, grant us comfort of eyes from our spouses and offspring and make us leaders of the righteous.","রব্বানা হাব লানা মিন আজওয়াজিনা ওয়া জুররিয়্যাতিনা কুররাতা আইয়ুনিও ওয়াজআলনা লিল মুত্তাকিনা ইমামা"),
 Dua("3:8","general","رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِنْ لَدُنْكَ رَحْمَةً إِنَّكَ أَنْتَ الْوَهَّابُ","হে আমাদের রব, হিদায়াত দেওয়ার পর আমাদের অন্তর বক্র করবেন না এবং আপনার পক্ষ থেকে রহমত দান করুন। নিশ্চয়ই আপনি মহাদাতা।","Our Lord, do not let our hearts deviate after You have guided us, and grant us mercy from Yourself. Indeed, You are the Bestower.","রব্বানা লা তুজিগ কুলুবানা বা'দা ইজ হাদাইতানা ওয়াহাব লানা মিল লাদুনকা রহমাহ, ইন্নাকা আনতাল ওয়াহহাব")
 )
 fun search(query:String,category:String="all",favorites:Set<String> = emptySet()):List<Dua> {val q=query.trim();return entries.filter{(category=="all"||category==it.category||category=="favorites"&&it.id in favorites)&&listOf(it.id,it.arabic,it.bn,it.en,it.pronunciation).any{s->s.contains(q,ignoreCase=true)}}}
}
