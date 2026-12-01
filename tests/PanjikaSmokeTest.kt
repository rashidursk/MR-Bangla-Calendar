import com.mrvisiontech.banglacalendar.*
import java.time.LocalDate
fun main(){
 var count=0; var changes=0; var bands=0
 for(city in SolarTimes.cities){
  for(year in 2026..2027){
   val first=LocalDate.of(year,1,1)
   for(i in 0 until first.lengthOfYear()){
    val d=first.plusDays(i.toLong());val rise=SolarTimes.sunriseMinutes(d,city)!!;val set=SolarTimes.sunsetMinutes(d,city)!!
    check(rise in 0..719 && set in 720..1439);val index=AstroPanjika.indices(d,city)!!
    val short=AstroPanjika.tithiShort(d,city)
    val number=(index.tithi%15+1).toString().map{"০১২৩৪৫৬৭৮৯"[it-'0']}.joinToString("")
    check(short==when(index.tithi){14->"পূ";29->"অ";else->(if(index.tithi<15)"শু" else "কৃ")+number})
    val c=AstroPanjika.changes(d,city);check(c.size==4);check(c.all{it.minute!=null && it.minute!!>rise && it.minute!!<=rise+2880});changes+=c.size
    check(SolarTimes.daylightPeriods(d,city).size==3)
    val traditional=TraditionalPeriods.bands(d,city)
    check(traditional.size==if(d.dayOfWeek.value==6)5 else 3)
    val next=SolarTimes.sunriseMinutes(d.plusDays(1),city)!!+1440
    check(traditional.all{it.start<it.end && it.start>=rise && it.end<=next})
    check(traditional.filter{it.name=="কালরাত্রি"}.all{it.start>=set})
    check(traditional.filter{it.name!="কালরাত্রি"}.all{it.end<=set})
    bands+=traditional.size;count++
   }
   check(AstroPanjika.lunarDays(year,city).isNotEmpty())
  }
 }
 val d=LocalDate.of(2026,12,1);println("$count city/date cases; $changes transition results; $bands traditional time bands; bounds and availability checks passed")
 for(city in SolarTimes.cities.take(3)){println(city.name+" "+SolarTimes.summary(d,city));println(AstroPanjika.summary(d,city));println(AstroPanjika.changeSummary(d,city))}
 check(AstroPanjika.indices(LocalDate.of(1999,12,31))==null)
 check(AstroPanjika.tithiShort(LocalDate.of(1999,12,31),SolarTimes.cities[0])=="—")
}
