package com.mrvisiontech.banglacalendar
fun main(){check(DuaLibrary.entries.size==8);check(DuaLibrary.entries.map{it.id}.distinct().size==8);check(DuaLibrary.search("", "family").size==2);check(DuaLibrary.search("knowledge").size==1);check(DuaLibrary.search("", "favorites",setOf("2:201")).single().id=="2:201");check(DuaLibrary.search("xyz").isEmpty());println("6 checks passed")}
