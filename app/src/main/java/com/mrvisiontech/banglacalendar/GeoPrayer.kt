package com.mrvisiontech.banglacalendar

import java.time.*
import java.time.temporal.ChronoField
import java.util.Locale
import kotlin.math.*

/** Independent approximate solar prayer times, India/IST only. No network. */
object GeoPrayer {
 data class Place(val name:String,val lat:Double,val lon:Double) {
  fun valid()=lat in 6.0..38.0 && lon in 68.0..98.0 && name.isNotBlank()
  fun coordinates()=String.format(Locale.US,"%.5f° N, %.5f° E",lat,lon)
  fun adjustmentKey()=String.format(Locale.US,"%.2f_%.2f",lat,lon)
 }
 val names=listOf("ফজর","সূর্যোদয়","যোহর","আসর","সূর্যাস্ত","মাগরিব","ইশা")
 private val aliases=listOf("Kolkata","Bardhaman","Asansol","Durgapur","Siliguri","Suri","Malda","Berhampore","Medinipur","Cooch Behar")
 val villages=listOf(Place("Hariektala, Birbhum",23.806938,87.186849))
 val places=villages+SolarTimes.cities.mapIndexed{i,c->Place("${aliases[i]} • ${c.name}",c.lat,c.lon)}
 private fun normalize(s:String)=s.lowercase(Locale.ROOT).filter{it.isLetterOrDigit() || Character.getType(it)==Character.NON_SPACING_MARK.toInt() || Character.getType(it)==Character.COMBINING_SPACING_MARK.toInt()}
 fun lookup(s:String):Place? {
  val n=normalize(s)
  if(n in listOf("hariektala","hariektalabirbhum","hariyektala","হরিয়েকতলা","হরিয়েকতলা","হরিয়েকতলা বীরভূম".let(::normalize)).map(::normalize))return villages.first()
  if(n in listOf("siuri","siudy","suri","suri birbhum".let(::normalize),"সিউড়ি".let(::normalize)))return places[6]
  if(n in listOf("burdwan","barddhaman"))return places[2]
  return places.firstOrNull{normalize(it.name)==n || normalize(it.name.substringBefore(" •"))==n || normalize(it.name.substringAfter("• "))==n}
 }
 private fun r(x:Double)=Math.toRadians(x)
 private fun norm(x:Double)=((x%360)+360)%360
 private data class Sun(val decl:Double,val eq:Double)
 // Julian-century solar coordinates and equation of time (minutes).
 private fun solar(d:LocalDate,minute:Double):Sun {
  val t=(2440587.5+d.toEpochDay()+(minute-330)/1440-2451545.0)/36525.0
  val l=norm(280.46646+t*(36000.76983+t*0.0003032));val m=r(357.52911+t*(35999.05029-0.0001537*t))
  val e=0.016708634-t*(0.000042037+0.0000001267*t)
  val c=sin(m)*(1.914602-t*(0.004817+0.000014*t))+sin(2*m)*(0.019993-0.000101*t)+sin(3*m)*0.000289
  val omega=r(125.04-1934.136*t);val lambda=r(l+c-0.00569-0.00478*sin(omega))
  val eps=r(23+(26+(21.448-t*(46.815+t*(0.00059-t*0.001813)))/60)/60+0.00256*cos(omega))
  val y=tan(eps/2).pow(2);val L=r(l)
  val eq=4*Math.toDegrees(y*sin(2*L)-2*e*sin(m)+4*e*y*sin(m)*cos(2*L)-0.5*y*y*sin(4*L)-1.25*e*e*sin(2*m))
  return Sun(asin(sin(eps)*sin(lambda)),eq)
 }
 fun calculate(d:LocalDate,p:Place,method:Int,school:Int,offsets:Map<String,Int> = emptyMap(),hijriOffset:Int=0):Map<String,LocalTime> {
  if(!p.valid() || d.year !in 1900..2100)return emptyMap()
  val lat=r(p.lat);val base=720+330-4*p.lon
  fun event(guess:Double,side:Int,alt:(Sun)->Double):Double? {
   var minute=guess
   repeat(4){val s=solar(d,minute);val cosH=(sin(alt(s))-sin(lat)*sin(s.decl))/(cos(lat)*cos(s.decl));if(cosH !in -1.0..1.0)return null;minute=base-s.eq+side*4*Math.toDegrees(acos(cosH))}
   return minute
  }
  var noon=base;repeat(3){noon=base-solar(d,noon).eq}
  val angles=when(method){2->15.0 to 15.0;3->18.0 to 17.0;4->18.5 to 0.0;5->19.5 to 17.5;else->18.0 to 18.0}
  val fajr=event(noon-420,-1){r(-angles.first)} ?: return emptyMap()
  val rise=event(noon-360,-1){r(-0.833)} ?: return emptyMap()
  val asr=event(noon+210,1){s->atan(1.0/((if(school==1)2.0 else 1.0)+tan(abs(lat-s.decl))))} ?: return emptyMap()
  val set=event(noon+360,1){r(-0.833)} ?: return emptyMap()
  val isha=if(method==4){val ramadan=runCatching{java.time.chrono.HijrahDate.from(d.plusDays(hijriOffset.toLong())).get(ChronoField.MONTH_OF_YEAR)==9}.getOrDefault(false);set+if(ramadan)120 else 90}else event(noon+450,1){r(-angles.second)} ?: return emptyMap()
  val raw=listOf(fajr,rise,noon,asr,set,set,isha)
  return names.zip(raw).mapNotNull{(name,min)->val m=min.roundToInt()+(offsets[name]?:0).coerceIn(-30,30);if(m in 0..1439)name to LocalTime.of(m/60,m%60) else null}.toMap()
 }
 fun text(d:LocalDate,p:Place,method:Int,school:Int,offsets:Map<String,Int> = emptyMap(),hijriOffset:Int=0):String? {
  val times=calculate(d,p,method,school,offsets,hijriOffset);if(times.size!=names.size)return null
  return "${p.name} • $d • IST\n"+names.joinToString("\n"){"$it : ${times.getValue(it)}"}
 }
}
