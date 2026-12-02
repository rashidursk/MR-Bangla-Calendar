package com.mrvisiontech.banglacalendar
import java.time.*
fun main(){
 check(PrayerUiMath.fraction(5,10)==.5f);check(PrayerUiMath.fraction(-1,10)==0f);check(PrayerUiMath.fraction(11,10)==1f);check(PrayerUiMath.fraction(1,0)==0f)
 val d=LocalDate.of(2026,12,2)
 val x=PrayerUiMath.extraTimes(mapOf("মাগরিব" to LocalTime.of(18,0)),"ফজর : 06:00\nসূর্যোদয় : 07:00",d)
 check(x.first==LocalTime.of(2,0));check(x.second==LocalTime.of(7,20));check(PrayerUiMath.extraTimes(emptyMap(),null,d)==(null to null));println("7 checks passed")
}
