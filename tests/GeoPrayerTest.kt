import com.mrvisiontech.banglacalendar.GeoPrayer
import com.mrvisiontech.banglacalendar.PrayerCountdown
import com.mrvisiontech.banglacalendar.SolarTimes
import java.time.*
import kotlin.math.abs
fun main(){
 val h=GeoPrayer.lookup("Hariektala")!!;val s=GeoPrayer.lookup("Suri")!!
 check(h==GeoPrayer.lookup("হরিয়েকতলা"));check(h==GeoPrayer.lookup("Hariektala, Birbhum"));check(s==GeoPrayer.lookup("Siuri"));check(GeoPrayer.lookup("unknown village")==null)
 val d=LocalDate.of(2026,12,1)
 val a=GeoPrayer.calculate(d,h,1,1);val b=GeoPrayer.calculate(d,s,1,1)
 for(n in GeoPrayer.names)println("$n: Suri ${b[n]} / Hariektala ${a[n]} / difference ${Duration.between(b[n],a[n]).toMinutes()} min")
 check(Duration.between(b.getValue("যোহর"),a.getValue("যোহর")).toMinutes() in 1..2)
 check(GeoPrayer.calculate(d,h,1,1,mapOf("ফজর" to 2)).getValue("ফজর")==a.getValue("ফজর").plusMinutes(2))
 check(GeoPrayer.calculate(d,h,1,0).getValue("আসর")<a.getValue("আসর"))
 check(GeoPrayer.calculate(d,h,2,1).getValue("ফজর")>a.getValue("ফজর"))
 check(GeoPrayer.calculate(d,GeoPrayer.Place("invalid",0.0,0.0),1,1).isEmpty())
 check(PrayerCountdown.next(d.atTime(20,0).atZone(PrayerCountdown.zone)){GeoPrayer.text(it,h,1,1)}?.at?.toLocalDate()==d.plusDays(1))
 var count=0
 for(p in GeoPrayer.places)for(i in 0..364)for(method in 1..5){val date=LocalDate.of(2026,1,1).plusDays(i.toLong());val v=GeoPrayer.calculate(date,p,method,1);check(v.size==7);check(v.getValue("ফজর")<v.getValue("সূর্যোদয়"));check(v.getValue("সূর্যোদয়")<v.getValue("যোহর"));check(v.getValue("যোহর")<v.getValue("আসর"));check(v.getValue("আসর")<v.getValue("মাগরিব"));check(v.getValue("মাগরিব")<v.getValue("ইশা"));count++}
 println("$count location/date/method checks passed")
}
