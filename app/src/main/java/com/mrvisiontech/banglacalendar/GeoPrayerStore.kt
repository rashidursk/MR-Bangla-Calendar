package com.mrvisiontech.banglacalendar

import android.content.SharedPreferences
import java.time.LocalDate

/** One selected location for prayer display, Ramadan, countdown and alarms. */
object GeoPrayerStore {
 fun place(p:SharedPreferences):GeoPrayer.Place? {
  val lat=p.getString("prayer_geo_lat",null)?.toDoubleOrNull();val lon=p.getString("prayer_geo_lon",null)?.toDoubleOrNull()
  if(lat!=null && lon!=null)return GeoPrayer.Place(p.getString("prayer_geo_name","GPS") ?: "GPS",lat,lon).takeIf{it.valid()}
  return GeoPrayer.lookup(p.getString("prayer_city","Kolkata") ?: "Kolkata")
 }
 fun auto(p:SharedPreferences)=p.getBoolean("prayer_geo_auto",!p.contains("prayer_city"))
 fun save(p:SharedPreferences,place:GeoPrayer.Place,auto:Boolean){require(place.valid());p.edit().putString("prayer_geo_lat",place.lat.toString()).putString("prayer_geo_lon",place.lon.toString()).putString("prayer_geo_name",place.name).putString("prayer_city",place.name).putBoolean("prayer_geo_auto",auto).apply()}
 fun offsetKey(place:GeoPrayer.Place,name:String)="prayer_adjust_${place.adjustmentKey()}_$name"
 fun offsets(p:SharedPreferences,place:GeoPrayer.Place)=GeoPrayer.names.associateWith{p.getInt(offsetKey(place,it),0).coerceIn(-30,30)}
 fun text(p:SharedPreferences,d:LocalDate):String? {val place=place(p) ?: return null;return GeoPrayer.text(d,place,p.getInt("prayer_method",1),p.getInt("prayer_school",1),offsets(p,place),p.getInt("hijri_offset",0))}
}
