package com.mrvisiontech.banglacalendar
import java.time.LocalDate
import kotlin.math.*
/** Low precision Schlyter lunar model, USNO upper-limb horizon, fixed IST. */
object MoonTimes {
 private fun norm(x:Double)=((x%360)+360)%360
 private fun s(x:Double)=sin(Math.toRadians(x))
 private fun c(x:Double)=cos(Math.toRadians(x))
 private fun deg(x:Double)=Math.toDegrees(x)
 private fun anomaly(m:Double,e:Double):Double {val mr=Math.toRadians(norm(m));var a=mr;repeat(6){a-=(a-e*sin(a)-mr)/(1-e*cos(a))};return a}
 private data class Orbit(val moon:Double,val sun:Double,val lat:Double,val distance:Double,val d:Double)
 private fun orbit(date:LocalDate,minute:Double):Orbit {
  val d=date.toEpochDay()-LocalDate.of(1999,12,31).toEpochDay()+(minute-330)/1440.0+69.0/86400
  val ms=norm(356.0470+0.9856002585*d);val ws=norm(282.9404+4.70935e-5*d)
  val ls=norm(ms+ws);val es=0.016709-1.151e-9*d;val ea=anomaly(ms,es)
  val sun=norm(deg(atan2(sqrt(1-es*es)*sin(ea),cos(ea)-es))+ws)
  val node=norm(125.1228-0.0529538083*d);val wm=norm(318.0634+0.1643573223*d)
  val mm=norm(115.3654+13.0649929509*d);val lm=norm(node+wm+mm)
  val elong=norm(lm-ls);val f=norm(lm-node);val e=0.0549;val a=anomaly(mm,e)
  val u=deg(atan2(sqrt(1-e*e)*sin(a),cos(a)-e))+wm
  val moon=norm(node+deg(atan2(s(u)*c(5.1454),c(u)))-1.274*s(mm-2*elong)+0.658*s(2*elong)-0.186*s(ms)-0.059*s(2*mm-2*elong)-0.057*s(mm-2*elong+ms)+0.053*s(mm+2*elong)+0.046*s(2*elong-ms)+0.041*s(mm-ms)-0.035*s(elong)-0.031*s(mm+ms)-0.015*s(2*f-2*elong)+0.011*s(mm-4*elong))
  val lat=deg(asin(s(u)*s(5.1454)))-0.173*s(f-2*elong)-0.055*s(mm-f-2*elong)-0.046*s(mm+f-2*elong)+0.033*s(f+2*elong)+0.017*s(2*mm+f)
  val distance=60.2666*(1-e*cos(a))-0.58*c(mm-2*elong)-0.46*c(2*elong)
  return Orbit(moon,sun,lat,distance,d)
 }
 data class Phase(val angle:Double,val illuminated:Double,val name:String,val emoji:String)
 fun phase(date:LocalDate):Phase? {
  if(date.year !in 2000..2050)return null
  val o=orbit(date,720.0);val angle=norm(o.moon-o.sun)
  val names=listOf("অমাবস্যার কাছাকাছি","বর্ধমান চন্দ্রকলা","প্রথম চতুর্থাংশ","বর্ধমান প্রায় পূর্ণ চাঁদ","পূর্ণিমার কাছাকাছি","ক্ষয়মান প্রায় পূর্ণ চাঁদ","শেষ চতুর্থাংশ","ক্ষয়মান চন্দ্রকলা")
  val icons=listOf("🌑","🌒","🌓","🌔","🌕","🌖","🌗","🌘");val i=((angle+22.5)/45).toInt()%8
  return Phase(angle,((1-c(o.lat)*c(angle))/2).coerceIn(0.0,1.0),names[i],icons[i])
 }
 private fun horizon(date:LocalDate,minute:Double,city:SolarTimes.City):Double {
  val o=orbit(date,minute);val eps=23.4393-3.563e-7*o.d
  val x=c(o.moon)*c(o.lat);val y=s(o.moon)*c(o.lat)*c(eps)-s(o.lat)*s(eps);val z=s(o.moon)*c(o.lat)*s(eps)+s(o.lat)*c(eps)
  val ra=deg(atan2(y,x));val dec=deg(asin(z.coerceIn(-1.0,1.0)))
  val jd=2440587.5+date.toEpochDay()+(minute-330)/1440.0;val t=(jd-2451545.0)/36525
  val lst=norm(280.46061837+360.98564736629*(jd-2451545.0)+0.000387933*t*t-t*t*t/38710000+city.lon)
  val alt=deg(asin((s(city.lat)*s(dec)+c(city.lat)*c(dec)*c(lst-ra)).coerceIn(-1.0,1.0)))
  return alt-(0.7275*deg(asin(1/o.distance))-34.0/60)
 }
 data class Events(val rise:Int?,val set:Int?)
 fun events(date:LocalDate,city:SolarTimes.City):Events? {
  if(date.year !in 2000..2050)return null
  var rise:Int?=null;var set:Int?=null;var start=0;var prev=horizon(date,0.0,city)
  for(end in 10..1440 step 10){val next=horizon(date,end.toDouble(),city)
   if((prev<0 && next>=0)||(prev>=0 && next<0)){val rising=prev<0;var lo=start.toDouble();var hi=end.toDouble()
    repeat(18){val mid=(lo+hi)/2;if((horizon(date,mid,city)<0)==rising)lo=mid else hi=mid}
    val root=(lo+hi)/2;if(root<1440){val m=root.roundToInt().coerceIn(0,1439);if(rising)rise=m else set=m}
   };start=end;prev=next
  };return Events(rise,set)
 }
 fun summary(date:LocalDate,city:SolarTimes.City):List<String>{
  val p=phase(date) ?: return listOf("গণনার সীমা: ২০০০–২০৫০");val e=events(date,city) ?: return emptyList()
  val pct=(p.illuminated*100).roundToInt().toString().map{"০১২৩৪৫৬৭৮৯"[it-'0']}.joinToString("")
  return listOf("চন্দ্রকলা (দুপুর ১২টা): ${p.name}","আলোকিত অংশ: $pct% (আনুমানিক)","চন্দ্রোদয়: ${e.rise?.let{SolarTimes.clock(it)} ?: "এই দিনে নেই"}","চন্দ্রাস্ত: ${e.set?.let{SolarTimes.clock(it)} ?: "এই দিনে নেই"}","IST • সমতল দিগন্ত ধরে আনুমানিক গণনা।")
 }
}
