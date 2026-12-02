import com.mrvisiontech.banglacalendar.ArtworkPolicy
import java.time.LocalDate
import java.time.chrono.HijrahDate
fun main(){
 val d=LocalDate.of(2026,7,10)
 check(ArtworkPolicy.choose(1,d,12,false,0,0)==5)
 check(ArtworkPolicy.choose(2,d,22,false,0,0)==2)
 check(ArtworkPolicy.choose(4,d,12,false,0,0)==0)
 check(ArtworkPolicy.choose(6,d,12,false,0,0)==0)
 check(ArtworkPolicy.choose(0,LocalDate.of(2026,12,25),12,false,0,0)==9)
 val ramadan=LocalDate.from(HijrahDate.of(1448,9,1))
 check(ArtworkPolicy.choose(0,ramadan,12,true,0,0)==10)
 check(ArtworkPolicy.choose(0,ramadan,12,false,0,0)!=10)
 check(ArtworkPolicy.choose(0,ramadan.minusDays(1),12,true,1,0)==10)
 check(ArtworkPolicy.choose(7,d,12,false,0,1)==0)
 println("9 artwork policy checks passed")
}
