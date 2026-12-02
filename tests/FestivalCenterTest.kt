package com.mrvisiontech.banglacalendar
fun main(){
 check(FestivalCenter.category(1,"স্বাধীনতা দিবস")==1)
 check(FestivalCenter.category(3,"ঈদুল ফিতর")==3)
 check(FestivalCenter.category(3,"দুর্গাপূজা")==2)
 check(FestivalCenter.category(3,"বড়দিন")==4)
 check(FestivalCenter.matches(5,3,"বড়দিন"))
 check(!FestivalCenter.matches(5,2,"মহাশিবরাত্রি"))
 check(FestivalCenter.matches(6,3,"ঈদুল ফিতর"))
 println("7 FestivalCenter checks passed")
}
