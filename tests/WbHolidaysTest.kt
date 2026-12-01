package com.mrvisiontech.banglacalendar
import java.time.LocalDate
fun main(){
 fun on(s:String)=WbHolidays.on(LocalDate.parse(s))
 check(on("2026-05-28").any{it.second.contains("ঈদুল আজহা")})
 check(on("2026-05-27").isEmpty());check(on("2026-05-26").isEmpty())
 check(on("2026-09-17").isEmpty());check(on("2026-09-18").any{it.second.contains("বিশ্বকর্মা")})
 check(on("2026-09-22").any{it.second.contains("করম")})
 check(on("2026-10-18").any{it.first==2});check(on("2026-10-19").any{it.first==3})
 check(on("2027-01-01").all{it.first!=3});check(on("2027-01-26").any{it.first==1})
 val all=(1..365).flatMap{WbHolidays.on(LocalDate.ofYearDay(2026,it))}
 check(all.size>50);println("2026 entries: ${all.size}")
 println("Holiday checks PASS")
}
