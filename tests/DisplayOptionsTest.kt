package com.mrvisiontech.banglacalendar
fun main(){
 check(DisplayOptions.home.size==6 && DisplayOptions.widget.size==3)
 check((DisplayOptions.home+DisplayOptions.widget).map{it.first}.distinct().size==9)
 check(DisplayOptions.matches("তিথি: একাদশী", " একাদশী "))
 check(!DisplayOptions.matches("একাদশী", " "))
 check(DisplayOptions.matches("PAC", "pac"))
 check(DisplayOptions.widgetLines(94,true,true,true,"a","b","c").isEmpty())
 check(DisplayOptions.widgetLines(95,true,true,true,"a","b","c")==listOf("a"))
 check(DisplayOptions.widgetLines(165,false,true,true,"a","b","c")==listOf("b","c"))
 check(DisplayOptions.widgetLines(165,false,false,false,"a","b","c").isEmpty())
 check(DisplayOptions.widgetLines(165,true,true,true,"a","","c")==listOf("a","c"))
 println("10 display option checks PASS")
}
