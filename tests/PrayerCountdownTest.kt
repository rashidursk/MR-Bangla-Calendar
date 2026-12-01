import com.mrvisiontech.banglacalendar.PrayerCountdown
import java.time.*
fun main() {
 val d=LocalDate.of(2026,12,1);val zone=PrayerCountdown.zone
 val raw="Kolkata\nফজর : 04:50 (IST)\nযোহর : 11:30\nআসর : 15:10\nমাগরিব : 16:55\nইশা : 18:15"
 val data=mapOf(d to raw,d.plusDays(1) to raw)
 fun now(h:Int,m:Int,s:Int=0)=d.atTime(h,m,s).atZone(zone)
 fun next(h:Int,m:Int)=PrayerCountdown.next(now(h,m)){data[it]}
 check(next(4,0)?.name=="ফজর");check(next(4,50)?.name=="যোহর");check(next(12,0)?.name=="আসর");check(next(16,0)?.name=="মাগরিব");check(next(17,0)?.name=="ইশা");check(next(20,0)?.at?.toLocalDate()==d.plusDays(1))
 check(PrayerCountdown.next(now(20,0)){if(it==d)raw else null}==null)
 check(PrayerCountdown.next(now(4,0)){if(it==d.plusDays(1))raw else null}==null)
 check(PrayerCountdown.parse("ফজর : 25:00").isEmpty());check(PrayerCountdown.parse("ফজর : 04:50 (IST)")["ফজর"]==LocalTime.of(4,50))
 check(PrayerCountdown.next(now(5,0),listOf("ফজর")){data[it]}?.at?.toLocalDate()==d.plusDays(1))
 check(PrayerCountdown.remaining(now(4,49,59),next(4,49)!!)=="০০:০০:০১")
 check(PrayerCountdown.key("Kolkata",d,1,1)=="prayer_2026-12-01_Kolkata")
 check(PrayerCountdown.key("Kolkata",d,3,0)=="prayer_2026-12-01_Kolkata_3_0")
 println("14 countdown/cache assertions passed")
}
