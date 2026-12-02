package com.mrvisiontech.banglacalendar
import java.time.LocalDate
fun main(){
 check(DateTools.parse("২০২৪-০২-২৯")==LocalDate.of(2024,2,29))
 check(DateTools.parse("2025-02-29")==null)
 check(DateTools.parse("2051-01-01")==null)
 check(DateTools.matches("১৬ অগ্রহায়ণ","16"))
 check(DateTools.nextBirthday(LocalDate.of(2000,2,29),LocalDate.of(2025,1,1))==LocalDate.of(2025,2,28))
 check(DateTools.nextBirthday(LocalDate.of(2000,12,2),LocalDate.of(2026,12,2))==LocalDate.of(2026,12,2))
 check(DateTools.fromBengali(1,1,1433,true)==LocalDate.of(2026,4,15))
 check(DateTools.fromBengali(1,1,1433,false)==LocalDate.of(2026,4,14))
 check(DateTools.fromBengali(32,2,1433,false)==null)
 val d=LocalDate.of(2026,12,2);val h=java.time.chrono.HijrahDate.from(d.plusDays(1));val f=java.time.temporal.ChronoField.DAY_OF_MONTH;check(DateTools.fromHijri(h.get(f),h.get(java.time.temporal.ChronoField.MONTH_OF_YEAR),h.get(java.time.temporal.ChronoField.YEAR),1)==d)
 println("10 DateTools checks passed")
}
