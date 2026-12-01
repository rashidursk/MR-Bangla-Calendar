import com.mrvisiontech.banglacalendar.*
import java.time.LocalDate
fun main(){
 val d=LocalDate.of(2026,4,15)
 val wb=BengaliAnnual.create("Test | birthday","জন্মদিন",true,d)!!
 check(wb.day==1 && wb.month==0 && wb.matches(d));check(BengaliAnnual.decode(wb.encode())==wb)
 val next=wb.next(d.plusDays(1))!!;check(next.year==2027 && wb.matches(next));check(!wb.matches(d.minusDays(1)))
 val bd=BengaliAnnual.create("Anniversary","বার্ষিকী",false,LocalDate.of(2026,4,14))!!
 check(bd.next(LocalDate.of(2026,4,15))==LocalDate.of(2027,4,14));check(!bd.matches(d))
 val leap=BengaliAnnual.create("Leap","অন্যান্য",false,LocalDate.of(2028,3,14))!!
 check(leap.day==30 && leap.month==10);check(leap.next(LocalDate.of(2028,3,15))==LocalDate.of(2032,3,14));check(BengaliAnnual.decode("bad")==null);check(BengaliAnnual.create("","জন্মদিন",true,d)==null);check(BengaliAnnual.date(LocalDate.of(2051,1,1),true)==null);println("Bengali annual recurrence checks passed")
}
