import com.mrvisiontech.banglacalendar.*
import java.time.LocalDate
fun main(){var count=0;var missingRise=0;var missingSet=0
 for(city in SolarTimes.cities)for(year in 2026..2027){val start=LocalDate.of(year,1,1)
  for(i in 0 until start.lengthOfYear()){val d=start.plusDays(i.toLong());val p=MoonTimes.phase(d)!!;val e=MoonTimes.events(d,city)!!
   check(p.angle>=0 && p.angle<360 && p.illuminated in 0.0..1.0);check(e.rise==null || e.rise in 0..1439);check(e.set==null || e.set in 0..1439);check(e.rise!=null || e.set!=null)
   if(e.rise==null)missingRise++;if(e.set==null)missingSet++;count++
   println("$d,${city.lon},${city.lat},${p.illuminated},${e.rise ?: -1},${e.set ?: -1}")
  }
 };check(MoonTimes.phase(LocalDate.of(1999,12,31))==null);check(MoonTimes.events(LocalDate.of(2051,1,1),SolarTimes.cities[0])==null)
 System.err.println("$count city/date cases; $missingRise missing rise; $missingSet missing set; range and availability checks passed")
}
