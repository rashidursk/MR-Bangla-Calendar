import com.mrvisiontech.banglacalendar.*
import java.time.LocalDate
import java.time.YearMonth
fun main(){
 var n=0;var transitions=0;var prev:SolarCalendar.BengaliDate?=null
 var d=LocalDate.of(1900,1,1)
 while(d.year<=2100){val v=SolarCalendar.date(d)!!;check(v.day in 1..32){"$d $v"};val last=prev;if(last!=null){if(v.day==1){check(v.month==(last.month+1)%12);check(last.day in 29..32);check(v.year==last.year+(if(v.month==0)1 else 0));transitions++}else{check(v.month==last.month&&v.year==last.year&&v.day==last.day+1){"$d $v $last"}}};n++;prev=v;d=d.plusDays(1)}
 val pac=listOf("2026-04-15","2026-05-16","2026-06-16","2026-07-17","2026-08-18","2026-09-18","2026-10-18","2026-11-17","2026-12-16","2027-01-15","2027-02-14","2027-03-16")
 for((i,text) in pac.withIndex()){val v=SolarCalendar.date(LocalDate.parse(text))!!;check(v.day==1&&v.month==i&&v.year==1433&&v.official)}
 var ing=0
 for(y in 1900..2100)for(m in 1..12){val i=SolarCalendar.ingress(YearMonth.of(y,m))!!;check(i.sign==(m+8)%12&&i.minute in 0..1439);val a=(AstroPanjika.solarLongitude(i.date,i.minute.toDouble())/30).toInt();val b=(AstroPanjika.solarLongitude(i.date,i.minute+1.0)/30).toInt();check(a!=b&&b==i.sign);ing++}
 check(SolarCalendar.date(LocalDate.of(1899,12,31))==null);check(SolarCalendar.date(LocalDate.of(2101,1,1))==null)
 println("$n dates, $transitions month boundaries, $ing ingress events, 12 PAC starts passed")
 println(SolarCalendar.date(LocalDate.of(2026,12,1)));println(SolarCalendar.date(LocalDate.of(2027,4,14)))
}
