package com.mrvisiontech.banglacalendar
fun main(){
 for(mask in 0..31) for(i in 0..4){
  check(PrayerTracker.toggle(mask,i,true) and (1 shl i)!=0)
  check(PrayerTracker.toggle(mask,i,false) and (1 shl i)==0)
  check(PrayerTracker.count(mask)==(0..4).count{mask and (1 shl it)!=0})
 }
 println("480 assertions passed")
}
