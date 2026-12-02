package com.mrvisiontech.banglacalendar
fun main(){check(IslamicTools.delta(1.0,359.0)==2.0);check(IslamicTools.delta(359.0,1.0)==-2.0);check(IslamicTools.distance(21.4225,39.8262)<0.001);check(IslamicTools.distance(23.0,87.0) in 4500.0..5200.0);check(IslamicTools.increment(Int.MAX_VALUE)==Int.MAX_VALUE);check(IslamicTools.increment(32)==33);println("6 checks passed")}
