package com.mrvisiontech.banglacalendar

import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

object ArtworkPolicy {
 // 0 landscape, 1 mosque, 2 night, 3 spring, 4 summer, 5 monsoon,
 // 6 autumn, 7 late autumn, 8 winter, 9 festival, 10 Ramadan.
 fun season(month:Int):Int = when(month){3,4->3;5,6->4;7,8->5;9,10->6;11->7;else->8}
 fun period(hour:Int):Int = when(hour){in 5..10->0;in 11..15->1;in 16..18->2;else->3}
 fun choose(mode:Int,date:LocalDate,hour:Int,islamic:Boolean,offset:Int,original:Int):Int {
  val hm=if(islamic)runCatching{HijrahDate.from(date.plusDays(offset.toLong())).get(ChronoField.MONTH_OF_YEAR)}.getOrDefault(0) else 0
  val hd=if(islamic)runCatching{HijrahDate.from(date.plusDays(offset.toLong())).get(ChronoField.DAY_OF_MONTH)}.getOrDefault(0) else 0
  val festival=(date.monthValue==12 && date.dayOfMonth==25)||(date.monthValue==1 && date.dayOfMonth==1)||(date.monthValue==8 && date.dayOfMonth==15)||(date.monthValue==1 && date.dayOfMonth==26)||(islamic && ((hm==10 && hd==1)||(hm==12 && hd==10)))
  return when(mode){1->season(date.monthValue);2->if(period(hour)==3)2 else 0;3->0;4->if(islamic)1 else 0;5->2;6->if(islamic)10 else 0;7->if(original==1 && !islamic)0 else original;else->when{hm==9->10;festival->9;period(hour)==3->2;else->season(date.monthValue)}}
 }
}
