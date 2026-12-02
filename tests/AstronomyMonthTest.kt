package com.mrvisiontech.banglacalendar
import java.time.YearMonth
import java.time.LocalDate
fun main(){
 val city=SolarTimes.cities[0];var count=0
 for(m in 1..12){val ym=YearMonth.of(2026,m);val rows=AstronomyMonth.days(ym,city);check(rows.size==ym.lengthOfMonth());for(d in rows){check(d.illumination!! in 0..100);check(d.daylight!!+d.night!! ==1440);check(d.sunRise!!<d.sunSet!!);check(d.moonRise==null||d.moonRise in 0..1439);check(d.moonSet==null||d.moonSet in 0..1439);count++}}
 check(AstronomyMonth.days(YearMonth.of(2028,2),city).size==29);check(AstronomyMonth.days(YearMonth.of(2051,1),city).isEmpty())
 for(t in listOf(14,29)){val start=LocalDate.of(2026,12,2);val next=AstronomyMonth.nextTithi(start,city,t)!!;check(!next.isBefore(start));check(AstroPanjika.indices(next,city)?.tithi==t)}
 println("PASS $count daily astronomy rows, leap month, range, countdown")
}
