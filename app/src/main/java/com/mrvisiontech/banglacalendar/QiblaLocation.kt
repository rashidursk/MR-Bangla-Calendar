package com.mrvisiontech.banglacalendar

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock

/** Foreground-only one-shot lookup. No network upload or persisted GPS coordinates. */
class QiblaLocation(private val context:Context) {
 companion object {
  fun englishStatus(msg:String):String=when {
   msg.startsWith("বর্তমান লোকেশন পাওয়া গেছে") -> "Current Location Found • "+msg.substringAfter("• ")
   msg.startsWith("সেরা উপলব্ধ") -> "Best Available Location • "+msg.substringAfter("• ")
   msg.startsWith("সাম্প্রতিক লোকেশন ব্যবহার হচ্ছে") -> "Using Recent Location; Refreshing…"
   msg.startsWith("সাম্প্রতিক") -> "Using Recent Location"
   msg.startsWith("বর্তমান লোকেশন খোঁজা") -> "Finding Current Location…"
   msg.startsWith("লোকেশন অনুমতি") -> "Location Permission Required"
   msg.startsWith("লোকেশন চালু") -> "Enable Location Or Choose A City"
   else -> "Location Unavailable; Retry Or Choose A City"
  }
 }
 private val manager=context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
 private val handler=Handler(Looper.getMainLooper())
 private var listener:LocationListener?=null
 private var timeout:Runnable?=null
 private var generation=0
 fun permitted()=context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED || context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED
 fun cancel(){generation++;listener?.let{runCatching{manager.removeUpdates(it)}};listener=null;timeout?.let{handler.removeCallbacks(it)};timeout=null}
 @Suppress("MissingPermission")
 fun start(onLocation:(Location)->Unit,onStatus:(String)->Unit){
  cancel();val token=generation
  if(!permitted()){onStatus("লোকেশন অনুমতি প্রয়োজন");return}
  val fine=context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED
  val providers=listOf(LocationManager.GPS_PROVIDER,LocationManager.NETWORK_PROVIDER).filter{(fine || it!=LocationManager.GPS_PROVIDER) && runCatching{manager.isProviderEnabled(it)}.getOrDefault(false)}
  if(providers.isEmpty()){onStatus("লোকেশন চালু করুন অথবা শহর নির্বাচন করুন");return}
  val cached=providers.mapNotNull{runCatching{manager.getLastKnownLocation(it)}.getOrNull()}.filter{val age=SystemClock.elapsedRealtimeNanos()-it.elapsedRealtimeNanos;age in 0L..900_000_000_000L && it.hasAccuracy() && it.accuracy.isFinite() && it.accuracy>0f}.minByOrNull{it.accuracy}
  var best=cached
  if(cached!=null)onLocation(cached)
  onStatus(if(cached==null)"বর্তমান লোকেশন খোঁজা হচ্ছে…" else "সাম্প্রতিক লোকেশন ব্যবহার হচ্ছে; নতুন অবস্থান খোঁজা হচ্ছে…")
  val cb=object:LocationListener{
   override fun onLocationChanged(location:Location){if(token!=generation)return
    if(!location.hasAccuracy() || !location.accuracy.isFinite() || location.accuracy<=0f)return
    val age=SystemClock.elapsedRealtimeNanos()-location.elapsedRealtimeNanos
    if(age !in 0L..30_000_000_000L)return
    val previous=best
    if(previous==null || location.accuracy<previous.accuracy || (SystemClock.elapsedRealtimeNanos()-previous.elapsedRealtimeNanos>120_000_000_000L && location.accuracy<=previous.accuracy*2)) {best=location;onLocation(location)}
    if(location.accuracy<=50f){cancel();onStatus("বর্তমান লোকেশন পাওয়া গেছে • ${location.accuracy.toInt()} m")}}
   override fun onProviderEnabled(provider:String){}
   override fun onProviderDisabled(provider:String){}
   override fun onStatusChanged(provider:String?,status:Int,extras:Bundle?){}
  }
  listener=cb
  var started=false
  for(provider in providers)if(runCatching{manager.requestLocationUpdates(provider,1000L,0f,cb,Looper.getMainLooper())}.isSuccess)started=true
  if(!started){cancel();onStatus(if(cached!=null)"সাম্প্রতিক লোকেশন ব্যবহৃত" else "লোকেশন পাওয়া যায়নি; শহর নির্বাচন করুন");return}
  val task=Runnable{if(token==generation){cancel();onStatus(if(best!=null)"সেরা উপলব্ধ লোকেশন ব্যবহৃত • ${best?.accuracy?.toInt()} m" else "লোকেশন পাওয়া যায়নি; আবার চেষ্টা করুন বা শহর নির্বাচন করুন")}}
  timeout=task;handler.postDelayed(task,25000L)
 }
}
