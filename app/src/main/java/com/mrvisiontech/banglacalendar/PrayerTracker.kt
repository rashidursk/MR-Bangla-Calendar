package com.mrvisiontech.banglacalendar

object PrayerTracker {
 fun toggle(mask:Int,index:Int,checked:Boolean):Int {
  require(index in 0..4)
  val bit=1 shl index
  return (if(checked) mask or bit else mask and bit.inv()) and 31
 }
 fun count(mask:Int):Int=Integer.bitCount(mask and 31)
}
