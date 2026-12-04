package com.mrvisiontech.banglacalendar

import android.os.Bundle
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.button.MaterialButton
import java.time.LocalDate
import java.time.YearMonth

class MainActivity : AppCompatActivity() {
 private var exportMonth = YearMonth.now()
 private var dailyExportText=""
 private var previewExportFile: String? = null
 private val previewPdfOut=registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/pdf")){ uri ->
  val path=previewExportFile;previewExportFile=null
  if(uri!=null)runCatching{val file=PrayerPdfActions.cachedFile(this,requireNotNull(path));contentResolver.openOutputStream(uri)?.use{out->file.inputStream().use{it.copyTo(out)}} ?: error("Cannot open output")}.onSuccess{Toast.makeText(this,tr("PDF সংরক্ষিত"),Toast.LENGTH_LONG).show()}.onFailure{Toast.makeText(this,tr("PDF সংরক্ষণ ব্যর্থ"),Toast.LENGTH_LONG).show()}
 }
 private val dailyPdfOut=registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/pdf")){ uri ->
  if(uri!=null)runCatching {
   require(dailyExportText.isNotBlank())
   contentResolver.openOutputStream(uri)?.use { out ->
    val pdf=android.graphics.pdf.PdfDocument()
    try {
     if(dailyExportText.startsWith("ASTRO_MONTH_V1\n")){
      AstronomyPdf.draw(pdf,dailyExportText,prefs.getInt("pdf_color",0));pdf.writeTo(out)
     } else if(dailyExportText.startsWith("PANJIKA_MONTH_V1\n")){
      MonthlyPanjikaPdf.draw(pdf,dailyExportText,prefs.getInt("pdf_color",0));pdf.writeTo(out)
     } else if(HijriPdfTable.accepts(dailyExportText)){
      HijriPdfTable.draw(pdf,dailyExportText,prefs.getInt("pdf_color",0));pdf.writeTo(out)
     } else if(dailyExportText.startsWith("Monthly Prayer Timetable\n") || dailyExportText.startsWith("Ramadan • Sehri & Iftar\n") || dailyExportText.startsWith("মাসিক নামাজের সময়সূচি\n") || dailyExportText.startsWith("রমজান • সেহরি ও ইফতার\n")){
      PrayerPdfTable.draw(pdf,dailyExportText,prefs.getInt("pdf_color",0));pdf.writeTo(out)
     } else {
     val paint=android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply{color=Color.BLACK;textSize=15f}
     val layout=android.text.StaticLayout.Builder.obtain(dailyExportText,0,dailyExportText.length,paint,531).setIncludePad(false).setLineSpacing(3f,1f).build()
     var first=0;var pageNo=1
     while(first<layout.lineCount){
      val y=layout.getLineTop(first);var end=first+1
      while(end<layout.lineCount && layout.getLineTop(end+1)-y<=730)end++
      val page=pdf.startPage(android.graphics.pdf.PdfDocument.PageInfo.Builder(595,842,pageNo).create())
      val canvas=page.canvas;canvas.drawColor(Color.WHITE)
      val header=android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply{color=0xff087f68.toInt()}
      canvas.drawRect(0f,0f,595f,62f,header);header.color=Color.WHITE;header.textSize=23f
      canvas.drawText("MR Bangla Calendar",32f,39f,header)
      canvas.save();canvas.clipRect(32f,76f,563f,76f+(layout.getLineTop(end)-y));canvas.translate(32f,76f-y);layout.draw(canvas);canvas.restore()
      header.color=Color.DKGRAY;header.textSize=11f;canvas.drawText("MR VisionTech | Page $pageNo",32f,827f,header)
      pdf.finishPage(page);first=end;pageNo++
     }
     pdf.writeTo(out)
     }
    }finally{pdf.close()}
   } ?: error("Cannot open output")
  }.onSuccess{Toast.makeText(this,tr("PDF সংরক্ষিত"),Toast.LENGTH_LONG).show()}.onFailure{Toast.makeText(this,tr("PDF সংরক্ষণ ব্যর্থ"),Toast.LENGTH_LONG).show()}
 }
 override fun onSaveInstanceState(outState:Bundle){outState.putString("preview_export_file",previewExportFile);outState.putString("daily_export",dailyExportText);outState.putString("export_month",exportMonth.toString());outState.putString("page",page);outState.putString("selected",selected.toString());outState.putString("month",month.toString());outState.putString("bangla_month",banglaMonthAnchor.toString());super.onSaveInstanceState(outState)}

 private val pdfOut=registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/pdf")){ uri ->
  if(uri!=null) runCatching { contentResolver.openOutputStream(uri)?.use { out ->
   val pdf=android.graphics.pdf.PdfDocument()
   try {
    val page=pdf.startPage(android.graphics.pdf.PdfDocument.PageInfo.Builder(595,842,1).create())
    val canvas=page.canvas
    canvas.drawColor(Color.WHITE)
    val paint=android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
    val tp=android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG)
    val pdfAccent=intArrayOf(0xff087f68.toInt(),0xff194d91.toInt(),0xff303030.toInt(),0xff927126.toInt())[prefs.getInt("pdf_color",0).coerceIn(0,3)];paint.color=pdfAccent;canvas.drawRect(0f,0f,595f,105f,paint)
    fun line(text:String,x:Float,y:Float,size:Float,color:Int=Color.BLACK,width:Int=540){
     tp.color=color;tp.textSize=size
     val layout=android.text.StaticLayout.Builder.obtain(text,0,text.length,tp,width).setIncludePad(false).build()
     canvas.save();canvas.translate(x,y);layout.draw(canvas);canvas.restore()
    }
    line("MR Bangla Calendar",28f,20f,25f,Color.WHITE)
    line("${months[exportMonth.monthValue-1]} ${bn(exportMonth.year)}",28f,60f,22f,Color.WHITE)
    val days=listOf("রবি","সোম","মঙ্গল","বুধ","বৃহঃ","শুক্র","শনি")
    for(c in 0..6) line(days[c],30f+c*77f,125f,14f)
    val offset=exportMonth.atDay(1).dayOfWeek.value%7
    for(i in 0..41){val x=28f+(i%7)*77f;val y=155f+(i/7)*85f;paint.color=0xffdddddd.toInt();paint.style=android.graphics.Paint.Style.STROKE;canvas.drawRect(x,y,x+77f,y+85f,paint);paint.style=android.graphics.Paint.Style.FILL
     val n=i-offset+1;if(n in 1..exportMonth.lengthOfMonth()){val d=exportMonth.atDay(n);val holiday=specialDays(d).isNotEmpty();if(holiday){paint.color=0xfffff0cf.toInt();canvas.drawRect(x+1,y+1,x+76,y+84,paint)};line(bn(n)+(if(holiday) " ★" else ""),x+7f,y+8f,22f,if(i%7==0 || holiday)0xffb91c1c.toInt() else Color.BLACK,63);line(regionalDate(d).let{if(it=="তথ্য নেই") "—" else it.substringBefore(' ')},x+7f,y+40f,15f,width=63)}
    }
    line(if(prefs.getBoolean("west_bengal",true)) "পশ্চিমবঙ্গ • PAC / আমদানি / আনুমানিক" else "বাংলাদেশ নাগরিক ক্যালেন্ডার",28f,690f,15f)
    line("MR VisionTech • Offline • No Ads",28f,755f,14f)
    pdf.finishPage(page);pdf.writeTo(out)
   } finally {pdf.close()}
  } ?: error("Cannot open output") }.onSuccess{Toast.makeText(this,"PDF সংরক্ষিত",Toast.LENGTH_LONG).show()}.onFailure{Toast.makeText(this,tr("PDF সংরক্ষণ ব্যর্থ"),Toast.LENGTH_LONG).show()}
 }
 private val backupOut=registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json")){ uri -> if(uri!=null) runCatching { val obj=org.json.JSONObject();for((k,v) in prefs.all) if(k.startsWith("diary_") || k.startsWith("event_") || k.startsWith("annual_bengali_")) obj.put(k,v);contentResolver.openOutputStream(uri)!!.bufferedWriter().use{it.write(obj.toString())} }.onSuccess{Toast.makeText(this,"Backup saved",Toast.LENGTH_SHORT).show()}.onFailure{Toast.makeText(this,"Backup failed",Toast.LENGTH_SHORT).show()} }
 private val backupIn=registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()){ uri -> if(uri!=null) runCatching { val obj=org.json.JSONObject(String(contentResolver.openInputStream(uri)?.use{SafeInput.read(it,SafeInput.BACKUP_LIMIT)} ?: error("Cannot open backup"),Charsets.UTF_8));val editor=prefs.edit();for(k in obj.keys()){if((k.startsWith("diary_") || k.startsWith("event_") || k.startsWith("annual_bengali_")) && !prefs.contains(k)){val value=obj.getString(k);if(k.startsWith("annual_bengali_")){require(BengaliAnnual.decode(value)!=null)}else{LocalDate.parse(k.substringAfter("_"));if(k.startsWith("event_")) org.json.JSONArray(value)};editor.putString(k,value)}};check(editor.commit()) }.onSuccess{ReminderReceiver.schedule(this);render();Toast.makeText(this,"Restore complete (existing entries kept)",Toast.LENGTH_LONG).show()}.onFailure{Toast.makeText(this,"Invalid backup",Toast.LENGTH_SHORT).show()} }
 private val panjikaBackup=registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json")){uri->if(uri!=null)runCatching{
  val raw=prefs.getString("panjika_import","{}").orEmpty();contentResolver.openOutputStream(uri)?.bufferedWriter()?.use{it.write(raw)} ?: error("Cannot open output")
 }.onSuccess{Toast.makeText(this,"পঞ্জিকা ব্যাকআপ সংরক্ষিত",Toast.LENGTH_SHORT).show()}.onFailure{Toast.makeText(this,"ব্যাকআপ ব্যর্থ",Toast.LENGTH_SHORT).show()}}
 private val panjikaRestore=registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()){uri->if(uri!=null)runCatching{
  val bytes=contentResolver.openInputStream(uri)?.use{SafeInput.read(it,SafeInput.BACKUP_LIMIT)} ?: error("Cannot open input")
  val incoming=org.json.JSONObject(String(bytes,Charsets.UTF_8));val merged=org.json.JSONObject(prefs.getString("panjika_import","{}").orEmpty());var added=0
  for(key in incoming.keys()){require(LocalDate.parse(key).toString()==key);val row=incoming.getJSONObject(key);require(row.optString("উৎস").isNotBlank() && row.optString("বাংলা তারিখ").isNotBlank());if(!merged.has(key)){merged.put(key,row);added++}}
  prefs.edit().putString("panjika_import",merged.toString()).apply();added
 }.onSuccess{render();Toast.makeText(this,"${bn(it)} দিন যোগ হয়েছে; পুরোনো তথ্য অক্ষত",Toast.LENGTH_LONG).show()}.onFailure{Toast.makeText(this,"অবৈধ বা অতিরিক্ত বড় ব্যাকআপ",Toast.LENGTH_LONG).show()}}
 private var page = "হোম"
 private val palette = intArrayOf(0xff087f68.toInt(),0xff3949ab.toInt(),0xff8e2470.toInt(),0xffad541c.toInt(),0xff455a64.toInt(),0xff55752b.toInt(),0xff006064.toInt(),0xff512da8.toInt(),0xffad1457.toInt(),0xff37474f.toInt(),0xff795548.toInt(),0xff1565c0.toInt())
 private val accent get() = palette[prefs.getInt("color",0).coerceIn(0,palette.lastIndex)]
 private fun hijri(d:LocalDate):String = try { java.time.chrono.HijrahDate.from(d.plusDays(prefs.getInt("hijri_offset",0).toLong())).let { h -> val names=listOf("মহরম","সফর","রবিউল আউয়াল","রবিউস সানি","জমাদিউল আউয়াল","জমাদিউস সানি","রজব","শাবান","রমজান","শাওয়াল","জিলকদ","জিলহজ"); "${bn(h.get(java.time.temporal.ChronoField.DAY_OF_MONTH))} ${names[h.get(java.time.temporal.ChronoField.MONTH_OF_YEAR)-1]} ${bn(h.get(java.time.temporal.ChronoField.YEAR))} হিজরি" } } catch(e:Exception){ "তারিখ উপলব্ধ নয়" }
 private var month = YearMonth.now()
 private var selected = LocalDate.now()
 private var banglaMonthAnchor = LocalDate.now()
 private var rangeStart = LocalDate.now()
 private var touchX=0f
 private var touchY=0f
 override fun dispatchTouchEvent(e:android.view.MotionEvent):Boolean {
  if(page=="ক্যালেন্ডার") { if(e.actionMasked==0){touchX=e.x;touchY=e.y}; if(e.actionMasked==1){val dx=e.x-touchX;val dy=e.y-touchY;if(kotlin.math.abs(dx)>dp(80) && kotlin.math.abs(dx)>2*kotlin.math.abs(dy)){val cancel=android.view.MotionEvent.obtain(e);cancel.action=3;super.dispatchTouchEvent(cancel);cancel.recycle();month=month.plusMonths(if(dx<0)1L else -1L);render();return true}} };return super.dispatchTouchEvent(e)
 }
 private val prefs by lazy { getSharedPreferences("calendar", MODE_PRIVATE) }
 private val months = listOf("জানুয়ারি","ফেব্রুয়ারি","মার্চ","এপ্রিল","মে","জুন","জুলাই","আগস্ট","সেপ্টেম্বর","অক্টোবর","নভেম্বর","ডিসেম্বর")
 private val bnMonths = listOf("বৈশাখ","জ্যৈষ্ঠ","আষাঢ়","শ্রাবণ","ভাদ্র","আশ্বিন","কার্তিক","অগ্রহায়ণ","পৌষ","মাঘ","ফাল্গুন","চৈত্র")
 private fun bn(n:Int) = UiLanguage.digits(n.toString(),false)
 // Bangladesh revised civil calendar, NOT a West Bengal panjika.
 private fun regionalDate(d:LocalDate):String = if(prefs.getBoolean("west_bengal",true)) localPanjika(d)?.optString("বাংলা তারিখ")?.takeIf{it.isNotBlank()} ?: "তথ্য নেই" else bangla(d)
 private fun regionLabel(d:LocalDate=selected):String {
  if(!prefs.getBoolean("west_bengal",true))return "বাংলাদেশ নাগরিক ক্যালেন্ডার"
  if(importedPanjika().optJSONObject(d.toString())!=null)return "পশ্চিমবঙ্গ • আমদানিকৃত (যাচাই করুন)"
  val date=SolarCalendar.date(d) ?: return "পশ্চিমবঙ্গ • তথ্য নেই"
  return if(date.official) "পশ্চিমবঙ্গ • PAC মাসের সূচনা" else "পশ্চিমবঙ্গ • আনুমানিক সৌর গণনা"
 }
 private fun bangla(d:LocalDate):String {
  val startYear = if(d.isBefore(LocalDate.of(d.year,4,14))) d.year-1 else d.year
  var days = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.of(startYear,4,14),d).toInt()
  val lengths = listOf(31,31,31,31,31,31,30,30,30,30,if(java.time.Year.isLeap((startYear+1).toLong()))30 else 29,30)
  var m=0; while(m<11 && days>=lengths[m]) {days-=lengths[m];m++}
  return "${bn(days+1)} ${bnMonths[m]} ${bn(startYear-593)}"
 }
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); previewExportFile=savedInstanceState?.getString("preview_export_file"); dailyExportText=savedInstanceState?.getString("daily_export").orEmpty();exportMonth=runCatching{YearMonth.parse(savedInstanceState?.getString("export_month"))}.getOrDefault(exportMonth); page=savedInstanceState?.getString("page") ?: if(intent.getBooleanExtra("open_prayer",false)) "নামাজের সময়" else if(intent.getBooleanExtra("open_panjika",false)) "পঞ্জিকা" else "হোম";savedInstanceState?.let{state->selected=runCatching{LocalDate.parse(state.getString("selected"))}.getOrDefault(selected);month=runCatching{YearMonth.parse(state.getString("month"))}.getOrDefault(month);banglaMonthAnchor=runCatching{LocalDate.parse(state.getString("bangla_month"))}.getOrDefault(banglaMonthAnchor)};onBackPressedDispatcher.addCallback(this,object:androidx.activity.OnBackPressedCallback(true){override fun handleOnBackPressed(){if(page=="হোম"){com.google.android.material.dialog.MaterialAlertDialogBuilder(this@MainActivity).setTitle(tr("অ্যাপ থেকে বের হবেন? ".trim())).setNegativeButton(tr("না"),null).setPositiveButton(tr("হ্যাঁ")){_,_->finish()}.show()}else{page=if(page.startsWith("সেটিংস •")) "সেটিংস" else if(page in listOf("চন্দ্রতিথি","পঞ্জিকা অনুসন্ধান","জ্যোতির্বিজ্ঞান")) "পঞ্জিকা" else if(page=="সেটিংস" || page=="About App") "আরও" else "হোম";render()}}}); AppCompatDelegate.setDefaultNightMode(prefs.getInt("theme",AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)); render(); if(!prefs.contains("calendar_mode"))chooseMode(); ReminderReceiver.schedule(this); DataSync.schedule(this); val cleanupContext=applicationContext; val protectedPdf=previewExportFile; Thread { runCatching{PrayerPdfActions.cleanup(cleanupContext,protectedPdf)} }.start() }
 private fun panjikaCity()=if(prefs.getBoolean("panjika_use_prayer_geo",false))GeoPrayerStore.place(prefs)?.let{SolarTimes.City(it.name,it.lat,it.lon)} ?: SolarTimes.cities[0] else SolarTimes.cities[prefs.getInt("panjika_city",0).coerceIn(0,SolarTimes.cities.lastIndex)]
 private fun choosePanjikaCity(){android.app.AlertDialog.Builder(this).setTitle(tr("পঞ্জিকার শহর (IST)")).setSingleChoiceItems(SolarTimes.cities.map{it.name}.toTypedArray(),prefs.getInt("panjika_city",0).coerceIn(0,SolarTimes.cities.lastIndex)){dialog,i->prefs.edit().putInt("panjika_city",i).putBoolean("panjika_use_prayer_geo",false).apply();dialog.dismiss();render()}.apply{if(islamic())setNeutralButton(tr("নামাজের অবস্থান")){_,_->if(GeoPrayerStore.place(prefs)!=null){prefs.edit().putBoolean("panjika_use_prayer_geo",true).apply();render()}else Toast.makeText(this@MainActivity,"প্রথমে নামাজের অবস্থান নির্বাচন করুন",Toast.LENGTH_SHORT).show()}}.setNegativeButton(tr("বন্ধ"),null).show()}
 private fun dailyReport(d:LocalDate,city:SolarTimes.City):String = buildString {
  appendLine("দৈনিক পঞ্জিকা • ${dateText(d)}")
  appendLine("${regionalDate(d)} • ${regionLabel(d)}")
  appendLine("${city.name} • IST • আনুমানিক অফলাইন গণনা")
  appendLine();appendLine(SolarTimes.summary(d,city));appendLine()
  MoonTimes.summary(d,city).forEach{appendLine(it)}
  AstroPanjika.summary(d,city).forEach{appendLine(it)}
  SolarCalendar.summary(d,city).forEach{appendLine(it)}
  AstroPanjika.changeSummary(d,city).forEach{appendLine(it)}
  appendLine();SolarTimes.daylightPeriods(d,city).forEach{appendLine(it)}
  TraditionalPeriods.summary(d,city).forEach{appendLine(it)}
  val events=specialDays(d)
  if(events.isNotEmpty()){appendLine();appendLine("বিশেষ দিন (স্থির / আমদানিকৃত)");events.forEach{appendLine(it.second.take(240))}}
  appendLine();appendLine("বারবেলা/কালবেলার সম্মিলিত সময় ও কালরাত্রি: প্রচলিত বারভিত্তিক নিয়ম।")
  val ceremonies=ceremonyDetails(d)
  if(ceremonies.isEmpty())appendLine("শুভমুহূর্ত: আমদানিকৃত তথ্য নেই।") else {
   appendLine("শুভমুহূর্ত • আমদানিকৃত, স্বাধীনভাবে যাচাই করা হয়নি")
   ceremonies.forEach{(key,value)->appendLine("$key: $value")};appendLine("উৎস: ${ceremonySource(d)}")
  }
  appendLine("সরকারি পঞ্জিকা নয়; পূজা, উপবাস বা শুভমুহূর্ত নির্ধারণের আগে যাচাই করুন।")
 }
 private fun shareDaily(d:LocalDate,city:SolarTimes.City){
  val send=android.content.Intent(android.content.Intent.ACTION_SEND).apply{type="text/plain";putExtra(android.content.Intent.EXTRA_TEXT,dailyReport(d,city))}
  startActivity(android.content.Intent.createChooser(send,"দৈনিক পঞ্জিকা শেয়ার"))
 }
 private fun dp(n:Int)=(n*resources.displayMetrics.density).toInt()
 private fun dateText(d:LocalDate) = "${bn(d.dayOfMonth)} ${months[d.monthValue-1]} ${bn(d.year)}"
 private fun tint(base:Int,other:Int,ratio:Float)=androidx.core.graphics.ColorUtils.blendARGB(base,other,ratio)
 private fun gradient(c:Int,r:Int=20)=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(c,tint(c,Color.BLACK,0.32f))).apply{cornerRadius=dp(r).toFloat()}
 private fun rounded(c:Int,r:Int=16)=GradientDrawable().apply{setColor(c);cornerRadius=dp(r).toFloat()}
 private val prayerHandler=android.os.Handler(android.os.Looper.getMainLooper())
 private var prayerActive=false
 private var homeEdit=false
 private val prayerDayCache=mutableMapOf<LocalDate,String?>()
 private val homePrayerViews=mutableListOf<Pair<TextView,TextView>>()
 private val prayerViews=mutableListOf<Pair<TextView,Boolean>>()
 private val prayerTick=object:Runnable{override fun run(){if(!prayerActive || isDestroyed)return;updatePrayerViews();if(prayerViews.isNotEmpty() || prayerRings.isNotEmpty() || homePrayerViews.isNotEmpty())prayerHandler.postDelayed(this,1000)}}
 override fun onResume(){super.onResume();prayerDayCache.clear();prayerActive=true;prayerGpsAttempted=false;if(islamic() && prefs.contains("calendar_mode") && page in listOf("হোম","নামাজের সময়","রমজান ক্যালেন্ডার") && GeoPrayerStore.auto(prefs) && prayerLocation.permitted())startPrayerGps(false);PrayerNotice.schedule(this);ReminderReceiver.schedule(this);startPrayerTick();if(page=="কিবলা" && qiblaAuto && qiblaLocation.permitted())qiblaRefresh?.invoke()}
 override fun onPause(){prayerLocation.cancel();qiblaLocation.cancel();prayerActive=false;prayerHandler.removeCallbacks(prayerTick);super.onPause()}
 override fun onDestroy(){prayerLocation.cancel();placeSearchGeneration++;manualSyncGeneration++;qiblaLocation.cancel();qiblaRefresh=null;qiblaStatus=null;prayerActive=false;prayerHandler.removeCallbacks(prayerTick);prayerViews.clear();homePrayerViews.clear();prayerRings.clear();super.onDestroy()}
 override fun onRequestPermissionsResult(requestCode:Int,permissions:Array<out String>,grantResults:IntArray){super.onRequestPermissionsResult(requestCode,permissions,grantResults);if(requestCode==44 || requestCode==42){PrayerNotice.schedule(this);ReminderReceiver.schedule(this)};if(requestCode==46 && islamic()){if(prayerLocation.permitted())startPrayerGps(false,true) else {prayerGpsStatus="লোকেশন অনুমতি নেই; সংরক্ষিত অবস্থান বা গ্রাম নির্বাচন করুন";if(page=="নামাজের সময়")render()}};if(requestCode==45 && page=="কিবলা"){if(qiblaLocation.permitted())qiblaRefresh?.invoke() else qiblaStatus?.text=if(english()) "Location Permission Denied; Choose A City Or Retry" else "লোকেশনের অনুমতি দেওয়া হয়নি; শহর নির্বাচন করুন অথবা আবার চেষ্টা করুন"}}
 private fun startPrayerTick(){prayerHandler.removeCallbacks(prayerTick);if(prayerViews.isNotEmpty() || prayerRings.isNotEmpty() || homePrayerViews.isNotEmpty()){updatePrayerViews();if(prayerActive)prayerHandler.postDelayed(prayerTick,1000)}}
 private fun updatePrayerViews(){
  val now=java.time.ZonedDateTime.now(PrayerCountdown.zone);val city=GeoPrayerStore.place(prefs)?.name ?: "লোকেশন নির্বাচন করুন"
  val cache=prayerDayCache
  cache.keys.retainAll(setOf(now.toLocalDate().minusDays(1),now.toLocalDate(),now.toLocalDate().plusDays(1)))
  fun read(d:LocalDate):String? {if(!cache.containsKey(d))cache[d]=GeoPrayerStore.text(prefs,d);return cache[d]}
  fun line(title:String,names:List<String>):String {
   val target=PrayerCountdown.next(now,names,::read) ?: return if(english()) "Check Location Or Calculation Data" else "$title: লোকেশন বা গণনার তথ্য যাচাই করুন"
   val day=if(target.at.toLocalDate()==now.toLocalDate()) (if(english()) "Today" else "আজ") else (if(english()) "Tomorrow" else "আগামীকাল")
   val name=if(english()) mapOf("ফজর" to "Fajr","যোহর" to "Dhuhr","আসর" to "Asr","মাগরিব" to "Maghrib","ইশা" to "Isha")[target.name] ?: target.name else target.name
   val remaining=PrayerCountdown.remaining(now,target).let{if(english())it.map{c->if(c in '০'..'৯') ('0'+(c-'০')) else c}.joinToString("") else it}
   return "${if(english()) when(title){"সেহরির সময়সীমা (ফজর)"->"Sehri Ends";"ইফতার"->"Iftar";"পরবর্তী নামাজ"->"Next Prayer";else->tr(title)} else title} • $name ($day ${target.at.toLocalTime()})\n$remaining"
  }
  if(prayerRings.isNotEmpty()){
   val target=PrayerCountdown.next(now,PrayerCountdown.prayers,::read)
   val previous=target?.let{(listOf(now.toLocalDate().minusDays(1),now.toLocalDate()).flatMap{d->PrayerCountdown.parse(read(d)).values.map{d.atTime(it).atZone(PrayerCountdown.zone)}}).filter{it<=now}.maxOrNull()}
   val fraction=if(target!=null && previous!=null)PrayerUiMath.fraction(java.time.Duration.between(previous,now).seconds,java.time.Duration.between(previous,target.at).seconds) else 0f
   for(ring in prayerRings)ring.update(fraction,target!=null, target?.let{PrayerCountdown.remaining(now,it)}?.let{if(english())it.map{c->if(c in '০'..'৯') ('0'+(c-'০')) else c}.joinToString("") else it} ?: "—")
  }
  if(homePrayerViews.isNotEmpty()){
   val target=PrayerCountdown.next(now,PrayerCountdown.prayers,::read)
   val countdown=target?.let{UiLanguage.digits(PrayerCountdown.remaining(now,it),english())} ?: "—"
   val info=line("পরবর্তী নামাজ",PrayerCountdown.prayers).substringBeforeLast("\n")+"\n$city • IST"
   for((clock,detail) in homePrayerViews){if(clock.text.toString()!=countdown)clock.text=countdown;if(detail.text.toString()!=info)detail.text=info}
  }
  for((view,fasting) in prayerViews){val updated=if(fasting) "$city • IST\n"+line("সেহরির সময়সীমা (ফজর)",listOf("ফজর"))+"\n"+line("ইফতার",listOf("মাগরিব")) else "$city • IST\n"+line("পরবর্তী নামাজ",PrayerCountdown.prayers);if(view.text.toString()!=updated)view.text=updated}
 }
 private val prayerRings=mutableListOf<PrayerRing>()
 private fun attachPrayerCountdown(view:TextView,fasting:Boolean=false){prayerViews.add(view to fasting);startPrayerTick()}
 private val qiblaLocation by lazy { QiblaLocation(this) }
 private var qiblaRefresh:(()->Unit)?=null
 private var qiblaStatus:TextView?=null
 private var qiblaAuto=true
 private var lastRenderedPage = ""
 private val islamicPages=setOf("হিজরি","নামাজের সময়","রমজান ক্যালেন্ডার","কিবলা","তসবিহ ও দোয়া","সেটিংস • ইসলামিক")
 private fun english()=prefs.getString("ui_language","bn")=="en"
 private fun tr(value:String):String=if(english()) UiLanguage.translate(value) else value
 private fun chooseLanguage(){android.app.AlertDialog.Builder(this).setTitle(if(english()) "Language" else "ভাষা").setSingleChoiceItems(arrayOf("বাংলা","English"),if(english())1 else 0){dialog,i->prefs.edit().putString("ui_language",if(i==1)"en" else "bn").apply();dialog.dismiss();render()}.show()}
 private fun islamic()=prefs.getString("calendar_mode", "") == "muslim"
 private fun chooseMode(){
  val content=LinearLayout(this).apply{orientation=1;setPadding(dp(24),dp(16),dp(24),dp(16))}
  content.addView(ImageView(this).apply{setImageResource(R.mipmap.ic_launcher);scaleType=ImageView.ScaleType.FIT_CENTER},LinearLayout.LayoutParams(-1,dp(90)))
  content.addView(TextView(this).apply{text=if(english()) "Choose the services you want to see. You can change this later in Settings." else "আপনার পছন্দের পরিষেবা নির্বাচন করুন। পরে সেটিংস থেকে পরিবর্তন করা যাবে।";textSize=16f;setPadding(0,dp(12),0,dp(12))})
  val dialog=com.google.android.material.dialog.MaterialAlertDialogBuilder(this).setTitle("MR Bangla Calendar").setView(content).setCancelable(prefs.contains("calendar_mode")).create()
  for((mode,title,detail) in listOf(Triple("hindu","হিন্দু / Hindu",if(english()) "Calendar, Panjika and general holidays" else "ক্যালেন্ডার, পঞ্জিকা ও সাধারণ ছুটি"),Triple("muslim","মুসলিম / Muslim",if(english()) "All services including prayer and Hijri" else "নামাজ ও হিজরিসহ সমস্ত পরিষেবা"))){
   content.addView(MaterialButton(this).apply{text=if(english()) title.substringAfter(" / ") else title.substringBefore(" / ");isAllCaps=false;setOnClickListener{prefs.edit().putString("calendar_mode",mode).apply();if(mode=="hindu"){prayerLocation.cancel();qiblaLocation.cancel();placeSearchGeneration++;getSystemService(android.app.NotificationManager::class.java).cancel(440)};PrayerNotice.schedule(this@MainActivity);page="হোম";dialog.dismiss();render()}},LinearLayout.LayoutParams(-1,dp(56)))
   content.addView(TextView(this).apply{text=detail;textSize=13f;setPadding(dp(8),0,dp(8),dp(12))})
  };dialog.show()
 }
 private fun artworkNames():Array<String> = if(english()) arrayOf("Automatic", "Seasonal", "Time of day", "Bengal landscape", "Mosque", "Night sky", "Ramadan", "Original") else arrayOf("স্বয়ংক্রিয়", "ঋতু অনুযায়ী", "দিনের সময় অনুযায়ী", "গ্রামবাংলা", "মসজিদ", "রাতের আকাশ", "রমজান", "আগের অলংকরণ")
 private fun artworkChoice(key:String,default:Int){
  val ids=artworkNames().indices.filter{islamic() || it !in listOf(4,6)}
  val names=artworkNames();val current=ids.indexOf(prefs.getInt(key,default)).coerceAtLeast(0)
  android.app.AlertDialog.Builder(this).setTitle(if(english()) "Header artwork" else "হেডার অলংকরণ").setSingleChoiceItems(ids.map{names[it]}.toTypedArray(),current){dialog,i->prefs.edit().putInt(key,ids[i]).apply();dialog.dismiss();render()}.setNegativeButton(if(english()) "Cancel" else "বাতিল",null).show()
 }
 private fun artworkLabel(key:String,default:Int):String {val i=prefs.getInt(key,default).coerceIn(0,7);return artworkNames()[if(!islamic() && i in listOf(4,6))0 else i]}
 private fun decorate(base:android.graphics.drawable.Drawable,key:String,default:Int,original:Int):HeroArtwork {
  val now=java.time.ZonedDateTime.now(PrayerCountdown.zone)
  val mode=prefs.getInt(key,default)
  return HeroArtwork(base,ArtworkPolicy.choose(mode,now.toLocalDate(),now.hour,islamic(),prefs.getInt("hijri_offset",0),original),if(mode in listOf(0,2))ArtworkPolicy.period(now.hour) else -1)
 }
 private fun render(){
  if(!islamic() && page in islamicPages)page="হোম"

  qiblaLocation.cancel();qiblaRefresh=null;qiblaStatus=null
  prayerHandler.removeCallbacks(prayerTick);prayerViews.clear();homePrayerViews.clear();prayerRings.clear();prayerDayCache.clear()
  if(page!="হোম")homeEdit=false
  val changedPage = lastRenderedPage != page
  lastRenderedPage = page
  CalendarWidget.refreshIfChanged(this)
  val style = if(page=="হোম") prefs.getInt("dashboard_style",0).coerceIn(0,6).let{if(it==5 && !islamic())0 else it} else 0
  val colors = intArrayOf(accent,0xff00695c.toInt(),0xff4338ca.toInt(),0xffb91c1c.toInt(),0xff07549b.toInt(),0xff07523c.toInt(),0xff087e9b.toInt())
  val homeAccent=colors[style]
  val dark = style==6 || resources.configuration.uiMode and 48 == 32
  val black = dark && prefs.getBoolean("amoled",false)
  val fg=if(dark) Color.WHITE else Color.rgb(22,45,48)
  val homeBackground=if(black) Color.BLACK else if(dark) 0xff101d2b.toInt() else if(style==0) 0xffeff7f5.toInt() else tint(homeAccent,Color.WHITE,0.94f)
  val compactScreen=resources.configuration.screenWidthDp<360 || resources.configuration.fontScale>=1.3f
  val motionEnabled=android.animation.ValueAnimator.areAnimatorsEnabled()
  val sidePadding=if(compactScreen) 8 else if(resources.configuration.screenWidthDp>=600) 24 else 16
  val root=LinearLayout(this).apply {orientation=1;setPadding(dp(sidePadding),dp(4),dp(sidePadding),dp(16));setBackgroundColor(homeBackground)}
  val shell=LinearLayout(this).apply{orientation=1;setBackgroundColor(homeBackground)}
  window.statusBarColor=Color.TRANSPARENT; window.navigationBarColor=Color.TRANSPARENT
  androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window,false)
  androidx.core.view.WindowCompat.getInsetsController(window,window.decorView).apply {isAppearanceLightStatusBars=!dark;isAppearanceLightNavigationBars=!dark}
  val scroll=ScrollView(this).apply {addView(root);isFillViewport=true;isVerticalScrollBarEnabled=false;clipToPadding=false};shell.addView(scroll,LinearLayout.LayoutParams(-1,0,1f));setContentView(shell);if(changedPage && motionEnabled){root.alpha=0f;root.animate().alpha(1f).setDuration(120).start()}
  androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(shell){v,insets->val bars=insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars() or androidx.core.view.WindowInsetsCompat.Type.displayCutout());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);insets};androidx.core.view.ViewCompat.requestApplyInsets(shell)
  val bottom=LinearLayout(this).apply{setBackgroundColor(if(black) Color.BLACK else if(dark) 0xff25323b.toInt() else Color.WHITE)};shell.addView(bottom)
  val navItems=listOf("হোম" to "⌂","ক্যালেন্ডার" to "▦","পঞ্জিকা" to "▤","আরও" to "⋯")
  for((index,entry) in navItems.withIndex()){bottom.addView(LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;minimumHeight=dp(64);setPadding(0,dp(4),0,dp(4));contentDescription=tr(entry.first);val item=entry.first;val active=page==item || (item=="আরও" && page !in listOf("হোম","ক্যালেন্ডার","পঞ্জিকা"));addView(ImageView(this@MainActivity).apply{setImageResource(listOf(R.drawable.nav_0,R.drawable.nav_1,R.drawable.nav_2,R.drawable.nav_3)[index]);setColorFilter(if(active && !dark)accent else fg);setPadding(dp(16),dp(4),dp(16),dp(4));if(active)background=rounded(if(dark)0xff35434a.toInt() else 0xffd6eee5.toInt(),20)},LinearLayout.LayoutParams(dp(56),dp(32)));addView(TextView(this@MainActivity).apply{text=tr(item);textSize=11f;gravity=Gravity.CENTER;maxLines=2;setTextColor(fg)});setOnClickListener{page=item;render()}},LinearLayout.LayoutParams(0,-2,1f).apply{gravity=Gravity.CENTER_VERTICAL})}
  fun label(s:String,size:Float, parent:LinearLayout=root):TextView=TextView(this).apply{text=tr(s);textSize=size;typeface=android.graphics.Typeface.create(listOf("sans-serif","sans-serif","serif")[prefs.getInt("font_style",0).coerceIn(0,2)],0);setTextColor(fg);setPadding(dp(8),dp(6),dp(8),dp(6));if(size>=19f)setTypeface(typeface,android.graphics.Typeface.BOLD);parent.addView(this)}
  val surface=if(black)0xff171717.toInt() else if(dark)0xff25323b.toInt() else Color.WHITE
  fun homeText(b:String,e:String)=if(english())e else b
  val calStyle=prefs.getInt("premium_calendar_style",0).coerceIn(0,2)
  val calSize=prefs.getInt("premium_calendar_size",1).coerceIn(0,2)
  val calFont=prefs.getInt("premium_calendar_font",1).coerceIn(0,2)
  val calAccent=when(calStyle){1->0xff075b50.toInt();2->0xff64449b.toInt();else->accent}
  fun calChoice(key:String,b:String,e:String,options:Array<String>,default:Int){android.app.AlertDialog.Builder(this).setTitle(homeText(b,e)).setSingleChoiceItems(options,prefs.getInt(key,default).coerceIn(options.indices)){dialog,i->prefs.edit().putInt(key,i).apply();dialog.dismiss();render()}.setNegativeButton(tr("বন্ধ"),null).show()}
  fun calStyleChoice(){calChoice("premium_calendar_style","ক্যালেন্ডার ডিজাইন","Calendar design",arrayOf("Classic","Emerald Seasonal","Royal Panjika"),0)}
  fun calCellHeight(base:Int)=base+listOf(-8,0,16)[calSize]
  fun calTextSize(base:Float)=base+listOf(-1f,0f,1f)[calFont]
  fun calFill(holiday:Boolean,chosen:Boolean,today:Boolean):Int=when{chosen->calAccent;today->tint(surface,calAccent,0.18f);holiday && calStyle!=0->if(dark)0xff514327.toInt() else 0xffffedc7.toInt();calStyle==1->tint(surface,calAccent,0.07f);calStyle==2->tint(surface,calAccent,0.13f);else->surface}
  fun seasonText(d:LocalDate):String{val index=bnMonths.indexOf(regionalDate(d).trim().split(Regex("\\s+")).getOrNull(1));return if(index in 0..11)homeText(listOf("☀ গ্রীষ্ম","☂ বর্ষা","☁ শরৎ","◈ হেমন্ত","❄ শীত","✿ বসন্ত")[index/2],listOf("Summer","Monsoon","Autumn","Late autumn","Winter","Spring")[index/2]) else "—"}
  fun button(s:String,parent:LinearLayout=root, action:()->Unit){parent.addView(MaterialButton(this).apply{text=tr(s);isAllCaps=false;textSize=14f;cornerRadius=dp(16);minimumHeight=dp(48);minHeight=dp(48);insetTop=dp(3);insetBottom=dp(3);setTextColor(Color.WHITE);setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));setOnClickListener{action()}},if(parent.orientation==LinearLayout.VERTICAL) LinearLayout.LayoutParams(-1,-2) else LinearLayout.LayoutParams(0,-2,1f))}
  val groups=listOf(
   "ক্যালেন্ডার ও পঞ্জিকা" to listOf("ক্যালেন্ডার" to R.drawable.nav_1,"বাংলা মাস" to R.drawable.nav_1,"পঞ্জিকা" to R.drawable.nav_2,"উৎসব ও ছুটি" to R.drawable.nav_9,"শুভদিন" to R.drawable.menu_sun,"চন্দ্রতিথি" to R.drawable.menu_moon,"জ্যোতির্বিজ্ঞান" to R.drawable.menu_stars),
   "ইসলামিক পরিষেবা" to listOf("হিজরি" to R.drawable.nav_4,"নামাজের সময়" to R.drawable.nav_10,"রমজান ক্যালেন্ডার" to R.drawable.menu_ramadan,"কিবলা" to R.drawable.dashboard_compass,"তসবিহ ও দোয়া" to R.drawable.menu_tasbih),
   "ব্যক্তিগত ও টুলস" to listOf("স্মার্ট অনুসন্ধান" to R.drawable.menu_search,"ডায়েরি" to R.drawable.nav_7,"রিমাইন্ডার" to R.drawable.nav_8,"Date Converter" to R.drawable.nav_5,"বয়স গণনা" to R.drawable.nav_6,"দিন গণনা" to R.drawable.nav_1),
   "অ্যাপ" to listOf("সেটিংস" to R.drawable.nav_11,"About App" to R.drawable.nav_12))
  val shortcutCatalog=groups.take(3).flatMap{it.second}.map{if(it.first=="কিবলা") it.first to R.drawable.dashboard_compass else it}.distinctBy{it.first}
  val shortcutIds=shortcutCatalog.map{it.first}
  fun shortcutPrefs(key:String)=prefs.getString(key,"").orEmpty().split("|").filter{it in shortcutIds}.distinct()
  fun shortcutSave(key:String,items:List<String>){prefs.edit().putString(key,items.joinToString("|")).apply()}
  fun tileHeight(id:String,default:Int):Int {val sizes=runCatching{org.json.JSONObject(prefs.getString("home_tile_heights","{}")!!)}.getOrDefault(org.json.JSONObject());return when(sizes.optInt(id,0)){1->(default*0.85).toInt().coerceAtLeast(48);2->default;3->(default*1.25).toInt();else->default}}
  fun shortcutOrder()=shortcutPrefs("home_shortcut_order")+shortcutIds.filterNot{it in shortcutPrefs("home_shortcut_order")}
  fun go(destination:String){page=destination;render()}
  fun editTile(id:String){
   val pinned=shortcutPrefs("home_shortcut_pinned");val hidden=shortcutPrefs("home_shortcut_hidden")
   val actions=arrayOf(if(id in pinned)homeText("পিন সরান","Unpin") else homeText("পিন করুন","Pin"),homeText("লুকান","Hide"),homeText("কার্ডের উচ্চতা","Card height"),homeText("আগে আনুন","Move earlier"),homeText("পরে নিন","Move later"))
   android.app.AlertDialog.Builder(this).setTitle(tr(id)).setItems(actions){_,n->when(n){
    0->{shortcutSave("home_shortcut_pinned",if(id in pinned)pinned-id else pinned+id);render()}
    1->{shortcutSave("home_shortcut_hidden",(hidden+id).distinct());render()}
    2->{val data=runCatching{org.json.JSONObject(prefs.getString("home_tile_heights","{}")!!)}.getOrDefault(org.json.JSONObject());android.app.AlertDialog.Builder(this).setTitle(actions[2]).setSingleChoiceItems(arrayOf("Auto","Compact","Medium","Large"),data.optInt(id,0).coerceIn(0,3)){d,i->if(i==0)data.remove(id) else data.put(id,i);prefs.edit().putString("home_tile_heights",data.toString()).apply();d.dismiss();render()}.show()}
    else->{val key=if(id in pinned)"home_shortcut_pinned" else "home_shortcut_order";val order=(if(id in pinned)pinned else shortcutOrder()).toMutableList();val a=order.indexOf(id);val b=a+if(n==3)-1 else 1;if(a>=0 && b in order.indices){java.util.Collections.swap(order,a,b);shortcutSave(key,order);render()}}
   }}.setNegativeButton(tr("বন্ধ"),null).show()
  }
  fun panel(parent:LinearLayout=root):LinearLayout=LinearLayout(this).apply{orientation=1;background=rounded(surface,20);setPadding(dp(8),dp(6),dp(8),dp(6));parent.addView(this,LinearLayout.LayoutParams(-1,-2).apply{setMargins(0,dp(4),0,dp(10))})}
  fun settingRow(title:String,detail:String="",parent:LinearLayout=root,icon:Int=R.drawable.nav_11,action:()->Unit){
   val row=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;minimumHeight=dp(54);setPadding(dp(8),dp(5),dp(8),dp(5));isClickable=true;isFocusable=true;val value=android.util.TypedValue();theme.resolveAttribute(android.R.attr.selectableItemBackground,value,true);if(value.resourceId!=0)setBackgroundResource(value.resourceId)}
   parent.addView(row,LinearLayout.LayoutParams(-1,-2));row.addView(ImageView(this).apply{setImageResource(icon);setColorFilter(if(dark)fg else accent);setPadding(dp(8),dp(8),dp(8),dp(8));background=rounded(if(dark)0xff35434a.toInt() else 0xffe1f0ec.toInt(),12)},LinearLayout.LayoutParams(dp(36),dp(36)))
   val texts=LinearLayout(this).apply{orientation=1;setPadding(dp(12),0,dp(8),0)};row.addView(texts,LinearLayout.LayoutParams(0,-2,1f));label(UiLanguage.menuLabel(title,english()),15f,texts).apply{setPadding(0,0,0,0);setTypeface(typeface,android.graphics.Typeface.BOLD)};if(detail.isNotBlank())label(UiLanguage.menuLabel(detail,english()),12f,texts).apply{setPadding(0,dp(3),0,0);alpha=if(dark)0.90f else 0.78f};label("›",24f,row).apply{alpha=if(dark)0.85f else 0.65f};row.setOnClickListener{action()}
  }
  fun toggleRow(title:String,detail:String,key:String,parent:LinearLayout,default:Boolean=true){
   val item=com.google.android.material.materialswitch.MaterialSwitch(this).apply{text=tr(title);setTextColor(fg);textSize=16f;minimumHeight=dp(48);setPadding(dp(8),dp(3),dp(8),dp(3));isChecked=prefs.getBoolean(key,default)}
   parent.addView(item,LinearLayout.LayoutParams(-1,-2));if(detail.isNotBlank())label(detail,12f,parent).apply{alpha=if(dark)0.90f else 0.75f;setPadding(dp(10),0,dp(10),dp(8))}
   item.setOnCheckedChangeListener{_,checked->prefs.edit().putBoolean(key,checked).apply();if(key.startsWith("widget_"))CalendarWidget.refreshIfChanged(this)}
  }
  // The drawer is for navigation/settings; More is the service catalog.
  fun drawerMenu(parent:LinearLayout,close:()->Unit){
   val main=panel(parent)
   for((item,icon) in listOf("হোম" to R.drawable.nav_0,"আরও" to R.drawable.nav_3,"সেটিংস" to R.drawable.nav_11)){
    settingRow(if(item=="আরও") "সব পরিষেবা" else item,"",main,icon){close();go(item)}
   }
   label(homeText("অ্যাপ নিয়ন্ত্রণ","App controls"),14f,parent)
   val controls=panel(parent)
   settingRow("ডিজাইন","",controls,R.drawable.nav_11){close();go("সেটিংস • ডিজাইন")}
   settingRow("ভাষা","",controls,R.drawable.menu_language){close();chooseLanguage()}
   settingRow("নোটিফিকেশন","",controls,R.drawable.nav_8){close();go("সেটিংস • নোটিফিকেশন")}
   settingRow("About App","",controls,R.drawable.nav_12){close();go("About App")}
   settingRow(homeText("বের হোন","Exit"),"",controls,R.drawable.menu_exit){close();com.google.android.material.dialog.MaterialAlertDialogBuilder(this).setTitle(tr("অ্যাপ থেকে বের হবেন?")).setNegativeButton(tr("না"),null).setPositiveButton(tr("হ্যাঁ")){_,_->finish()}.show()}
  }
  fun serviceCatalog(parent:LinearLayout){
   val visible=groups.take(3).filter{islamic() || it.first!="ইসলামিক পরিষেবা"}
   for((heading,entries) in visible){
    label(heading,16f,parent).apply{setTypeface(typeface,android.graphics.Typeface.BOLD)}
    val services=entries.filterNot{it.first in setOf("ক্যালেন্ডার","পঞ্জিকা")}
    val columns=if(resources.configuration.screenWidthDp<320 || resources.configuration.fontScale>=1.5f) 1 else 2
    for(chunk in services.chunked(columns)){
     val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.TOP};parent.addView(row,LinearLayout.LayoutParams(-1,-2))
     for((item,icon) in chunk){
      val tile=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;minimumHeight=dp(88);setPadding(dp(8),dp(9),dp(8),dp(9));background=rounded(surface,18);isClickable=true;isFocusable=true;contentDescription=UiLanguage.menuLabel(item,english());setOnClickListener{go(item)}}
      row.addView(tile,LinearLayout.LayoutParams(0,-2,1f).apply{setMargins(dp(3),dp(3),dp(3),dp(3))})
      tile.addView(ImageView(this).apply{setImageResource(icon);setColorFilter(if(dark)fg else accent);setPadding(dp(7),dp(7),dp(7),dp(7));background=rounded(tint(surface,accent,0.12f),12)},LinearLayout.LayoutParams(dp(36),dp(36)))
      label(UiLanguage.menuLabel(item,english()),14f,tile).apply{gravity=Gravity.CENTER;setPadding(0,dp(5),0,0)}
     }
     repeat(columns-chunk.size){row.addView(android.view.View(this),LinearLayout.LayoutParams(0,1,1f))}
    }
   }
  }
  val toolbar=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;setPadding(0,dp(4),0,dp(8))};root.addView(toolbar)
  fun toolbarAction(symbol:String,description:String,action:()->Unit){toolbar.addView(TextView(this).apply{text=symbol;textSize=25f;gravity=Gravity.CENTER;setTextColor(fg);contentDescription=tr(description);background=rounded(surface,14);setOnClickListener{action()}},LinearLayout.LayoutParams(dp(48),dp(48)))}
  toolbarAction(if(page.startsWith("সেটিংস •")) "‹" else "☰",if(page.startsWith("সেটিংস •")) "সেটিংসে ফিরুন" else "নেভিগেশন মেনু"){
   if(page.startsWith("সেটিংস •"))go("সেটিংস") else {val dialog=android.app.Dialog(this);val menu=LinearLayout(this).apply{orientation=1;setPadding(dp(14),dp(20),dp(14),dp(20));setBackgroundColor(if(dark)0xff121b24.toInt() else 0xffeff7f5.toInt())};val header=LinearLayout(this).apply{orientation=1;background=gradient(accent);setPadding(dp(12),dp(12),dp(12),dp(12))};menu.addView(header,LinearLayout.LayoutParams(-1,-2));header.addView(ImageView(this).apply{setImageResource(R.mipmap.ic_launcher);scaleType=ImageView.ScaleType.FIT_CENTER},LinearLayout.LayoutParams(dp(52),dp(52)));label("MR Bangla Calendar",20f,header).setTextColor(Color.WHITE);label(if(islamic()) "বাংলা • ইংরেজি • হিজরি" else "বাংলা • ইংরেজি",13f,header).setTextColor(Color.WHITE);drawerMenu(menu){dialog.dismiss()};menu.addView(android.view.View(this),LinearLayout.LayoutParams(1,0,1f));label("MR VisionTech • v6.1.8",12f,menu).gravity=Gravity.CENTER;dialog.setContentView(ScrollView(this).apply{isFillViewport=true;addView(menu,android.widget.FrameLayout.LayoutParams(-1,-1))});dialog.show();dialog.window?.apply{setBackgroundDrawableResource(android.R.color.transparent);setLayout((resources.displayMetrics.widthPixels*0.85).toInt(),-1);setGravity(Gravity.START or Gravity.TOP)}}
  }
  toolbar.addView(TextView(this).apply{text=if(page=="হোম") "MR Bangla Calendar" else UiLanguage.menuLabel(page.substringAfter("সেটিংস • "),english());textSize=19f;setTypeface(null,android.graphics.Typeface.BOLD);setTextColor(fg);setPadding(dp(12),0,dp(8),0);maxLines=2},LinearLayout.LayoutParams(0,-2,1f))
  if(page!="স্মার্ট অনুসন্ধান" && !page.startsWith("সেটিংস"))toolbarAction("⌕","স্মার্ট অনুসন্ধান"){go("স্মার্ট অনুসন্ধান")}
  if(!page.startsWith("সেটিংস"))toolbarAction("⚙","সেটিংস"){go("সেটিংস")}

  if(page!="ক্যালেন্ডার"){
   when(page){
    "হোম","আরও" -> {
     if(page=="হোম") {
      val today=LocalDate.now();val hero=LinearLayout(this).apply{orientation=1;background=if(style==0) gradient(accent,24) else GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(homeAccent,when(style){2->0xffa21caf.toInt();3->0xffb45309.toInt();5->0xff153e2c.toInt();6->0xff101d2b.toInt();else->tint(homeAccent,Color.BLACK,0.35f)})).apply{cornerRadius=dp(24).toFloat();if(style==5 || style==6)setStroke(dp(1),0xffd4af69.toInt())};setPadding(dp(14),dp(12),dp(14),dp(12))};root.addView(hero,LinearLayout.LayoutParams(-1,-2).apply{setMargins(0,dp(4),0,dp(10))});if(prefs.getBoolean("home_art",true))hero.background=decorate(hero.background,"home_art_mode",0,if(islamic() && style==5)1 else if(style==6)2 else 0)
      val hour=java.time.LocalTime.now().hour
      val greeting=when(hour){in 5..11->homeText("শুভ সকাল","Good morning");in 12..16->homeText("শুভ অপরাহ্ণ","Good afternoon");in 17..20->homeText("শুভ সন্ধ্যা","Good evening");else->homeText("শুভ রাত্রি","Good night")}
      label(greeting,15f,hero).setTextColor(Color.WHITE)
      label(homeText("আজ • ${dateText(today)}",today.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy",java.util.Locale.ENGLISH))),14f,hero).setTextColor(Color.WHITE)
      label(regionalDate(today),if(style==3 || style==5)32f else 28f,hero).setTextColor(Color.WHITE)
      label(regionLabel(today)+(if(islamic() && prefs.getBoolean("home_hijri",true)) " • ${hijri(today)}" else ""),14f,hero).setTextColor(Color.WHITE)
      val city=panjikaCity();val tithi=if(prefs.getBoolean("home_tithi",true)) AstroPanjika.summary(today,city).firstOrNull{it.startsWith("তিথি:")}.orEmpty() else ""
      if(tithi.isNotBlank())label("$tithi • ${city.name} (আনু.)",14f,hero).setTextColor(Color.WHITE)
      label("আজকের পঞ্জিকা দেখুন ›",15f,hero).apply{setTextColor(Color.WHITE);minimumHeight=dp(48);gravity=Gravity.CENTER_VERTICAL;background=rounded(0x26FFFFFF,12);isFocusable=true;setOnClickListener{selected=today;month=YearMonth.from(today);go("পঞ্জিকা")}}
     }
     if(page=="আরও"){label("সব পরিষেবা",22f);serviceCatalog(root)}else{
      if(prefs.getBoolean("home_quick",true)){
      val editRow=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL};root.addView(editRow)
      label("প্রয়োজনীয় পরিষেবা",19f,editRow).apply{layoutParams=LinearLayout.LayoutParams(0,-2,1f)}
      editRow.addView(TextView(this).apply{text=if(homeEdit)homeText("সম্পন্ন","Done") else homeText("✎ সম্পাদনা","✎ Edit");textSize=14f;setTextColor(accent);gravity=Gravity.CENTER;minimumHeight=dp(48);setPadding(dp(12),0,dp(12),0);setOnClickListener{homeEdit=!homeEdit;render()}},LinearLayout.LayoutParams(-2,-2))
      if(homeEdit){label(homeText("কার্ডে চাপ দিয়ে সম্পাদনা করুন।","Tap a card to customize it."),13f);button(homeText("সব কার্ড ও বিন্যাস সেটিংস","All cards and layout settings")){go("সেটিংস • ড্যাশবোর্ড")}}
      val quick=listOf("ক্যালেন্ডার" to R.drawable.nav_1,"পঞ্জিকা" to R.drawable.nav_2,"উৎসব ও ছুটি" to R.drawable.nav_9,"নামাজের সময়" to R.drawable.nav_10,"কিবলা" to R.drawable.dashboard_compass,"রিমাইন্ডার" to R.drawable.nav_8) + (if(style in listOf(1,2,4,5,6)) listOf("হিজরি" to R.drawable.nav_4,"রমজান ক্যালেন্ডার" to R.drawable.menu_ramadan,"ডায়েরি" to R.drawable.nav_7,"Date Converter" to R.drawable.nav_5) else emptyList())
      val cardSize=prefs.getInt("home_card_size",0).coerceIn(0,3)
      val columns=when(cardSize){1->4;2->3;3->2;else->when(style){1,2,6->4;3->2;else->3}}.coerceAtMost(if(compactScreen) 2 else 4)
      val tileColors=intArrayOf(0xff1262a3.toInt(),0xff7938a9.toInt(),0xffba285c.toInt(),0xff087f68.toInt(),0xff1666b4.toInt(),0xffb65b13.toInt())
      val pinned=shortcutPrefs("home_shortcut_pinned")
      val hidden=shortcutPrefs("home_shortcut_hidden")
      val custom=prefs.contains("home_shortcut_order")
      val base=if(custom) shortcutOrder() else quick.map{it.first}
      val visible=(pinned+base).distinct().filter{it !in hidden && (islamic() || it !in islamicPages)}.mapNotNull{id->shortcutCatalog.firstOrNull{it.first==id}}
      for(group in visible.chunked(columns)){
       val r=LinearLayout(this);root.addView(r,LinearLayout.LayoutParams(-1,-2))
       for((item,icon) in group){
        val tileColor=if(style in listOf(2,3,4,6))tileColors[shortcutIds.indexOf(item).coerceAtLeast(0)%tileColors.size] else homeAccent
        val tile=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;setPadding(dp(5),dp(8),dp(5),dp(8));background=if(style==0)rounded(surface,16) else GradientDrawable().apply{setColor(if(dark)0xff203347.toInt() else tint(tileColor,Color.WHITE,0.94f));cornerRadius=dp(18).toFloat();setStroke(dp(1),if(dark)tint(tileColor,Color.WHITE,0.25f) else tint(tileColor,Color.WHITE,0.82f))};contentDescription=tr(item);isFocusable=true
         addView(ImageView(this@MainActivity).apply{setImageResource(icon);setColorFilter(if(style==1 || style==5)tileColor else Color.WHITE);setPadding(dp(8),dp(8),dp(8),dp(8));background=if(style==1 || style==5)rounded(tint(tileColor,Color.WHITE,0.88f),12) else gradient(tileColor,12)},LinearLayout.LayoutParams(dp(38),dp(38)))
         addView(TextView(this@MainActivity).apply{text=UiLanguage.menuLabel(item,english());textSize=if(columns==4)12f else 13f;gravity=Gravity.CENTER;setTextColor(fg);setPadding(dp(3),dp(5),dp(3),0)},LinearLayout.LayoutParams(-1,-2));setOnClickListener{if(homeEdit)editTile(item) else go(item)};setOnLongClickListener{editTile(item);true}}
        tile.minimumHeight=dp(tileHeight(item,when(cardSize){1->78;2->90;3->112;else->84}));r.addView(tile,LinearLayout.LayoutParams(0,-2,1f).apply{setMargins(dp(4),dp(4),dp(4),dp(4))})
       };repeat(columns-group.size){r.addView(android.view.View(this),LinearLayout.LayoutParams(0,1,1f))}
      }
      }
      settingRow("সব পরিষেবা দেখুন",if(islamic()) "বাংলা মাস, হিজরি, ডায়েরি ও অন্যান্য টুলস" else "বাংলা মাস, ডায়েরি ও অন্যান্য টুলস",icon=R.drawable.nav_3){go("আরও")}
     }
     if(page=="হোম") {
      if(islamic() && prefs.getBoolean("home_prayer",true)){
       val prayerCard=panel();prayerCard.background=rounded(tint(surface,homeAccent,if(dark)0.20f else 0.09f),20)
       label(homeText("পরবর্তী নামাজ • লাইভ","Next Prayer • Live"),15f,prayerCard).apply{setTextColor(if(dark)fg else homeAccent);setTypeface(typeface,android.graphics.Typeface.BOLD)}
       val clock=label("",28f,prayerCard).apply{gravity=Gravity.CENTER;setTypeface(android.graphics.Typeface.MONOSPACE,android.graphics.Typeface.BOLD)}
       val detail=label("",15f,prayerCard).apply{gravity=Gravity.CENTER}
       homePrayerViews.add(clock to detail);startPrayerTick()
       prayerCard.setOnClickListener{selected=LocalDate.now(PrayerCountdown.zone);go("নামাজের সময়")}
      }
      if(prefs.getBoolean("home_festivals",true)){
       label(homeText("আসন্ন উৎসব ও বিশেষ দিন","Upcoming Festivals And Special Days"),19f)
       val upcoming=upcomingDays()
       fun daysLeft(d:LocalDate):String {val n=java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(),d).toInt();return if(n==0)homeText("আজ","Today") else homeText("${bn(n)} দিন বাকি","$n Days Left")}
       fun festivalName(name:String):String=if(english()) HomeFestivalText.english(name) else name
       upcoming.firstOrNull()?.let{(d,name)->
        val card=panel();card.background=gradient(homeAccent,20)
        label(homeText("পরবর্তী বিশেষ দিন","Next Special Day"),13f,card).setTextColor(Color.WHITE)
        label(festivalName(name),19f,card).setTextColor(Color.WHITE)
        label(homeText(dateText(d),d.format(java.time.format.DateTimeFormatter.ofPattern("d MMMM yyyy",java.util.Locale.ENGLISH)))+" • "+daysLeft(d),16f,card).setTextColor(Color.WHITE)
        card.setOnClickListener{selected=d;month=YearMonth.from(d);go("পঞ্জিকা")}
       }
       for((d,name) in upcoming.drop(1)){
        val row=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;setPadding(dp(8),dp(6),dp(8),dp(6));background=rounded(surface,16)}
        root.addView(row,LinearLayout.LayoutParams(-1,-2).apply{setMargins(0,dp(4),0,dp(4))})
        val badge=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;background=rounded(tint(surface,homeAccent,0.14f),12)}
        row.addView(badge,LinearLayout.LayoutParams(dp(54),-2))
        label(homeText(bn(d.dayOfMonth),d.dayOfMonth.toString()),20f,badge).apply{gravity=Gravity.CENTER;setPadding(0,dp(3),0,0)}
        label(homeText(months[d.monthValue-1].take(4),d.month.getDisplayName(java.time.format.TextStyle.SHORT,java.util.Locale.ENGLISH)),11f,badge).apply{gravity=Gravity.CENTER;setPadding(0,0,0,dp(4))}
        val body=LinearLayout(this).apply{orientation=1};row.addView(body,LinearLayout.LayoutParams(0,-2,1f))
        label(festivalName(name),14f,body).apply{setTypeface(typeface,android.graphics.Typeface.BOLD)}
        label(homeText(bn(d.year),d.year.toString())+" • "+daysLeft(d),12f,body)
        row.setOnClickListener{selected=d;month=YearMonth.from(d);go("পঞ্জিকা")}
       }
       label(homeText("পশ্চিমবঙ্গ • ২০২৬ সরকারি তালিকা, স্থির বিশেষ দিন ও আমদানিকৃত তথ্য।","West Bengal • 2026 official list, fixed special days and imported data."),12f)
      }
      val personal=if(prefs.getBoolean("home_personal",true))annualUpcoming(LocalDate.now()).take(3) else emptyList()
      if(personal.isNotEmpty()){label("আসন্ন জন্মদিন ও বার্ষিকী",19f);val card=panel();for((d,_,e) in personal){val days=java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(),d).toInt();settingRow(e.title,"${e.kind} • ${dateText(d)} • ${if(days==0) "আজ" else "${bn(days)} দিন বাকি"}",card,R.drawable.nav_8){selected=d;month=YearMonth.from(d);go("রিমাইন্ডার")}}}

     }


    }
    "পঞ্জিকা অনুসন্ধান" -> {
     val searchMonth=YearMonth.from(selected);val city=panjikaCity();label("${months[searchMonth.monthValue-1]} ${bn(searchMonth.year)} • ${city.name}",19f)
     label("বাংলা তারিখ, তিথি, নক্ষত্র, যোগ, করণ ও উৎসবের নাম লিখুন। সূর্যোদয়ভিত্তিক গণনা আনুমানিক।",14f)
     val nav=LinearLayout(this);root.addView(nav);button("‹ আগের মাস",nav){selected=searchMonth.minusMonths(1).atDay(1);render()};button("পরের মাস ›",nav){selected=searchMonth.plusMonths(1).atDay(1);render()}
     val query=EditText(this).apply{hint="যেমন: একাদশী";isSingleLine=true;setTextColor(fg)};root.addView(query)
     val results=LinearLayout(this).apply{orientation=1};
     button("অনুসন্ধান করুন"){
      results.removeAllViews();val q=query.text.toString().trim();if(q.isBlank()){label("অনুসন্ধানের শব্দ লিখুন।",15f,results)}else{
       var count=0;for(day in 1..searchMonth.lengthOfMonth()){val d=searchMonth.atDay(day);val fields=listOf(regionalDate(d))+AstroPanjika.summary(d,city)+specialDays(d).map{it.second}+ceremonyDetails(d).map{(key,value)->"$key: $value"};val matches=fields.filter{DisplayOptions.matches(it,q)};if(matches.isNotEmpty()){count++;settingRow(dateText(d),matches.joinToString(" • ").take(180),results,R.drawable.nav_2){selected=d;month=YearMonth.from(d);go("পঞ্জিকা")}}};if(count==0)label("এই মাসে মিল পাওয়া যায়নি।",15f,results)
      }
     };root.addView(results);button("পঞ্জিকায় ফিরুন"){go("পঞ্জিকা")}
    }
    "জ্যোতির্বিজ্ঞান" -> {
     val city=panjikaCity();val ym=YearMonth.from(selected);val en=english()
     fun l(b:String,e:String)=homeText(b,e)
     fun num(n:Int)=if(en)n.toString() else bn(n)
     fun clock(n:Int?)=AstronomyMonth.clock(n,en)
     label(l("জ্যোতির্বিজ্ঞান","Astronomy"),24f)
     label("$ym • ${city.name} • IST",18f);button(l("শহর পরিবর্তন","Change city")){choosePanjikaCity()}
     val nav=LinearLayout(this);root.addView(nav);button("‹",nav){if(ym>YearMonth.of(2000,1)){selected=selected.minusMonths(1);render()}};button(l("আজ","Today"),nav){selected=LocalDate.now();render()};button("›",nav){if(ym<YearMonth.of(2050,12)){selected=selected.plusMonths(1);render()}}
     val rows=AstronomyMonth.days(ym,city)
     if(rows.isEmpty())label(l("গণনার সীমা: ২০০০–২০৫০","Supported years: 2000–2050"),16f) else {
      val d=rows[selected.dayOfMonth-1];val hero=panel();label(dateText(selected),19f,hero)
      d.phase?.let{ph->hero.addView(MoonPhaseView(this,ph).apply{contentDescription=ph.name},LinearLayout.LayoutParams(-1,dp(140)));label(l(ph.name,"Moon phase")+" • "+num(d.illumination ?: 0)+"%",17f,hero).apply{gravity=Gravity.CENTER}}
      label(l("সূর্যোদয় / সূর্যাস্ত","Sunrise / sunset")+": "+clock(d.sunRise)+" / "+clock(d.sunSet),15f,hero)
      label(l("চন্দ্রোদয় / চন্দ্রাস্ত","Moonrise / moonset")+": "+clock(d.moonRise)+" / "+clock(d.moonSet),15f,hero)
      label(l("দিন / রাত (ঘণ্টা:মিনিট)","Day / night (h:mm)")+": "+clock(d.daylight)+" / "+clock(d.night),15f,hero)
      val today=LocalDate.now();val countdown=panel();for((t,n) in listOf(14 to l("পূর্ণিমা","Full moon tithi"),29 to l("অমাবস্যা","New moon tithi"))){val next=AstronomyMonth.nextTithi(today,city,t);label(n+": "+(next?.let{num(java.time.temporal.ChronoUnit.DAYS.between(today,it).toInt())+l(" দিন • "," days • ")+it} ?: "—"),16f,countdown)}
      label(l("মাসিক চন্দ্রকলা","Monthly moon phases"),19f)
      val grid=panel();for(chunk in rows.chunked(7)){val line=LinearLayout(this);grid.addView(line);for(item in chunk){val cell=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;background=rounded(if(item.date==selected)tint(surface,accent,0.25f) else surface,10);setOnClickListener{selected=item.date;render()}};line.addView(cell,LinearLayout.LayoutParams(0,dp(66),1f));item.phase?.let{ph->cell.addView(MoonPhaseView(this,ph).apply{contentDescription=ph.name},LinearLayout.LayoutParams(-1,dp(36)))};label(num(item.date.dayOfMonth),12f,cell).apply{gravity=Gravity.CENTER}};repeat(7-chunk.size){line.addView(android.view.View(this),LinearLayout.LayoutParams(0,1,1f))}}
      label(l("সূর্যোদয় ও সূর্যাস্তের মাসিক চার্ট","Monthly sunrise and sunset chart"),19f)
      root.addView(SunMonthChart(this,rows,fg,accent),LinearLayout.LayoutParams(-1,dp(190)))
      label(l("একাদশী • সূর্যোদয়ভিত্তিক","Ekadashi • sunrise tithi"),19f)
      for(item in rows.filter{it.ekadashi}){val line=panel();label(item.date.toString()+" • "+(if(item.tithi==10)l("শুক্ল একাদশী","Shukla Ekadashi") else l("কৃষ্ণ একাদশী","Krishna Ekadashi")),15f,line);val key="astro_reminder_${item.date}";val saved=prefs.contains(key);val reminder=TextView(this).apply{text=if(saved)l("রিমাইন্ডার মুছুন","Remove reminder") else l("রিমাইন্ডার যোগ করুন","Add reminder");setTextColor(accent);textSize=15f;setPadding(dp(8),dp(12),dp(8),dp(12));setOnClickListener{if(saved)prefs.edit().remove(key).apply() else if(item.date.isAfter(today)){prefs.edit().putString(key,l("একাদশী • আনুমানিক তিথি","Ekadashi • estimated tithi")).putBoolean("daily_notice",true).apply();if(android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),42);ReminderReceiver.schedule(this@MainActivity)}else Toast.makeText(this@MainActivity,l("ভবিষ্যতের দিন নির্বাচন করুন","Choose a future day"),Toast.LENGTH_SHORT).show();render()}};line.addView(reminder)}
      label(l("মাসিক চন্দ্রোদয় ও চন্দ্রাস্ত","Monthly moonrise and moonset"),19f)
      val times=panel();for(item in rows)label(num(item.date.dayOfMonth)+"  •  "+clock(item.moonRise)+" / "+clock(item.moonSet),14f,times)
      button(l("মাসিক Astronomy PDF","Monthly Astronomy PDF")){dailyExportText=buildString{appendLine("ASTRO_MONTH_V1");appendLine("$ym • ${city.name} • IST");appendLine(if(en)"en" else "bn");for(item in rows)appendLine(listOf(num(item.date.dayOfMonth),clock(item.sunRise),clock(item.sunSet),clock(item.moonRise),clock(item.moonSet),clock(item.daylight),item.illumination?.let{num(it)+"%"} ?: "—").joinToString(" | "))};dailyPdfOut.launch("MR-Astronomy-$ym.pdf")}
     }
     label(l("আনুমানিক অফলাইন গণনা। চন্দ্রকলা দুপুর ১২টার; চাঁদের চিত্র দিকনির্দেশক নয়। তিথি সূর্যোদয়ভিত্তিক, উপবাসের দিন যাচাই করুন। রাত = ২৪ ঘণ্টা − দিনের দৈর্ঘ্য।","Approximate offline estimates. Moon phase at noon IST; diagram is schematic. Sunrise tithi is not a fasting calendar. Night = 24h minus daylight."),13f)
     button(l("পঞ্জিকায় ফিরুন","Back to Panjika")){go("পঞ্জিকা")}
    }
    "চন্দ্রতিথি" -> {label("চন্দ্রতিথির তালিকা",24f);val city=panjikaCity();label("${bn(selected.year)} • ${city.name} • সূর্যোদয়ভিত্তিক",16f);button("শহর পরিবর্তন"){choosePanjikaCity()};val nav=LinearLayout(this);root.addView(nav);button("আগের বছর",nav){selected=selected.minusYears(1);render()};button("পরের বছর",nav){selected=selected.plusYears(1);render()};label("এটি গণনাভিত্তিক তিথির তালিকা, উপবাস বা পূজার নির্ধারিত দিন নয়। সূর্যোদয়ে অনুপস্থিত তিথি তালিকায় নাও আসতে পারে।",14f);val rows=AstroPanjika.lunarDays(selected.year,city);if(rows.isEmpty())label("গণনার সীমা: ২০০০–২০৫০",16f);for((d,name) in rows){label("${dateText(d)} • $name",16f).apply{setOnClickListener{selected=d;month=YearMonth.from(d);page="পঞ্জিকা";render()}}};button("পঞ্জিকায় ফিরুন"){page="পঞ্জিকা";render()}}
    "পঞ্জিকা" -> {
     val city=panjikaCity();val entry=localPanjika(selected)
     fun section(title:String,lines:List<String>){
      val panel=LinearLayout(this).apply{orientation=1;background=rounded(if(black)0xff171717.toInt() else if(dark)0xff25323b.toInt() else Color.WHITE,16);setPadding(dp(8),dp(8),dp(8),dp(8))}
      root.addView(panel,LinearLayout.LayoutParams(-1,-2).apply{setMargins(0,dp(5),0,dp(5))})
      label(title,18f,panel).apply{setTextColor(if(dark)fg else accent);setTypeface(typeface,android.graphics.Typeface.BOLD)}
      for((index,line) in lines.withIndex()){
       if(index>0)panel.addView(android.view.View(this).apply{setBackgroundColor(tint(surface,fg,0.12f))},LinearLayout.LayoutParams(-1,dp(1)).apply{setMargins(dp(8),0,dp(8),0)})
       val key=line.substringBefore(":", "");val value=line.substringAfter(":", "").trim()
       if(key.isNotBlank() && key.length<=30 && value.isNotBlank() && value.length<=72){
        val row=LinearLayout(this).apply{gravity=Gravity.TOP;orientation=LinearLayout.HORIZONTAL;setPadding(dp(8),dp(8),dp(8),dp(8))};panel.addView(row,LinearLayout.LayoutParams(-1,-2))
        row.addView(TextView(this).apply{text=key;textSize=14f;setTextColor(fg)},LinearLayout.LayoutParams(0,-2,0.44f))
        row.addView(TextView(this).apply{text=value;textSize=15f;setTextColor(fg);gravity=Gravity.END;setTypeface(typeface,android.graphics.Typeface.BOLD);setPadding(dp(8),0,0,0)},LinearLayout.LayoutParams(0,-2,0.56f))
       }else label(line,15f,panel)
      }
     }
     label("দৈনিক পঞ্জিকা",24f);label(seasonText(selected),16f)
     label("${dateText(selected)}\n${regionalDate(selected)}\n${regionLabel()}",20f).apply{background=gradient(calAccent,20);setTextColor(Color.WHITE);setPadding(dp(16),dp(14),dp(16),dp(14))}
     val dates=LinearLayout(this);root.addView(dates);button("‹ আগের দিন",dates){selected=selected.minusDays(1);month=YearMonth.from(selected);render()};button("আজ",dates){selected=LocalDate.now();month=YearMonth.from(selected);render()};button("পরের দিন ›",dates){selected=selected.plusDays(1);month=YearMonth.from(selected);render()}
     val locationRow=LinearLayout(this);root.addView(locationRow);button("তারিখ নির্বাচন",locationRow){DatePickerDialogHelper()};button("শহর: ${city.name}",locationRow){choosePanjikaCity()}
     button(homeText("জ্যোতির্বিজ্ঞান ও চন্দ্রকলা","Astronomy & Moon Phases")){go("জ্যোতির্বিজ্ঞান")}
     button("এই মাসের পঞ্জিকা অনুসন্ধান"){go("পঞ্জিকা অনুসন্ধান")}
     button(homeText("মাসিক পঞ্জিকা PDF","Monthly Panjika PDF")){monthlyPanjikaExport(YearMonth.from(selected))}
     val sky=panel();label(homeText("সূর্য ও চাঁদ • আনুমানিক","Sun & Moon • approximate"),19f,sky)
     sky.addView(DaylightArc(this,SolarTimes.sunriseMinutes(selected,city),SolarTimes.sunsetMinutes(selected,city),calAccent,fg),LinearLayout.LayoutParams(-1,dp(118)))
     label(SolarTimes.summary(selected,city).replace("\n","  •  "),14f,sky)
     section("সূর্যোদয় ও সূর্যাস্ত • ${city.name}",SolarTimes.summary(selected,city).split("\n"))
     MoonTimes.phase(selected)?.let{p->val moon=panel();label(p.emoji,52f,moon).apply{gravity=Gravity.CENTER;contentDescription=p.name};label(p.name+" • "+homeText("আলোকিত অংশ","Illuminated fraction")+": "+(p.illuminated*100).toInt()+"%",16f,moon).apply{gravity=Gravity.CENTER}}
     section("চন্দ্রকলা • চন্দ্রোদয় ও চন্দ্রাস্ত",MoonTimes.summary(selected,city))
     section("সূর্যোদয়কালীন পঞ্জিকা • আনুমানিক",AstroPanjika.summary(selected,city))
     section("সূর্যরাশি ও সংক্রান্তি • আনুমানিক",SolarCalendar.summary(selected,city))
     val tithiStart=AstroPanjika.tithiStart(selected,city)
     val startLine=tithiStart?.let{m->homeText("তিথি শুরু","Tithi begins")+": "+dateText(selected.plusDays(Math.floorDiv(m,1440).toLong()))+" • "+SolarTimes.clock(m)}
     section("তিথি ও নক্ষত্র পরিবর্তন • IST",listOfNotNull(startLine)+AstroPanjika.changeSummary(selected,city).ifEmpty{listOf("গণনার সীমা: ২০০০–২০৫০")})
     section("প্রচলিত দিবাকালীন সময়",SolarTimes.daylightPeriods(selected,city))
     section("বারবেলা / কালবেলা ও কালরাত্রি",TraditionalPeriods.summary(selected,city).ifEmpty{listOf("গণনার সীমা: ২০০০–২০৫০")}+"সম্মিলিত বারবেলা/কালবেলা; সূর্যোদয়ভিত্তিক আনুমানিক সময়।")
     val ceremonies=ceremonyDetails(selected)
     section("শুভদিন ও শুভমুহূর্ত",if(ceremonies.isEmpty())listOf("আমদানিকৃত তথ্য নেই।","নির্ভরযোগ্য পঞ্জিকা মিলিয়ে নিন।") else ceremonies.map{(key,value)->"$key: $value"}+listOf("উৎস: ${ceremonySource(selected)}","আমদানিকৃত • স্বাধীনভাবে যাচাই করা হয়নি।"))
     button("বার্ষিক শুভদিনের তালিকা"){page="শুভদিন";render()}
     val special=specialDays(selected);if(special.isNotEmpty())section("উৎসব ও বিশেষ দিন",special.map{it.second})
     if(entry==null)section("পঞ্জিকা তথ্যসূত্র",listOf("এই দিনের যাচাইকৃত পঞ্জিকা এখনও আমদানি করা হয়নি।")) else section(if(importedPanjika().optJSONObject(selected.toString())==null) (if(entry.optBoolean("estimated")) "আনুমানিক সৌর গণনা" else "PAC মাসের সূচনা থেকে গণনা") else "আমদানিকৃত তথ্য • স্বাধীনভাবে যাচাই করা হয়নি",listOf("বাংলা তারিখ","তিথি","নক্ষত্র","যোগ","করণ","উৎসব","ছুটি","উৎস").map{"$it: ${entry.optString(it,"—")}"})
     label("গণনা: আনুমানিক লাহিড়ী অয়নাংশ। সরকারি পঞ্জিকা নয়; সীমান্তবর্তী তিথি এবং পূজার সময় যাচাই করুন।",13f)
     val exports=LinearLayout(this);root.addView(exports);button("পঞ্জিকা PDF",exports){dailyExportText=dailyReport(selected,city);dailyPdfOut.launch("MR-Panjika-$selected.pdf")};button("পঞ্জিকা শেয়ার",exports){shareDaily(selected,city)}
     button("পূর্ণিমা • অমাবস্যা • একাদশী"){page="চন্দ্রতিথি";render()};button("পঞ্জিকা ডেটা সেটিংস"){go("সেটিংস • ডেটা ও ব্যাকআপ")}
    }
    "শুভদিন" -> {
     label("শুভদিন ও শুভমুহূর্ত • ${bn(selected.year)}",24f)
     val yearNav=LinearLayout(this);root.addView(yearNav);button("‹ আগের বছর",yearNav){selected=selected.minusYears(1);render()};button("পরের বছর ›",yearNav){selected=selected.plusYears(1);render()}
     label("শুধু আমদানিকৃত তথ্য; কোনো দিনকে স্বয়ংক্রিয়ভাবে শুভ ঘোষণা করা হয় না। উৎস ও স্থানীয় পঞ্জিকা যাচাই করুন।",14f)
     val category=Spinner(this);category.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,listOf("সব")+ceremonyFields);root.addView(category)
     val results=LinearLayout(this).apply{orientation=1};root.addView(results)
     val yearStart=LocalDate.of(selected.year,1,1)
     val records=(0 until yearStart.lengthOfYear()).mapNotNull{i->val d=yearStart.plusDays(i.toLong());val details=ceremonyDetails(d);if(details.isEmpty())null else d to details}
     fun showCeremonies(){results.removeAllViews();val field=ceremonyFields.getOrNull(category.selectedItemPosition-1);var count=0
      for((d,details) in records){val matching=details.filter{field==null || it.first==field};if(matching.isEmpty())continue;count++
       label(dateText(d)+" • "+regionalDate(d)+"\n"+matching.joinToString("\n"){(key,value)->"$key: $value"}+"\nউৎস: "+ceremonySource(d),16f,results).apply{background=rounded(if(dark)0xff25323b.toInt() else Color.WHITE,12);setOnClickListener{selected=d;month=YearMonth.from(d);page="পঞ্জিকা";render()}}
      };if(count==0)label("এই বিভাগে কোনো আমদানিকৃত রেকর্ড নেই।",16f,results)
     }
     category.onItemSelectedListener=object:android.widget.AdapterView.OnItemSelectedListener{override fun onItemSelected(parent:android.widget.AdapterView<*>?,view:android.view.View?,position:Int,id:Long){showCeremonies()};override fun onNothingSelected(parent:android.widget.AdapterView<*>?){}}
     showCeremonies();button("পঞ্জিকা JSON আমদানি"){panjikaImport.launch(arrayOf("application/json","text/plain"))};button("দৈনিক পঞ্জিকা"){page="পঞ্জিকা";render()}
    }
    "উৎসব ও ছুটি" -> {
     fun l(b:String,e:String)=homeText(b,e)
     val year=selected.year
     val today=LocalDate.now()
     val records=(1..LocalDate.of(year,1,1).lengthOfYear()).flatMap{i->val d=LocalDate.ofYearDay(year,i);specialDays(d).map{Triple(d,it.first,it.second)}}
     val favorites=prefs.getStringSet("festival_favorites",emptySet()).orEmpty().toMutableSet()
     fun key(d:LocalDate,name:String)="$d|$name"
     val next=records.firstOrNull{!it.first.isBefore(today)&&WbHolidays.festival(it.third)}
     label(l("উৎসব ও ছুটি • $year","Festival & Holiday Center • $year"),24f).apply{setTextColor(Color.WHITE);background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(accent,0xff174b43.toInt())).apply{cornerRadius=dp(18).toFloat()}}
     if(next!=null)label(l("পরবর্তী উৎসব","Next festival")+" • "+next.third+"\n"+dateText(next.first)+" • "+java.time.temporal.ChronoUnit.DAYS.between(today,next.first)+l(" দিন বাকি"," days left"),18f)
     val yearNav=LinearLayout(this);root.addView(yearNav);button("‹ আগের বছর",yearNav){selected=selected.minusYears(1);render()};button("পরের বছর ›",yearNav){selected=selected.plusYears(1);render()}
     val monthFilter=Spinner(this);monthFilter.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,listOf(l("সব মাস","All months"))+months);root.addView(monthFilter)
     val search=EditText(this).apply{hint=l("উৎসব খুঁজুন","Search festivals");setSingleLine();setTextColor(fg);setHintTextColor(fg)};root.addView(search)
     val filters=Spinner(this);filters.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,listOf(l("সব","All"),l("জাতীয় দিবস","National"),l("হিন্দু উৎসব","Hindu"),l("ইসলামিক উৎসব","Islamic"),l("অন্যান্য","Other"),l("ছুটির তালিকা","Holiday records"),l("উৎসব","Festivals"),l("পছন্দের দিন","Favorites")));root.addView(filters)
     button(l("বার্ষিক ছুটির PDF","Annual holiday PDF")){dailyExportText=buildString{appendLine(l("বার্ষিক উৎসব ও ছুটি","Annual festivals and holidays")+" • $year");appendLine(WbHolidays.coverage(year));for((d,k,n) in records)appendLine("$d • $n");appendLine(l("আমদানিকৃত তথ্য স্বাধীনভাবে যাচাই করা হয়নি।","Imported records are not independently verified."))};dailyPdfOut.launch("MR-Festivals-$year.pdf")}
     button(l("নিজস্ব উৎসব / ইভেন্ট যোগ করুন","Add custom festival / event")){page="রিমাইন্ডার";render()}
     val results=LinearLayout(this).apply{orientation=1};root.addView(results)
     fun refreshList(){results.removeAllViews();val q=search.text.toString().trim();val filter=filters.selectedItemPosition;var count=0
      for((d,kind,name) in records){if(monthFilter.selectedItemPosition>0&&d.monthValue!=monthFilter.selectedItemPosition)continue
       if(!(if(filter==7)key(d,name) in favorites else FestivalCenter.matches(filter,kind,name)))continue
       if(!name.contains(q,true)&&!dateText(d).contains(q,true)&&!d.toString().contains(q))continue
       count++;val card=LinearLayout(this).apply{orientation=1;setPadding(dp(8),dp(4),dp(8),dp(4));background=rounded(if(dark)0xff25323b.toInt() else Color.WHITE,14)};results.addView(card,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(6)})
       label("${dateText(d)} • $name",16f,card).setOnClickListener{selected=d;month=YearMonth.from(d);page="পঞ্জিকা";render()}
       val row=LinearLayout(this);card.addView(row)
       button(if(key(d,name) in favorites) "★" else "☆",row){if(!favorites.add(key(d,name)))favorites.remove(key(d,name));prefs.edit().putStringSet("festival_favorites",favorites.toSet()).apply();refreshList()}
       button(l("রিমাইন্ডার","Reminder"),row){val list=events(d);if((0 until list.length()).none{list.optString(it)==name})list.put(name);prefs.edit().putString("event_$d",list.toString()).putBoolean("daily_notice",true).apply();if(android.os.Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),42);ReminderReceiver.schedule(this);Toast.makeText(this,l("দৈনিক রিমাইন্ডারে যোগ হয়েছে","Added to daily reminders"),Toast.LENGTH_SHORT).show()}
      };if(count==0)label(l("কোনো তথ্য পাওয়া যায়নি","No records found"),16f,results)
     }
     search.addTextChangedListener(object:android.text.TextWatcher{override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){};override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){refreshList()};override fun afterTextChanged(s:android.text.Editable?){} })
     val listener=object:android.widget.AdapterView.OnItemSelectedListener{override fun onItemSelected(parent:android.widget.AdapterView<*>?,view:android.view.View?,position:Int,id:Long){refreshList()};override fun onNothingSelected(parent:android.widget.AdapterView<*>?){} }
     filters.onItemSelectedListener=listener;monthFilter.onItemSelectedListener=listener
     refreshList();button("বছর নির্বাচন"){DatePickerDialogHelper()};label(WbHolidays.coverage(year),14f);button("পশ্চিমবঙ্গ সরকারের ছুটির তালিকা"){openSource("https://par.wb.gov.in/holidaylist.php")}
    }
    "রমজান ক্যালেন্ডার" -> {
     val offset=prefs.getInt("hijri_offset",0).toLong()
     val hy=java.time.chrono.HijrahDate.from(selected.plusDays(offset)).get(java.time.temporal.ChronoField.YEAR)
     val first=java.time.chrono.HijrahDate.of(hy,9,1)
     val start=LocalDate.from(first).minusDays(offset)
     val fastingDates=(0 until 30).map{start.plusDays(it.toLong())}
     val today=LocalDate.now(PrayerCountdown.zone)
     val inRamadan=today in fastingDates.take(first.lengthOfMonth())
     val shown=if(inRamadan)today else start
     fun number(n:Int)=homeText(bn(n),n.toString())
     fun time(d:LocalDate,key:String)=PrayerCountdown.parse(GeoPrayerStore.text(prefs,d))[key]?.toString() ?: "—"
     val hero=panel();hero.background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(0xff064e3b.toInt(),0xff12382f.toInt())).apply{cornerRadius=dp(20).toFloat()}
     fun heroLabel(s:String,size:Float,p:LinearLayout=hero)=label(s,size,p).apply{setTextColor(0xffffe5ac.toInt());gravity=Gravity.CENTER}
     heroLabel(homeText("☾ রমজান মোবারক","☾ Ramadan Kareem"),26f)
     heroLabel("${number(hy)} ${homeText("হিজরি","AH")} • ${start.year}",16f)
     heroLabel(GeoPrayerStore.place(prefs)?.name ?: homeText("লোকেশন নির্বাচন করুন","Choose Location"),14f)
     val timesRow=LinearLayout(this);hero.addView(timesRow)
     for((title,key) in listOf(homeText("সেহরি শেষ","Sehri Ends") to "ফজর",homeText("ইফতার","Iftar Time") to "মাগরিব")){
      val tile=LinearLayout(this).apply{orientation=1;background=rounded(0xff21634f.toInt(),14)};timesRow.addView(tile,LinearLayout.LayoutParams(0,-2,1f).apply{setMargins(dp(4),dp(4),dp(4),dp(4))});heroLabel(title,14f,tile);heroLabel(time(shown,key),25f,tile)
     }
     heroLabel("${number((java.time.temporal.ChronoUnit.DAYS.between(start,shown)+1).toInt())} ${homeText("রমজান","Ramadan")} • $shown",14f)
     if(inRamadan)attachPrayerCountdown(label("",14f,hero).apply{setTextColor(Color.WHITE)},true)
     else heroLabel(homeText("নির্বাচিত রমজানের আনুমানিক সময়","Estimated Times For Selected Ramadan"),12f)
     val tools=LinearLayout(this);root.addView(tools)
     fun tool(title:String,action:()->Unit){tools.addView(MaterialButton(this).apply{text=title;isAllCaps=false;minWidth=0;minimumWidth=0;minHeight=dp(48);textSize=12f;setPadding(dp(2),0,dp(2),0);setOnClickListener{action()}},LinearLayout.LayoutParams(0,-2,1f).apply{setMargins(dp(3),0,dp(3),0)})}
     tool(homeText("বছর","Select Year")){DatePickerDialogHelper()};tool(homeText("অবস্থান","Location")){go("নামাজের সময়")};tool("PDF"){monthlyPrayerPdf(true)}
     val fastCard=panel();val fastSummary=label("",19f,fastCard)
     val fastBar=ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal).apply{max=30;progressTintList=android.content.res.ColorStateList.valueOf(accent)};fastCard.addView(fastBar,LinearLayout.LayoutParams(-1,dp(8)))
     val fastTiles=mutableListOf<TextView>();val fastChecks=mutableListOf<CheckBox>()
     fun refreshFasts(){val count=fastingDates.count{prefs.getBoolean("fast_track_$it",false)};fastSummary.text=homeText("রোজার হিসাব","Fasting Tracker")+": $count / 30*";fastBar.progress=count;fastTiles.forEachIndexed{i,tile->val done=prefs.getBoolean("fast_track_${fastingDates[i]}",false);tile.text=number(i+1)+(if(i==29)"*" else "")+(if(done)" ✓" else "");tile.background=rounded(if(done)accent else if(dark)0xff35434a.toInt() else 0xffe5eee7.toInt(),10);tile.setTextColor(if(done)Color.WHITE else fg);tile.alpha=if(tile.isEnabled)1f else .65f}}
     fastingDates.chunked(6).forEachIndexed{r,dates->val row=LinearLayout(this);fastCard.addView(row);dates.forEachIndexed{c,d->val i=r*6+c;val tile=TextView(this).apply{gravity=Gravity.CENTER;textSize=15f;isEnabled=!d.isAfter(today);setOnClickListener{fastChecks.getOrNull(i)?.let{it.isChecked=!it.isChecked}}};row.addView(tile,LinearLayout.LayoutParams(0,dp(44),1f).apply{setMargins(dp(2),dp(2),dp(2),dp(2))});fastTiles.add(tile)}}
     label(homeText("*৩০তম দিন চাঁদ দেখার ওপর নির্ভরশীল","*Day 30 Depends On Moon Sighting"),12f,fastCard)
     val table=panel();label(homeText("রমজানের সময়সূচি","Ramadan Timetable"),19f,table)
     fun cell(row:LinearLayout,value:String,weight:Float){row.addView(TextView(this).apply{text=value;textSize=13f;gravity=Gravity.CENTER;setTextColor(fg);setPadding(dp(2),dp(5),dp(2),dp(5))},LinearLayout.LayoutParams(0,-2,weight))}
     val header=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL};table.addView(header);listOf(homeText("দিন","Day"),homeText("তারিখ","Date"),homeText("সেহরি","Sehri"),homeText("ইফতার","Iftar"),homeText("রোজা","Fast")).forEach{cell(header,it,1f)}
     fastingDates.forEachIndexed{i,d->val row=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;minimumHeight=dp(48);if(d.dayOfWeek==java.time.DayOfWeek.FRIDAY)background=rounded(if(dark)0xff50462d.toInt() else 0xfffff0cc.toInt(),8)};table.addView(row);cell(row,number(i+1)+(if(i==29)"*" else ""),1f);cell(row,d.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM")),1f);cell(row,time(d,"ফজর"),1f);cell(row,time(d,"মাগরিব"),1f);val check=CheckBox(this).apply{isChecked=prefs.getBoolean("fast_track_$d",false);isEnabled=!d.isAfter(today);contentDescription=homeText("রোজা ","Fast ")+number(i+1);setOnCheckedChangeListener{_,checked->prefs.edit().putBoolean("fast_track_$d",checked).apply();refreshFasts()}};row.addView(check,LinearLayout.LayoutParams(0,-2,1f));fastChecks.add(check)}
     refreshFasts()
     button("রমজান PDF"){monthlyPrayerPdf(true)};label(homeText("ফজরের আগে সেহরি শেষ করুন। স্থানীয় চাঁদ দেখা ও মসজিদের সময় অনুসরণ করুন।","Finish Sehri Before Fajr. Follow Local Moon Sighting And Mosque Times."),13f)
    }
    "কিবলা" -> {
     val compassCard=panel()
     val status=label("লোকেশন প্রস্তুত হচ্ছে…",13f,compassCard);qiblaStatus=status
     val placeName=label("",13f,compassCard);placeName.visibility=View.GONE
     val result=label("—",20f,compassCard)
     val compass=QiblaCompass(this,fg,accent,english());compassCard.addView(compass,LinearLayout.LayoutParams(-1,dp(390 + ((resources.configuration.fontScale-1f).coerceAtLeast(0f)*80).toInt())))
     fun showTarget(a:Double,b:Double){val p1=Math.toRadians(a);val p2=Math.toRadians(21.4225);val dl=Math.toRadians(39.8262-b);val angle=(Math.toDegrees(kotlin.math.atan2(kotlin.math.sin(dl),kotlin.math.cos(p1)*kotlin.math.tan(p2)-kotlin.math.sin(p1)*kotlin.math.cos(dl)))+360)%360;compass.setTarget(a,b,angle);result.text=String.format(java.util.Locale.US,"%.1f° (True North) • %.0f km",angle,IslamicTools.distance(a,b))}
     var lookupToken=0
     fun startAuto(request:Boolean){
      val token=++lookupToken;placeName.visibility=View.GONE
      var requestedName=false
      qiblaAuto=true
      if(qiblaLocation.permitted())qiblaLocation.start({loc->showTarget(loc.latitude,loc.longitude);if(!requestedName){requestedName=true;Thread{val name=runCatching{android.location.Geocoder(this,if(english()) java.util.Locale.ENGLISH else java.util.Locale("bn")).getFromLocation(loc.latitude,loc.longitude,1)?.firstOrNull()?.let{a->listOfNotNull(a.subLocality ?: a.locality,a.subAdminArea,a.adminArea).distinct().joinToString(", ")}}.getOrNull();runOnUiThread{if(!isDestroyed && page=="কিবলা" && qiblaStatus===status && qiblaAuto && token==lookupToken && !name.isNullOrBlank()){placeName.text=name;placeName.visibility=View.VISIBLE}}}.start()}},{msg->status.text=if(english()) QiblaLocation.englishStatus(msg) else msg})
      else if(request){status.text=homeText("লোকেশনের অনুমতি দিন","Allow Location Permission");requestPermissions(arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION,android.Manifest.permission.ACCESS_COARSE_LOCATION),45)}
      else status.text=homeText("স্বয়ংক্রিয় লোকেশনের জন্য অনুমতি দিন","Allow Permission For Automatic Location")
     }
     qiblaRefresh={startAuto(false)}
     label(homeText("লোকেশন সেটিংস","Location Settings"),16f)
     fun locationTile(parent:LinearLayout,title:String,detail:String,icon:Int,action:()->Unit){
      val tile=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;minimumHeight=dp(92);setPadding(dp(6),dp(9),dp(6),dp(9));background=rounded(surface,16);isFocusable=true;isClickable=true;val v=android.util.TypedValue();theme.resolveAttribute(android.R.attr.selectableItemBackground,v,true);if(v.resourceId!=0)foreground=getDrawable(v.resourceId);setOnClickListener{action()}}
      parent.addView(tile,LinearLayout.LayoutParams(0,-2,1f).apply{setMargins(dp(4),0,dp(4),dp(8))})
      tile.addView(ImageView(this).apply{setImageResource(icon);setColorFilter(if(dark)fg else accent);setPadding(dp(7),dp(7),dp(7),dp(7));background=rounded(tint(surface,accent,0.13f),12)},LinearLayout.LayoutParams(dp(34),dp(34)))
      label(title,14f,tile).apply{gravity=Gravity.CENTER;setPadding(0,dp(4),0,0);setTypeface(typeface,android.graphics.Typeface.BOLD)}
      label(detail,11f,tile).apply{gravity=Gravity.CENTER;setPadding(0,dp(2),0,0);alpha=0.8f}
     }
     val locRow=LinearLayout(this);root.addView(locRow,LinearLayout.LayoutParams(-1,-2))
     locationTile(locRow,homeText("আমার লোকেশন","My Location"),homeText("স্বয়ংক্রিয় GPS","Automatic GPS"),R.drawable.qibla_gps){startAuto(true)}
     locationTile(locRow,homeText("নামাজের অবস্থান","Prayer Location"),homeText("সংরক্ষিত অবস্থান","Saved Location"),R.drawable.qibla_pin){val p=GeoPrayerStore.place(prefs);if(p!=null){qiblaAuto=false;lookupToken++;placeName.visibility=View.GONE;qiblaLocation.cancel();showTarget(p.lat,p.lon);status.text=p.name}else status.text=homeText("প্রথমে নামাজের অবস্থান নির্বাচন করুন","Select Prayer Location First")}
     val locRow2=LinearLayout(this);root.addView(locRow2,LinearLayout.LayoutParams(-1,-2))
     locationTile(locRow2,homeText("শহর নির্বাচন","Choose City"),homeText("শহরের তালিকা","City List"),R.drawable.qibla_city){val cities=SolarTimes.cities;android.app.AlertDialog.Builder(this).setTitle(tr("শহর নির্বাচন")).setItems(cities.map{it.name}.toTypedArray()){_,i->qiblaAuto=false;lookupToken++;placeName.visibility=View.GONE;qiblaLocation.cancel();val c=cities[i];showTarget(c.lat,c.lon);status.text=homeText("শহরের আনুমানিক অবস্থান","Approximate City Location")+" • ${c.name}"}.show()}
     locationTile(locRow2,homeText("স্থানাঙ্ক","Manual Coordinates"),homeText("অক্ষাংশ ও দ্রাঘিমাংশ","Latitude & Longitude"),R.drawable.dashboard_compass){val fields=LinearLayout(this).apply{orientation=1;setPadding(dp(16),0,dp(16),0)};val lat=EditText(this).apply{hint="Latitude";inputType=12290;setText(prefs.getString("qibla_lat",""))};val lon=EditText(this).apply{hint="Longitude";inputType=12290;setText(prefs.getString("qibla_lon",""))};fields.addView(lat);fields.addView(lon);android.app.AlertDialog.Builder(this).setTitle(tr("স্থানাঙ্ক")).setView(fields).setNegativeButton(tr("বাতিল"),null).setPositiveButton(tr("দিক গণনা")){_,_->val a=lat.text.toString().toDoubleOrNull();val b=lon.text.toString().toDoubleOrNull();if(a==null || b==null || a !in -90.0..90.0 || b !in -180.0..180.0){status.text=homeText("সঠিক স্থানাঙ্ক লিখুন","Enter Valid Coordinates")}else{qiblaAuto=false;lookupToken++;placeName.visibility=View.GONE;qiblaLocation.cancel();showTarget(a,b);status.text=homeText("ম্যানুয়াল অবস্থান","Manual Location");prefs.edit().putString("qibla_lat",a.toString()).putString("qibla_lon",b.toString()).apply()}}.show()}
     val links=panel()
     settingRow(homeText("ফোনের লোকেশন সেটিংস","Phone Location Settings"),"",links,R.drawable.nav_11){runCatching{startActivity(android.content.Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS))}.onFailure{status.text=homeText("লোকেশন সেটিংস খুলতে পারেনি","Unable To Open Location Settings")}}
     settingRow(homeText("তসবিহ ও দোয়া","Tasbih & Duas"),"",links,R.drawable.menu_tasbih){go("তসবিহ ও দোয়া")}
     label(homeText("ফোন সমতল রাখুন; ধাতব বস্তু থেকে দূরে থাকুন। স্থাননাম পেতে ইন্টারনেট লাগতে পারে।","Keep Your Phone Flat And Away From Metal. Place Names May Require Internet."),12f)
     val first=!prefs.getBoolean("qibla_permission_asked",false)
     if(first)prefs.edit().putBoolean("qibla_permission_asked",true).apply()
     startAuto(first)
    }
    "তসবিহ ও দোয়া" -> {
     val day=java.time.LocalDate.now(PrayerCountdown.zone).toString()
     val names=listOf("سُبْحَانَ اللَّهِ","الْحَمْدُ لِلَّهِ","اللَّهُ أَكْبَرُ","أَسْتَغْفِرُ اللَّهَ")
     var zikr=prefs.getString("zikr_selected",names[0]) ?: names[0]
     var goal=prefs.getInt("zikr_goal",33).coerceIn(1,10000)
     fun key()="zikr_count_${day}_$zikr"
     val ringHost=panel();val nameView=label(zikr,26f,ringHost).apply{gravity=Gravity.CENTER;setTextColor(Color.WHITE)}
     val countView=label("",16f,ringHost).apply{gravity=Gravity.CENTER;setTextColor(Color.WHITE)}
     val colors=listOf(0xff456526.toInt(),0xff087f68.toInt(),0xff926b25.toInt(),0xff3155a4.toInt(),0xff823e76.toInt())
     var ringColor=prefs.getInt("zikr_color",0).coerceIn(0,4)
     ringHost.background=rounded(colors[ringColor],24)
     val ring=TasbihRing(this);ringHost.addView(ring,LinearLayout.LayoutParams(-1,dp(220)))
     val today=LocalDate.parse(day);val month=today.withDayOfMonth(1)
     fun total(date:LocalDate)=prefs.all.filterKeys{it.startsWith("zikr_count_${date}_")}.values.sumOf{(it as? Int ?: 0).toLong()}
     val summary=label("",15f,ringHost).apply{gravity=Gravity.CENTER;setTextColor(Color.WHITE)}
     fun refresh(){val n=prefs.getInt(key(),0);nameView.text=zikr;countView.text=homeText("লক্ষ্য: ","Target: ")+goal;ring.update(n,goal,homeText("গণনা করতে ট্যাপ করুন","Tap To Count"),homeText("লক্ষ্য পূর্ণ","Target Completed"));summary.text=homeText("আজ: ","Today: ")+total(today)+"  •  "+homeText("এই মাস: ","This Month: ")+(1..today.dayOfMonth).sumOf{total(month.withDayOfMonth(it))}}
     fun increment(){val n=prefs.getInt(key(),0);val next=IslamicTools.increment(n);prefs.edit().putInt(key(),next).apply();if(next==goal && n!=next)ring.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS) else if(prefs.getBoolean("zikr_haptic",true))ring.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);refresh()}
     ring.setOnClickListener{increment()}
     fun tasButton(text:String,parent:LinearLayout,action:()->Unit){parent.addView(MaterialButton(this).apply{this.text=text;isAllCaps=false;textSize=13f;cornerRadius=dp(14);minHeight=dp(48);minimumWidth=0;minWidth=0;setPadding(dp(4),0,dp(4),0);setOnClickListener{action()}},LinearLayout.LayoutParams(0,-2,1f).apply{setMargins(dp(4),dp(2),dp(4),dp(2))})}
     val countRow=LinearLayout(this);ringHost.addView(countRow,3)
     tasButton("− 1",countRow){prefs.edit().putInt(key(),(prefs.getInt(key(),0)-1).coerceAtLeast(0)).apply();refresh()}
     tasButton("+ 1",countRow){increment()}
     tasButton(homeText("রিসেট","Reset"),countRow){android.app.AlertDialog.Builder(this).setMessage(tr("আজকের গণনা মুছে ফেলবেন? ")).setNegativeButton(tr("বাতিল"),null).setPositiveButton("OK"){_,_->prefs.edit().remove(key()).apply();refresh()}.show()}
     val controls=panel();val tasRow=LinearLayout(this);controls.addView(tasRow)
     fun selectZikr(value:String){zikr=value;prefs.edit().putString("zikr_selected",value).apply();refresh()}
     tasButton(homeText("জিকির নির্বাচন","Choose Dhikr"),tasRow){android.app.AlertDialog.Builder(this).setItems(names.toTypedArray()){_,i->selectZikr(names[i])}.show()}
     fun setGoal(value:Int){goal=value.coerceIn(1,10000);prefs.edit().putInt("zikr_goal",goal).apply();refresh()}
     tasButton(homeText("লক্ষ্য নির্বাচন","Choose Target"),tasRow){val goals=listOf(33,99,100,1000);android.app.AlertDialog.Builder(this).setItems((goals.map{it.toString()}+homeText("নিজস্ব","Custom")).toTypedArray()){_,i->if(i<goals.size)setGoal(goals[i]) else {val e=EditText(this).apply{inputType=android.text.InputType.TYPE_CLASS_NUMBER;setText(goal.toString())};android.app.AlertDialog.Builder(this).setTitle(homeText("নিজস্ব লক্ষ্য (১–১০০০০)","Custom Target (1–10000)")).setView(e).setNegativeButton(tr("বাতিল"),null).setPositiveButton("OK"){_,_->e.text.toString().toIntOrNull()?.let{setGoal(it)}}.show()}}.show()}
     val tasRow2=LinearLayout(this);controls.addView(tasRow2)
     tasButton(homeText("নিজস্ব জিকির","Custom Dhikr"),tasRow2){val e=EditText(this);android.app.AlertDialog.Builder(this).setTitle(tr("নিজস্ব জিকির")).setView(e).setNegativeButton(tr("বাতিল"),null).setPositiveButton("OK"){_,_->e.text.toString().trim().take(80).takeIf{it.isNotEmpty()}?.let{selectZikr(it)}}.show()}
     tasButton(homeText("তসবিহের রং","Tasbih Color"),tasRow2){android.app.AlertDialog.Builder(this).setItems(arrayOf("Olive","Emerald","Gold","Blue","Purple")){_,i->ringColor=i;prefs.edit().putInt("zikr_color",i).apply();ringHost.background=rounded(colors[i],24)}.show()}
     val haptic=android.widget.Switch(this).apply{text=homeText("কম্পন","Vibration");setTextColor(fg);isChecked=prefs.getBoolean("zikr_haptic",true);setOnCheckedChangeListener{_,checked->prefs.edit().putBoolean("zikr_haptic",checked).apply()}};controls.addView(haptic)
     button(homeText("জিকিরের ইতিহাস","Dhikr History"),controls){val history=(0..29).joinToString("\n"){i->val date=today.minusDays(i.toLong());"$date  •  ${total(date)}"};android.app.AlertDialog.Builder(this).setTitle(homeText("দৈনিক জিকিরের হিসাব","Daily Dhikr History")).setMessage(homeText("এই মাসের মোট: ","Monthly Total: ")+(1..today.dayOfMonth).sumOf{total(month.withDayOfMonth(it))}+"\n\n"+history).setPositiveButton("OK",null).show()}
     refresh()
     label(homeText("কুরআনের দোয়া","Quranic Supplications"),21f)
     val search=EditText(this).apply{hint=homeText("দোয়া অনুসন্ধান","Search Dua");setSingleLine(true);setTextColor(fg)};root.addView(search)
     val categories=listOf("all","general","knowledge","forgiveness","family","favorites")
     var category="all";var arabicSize=prefs.getInt("dua_font",26).coerceIn(20,40)
     val results=LinearLayout(this).apply{orientation=1};
     fun favorites()=prefs.getStringSet("dua_favorites",emptySet())?.toSet() ?: emptySet()
     fun report(d:DuaLibrary.Dua)=d.arabic+"\n"+d.pronunciation+"\n"+(if(english())d.en else d.bn)+"\nQuran "+d.id
     fun renderDuas(){results.removeAllViews();val found=DuaLibrary.search(search.text.toString(),category,favorites());if(found.isEmpty())label(homeText("কোনো দোয়া পাওয়া যায়নি","No duas found"),15f,results)
      for(d in found){val card=panel(results);label(d.arabic,arabicSize.toFloat(),card).apply{gravity=Gravity.RIGHT};label(d.pronunciation,15f,card);label(if(english())d.en else d.bn,16f,card);label("Quran ${d.id}",13f,card);val actions=LinearLayout(this);card.addView(actions);button(if(d.id in favorites()) "★" else "☆",actions){val set=favorites().toMutableSet();if(!set.add(d.id))set.remove(d.id);prefs.edit().putStringSet("dua_favorites",set).apply();renderDuas()};button(homeText("শেয়ার","Share"),actions){startActivity(android.content.Intent.createChooser(android.content.Intent(android.content.Intent.ACTION_SEND).apply{type="text/plain";putExtra(android.content.Intent.EXTRA_TEXT,report(d))},homeText("দোয়া শেয়ার","Share dua")))};button("PDF",actions){dailyExportText=report(d);dailyPdfOut.launch("MR-Dua-${d.id.replace(':','-')}.pdf")}}
     }
     button(homeText("বিষয় নির্বাচন","Category")){android.app.AlertDialog.Builder(this).setItems((if(english())listOf("All","General","Knowledge","Forgiveness","Family","Favorites") else listOf("সব","সাধারণ","জ্ঞান","ক্ষমা","পরিবার","পছন্দের")).toTypedArray()){_,i->category=categories[i];renderDuas()}.show()}
     button(homeText("আরবি অক্ষরের আকার","Arabic Font Size")){val sizes=listOf(20,26,32,40);android.app.AlertDialog.Builder(this).setItems(sizes.map{it.toString()}.toTypedArray()){_,i->arabicSize=sizes[i];prefs.edit().putInt("dua_font",arabicSize).apply();renderDuas()}.show()}
     root.addView(results);search.addTextChangedListener(object:android.text.TextWatcher{override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){};override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){renderDuas()};override fun afterTextChanged(s:android.text.Editable?) {}});renderDuas()

    }
    "নামাজের সময়" -> {
     val place=GeoPrayerStore.place(prefs)
     val location=panel()
     settingRow(place?.name ?: homeText("লোকেশন নির্বাচন করুন","Choose Location"),homeText("অবস্থান পরিবর্তন","Change Location")+" • IST",location,R.drawable.qibla_pin){android.app.AlertDialog.Builder(this).setItems(arrayOf("GPS",homeText("গ্রাম / শহর অনুসন্ধান","Search Village / City"),homeText("ম্যানুয়াল স্থানাঙ্ক","Manual Coordinates"))){_,i->when(i){0->startPrayerGps(true,true);1->searchPrayerPlace();else->manualPrayerPlace()}}.show()}
     val liveCard=panel();label(homeText("পরবর্তী নামাজ • লাইভ","Next Prayer • Live"),19f,liveCard)
     attachPrayerCountdown(label("",19f,liveCard).apply{gravity=Gravity.CENTER})
     fun displayTime(raw:String):String {val t=runCatching{java.time.LocalTime.parse(raw.trim())}.getOrNull() ?: return raw;return t.format(java.time.format.DateTimeFormatter.ofPattern(if(prefs.getBoolean("prayer_12h",false)) "hh:mm a" else "HH:mm",java.util.Locale.ENGLISH))}
     val dateCard=panel();val dateRow=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL};dateCard.addView(dateRow)
     fun dateAction(text:String,action:()->Unit){dateRow.addView(MaterialButton(this).apply{this.text=text;isAllCaps=false;minHeight=dp(48);minimumWidth=0;minWidth=0;setPadding(dp(4),0,dp(4),0);setOnClickListener{action()}},LinearLayout.LayoutParams(0,-2,1f).apply{setMargins(dp(3),0,dp(3),0)})}
     dateAction("‹"){selected=selected.minusDays(1);render()};dateAction(dateText(selected)){DatePickerDialogHelper()};dateAction("›"){selected=selected.plusDays(1);render()}
     settingRow(homeText("আজকের সময়","Today's Times"),"",dateCard,R.drawable.nav_1){selected=LocalDate.now(PrayerCountdown.zone);render()}
     val result=GeoPrayerStore.text(prefs,selected)
     val times=panel();val parsed=result?.lines()?.drop(1)?.associate{it.substringBefore(" : ").trim() to it.substringAfter(" : ").trim()}.orEmpty()
     val icons=listOf(R.drawable.prayer_dawn,R.drawable.prayer_sunrise,R.drawable.menu_sun,R.drawable.prayer_asr,R.drawable.prayer_sunset,R.drawable.prayer_sunset,R.drawable.menu_moon)
     val names=listOf("ফজর","সূর্যোদয়","যোহর","আসর","সূর্যাস্ত","মাগরিব","ইশা")
     if(result==null)label(homeText("সময় পাওয়া যায়নি। অবস্থান নির্বাচন করুন।","Times Unavailable. Choose Location."),15f,times)
     for((i,name) in names.withIndex()){
      if(name=="সূর্যাস্ত" && parsed[name]!=null && parsed[name]==parsed["মাগরিব"])continue
      val row=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;minimumHeight=dp(48);setPadding(dp(6),dp(3),dp(6),dp(3))};times.addView(row)
      row.addView(ImageView(this).apply{setImageResource(icons[i]);setColorFilter(accent);setPadding(dp(7),dp(7),dp(7),dp(7));background=rounded(tint(surface,accent,.12f),10)},LinearLayout.LayoutParams(dp(34),dp(34)))
      val title=if(name=="মাগরিব" && parsed[name]!=null && parsed[name]==parsed["সূর্যাস্ত"])homeText("মাগরিব / সূর্যাস্ত","Maghrib / Sunset") else tr(name)
      row.addView(TextView(this).apply{text=title;textSize=15f;setTextColor(fg);setPadding(dp(8),0,dp(4),0)},LinearLayout.LayoutParams(0,-2,1f))
      label(displayTime(parsed[name] ?: "—"),18f,row).apply{setTypeface(android.graphics.Typeface.DEFAULT_BOLD);setOnClickListener{prayerAdjustments()}}
      if(name in PrayerCountdown.prayers){val k="notice_prayer_$name";row.addView(ImageView(this).apply{setImageResource(if(prefs.getBoolean(k,true)&&prefs.getBoolean("prayer_notice",false))R.drawable.nav_8 else R.drawable.prayer_bell_off);setColorFilter(accent);setPadding(dp(10),dp(10),dp(10),dp(10));contentDescription=title+" "+homeText("রিমাইন্ডার","Reminder");setOnClickListener{val master=prefs.getBoolean("prayer_notice",false);prefs.edit().putBoolean(k,if(master)!prefs.getBoolean(k,true) else true).putBoolean("prayer_notice",true).apply();if(android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),44);PrayerNotice.schedule(this@MainActivity);render()}},LinearLayout.LayoutParams(dp(48),dp(48)))}else row.addView(View(this),LinearLayout.LayoutParams(dp(48),1))
     }
     val optional=panel();label(homeText("অতিরিক্ত আনুমানিক সময়","Additional Estimated Times"),19f,optional)
     val extra=PrayerUiMath.extraTimes(PrayerCountdown.parse(GeoPrayerStore.text(prefs,selected.minusDays(1))),result,selected)
     val extraRow=LinearLayout(this);optional.addView(extraRow)
     for((title,time) in listOf(homeText("তাহাজ্জুদ শুরু","Tahajjud Start") to extra.first,homeText("ইশরাক (+২০ মিনিট)","Ishraq (+20 Min)") to extra.second)){val tile=LinearLayout(this).apply{orientation=1;background=rounded(tint(surface,accent,.08f),12)};extraRow.addView(tile,LinearLayout.LayoutParams(0,-2,1f).apply{setMargins(dp(4),0,dp(4),0)});label(title,13f,tile);label(displayTime(time?.toString() ?: "—"),20f,tile)}
     label((if(english()) "Prayer tracker" else "নামাজ ট্র্যাকার")+" • "+dateText(selected),21f)
     val track=panel()
     val today=LocalDate.now(PrayerCountdown.zone)
     val trackingAllowed=!selected.isAfter(today)
     val key="prayer_track_$selected"
     val saved=prefs.getInt(key,0)
     val progress=label("",18f,track);val progressBar=ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal).apply{max=5;progressTintList=android.content.res.ColorStateList.valueOf(accent)};track.addView(progressBar,LinearLayout.LayoutParams(-1,dp(12)))
     fun updateTrack(){val n=PrayerTracker.count(prefs.getInt(key,0));progress.text=homeText("নথিভুক্ত নামাজ","Recorded prayers")+": $n / 5";progressBar.progress=n};updateTrack()
     for((i,name) in PrayerCountdown.prayers.withIndex()){
      track.addView(android.widget.CheckBox(this).apply{text=tr(name);setTextColor(fg);isChecked=saved and (1 shl i)!=0;isEnabled=trackingAllowed;setOnCheckedChangeListener{_,checked->val old=prefs.getInt(key,0);prefs.edit().putInt(key,PrayerTracker.toggle(old,i,checked)).apply();updateTrack()}})
     }
     button(if(english()) "Monthly prayer summary" else "মাসিক নামাজের হিসাব"){
      val ym=YearMonth.from(selected);val days=(1..ym.lengthOfMonth()).map{ym.atDay(it)}.filter{!it.isAfter(today)}
      val total=days.sumOf{PrayerTracker.count(prefs.getInt("prayer_track_$it",0))}
      val chart=LinearLayout(this).apply{orientation=1;setPadding(dp(20),dp(12),dp(20),dp(12))}
      label(homeText("নথিভুক্ত নামাজ","Recorded prayers")+": $total / ${days.size*5}",20f,chart)
      PrayerCountdown.prayers.forEachIndexed{i,n->val count=days.count{prefs.getInt("prayer_track_$it",0) and (1 shl i)!=0};label(tr(n)+" • $count / ${days.size}",16f,chart);chart.addView(ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal).apply{max=days.size.coerceAtLeast(1);this.progress=count;progressTintList=android.content.res.ColorStateList.valueOf(accent)},LinearLayout.LayoutParams(-1,dp(12)))}
      android.app.AlertDialog.Builder(this).setTitle(ym.toString()).setView(chart).setPositiveButton(tr("বন্ধ"),null).show()
     }
     button(if(english()) "Ramadan center" else "রমজান ক্যালেন্ডার"){go("রমজান ক্যালেন্ডার")}
     val tools=panel();label(homeText("নামাজের টুলস","Prayer Tools"),19f,tools)
     settingRow(homeText("মাসিক নামাজের PDF","Monthly Prayer PDF"),"",tools,R.drawable.nav_2){monthlyPrayerPdf(false)}
     settingRow(homeText("গণনা পদ্ধতি ও আসর","Calculation Method & Asr"),"",tools,R.drawable.nav_11){prayerSettings()}
     settingRow(homeText("স্থানীয় মসজিদের সময় সংশোধন","Mosque Time Adjustment"),"",tools,R.drawable.nav_10){prayerAdjustments()}
     settingRow(homeText("নামাজের নোটিফিকেশন","Prayer Notifications"),if(prefs.getBoolean("prayer_notice",false)) "ON" else "OFF",tools,R.drawable.nav_8){val enabled=!prefs.getBoolean("prayer_notice",false);prefs.edit().putBoolean("prayer_notice",enabled).apply();if(enabled && android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),44);PrayerNotice.schedule(this);render()}
     settingRow(homeText("সময়ের ফরম্যাট","Time Format"),if(prefs.getBoolean("prayer_12h",false)) "12 Hour" else "24 Hour",tools,R.drawable.nav_10){prefs.edit().putBoolean("prayer_12h",!prefs.getBoolean("prayer_12h",false)).apply();render()}
     settingRow(homeText("নোটিফিকেশন সাউন্ড","Notification Sound"),"",tools,R.drawable.nav_8){runCatching{getSystemService(android.app.NotificationManager::class.java).createNotificationChannel(android.app.NotificationChannel("prayer_times",tr("নামাজের সময়"),android.app.NotificationManager.IMPORTANCE_DEFAULT));startActivity(android.content.Intent(android.provider.Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,packageName).putExtra(android.provider.Settings.EXTRA_CHANNEL_ID,"prayer_times"))}.onFailure{Toast.makeText(this,homeText("ফোনের নোটিফিকেশন সেটিংস খুলুন","Open Phone Notification Settings"),Toast.LENGTH_SHORT).show()}}
     settingRow(homeText("কিবলা","Qibla Compass"),"",tools,R.drawable.dashboard_compass){go("কিবলা")}
     label(homeText("আনুমানিক অফলাইন গণনা • IST। স্থানীয় মসজিদের সময় অনুসরণ করুন। নোটিফিকেশন দেরি হতে পারে।","Estimated Offline Times • IST. Follow Local Mosque Guidance. Notifications May Be Delayed."),13f)
     if(GeoPrayerStore.auto(prefs) && !prayerGpsAttempted)startPrayerGps(!prefs.getBoolean("prayer_geo_asked",false))
    }
    "বাংলা মাস" -> {
     label("বাংলা মাসভিত্তিক ক্যালেন্ডার",24f);button(homeText("ডিজাইন নির্বাচন","Choose design")){calStyleChoice()}
     label(regionLabel(banglaMonthAnchor),14f)
     val current=regionalDate(banglaMonthAnchor)
     val parts=current.trim().split(Regex("\\s+"))
     val key=parts.drop(1).joinToString(" ")
     val dates=if(parts.size<3 || parts[1] !in bnMonths) emptyList() else (-31L..31L).map{banglaMonthAnchor.plusDays(it)}.filter{regionalDate(it).trim().split(Regex("\\s+")).drop(1).joinToString(" ")==key}
     button("তারিখ নির্বাচন"){android.app.DatePickerDialog(this,{_,y,m,d->banglaMonthAnchor=LocalDate.of(y,m+1,d);render()},banglaMonthAnchor.year,banglaMonthAnchor.monthValue-1,banglaMonthAnchor.dayOfMonth).show()}
     if(dates.isEmpty()){label("এই মাসের বাংলা তারিখের তথ্য নেই। পঞ্জিকা আমদানি করুন।",16f);button("পঞ্জিকা"){page="পঞ্জিকা";render()}}
     else {
      label(key+"\n"+seasonText(banglaMonthAnchor),22f).apply{background=gradient(calAccent,20);setTextColor(Color.WHITE);setPadding(dp(16),dp(18),dp(16),dp(18))}
      val controls=LinearLayout(this);root.addView(controls)
      button("আগের মাস",controls){banglaMonthAnchor=dates.first().minusDays(1);render()}
      button("পরের মাস",controls){banglaMonthAnchor=dates.last().plusDays(1);render()}
      val city=panjikaCity()
      val weekdays=LinearLayout(this);root.addView(weekdays);for(day in listOf("রবি","সোম","মঙ্গল","বুধ","বৃহঃ","শুক্র","শনি")){weekdays.addView(TextView(this).apply{text=day;textSize=12f;gravity=Gravity.CENTER;setTextColor(fg)},LinearLayout.LayoutParams(0,dp(30),1f))}
      val offset=dates.first().dayOfWeek.value%7
      val span=java.time.temporal.ChronoUnit.DAYS.between(dates.first(),dates.last()).toInt()+1
      val available=dates.toSet()
      for(w in 0 until (offset+span+6)/7){val row=LinearLayout(this);root.addView(row);for(c in 0..6){val n=w*7+c-offset;val d=dates.first().plusDays(n.toLong());val valid=n in 0 until span && d in available
       row.addView(TextView(this).apply{gravity=Gravity.CENTER;textSize=calTextSize(12f);setTextColor(fg);if(valid){val t=AstroPanjika.tithiShort(d,city);text=regionalDate(d).substringBefore(' ') + "\n"+bn(d.dayOfMonth)+"/"+bn(d.monthValue)+"\n"+t
        background=rounded(calFill(specialDays(d).isNotEmpty(),false,false),10);if(specialDays(d).isNotEmpty())text=text.toString()+" ★";if(t in listOf("পূ","অ","শু১১","কৃ১১"))setTextColor(if(dark)0xffffc078.toInt() else 0xffa64b00.toInt());if(d==LocalDate.now()){background=rounded(accent);setTextColor(Color.WHITE)};contentDescription=regionalDate(d)+" • "+dateText(d)+" • "+regionLabel(d);setOnClickListener{selected=d;month=YearMonth.from(d);page="পঞ্জিকা";render()}}},LinearLayout.LayoutParams(0,dp(calCellHeight(78)),1f).apply{setMargins(dp(2),dp(2),dp(2),dp(2))})}}
      label("বাংলা দিন / ইংরেজি দিন-মাস / তিথি • আনুমানিক তিথি; রঙিন লেখা: পূর্ণিমা, অমাবস্যা, একাদশী।",12f)
      label("উপলব্ধ দিন: ${bn(dates.size)}। PAC / আমদানিকৃত / আনুমানিক তথ্য দিনভেদে ভিন্ন হতে পারে।",14f)
     }
    }
    "হিজরি" -> {
     fun lang(b:String,e:String)=if(english())e else b
     fun num(n:Int)=if(english())n.toString() else bn(n)
     val styles=listOf("Clean Minimal","Islamic Elegant","Rich Information")
     val hs=prefs.getInt("hijri_style",1).coerceIn(0,2)
     val hc=listOf(0xff00796b.toInt(),0xff07543b.toInt(),0xff7132a5.toInt())[hs]
     val gold=0xffe9bd60.toInt()
     val offsetDays=prefs.getInt("hijri_offset",0).toLong()
     fun hd(d:LocalDate)=java.time.chrono.HijrahDate.from(d.plusDays(offsetDays))
     val field=java.time.temporal.ChronoField.DAY_OF_MONTH
     val mf=java.time.temporal.ChronoField.MONTH_OF_YEAR
     val yf=java.time.temporal.ChronoField.YEAR
     val h=runCatching{hd(selected)}.getOrNull()
     fun ht(d:LocalDate)=if(english())runCatching{val x=hd(d);"${x.get(field)} ${listOf("Muharram","Safar","Rabi I","Rabi II","Jumada I","Jumada II","Rajab","Shaban","Ramadan","Shawwal","Dhul Qadah","Dhul Hijjah")[x.get(mf)-1]} ${x.get(yf)} AH"}.getOrDefault(d.toString()) else hijri(d)
     fun gt(d:LocalDate)=if(english())d.format(java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy, EEEE",java.util.Locale.ENGLISH)) else dateText(d)+" • "+listOf("সোমবার","মঙ্গলবার","বুধবার","বৃহস্পতিবার","শুক্রবার","শনিবার","রবিবার")[d.dayOfWeek.value-1]
     fun events(d:LocalDate):List<String>{val x=hd(d);return IslamicDays.names(x.get(mf),x.get(field)).map{if(english()) when(it){"আইয়ামে বিজ"->"Ayyam al-Bid";"রমজান শুরু"->"Ramadan begins";"ঈদুল ফিতর"->"Eid al-Fitr";"ঈদুল আজহা"->"Eid al-Adha";"আশুরা"->"Ashura";"তাসুয়া"->"Tasu'a";"আরাফা"->"Day of Arafah";"ইসলামিক নববর্ষ"->"Islamic New Year";"হজ শুরু"->"Hajj begins";"আইয়ামে তাশরিক"->"Days of Tashriq";"মিলাদুন্নবী (প্রচলিত)"->"Mawlid (traditional)";"শবে মেরাজ (প্রচলিত)"->"Isra and Mi'raj (traditional)";"শবে বরাত (আগের সন্ধ্যা)"->"Mid-Shaban (preceding evening)";"কদর অনুসন্ধানের রাত (আগের সন্ধ্যা)"->"Seek Laylat al-Qadr (preceding evening)";else->it} else it}}
     val today=LocalDate.now()
     val hero=panel();hero.background=if(prefs.getBoolean("hijri_art",true))decorate(gradient(hc,22),"hijri_art_mode",4,1) else gradient(hc,22);hero.setPadding(dp(12),dp(10),dp(12),dp(12))
     if(hs==1)label("☾  "+lang("হিজরি ক্যালেন্ডার","Hijri Calendar"),23f,hero).setTextColor(gold) else label(lang("হিজরি ক্যালেন্ডার","Hijri Calendar"),23f,hero).setTextColor(Color.WHITE)
     label(lang("আজকের হিজরি তারিখ","Today's Hijri date"),13f,hero).setTextColor(Color.WHITE)
     label(ht(today),25f,hero).setTextColor(Color.WHITE)
     label(gt(today)+"\n"+regionalDate(today),15f,hero).setTextColor(Color.WHITE)
     settingRow(lang("ডিজাইন নির্বাচন","Calendar style"),styles[hs]){android.app.AlertDialog.Builder(this).setTitle(lang("হিজরি ডিজাইন","Hijri style")).setSingleChoiceItems(styles.toTypedArray(),hs){dialog,which->prefs.edit().putInt("hijri_style",which).apply();dialog.dismiss();render()}.setNegativeButton(lang("বাতিল","Cancel"),null).show()}
     settingRow(lang("অলংকরণ","Decorative artwork"),if(prefs.getBoolean("hijri_art",true))lang("চালু","On") else lang("বন্ধ","Off")){prefs.edit().putBoolean("hijri_art",!prefs.getBoolean("hijri_art",true)).apply();render()}
     if(prefs.getBoolean("hijri_art",true))settingRow(lang("হেডার অলংকরণ","Header artwork"),artworkLabel("hijri_art_mode",4)){artworkChoice("hijri_art_mode",4)}
     if(h!=null){
      val first=h.with(field,1);val start=LocalDate.from(first).minusDays(offsetDays);val count=h.lengthOfMonth();val offset=start.dayOfWeek.value%7
      fun move(delta:Long){runCatching{LocalDate.from(first.plus(delta,java.time.temporal.ChronoUnit.MONTHS)).minusDays(offsetDays)}.onSuccess{selected=it;render()}}
      val controls=LinearLayout(this);root.addView(controls);button("‹",controls){move(-1)};button(lang("আজ","Today"),controls){selected=today;render()};button("›",controls){move(1)}
      val grid=panel();label(ht(start),19f,grid).apply{setTextColor(if(dark)Color.WHITE else hc);gravity=Gravity.CENTER;setOnClickListener{DatePickerDialogHelper()}}
      val header=LinearLayout(this);grid.addView(header)
      val weekdays=if(english())listOf("Sun","Mon","Tue","Wed","Thu","Fri","Sat") else listOf("রবি","সোম","মঙ্গল","বুধ","বৃহঃ","শুক্র","শনি")
      for((i,day) in weekdays.withIndex())header.addView(TextView(this).apply{text=day;gravity=Gravity.CENTER;textSize=12f;setTextColor(if(i==5&&!dark)hc else fg)},LinearLayout.LayoutParams(0,dp(32),1f))
      for(w in 0 until (offset+count+6)/7){val week=LinearLayout(this);grid.addView(week);for(c in 0..6){val n=w*7+c-offset+1;val cell=TextView(this).apply{gravity=Gravity.CENTER;textSize=14f;setTextColor(fg);if(n in 1..count){val d=start.plusDays((n-1).toLong());val special=events(d).isNotEmpty();text=num(n)+(if(special)" ★" else "")+"\n"+num(d.dayOfMonth);val fill=when{d==selected->hc;d==today->tint(hc,Color.WHITE,0.65f);special->if(dark)0xff544324.toInt() else 0xffffedbd.toInt();c==5->if(dark)0xff24483e.toInt() else 0xffdff3e8.toInt();else->if(dark)0xff35434a.toInt() else 0xfff4f7f6.toInt()};background=rounded(fill,9);if(d==selected)setTextColor(Color.WHITE) else if(d==today)setTextColor(Color.BLACK);contentDescription=ht(d)+" • "+gt(d)+" • "+events(d).joinToString();setOnClickListener{selected=d;render()}}};week.addView(cell,LinearLayout.LayoutParams(0,dp(56),1f).apply{setMargins(dp(2),dp(2),dp(2),dp(2))})}}
      label(lang("★ বিশেষ দিন  •  সবুজ: শুক্রবার  •  উপরে হিজরি","★ Special day  •  Green: Friday  •  Hijri above"),12f,grid)
      val detail=panel();label(lang("নির্বাচিত দিনের তথ্য","Selected day"),19f,detail);label(ht(selected)+"\n"+gt(selected)+"\n"+regionalDate(selected),16f,detail);if(prefs.contains("hijri_reminder_$selected"))label(lang("রিমাইন্ডার সংরক্ষিত","Reminder saved"),13f,detail);label((events(selected)+if(selected.dayOfWeek==java.time.DayOfWeek.FRIDAY)listOf(lang("জুম্মাবার","Friday")) else emptyList()).joinToString(" • ").ifBlank{lang("বিশেষ ইসলামিক দিবস নেই","No marked Islamic event")},14f,detail)
      if(hs!=0){val upcoming=panel();label(lang("আসন্ন গুরুত্বপূর্ণ দিন","Upcoming observances"),19f,upcoming);for((m,n,title) in listOf(Triple(9,1,lang("রমজান শুরু","Ramadan begins")),Triple(10,1,lang("ঈদুল ফিতর","Eid al-Fitr")),Triple(12,10,lang("ঈদুল আজহা","Eid al-Adha")))){runCatching{val th=hd(today);var target=java.time.chrono.HijrahChronology.INSTANCE.date(th.get(yf),m,n);if(target.isBefore(th))target=java.time.chrono.HijrahChronology.INSTANCE.date(th.get(yf)+1,m,n);val d=LocalDate.from(target).minusDays(offsetDays);label(title+" • "+num(java.time.temporal.ChronoUnit.DAYS.between(today,d).toInt())+lang(" দিন বাকি"," days away"),15f,upcoming)}}}
      val specialPanel=panel();label(lang("এই মাসের গুরুত্বপূর্ণ দিন","Important days this month"),19f,specialPanel)
      for(n in 1..count){val d=start.plusDays((n-1).toLong());val names=events(d)+if(d.dayOfWeek==java.time.DayOfWeek.FRIDAY)listOf(lang("জুম্মাবার","Friday")) else emptyList();if(names.isNotEmpty())settingRow(num(n)+" • "+names.joinToString(" / "),gt(d),specialPanel,R.drawable.nav_4){selected=d;render()}}
      val actions=LinearLayout(this);root.addView(actions);button(lang("তারিখ","Date"),actions){DatePickerDialogHelper()};button(lang("রিমাইন্ডার","Reminder"),actions){val d=selected;val key="hijri_reminder_$d";val existing=prefs.contains(key);val title=ht(d)+" • "+events(d).joinToString().ifBlank{lang("হিজরি রিমাইন্ডার","Hijri reminder")};android.app.AlertDialog.Builder(this).setTitle(title).setMessage(if(existing)lang("এই রিমাইন্ডারটি মুছবেন?","Remove this reminder?") else lang("নির্বাচিত ইংরেজি তারিখে সকাল ৮টার দৈনিক নোটিফিকেশনে স্মরণ করানো হবে। দৈনিক নোটিফিকেশন চালু হবে।","Remind on this Gregorian date in the daily 8 AM notification. Daily notifications will be enabled.")).setPositiveButton(if(existing)lang("মুছুন","Remove") else lang("সংরক্ষণ","Save")){_,_->if(existing)prefs.edit().remove(key).apply() else if(!d.isAfter(LocalDate.now()))Toast.makeText(this@MainActivity,lang("ভবিষ্যতের তারিখ নির্বাচন করুন","Choose a future date"),Toast.LENGTH_SHORT).show() else {prefs.edit().putString(key,title).putBoolean("daily_notice",true).apply();if(android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),42);ReminderReceiver.schedule(this@MainActivity)};render()}.setNegativeButton(lang("বাতিল","Cancel"),null).show()}
      val exports=LinearLayout(this);root.addView(exports);button("PDF",exports){val report=lang("মাসিক হিজরি ক্যালেন্ডার","Monthly Hijri Calendar")+"\n"+ht(start)+"\n"+offset+"\n"+(1..count).joinToString("\n"){n->val d=start.plusDays((n-1).toLong());num(n)+" | "+num(d.dayOfMonth)+"/"+num(d.monthValue)+" | "+events(d).joinToString(" / ")}+"\n"+lang("উপরে হিজরি, নিচে ইংরেজি দিন/মাস। গণনাভিত্তিক; স্থানীয় চাঁদ দেখার সঙ্গে পার্থক্য হতে পারে।","Hijri above, Gregorian day/month below. Calculated dates; local moon sighting may differ.");showPrayerPdf(report,prefs.getInt("pdf_color",0),"MR-Hijri-${start}.pdf")};button(lang("শেয়ার","Share"),exports){startActivity(android.content.Intent.createChooser(android.content.Intent(android.content.Intent.ACTION_SEND).apply{type="text/plain";putExtra(android.content.Intent.EXTRA_TEXT,ht(selected)+"\n"+gt(selected)+"\n"+events(selected).joinToString())},null))}
     }else label(lang("এই তারিখের হিজরি তথ্য নেই","Hijri date unavailable"),16f)
     val note=panel();label(lang("ⓘ চাঁদ দেখার তথ্য","ⓘ Moon sighting"),17f,note);label(lang("হিজরি তারিখ গণনাভিত্তিক। স্থানীয় চাঁদ দেখার সঙ্গে পার্থক্য হতে পারে। হিজরি দিন সূর্যাস্তে শুরু হয়।","Hijri dates are calculated; local moon sighting may differ. The Hijri day begins at sunset."),13f,note)
    }
    "স্মার্ট অনুসন্ধান" -> {
     fun l(b:String,e:String)=homeText(b,e)
     fun saved(key:String)=prefs.getString(key,"").orEmpty().split("\n").filter{it.isNotBlank()}
     fun openDate(d:LocalDate){selected=d;month=YearMonth.from(d);banglaMonthAnchor=d;go("পঞ্জিকা")}
     label(l("স্মার্ট অনুসন্ধান","Smart Search"),24f)
     label(l("নির্বাচিত মাসে বাংলা, ইংরেজি, তিথি, নক্ষত্র ও উৎসব খুঁজুন। ISO তারিখ সরাসরি খুলুন।","Search the selected month for dates, tithi, nakshatra and festivals. Open ISO dates directly."),14f)
     val ym=YearMonth.from(selected);button(l("মাস / বছর: ","Month / year: ")+ym){DatePickerDialogHelper()}
     val query=EditText(this).apply{hint=l("যেমন: একাদশী / 2026-12-02","e.g. Ekadashi / 2026-12-02");setSingleLine();setTextColor(fg);filters=arrayOf(android.text.InputFilter.LengthFilter(120))};root.addView(query)
     val results=LinearLayout(this).apply{orientation=1}
     fun search(){results.removeAllViews();val q=query.text.toString().trim();if(q.isBlank())return
      prefs.edit().putString("smart_search_history",(listOf(q)+saved("smart_search_history").filter{it!=q}).take(12).joinToString("\n")).apply()
      val direct=DateTools.parse(q);if(direct!=null){settingRow(direct.toString(),regionalDate(direct),results,R.drawable.nav_1){openDate(direct)};return}
      var count=0;val city=panjikaCity()
      for(n in 1..ym.lengthOfMonth()){val d=ym.atDay(n);val fields=mutableListOf(d.toString(),dateText(d),regionalDate(d),d.format(java.time.format.DateTimeFormatter.ofPattern("d MMMM uuuu",java.util.Locale.ENGLISH)))
       fields.addAll(specialDays(d).map{it.second});if(d.year in 2000..2050)fields.addAll(AstroPanjika.summary(d,city))
       if(islamic()){fields.add(hijri(d));runCatching{val h=java.time.chrono.HijrahDate.from(d.plusDays(prefs.getInt("hijri_offset",0).toLong()));fields.addAll(IslamicDays.names(h.get(java.time.temporal.ChronoField.MONTH_OF_YEAR),h.get(java.time.temporal.ChronoField.DAY_OF_MONTH)))}}
       val matches=fields.filter{DateTools.matches(it,q)||DateTools.matches(tr(it),q)};if(matches.isNotEmpty()){count++;settingRow(d.toString(),matches.joinToString(" • ").take(200),results,R.drawable.nav_1){openDate(d)}}
      };if(count==0)label(l("এই মাসে মিল নেই","No matches in this month"),15f,results)
     }
     button(l("অনুসন্ধান করুন","Search")){search()};root.addView(results)
     val history=saved("smart_search_history");if(history.isNotEmpty()){label(l("সাম্প্রতিক অনুসন্ধান","Recent searches"),19f);for(q in history)settingRow(q){query.setText(q);search()};button(l("ইতিহাস মুছুন","Clear history")){prefs.edit().remove("smart_search_history").apply();render()}}
     label(l("প্রিয় তারিখ","Favorite dates"),19f);for(raw in saved("smart_favorite_dates")){val d=DateTools.parse(raw)?:continue;settingRow(raw,regionalDate(d)){openDate(d)};button(l("সরান ","Remove ")+raw){prefs.edit().putString("smart_favorite_dates",saved("smart_favorite_dates").filter{it!=raw}.joinToString("\n")).apply();render()}}
     button(l("নির্বাচিত তারিখ প্রিয় তালিকায় যোগ করুন","Favorite selected date")+" • $selected"){prefs.edit().putString("smart_favorite_dates",(listOf(selected.toString())+saved("smart_favorite_dates")).distinct().take(100).joinToString("\n")).apply();render()}
    }
    "Date Converter" -> {
     fun l(b:String,e:String)=homeText(b,e)
     val west=prefs.getBoolean("west_bengal",true)
     val inputCard=panel();label(l("ক্যালেন্ডার নির্বাচন","Convert From"),16f,inputCard)
     val types=listOf(l("ইংরেজি","Gregorian"),l("বাংলা","Bengali")) + if(islamic()) listOf(l("হিজরি","Hijri")) else emptyList()
     val type=Spinner(this).apply{adapter=ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,types)};inputCard.addView(type)
     val row=LinearLayout(this);inputCard.addView(row)
     fun field(h:String):EditText=EditText(this).apply{hint=h;setSingleLine();inputType=android.text.InputType.TYPE_CLASS_NUMBER;setTextColor(fg);row.addView(this,LinearLayout.LayoutParams(0,-2,1f))}
     val day=field(l("দিন","Day"));val mo=Spinner(this);row.addView(mo,LinearLayout.LayoutParams(0,-2,1.7f));val yr=field(l("বছর","Year"))
     val bnEn=listOf("Baishakh","Jyaishtha","Asharh","Shravan","Bhadra","Ashwin","Kartik","Agrahayan","Poush","Magh","Falgun","Chaitra")
     val hiBn=listOf("মহরম","সফর","রবিউল আউয়াল","রবিউস সানি","জমাদিউল আউয়াল","জমাদিউস সানি","রজব","শাবান","রমজান","শাওয়াল","জিলকদ","জিলহজ")
     val hiEn=listOf("Muharram","Safar","Rabi I","Rabi II","Jumada I","Jumada II","Rajab","Shaban","Ramadan","Shawwal","Dhul Qadah","Dhul Hijjah")
     fun setFields(i:Int){
      val names=when(i){1->if(english())bnEn else bnMonths;2->if(english())hiEn else hiBn;else->if(english())java.time.Month.values().map{it.getDisplayName(java.time.format.TextStyle.FULL,java.util.Locale.ENGLISH)} else months}
      mo.adapter=ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,names)
      val values=when(i){1->BengaliAnnual.date(selected,west)?.let{listOf(it.day,it.month+1,it.year)};2->runCatching{val h=java.time.chrono.HijrahDate.from(selected.plusDays(prefs.getInt("hijri_offset",0).toLong()));listOf(h.get(java.time.temporal.ChronoField.DAY_OF_MONTH),h.get(java.time.temporal.ChronoField.MONTH_OF_YEAR),h.get(java.time.temporal.ChronoField.YEAR))}.getOrNull();else->listOf(selected.dayOfMonth,selected.monthValue,selected.year)}
      day.setText(values?.get(0)?.toString().orEmpty());yr.setText(values?.get(2)?.toString().orEmpty());mo.setSelection((values?.get(1)?:1)-1)
     }
     type.onItemSelectedListener=object:android.widget.AdapterView.OnItemSelectedListener{override fun onNothingSelected(parent:android.widget.AdapterView<*>?){};override fun onItemSelected(parent:android.widget.AdapterView<*>?,view:android.view.View?,position:Int,id:Long){setFields(position)}}
     setFields(0)
     button(l("তারিখ রূপান্তর","Convert Date"),inputCard){val d=runCatching{val dd=DateTools.normalize(day.text.toString()).toInt();val yy=DateTools.normalize(yr.text.toString()).toInt();val mm=mo.selectedItemPosition+1;when(type.selectedItemPosition){1->DateTools.fromBengali(dd,mm,yy,west);2->DateTools.fromHijri(dd,mm,yy,prefs.getInt("hijri_offset",0));else->LocalDate.of(yy,mm,dd).takeIf{it.year in 1900..2100}}}.getOrNull();if(d==null)Toast.makeText(this@MainActivity,l("বৈধ তারিখ দিন","Invalid Or Unsupported Date"),Toast.LENGTH_SHORT).show() else{selected=d;month=YearMonth.from(d);render()}}
     val summary=panel();label(l("রূপান্তরের ফলাফল","Conversion Result"),20f,summary)
     val b=BengaliAnnual.date(selected,west);val bd=if(english() && b!=null && importedPanjika().optJSONObject(selected.toString())==null) "${b.day} ${bnEn[b.month]} ${b.year}" else regionalDate(selected)
     val h=runCatching{val v=java.time.chrono.HijrahDate.from(selected.plusDays(prefs.getInt("hijri_offset",0).toLong()));"${v.get(java.time.temporal.ChronoField.DAY_OF_MONTH)} ${hiEn[v.get(java.time.temporal.ChronoField.MONTH_OF_YEAR)-1]} ${v.get(java.time.temporal.ChronoField.YEAR)} AH"}.getOrDefault("Date Unavailable")
     val result=listOf(l("ইংরেজি তারিখ","Gregorian Date") to selected.toString(),l("বাংলা তারিখ","Bengali Date") to bd)+if(islamic())listOf(l("হিজরি তারিখ","Hijri Date") to if(english())h else hijri(selected)) else emptyList()
     for((name,value) in result){label(name,13f,summary);label(value,20f,summary)}
     label(if(english())if(!west)"Bangladesh Revised Civil Calendar (Retrospective)" else if(importedPanjika().optJSONObject(selected.toString())!=null)"West Bengal • Imported (Verify)" else if(SolarCalendar.date(selected)?.official==true)"West Bengal • PAC Month Starts" else "West Bengal • Estimated Solar Date" else regionLabel(),13f,summary)
     val text=result.joinToString("\n"){"${it.first}: ${it.second}"};val actions=LinearLayout(this);summary.addView(actions);button(l("কপি","Copy"),actions){(getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager).setPrimaryClip(android.content.ClipData.newPlainText("Date",text))};button(l("শেয়ার","Share"),actions){startActivity(android.content.Intent.createChooser(android.content.Intent(android.content.Intent.ACTION_SEND).apply{this.type="text/plain";putExtra(android.content.Intent.EXTRA_TEXT,text)},null))}
     label(l("১৯০০–২১০০ • পুরোনো সৌর তারিখ আনুমানিক। বিপরীত গণনায় আমদানিকৃত সংশোধন ব্যবহৃত হয় না।","1900–2100 • Historical Solar Dates Are Estimates. Reverse Conversion Uses Built-in Rules."),13f)
     if(islamic())label(l("হিজরি তারিখ গণনাভিত্তিক; স্থানীয় চাঁদ দেখায় পার্থক্য হতে পারে।","Calculated Hijri Dates May Differ From Local Moon Sighting."),13f)
    }
    "বয়স গণনা" -> {
     fun l(b:String,e:String)=homeText(b,e)
     label(selected.toString(),20f);button(l("তারিখ নির্বাচন","Select Date")){DatePickerDialogHelper()}
     val today=LocalDate.now();if(selected>today)label(l("ভবিষ্যতের জন্মতারিখ গ্রহণযোগ্য নয়","Birth date cannot be in the future"),18f) else {val age=java.time.Period.between(selected,today);label(l("${bn(age.years)} বছর ${bn(age.months)} মাস ${bn(age.days)} দিন","${age.years} years ${age.months} months ${age.days} days"),22f);val birthday=DateTools.nextBirthday(selected,today);label(l("পরবর্তী জন্মদিন","Next birthday")+": $birthday • "+java.time.temporal.ChronoUnit.DAYS.between(today,birthday)+l(" দিন"," days"),18f);label(l("মোট দিন","Total days")+": "+java.time.temporal.ChronoUnit.DAYS.between(selected,today),17f)}
    }
    "দিন গণনা" -> {label(homeText("দুটি তারিখের ব্যবধান","Date difference"),24f);label("$rangeStart → $selected",18f);button("শুরুর তারিখ"){android.app.DatePickerDialog(this,{_,y,m,d->rangeStart=LocalDate.of(y,m+1,d);render()},rangeStart.year,rangeStart.monthValue-1,rangeStart.dayOfMonth).show()};button("শেষের তারিখ"){DatePickerDialogHelper()};val days=kotlin.math.abs(java.time.temporal.ChronoUnit.DAYS.between(rangeStart,selected));val period=java.time.Period.between(minOf(rangeStart,selected),maxOf(rangeStart,selected));label(homeText("ব্যবধান","Difference")+": $days "+homeText("দিন","days"),22f);label("${period.years}y • ${period.months}m • ${period.days}d",18f);label(homeText("উভয় দিনসহ","Including both dates")+": ${days+1}",17f)}
    "রিমাইন্ডার" -> {
     label("ব্যক্তিগত ইভেন্ট ও রিমাইন্ডার",24f);label(dateText(selected),18f);button("তারিখ নির্বাচন"){DatePickerDialogHelper()}
     val edit=EditText(this).apply{hint="ইভেন্টের নাম";setSingleLine()};root.addView(edit)
     button("ইভেন্ট যোগ করুন"){val name=edit.text.toString().trim();if(name.isNotEmpty()){val key="event_$selected";val list=events(selected);list.put(name);prefs.edit().putString(key,list.toString()).apply();render()}}
     val list=events(selected);for(i in 0 until list.length()){label(list.getString(i),18f);button("মুছুন • ${list.getString(i)}"){android.app.AlertDialog.Builder(this).setMessage("ইভেন্টটি মুছে ফেলবেন?").setPositiveButton(tr("হ্যাঁ")){_,_->list.remove(i);prefs.edit().putString("event_$selected",list.toString()).apply();render()}.setNegativeButton(tr("না"),null).show()}}
     label("বাংলা বার্ষিক রিমাইন্ডার",20f)
     val west=prefs.getBoolean("west_bengal",true)
     val annualDay=BengaliAnnual.date(selected,west)
     label(if(annualDay==null) "গণনার সীমা ২০০০–২০৫০" else "${bn(annualDay.day)} ${bnMonths[annualDay.month]} • ${if(west) "পশ্চিমবঙ্গ" else "বাংলাদেশ"}",15f)
     val annualName=EditText(this).apply{hint="জন্মদিন / বার্ষিকীর নাম";setSingleLine();filters=arrayOf(android.text.InputFilter.LengthFilter(160))};root.addView(annualName)
     val kinds=listOf("জন্মদিন","বার্ষিকী","অন্যান্য");val kind=Spinner(this).apply{adapter=ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,kinds)};root.addView(kind)
     button("বাংলা বার্ষিক ইভেন্ট যোগ করুন"){val e=BengaliAnnual.create(annualName.text.toString(),kinds[kind.selectedItemPosition.coerceIn(0,2)],west,selected);if(e==null)Toast.makeText(this,"নাম ও বৈধ তারিখ দিন",Toast.LENGTH_SHORT).show() else {prefs.edit().putString("annual_bengali_"+java.util.UUID.randomUUID(),e.encode()).apply();ReminderReceiver.schedule(this);render()}}
     label("নির্বাচিত দিনের বাংলা ইভেন্ট",18f);for((_,e) in annualOn(selected))label("${e.kind} • ${e.title}",15f)
     val upcoming=annualUpcoming(LocalDate.now()).associateBy{it.second}
     for((key,e) in annualEvents().sortedBy{upcoming[it.first]?.first ?: LocalDate.MAX}){val card=panel();val next=upcoming[key]?.first;label("${e.title} • ${e.kind}",17f,card);label("${annualDate(e)} • পরবর্তী: ${next?.let{dateText(it)} ?: "গণনার সীমায় নেই"}",13f,card);settingRow("মুছুন","",card,R.drawable.nav_8){android.app.AlertDialog.Builder(this).setMessage("বার্ষিক ইভেন্টটি মুছে ফেলবেন?").setPositiveButton(tr("হ্যাঁ")){_,_->prefs.edit().remove(key).apply();render()}.setNegativeButton(tr("না"),null).show()}}
     label("বাংলা বার্ষিক ইভেন্ট নিজস্ব ক্যালেন্ডার গণনা অনুসরণ করে (আমদানিকৃত তারিখ নয়)। কোনো বছরে দিন না থাকলে সেই বছর বাদ যাবে। দৈনিক নোটিফিকেশন চালু রাখুন।",13f)
     label("আসন্ন ইভেন্ট",20f);val today=LocalDate.now();val dates=prefs.all.keys.filter{it.startsWith("event_")}.mapNotNull{runCatching{LocalDate.parse(it.removePrefix("event_"))}.getOrNull()}.filter{!it.isBefore(today)}.sorted();for(d in dates){val entries=events(d);if(entries.length()>0){label(dateText(d),16f).setOnClickListener{selected=d;render()};for(i in 0 until entries.length())label(entries.getString(i),15f)}};label("ইভেন্ট অফলাইনে সংরক্ষিত। সেটিংসে দৈনিক নোটিফিকেশন চালু করুন। বার্ষিক অপশন চালু করলে সাধারণ ইভেন্ট ইংরেজি তারিখে প্রতি বছর স্মরণ করাবে। বাংলা বার্ষিক ইভেন্টের জন্য শুধু দৈনিক নোটিফিকেশন চালু রাখুন।",14f)
    }
    "ডায়েরি" -> {label("ব্যক্তিগত ডায়েরি • $selected",20f);button("তারিখ নির্বাচন"){DatePickerDialogHelper()};val edit=EditText(this).apply{setText(prefs.getString("diary_$selected",""));hint=tr("নোট লিখুন");minLines=5};root.addView(edit);button("সংরক্ষণ"){prefs.edit().putString("diary_$selected",edit.text.toString()).apply();Toast.makeText(this,tr("সংরক্ষিত"),Toast.LENGTH_SHORT).show()}}
    "সেটিংস" -> {
     label("অ্যাপের পছন্দ ও নিয়ন্ত্রণ",16f)
     val section=panel();for((title,detail,icon) in listOf(Triple("ক্যালেন্ডার","অঞ্চল, শহর, হিজরি ও তিথি",R.drawable.nav_1),Triple("ডিজাইন","থিম, ১২টি রং ও ফন্ট",R.drawable.nav_11),Triple("ড্যাশবোর্ড","কোন কার্ড দেখাবেন বা লুকাবেন",R.drawable.nav_0),Triple("উইজেট","হোম স্ক্রিনে পঞ্জিকার তথ্য",R.drawable.nav_1),Triple("নোটিফিকেশন","দৈনিক, বার্ষিক ও নামাজের রিমাইন্ডার",R.drawable.nav_8),Triple("ইসলামিক","নামাজের গণনাপদ্ধতি ও আসর",R.drawable.nav_4),Triple("ডেটা ও ব্যাকআপ","পঞ্জিকা আপডেট, আমদানি ও Restore",R.drawable.nav_2)))if(islamic() || title!="ইসলামিক")settingRow(title,if(!islamic() && title=="ক্যালেন্ডার") "অঞ্চল, শহর ও তিথি" else if(!islamic() && title=="নোটিফিকেশন") "দৈনিক ও বার্ষিক রিমাইন্ডার" else detail,section,icon){go("সেটিংস • $title")}
     settingRow("ভাষা","বাংলা / English",section){chooseLanguage()};settingRow("Calendar Mode / ক্যালেন্ডার মোড","Hindu / Muslim",section){chooseMode()};val support=panel();settingRow("About App","ভার্সন ও তথ্যসূত্র",support,R.drawable.nav_12){go("About App")}
    }
    "সেটিংস • ড্যাশবোর্ড" -> {
     label("নিজের মতো হোম স্ক্রিন",20f);label("মূল বাংলা তারিখ ও সব পরিষেবার লিংক সব সময় থাকবে।",14f)
     val presetNames=arrayOf("Classic (Original)","Minimal Teal","Modern Gradient","Festive Colorful","Royal Material","Islamic Elegant","Dark Premium")
     val presetColors=intArrayOf(accent,0xff00695c.toInt(),0xff4338ca.toInt(),0xffb91c1c.toInt(),0xff07549b.toInt(),0xff07523c.toInt(),0xff087e9b.toInt())
     val presets=panel();label(if(english()) "Dashboard Style" else "ড্যাশবোর্ড ডিজাইন",19f,presets)
     for(i in presetNames.indices){if(i==5 && !islamic())continue;val chosen=prefs.getInt("dashboard_style",0)==i;val preview=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;setPadding(dp(8),dp(8),dp(8),dp(8));isFocusable=true;setOnClickListener{prefs.edit().putInt("dashboard_style",i).apply();go("হোম")}};presets.addView(preview,LinearLayout.LayoutParams(-1,-2));val sample=LinearLayout(this).apply{orientation=1;background=rounded(tint(presetColors[i],Color.WHITE,0.90f),8);setPadding(dp(4),dp(4),dp(4),dp(4))};preview.addView(sample,LinearLayout.LayoutParams(dp(76),dp(54)));sample.addView(android.view.View(this).apply{background=gradient(presetColors[i],5)},LinearLayout.LayoutParams(-1,dp(20)));val mini=LinearLayout(this);sample.addView(mini);repeat(if(i==3)2 else if(i in listOf(1,2,6))4 else 3){mini.addView(android.view.View(this).apply{background=rounded(presetColors[i],3)},LinearLayout.LayoutParams(0,dp(14),1f).apply{setMargins(dp(2),dp(5),dp(2),0)})};val name=TextView(this).apply{text=(if(chosen)"✓  " else "")+presetNames[i];textSize=16f;setTextColor(fg);setPadding(dp(12),0,0,0)};preview.addView(name,LinearLayout.LayoutParams(0,-2,1f))}
     val card=panel();settingRow(if(english()) "Dashboard artwork" else "ড্যাশবোর্ড অলংকরণ",if(prefs.getBoolean("home_art",true)) homeText("চালু","On") else homeText("বন্ধ","Off"),card){prefs.edit().putBoolean("home_art",!prefs.getBoolean("home_art",true)).apply();render()};if(prefs.getBoolean("home_art",true))settingRow(if(english()) "Header artwork" else "হেডার অলংকরণ",artworkLabel("home_art_mode",0),card){artworkChoice("home_art_mode",0)};for((key,title) in DisplayOptions.home.filter{islamic() || it.first !in listOf("home_hijri","home_prayer")})toggleRow(title,"",key,card)
     fun dashboardLang(b:String,e:String)=if(english())e else b
     val customize=panel();label(dashboardLang("শর্টকাট সাজান","Customize shortcuts"),19f,customize)
     val profileKeys=listOf("home_shortcut_order","home_shortcut_hidden","home_shortcut_pinned","home_card_size","dashboard_style","home_tile_heights")
     val profilePanel=panel();label(dashboardLang("ড্যাশবোর্ড প্রোফাইল","Dashboard profiles"),19f,profilePanel)
     for(slot in 1..3){
      val key="dashboard_profile_$slot"
      settingRow(dashboardLang("প্রোফাইল $slot","Profile $slot"),if(prefs.contains(key)) dashboardLang("সংরক্ষিত","Saved") else dashboardLang("খালি","Empty"),profilePanel){
       val actions=if(prefs.contains(key)) arrayOf(dashboardLang("লোড করুন","Load"),dashboardLang("বর্তমান বিন্যাস সংরক্ষণ","Overwrite with current"),dashboardLang("মুছুন","Delete")) else arrayOf(dashboardLang("বর্তমান বিন্যাস সংরক্ষণ","Save current layout"))
       android.app.AlertDialog.Builder(this).setTitle(dashboardLang("প্রোফাইল $slot","Profile $slot")).setItems(actions){_,index->
        if(prefs.contains(key) && index==0){runCatching{val data=org.json.JSONObject(prefs.getString(key,"{}")!!);val edit=prefs.edit();for(k in profileKeys){if(!data.has(k))edit.remove(k) else if(k in listOf("home_card_size","dashboard_style"))edit.putInt(k,data.getInt(k)) else edit.putString(k,data.getString(k))};edit.apply()};render()}
        else if(prefs.contains(key)&&index==2){prefs.edit().remove(key).apply();render()}
        else {val data=org.json.JSONObject();val snapshot=prefs.all;for(k in profileKeys){snapshot[k]?.let{data.put(k,it)}};prefs.edit().putString(key,data.toString()).apply();render()}
       }.show()
      }
     }
     val sizes=listOf(dashboardLang("স্বয়ংক্রিয়","Automatic"),dashboardLang("ছোট","Compact"),dashboardLang("মাঝারি","Medium"),dashboardLang("বড়","Large"))
     settingRow(dashboardLang("কার্ডের আকার","Card size"),sizes[prefs.getInt("home_card_size",0).coerceIn(0,3)],customize){android.app.AlertDialog.Builder(this).setTitle(dashboardLang("কার্ডের আকার","Card size")).setSingleChoiceItems(sizes.toTypedArray(),prefs.getInt("home_card_size",0)){d,n->prefs.edit().putInt("home_card_size",n).apply();d.dismiss();render()}.show()}
     label(dashboardLang("ধরে টানুন অথবা ↑ ↓ দিয়ে সাজান। ★ দিয়ে উপরে রাখুন।","Hold and drag, or use ↑ ↓. Use ★ to pin."),13f,customize)
     val live=panel();label(dashboardLang("লাইভ প্রিভিউ","Live preview"),19f,live)
     val previewGrid=LinearLayout(this).apply{orientation=1};live.addView(previewGrid)
     fun refreshPreview(){
      previewGrid.removeAllViews();val style=prefs.getInt("dashboard_style",0);val cols=when(prefs.getInt("home_card_size",0)){1->4;2->3;3->2;else->when(style){1,2,6->4;3->2;else->3}}
      val ids=(shortcutPrefs("home_shortcut_pinned")+shortcutOrder()).distinct().filter{it !in shortcutPrefs("home_shortcut_hidden") && (islamic()||it !in islamicPages)}
      for(group in ids.chunked(cols)){val line=LinearLayout(this);previewGrid.addView(line);for(id in group){val tile=TextView(this).apply{text=tr(id);textSize=12f;gravity=Gravity.CENTER;setTextColor(fg);background=rounded(surface,10);setPadding(dp(3),dp(3),dp(3),dp(3))};line.addView(tile,LinearLayout.LayoutParams(0,dp(tileHeight(id,56)),1f).apply{setMargins(dp(2),dp(2),dp(2),dp(2))})};repeat(cols-group.size){line.addView(android.view.View(this),LinearLayout.LayoutParams(0,1,1f))}}
     };refreshPreview()
     val order=shortcutOrder();val pinned=shortcutPrefs("home_shortcut_pinned");val hidden=shortcutPrefs("home_shortcut_hidden")
     val allowed=order.filter{islamic() || it !in islamicPages}
     for((index,id) in allowed.withIndex()){
      val r=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL};customize.addView(r)
      val check=android.widget.CheckBox(this).apply{text=tr(id);setTextColor(fg);isChecked=id !in hidden;setOnCheckedChangeListener{_,checked->shortcutSave("home_shortcut_hidden",if(checked)shortcutPrefs("home_shortcut_hidden").filterNot{it==id} else shortcutPrefs("home_shortcut_hidden")+id);if(!prefs.contains("home_shortcut_order"))shortcutSave("home_shortcut_order",order);refreshPreview()}};r.addView(check,LinearLayout.LayoutParams(0,-2,1f))
      fun control(text:String,description:String,enabled:Boolean=true,action:()->Unit){r.addView(android.widget.Button(this).apply{this.text=text;contentDescription=description;isEnabled=enabled;minWidth=0;minimumWidth=0;setPadding(0,0,0,0);setOnClickListener{action()}},LinearLayout.LayoutParams(dp(44),dp(48)))}
      val handle=TextView(this).apply{text="☰";gravity=Gravity.CENTER;textSize=20f;setTextColor(fg);contentDescription=dashboardLang("টেনে সাজান","Drag to reorder");setOnLongClickListener{v->v.startDragAndDrop(android.content.ClipData.newPlainText("dashboard-shortcut",id),android.view.View.DragShadowBuilder(v),id,0)}};r.addView(handle,LinearLayout.LayoutParams(dp(34),dp(48)))
      r.setOnDragListener{v,event->when(event.action){android.view.DragEvent.ACTION_DRAG_STARTED->event.localState is String && (event.localState as? String) in allowed;android.view.DragEvent.ACTION_DRAG_ENTERED->{v.alpha=0.55f;true};android.view.DragEvent.ACTION_DRAG_EXITED,android.view.DragEvent.ACTION_DRAG_ENDED->{v.alpha=1f;true};android.view.DragEvent.ACTION_DROP->{v.alpha=1f;val source=event.localState as? String; if(source!=null && source!=id && source in allowed){val updated=shortcutOrder().toMutableList();updated.remove(source);updated.add(updated.indexOf(id).coerceAtLeast(0),source);shortcutSave("home_shortcut_order",updated);render()};true};else->true}}
      control("↕",dashboardLang("কার্ডের উচ্চতা","Card height")){val data=runCatching{org.json.JSONObject(prefs.getString("home_tile_heights","{}")!!)}.getOrDefault(org.json.JSONObject());android.app.AlertDialog.Builder(this).setTitle(tr(id)).setSingleChoiceItems(sizes.toTypedArray(),data.optInt(id,0).coerceIn(0,3)){d,n->if(n==0)data.remove(id) else data.put(id,n);prefs.edit().putString("home_tile_heights",data.toString()).apply();d.dismiss();render()}.show()}
      control(if(id in pinned)"★" else "☆",dashboardLang("পিন","Pin")){shortcutSave("home_shortcut_pinned",if(id in pinned)pinned-id else pinned+id);render()}
      fun move(delta:Int){val next=allowed.getOrNull(index+delta)?:return;val updated=order.toMutableList();val a=updated.indexOf(id);val b=updated.indexOf(next);updated[a]=next;updated[b]=id;shortcutSave("home_shortcut_order",updated);render()}
      control("↑",dashboardLang("উপরে","Move up"),index>0){move(-1)};control("↓",dashboardLang("নিচে","Move down"),index<allowed.lastIndex){move(1)}
     }
     button(dashboardLang("শর্টকাট রিসেট","Reset shortcuts")){prefs.edit().remove("home_shortcut_order").remove("home_shortcut_hidden").remove("home_shortcut_pinned").remove("home_card_size").remove("home_tile_heights").apply();render()}
     button("ডিফল্ট বিন্যাস ফিরিয়ে আনুন"){val e=prefs.edit();DisplayOptions.home.forEach{e.remove(it.first)};e.remove("dashboard_style");e.remove("home_shortcut_order");e.remove("home_shortcut_hidden");e.remove("home_shortcut_pinned");e.remove("home_card_size");e.remove("home_tile_heights");e.apply();render()}
     button("হোম স্ক্রিন দেখুন"){go("হোম")}
    }
    "সেটিংস • উইজেট" -> {
     label("হোম স্ক্রিন উইজেট",20f);label("মূল বাংলা তারিখ সব সময় থাকবে। বড় উইজেটে অতিরিক্ত তথ্য দেখানো হবে।",14f)
     fun widgetChoice(key:String,bnTitle:String,enTitle:String,values:Array<String>,default:Int=0){val index=prefs.getInt(key,default).coerceIn(values.indices);settingRow(if(english()) enTitle else bnTitle,values[index]){android.app.AlertDialog.Builder(this).setTitle(if(english())enTitle else bnTitle).setSingleChoiceItems(values,index){dialog,i->prefs.edit().putInt(key,i).apply();dialog.dismiss();CalendarWidget.refresh(this);render()}.show()}}
     widgetChoice("widget_style","উইজেট ডিজাইন","Widget design",if(english())arrayOf("Classic Panjika","Compact Date","Three Calendars","Prayer Countdown") else arrayOf("ক্লাসিক পঞ্জিকা","কমপ্যাক্ট তারিখ","তিন ক্যালেন্ডার","নামাজ কাউন্টডাউন"))
     widgetChoice("widget_color","উইজেটের রং","Widget color",arrayOf("Emerald","Royal Blue","Dark","Gold"))
     widgetChoice("widget_text_size","লেখার আকার","Text size",arrayOf("Small","Medium","Large"),1)
     val card=panel();toggleRow(if(english())"Translucent background" else "আংশিক স্বচ্ছ ব্যাকগ্রাউন্ড","","widget_transparent",card,false);for((key,title) in DisplayOptions.widget)toggleRow(title,"",key,card)
     button("ডিফল্ট বিন্যাস ফিরিয়ে আনুন"){val e=prefs.edit();DisplayOptions.widget.forEach{e.remove(it.first)};listOf("widget_style","widget_color","widget_text_size","widget_transparent").forEach{e.remove(it)};e.apply();CalendarWidget.refreshIfChanged(this);render()}
     button("উইজেট রিফ্রেশ করুন"){CalendarWidget.refresh(this);Toast.makeText(this,tr("উইজেট আপডেট করা হয়েছে"),Toast.LENGTH_SHORT).show()}
    }
    "সেটিংস • নোটিফিকেশন" -> {settingRow("দৈনিক নোটিফিকেশন: "+if(prefs.getBoolean("daily_notice",false)) "ON" else "OFF"){val enabled=!prefs.getBoolean("daily_notice",false);prefs.edit().putBoolean("daily_notice",enabled).apply();if(enabled && android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED) requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),42);ReminderReceiver.schedule(this);render()};settingRow("বার্ষিক ইভেন্ট রিমাইন্ডার: "+if(prefs.getBoolean("annual_notice",false)) "ON" else "OFF"){prefs.edit().putBoolean("annual_notice",!prefs.getBoolean("annual_notice",false)).apply();render()};if(islamic())settingRow("নামাজের নোটিফিকেশন: "+if(prefs.getBoolean("prayer_notice",false)) "ON" else "OFF"){val enabled=!prefs.getBoolean("prayer_notice",false);prefs.edit().putBoolean("prayer_notice",enabled).apply();if(enabled && android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),44);PrayerNotice.schedule(this);render()};label(if(english()) "Notification customization" else "নোটিফিকেশন কাস্টমাইজেশন",20f)
     fun noticeToggle(b:String,e:String,key:String,default:Boolean=false){settingRow((if(english())e else b)+": "+if(prefs.getBoolean(key,default)) "ON" else "OFF"){val enabled=!prefs.getBoolean(key,default);prefs.edit().putBoolean(key,enabled).apply();if(enabled && android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),42);ReminderReceiver.schedule(this);PrayerNotice.schedule(this);render()}}
     settingRow((if(english()) "Daily reminder time" else "দৈনিক রিমাইন্ডারের সময়")+": "+String.format(java.util.Locale.ROOT,"%02d:%02d",prefs.getInt("notice_hour",8),prefs.getInt("notice_minute",0))){android.app.TimePickerDialog(this,{_,h,m->prefs.edit().putInt("notice_hour",h).putInt("notice_minute",m).apply();ReminderReceiver.schedule(this);render()},prefs.getInt("notice_hour",8),prefs.getInt("notice_minute",0),true).show()}
     noticeToggle("বাংলা তারিখ (পশ্চিমবঙ্গ)","Bengali date (West Bengal)","notice_bangla_date",true)
     noticeToggle("উৎসবের রিমাইন্ডার","Festival reminders","festival_notice")
     if(islamic())noticeToggle("ইসলামিক দিবসের রিমাইন্ডার","Islamic day reminders","islamic_day_notice")
     settingRow((if(english()) "Event reminder lead days" else "কত দিন আগে স্মরণ করাবে")+": "+prefs.getInt("festival_notice_lead",1)){val days=arrayOf("0","1","3","7");android.app.AlertDialog.Builder(this).setTitle(if(english()) "Days before event" else "দিবসের কত দিন আগে").setSingleChoiceItems(days,days.indexOf(prefs.getInt("festival_notice_lead",1).toString())){dialog,i->prefs.edit().putInt("festival_notice_lead",days[i].toInt()).apply();ReminderReceiver.schedule(this);dialog.dismiss();render()}.show()}
     if(islamic()){label(if(english()) "Individual prayer reminders" else "পৃথক নামাজের রিমাইন্ডার",18f);for(name in PrayerCountdown.prayers)noticeToggle(name,UiLanguage.translate(name),"notice_prayer_$name",true)}
     settingRow(if(english()) "Android notification settings" else "Android নোটিফিকেশন সেটিংস"){startActivity(android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE,packageName))}
     label("নোটিফিকেশন Android-এর ব্যাটারি ও অনুমতির ওপর নির্ভরশীল।",13f)}
    "সেটিংস • ক্যালেন্ডার" -> {settingRow(homeText("ক্যালেন্ডার ডিজাইন","Calendar design"),listOf("Classic","Emerald Seasonal","Royal Panjika")[calStyle]){calStyleChoice()};settingRow(homeText("ক্যালেন্ডার সেলের আকার","Calendar cell size"),listOf("Compact","Medium","Large")[calSize]){calChoice("premium_calendar_size","সেলের আকার","Cell size",arrayOf("Compact","Medium","Large"),1)};settingRow(homeText("ক্যালেন্ডার ফন্ট","Calendar font size"),listOf("Small","Medium","Large")[calFont]){calChoice("premium_calendar_font","ফন্টের আকার","Font size",arrayOf("Small","Medium","Large"),1)};settingRow("অঞ্চল: "+if(prefs.getBoolean("west_bengal",true)) "পশ্চিমবঙ্গ" else "বাংলাদেশ"){prefs.edit().putBoolean("west_bengal",!prefs.getBoolean("west_bengal",true)).apply();render()};if(islamic())settingRow("হিজরি সংশোধন: ${prefs.getInt("hijri_offset",0)} দিন"){val opts=arrayOf("-2","-1","0","+1","+2");android.app.AlertDialog.Builder(this).setTitle(tr("হিজরি তারিখ সংশোধন")).setSingleChoiceItems(opts,prefs.getInt("hijri_offset",0)+2){dialog,i->prefs.edit().putInt("hijri_offset",i-2).apply();PrayerNotice.schedule(this);dialog.dismiss();render()}.show()};settingRow("পঞ্জিকার শহর",panjikaCity().name){choosePanjikaCity()};settingRow("ক্যালেন্ডারে তিথি",if(prefs.getBoolean("grid_tithi",true)) "চালু" else "বন্ধ"){prefs.edit().putBoolean("grid_tithi",!prefs.getBoolean("grid_tithi",true)).apply();render()}}
    "সেটিংস • ডিজাইন" -> {val names=listOf("সবুজ","নীল","গোলাপি","কমলা","স্লেট","অলিভ","টিল","বেগুনি","ম্যাজেন্টা","চারকোল","বাদামি","রয়্যাল ব্লু");label("পছন্দের রং",18f);for(group in names.withIndex().toList().chunked(3)){val r=LinearLayout(this);root.addView(r);for((i,name) in group){r.addView(MaterialButton(this).apply{text=tr((if(prefs.getInt("color",0)==i) "✓ " else "")+name);setTextColor(Color.WHITE);setBackgroundTintList(android.content.res.ColorStateList.valueOf(palette[i]));setOnClickListener{prefs.edit().putInt("color",i).apply();render()}},LinearLayout.LayoutParams(0,dp(54),1f).apply{setMargins(dp(2),0,dp(2),0)})}};settingRow("AMOLED Black: "+if(prefs.getBoolean("amoled",false)) "ON" else "OFF"){prefs.edit().putBoolean("amoled",!prefs.getBoolean("amoled",false)).apply();if(!dark) {prefs.edit().putInt("theme",AppCompatDelegate.MODE_NIGHT_YES).apply();AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)} else render()};settingRow("ফন্টের ধরন"){val names=arrayOf("System","Sans Serif","Serif");android.app.AlertDialog.Builder(this).setItems(names){_,i->prefs.edit().putInt("font_style",i).apply();render()}.show()};settingRow("থিম মোড",when(prefs.getInt("theme",AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)){AppCompatDelegate.MODE_NIGHT_NO->"Light";AppCompatDelegate.MODE_NIGHT_YES->"Dark";else->"System"}){val modes=intArrayOf(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM,AppCompatDelegate.MODE_NIGHT_NO,AppCompatDelegate.MODE_NIGHT_YES);android.app.AlertDialog.Builder(this).setTitle(tr("থিম মোড")).setSingleChoiceItems(arrayOf("System","Light","Dark"),modes.indexOf(prefs.getInt("theme",modes[0])).coerceAtLeast(0)){dialog,i->dialog.dismiss();prefs.edit().putInt("theme",modes[i]).apply();AppCompatDelegate.setDefaultNightMode(modes[i]);if(!isFinishing && !isDestroyed)render()}.setNegativeButton(tr("বন্ধ"),null).show()}}
    "সেটিংস • ইসলামিক" -> {settingRow("নামাজের গণনাপদ্ধতি ও আসর","Calculation Method • Hanafi / Shafi"){prayerSettings()};settingRow("নামাজের সময়","GPS, গ্রাম ও অফলাইন সময়সূচি"){go("নামাজের সময়")};settingRow("কিবলা","স্বয়ংক্রিয় লোকেশন ও লাইভ কম্পাস"){go("কিবলা")}}
    "সেটিংস • ডেটা ও ব্যাকআপ" -> {settingRow("পঞ্জিকা আপডেট উৎস"){syncDialog()};settingRow("স্বয়ংক্রিয় পঞ্জিকা আপডেট: "+if(prefs.getBoolean("auto_sync",false)) "ON" else "OFF"){prefs.edit().putBoolean("auto_sync",!prefs.getBoolean("auto_sync",false)).apply();DataSync.schedule(this);render()};label("সর্বশেষ Sync: "+(prefs.getString("sync_status","এখনও হয়নি") ?: ""),14f);settingRow("পঞ্জিকা Backup"){panjikaBackup.launch("MR-Panjika-backup.json")};settingRow("পঞ্জিকা Restore (পুরোনো তথ্য রেখে)"){panjikaRestore.launch(arrayOf("application/json","text/plain"))};settingRow("ডায়েরি ও ইভেন্ট Backup"){backupOut.launch("MR-Calendar-backup.json")};settingRow("Backup Restore"){backupIn.launch(arrayOf("application/json","text/plain"))};settingRow("পঞ্জিকা JSON আমদানি"){panjikaImport.launch(arrayOf("application/json","text/plain"))};settingRow("পঞ্জিকা ডেটা Coverage"){coverageDialog()};settingRow("সরকারি পঞ্চাঙ্গ • PAC"){openSource("https://packolkata.imd.gov.in/")}}

    "About App" -> {root.addView(ImageView(this).apply{setImageResource(R.mipmap.ic_launcher);scaleType=ImageView.ScaleType.FIT_CENTER},LinearLayout.LayoutParams(-1,dp(160)));label("MR Bangla Calendar v6.1.8\n"+homeText("MR VisionTech দ্বারা তৈরি\nঅফলাইন • বিজ্ঞাপনমুক্ত","Developed by MR VisionTech\nOffline • No Ads"),20f).apply{gravity=Gravity.CENTER;background=rounded(if(dark)0xff25323b.toInt() else Color.WHITE)};label((if(islamic()) homeText("বাংলা, ইংরেজি ও হিজরি ক্যালেন্ডার","Bengali, Gregorian & Hijri calendar") else homeText("বাংলা ও ইংরেজি ক্যালেন্ডার","Bengali & Gregorian calendar"))+"\n"+homeText("ব্যক্তিগত ডায়েরি • রিমাইন্ডার • PDF","Personal diary • Reminders • PDF"),16f);label(homeText("তথ্যসূত্র: PAC • সৌর গণনা\nপশ্চিমবঙ্গের পঞ্জিকা যাচাইাধীন।","Sources: PAC • Solar calculation\nWest Bengal Panjika is under verification."),14f);val developer=panel();label(homeText("ডেভেলপারের পরিচয়","Developer Profile"),20f,developer);label("Rashidur Rahman • MR VisionTech",18f,developer);settingRow("+91 9153330300","Mobile",developer){runCatching{startActivity(android.content.Intent(android.content.Intent.ACTION_DIAL,android.net.Uri.parse("tel:+919153330300")))}};settingRow("me@rashidur.com","Email",developer){runCatching{startActivity(android.content.Intent(android.content.Intent.ACTION_SENDTO,android.net.Uri.parse("mailto:me@rashidur.com")))}}}
    else -> label("$page\nযাচাইকৃত তথ্য এখনও যুক্ত হয়নি।",20f)
   };return
  }
  button("বাংলা মাসভিত্তিক ক্যালেন্ডার"){banglaMonthAnchor=selected;page="বাংলা মাস";render()}
  button(homeText("ক্যালেন্ডার ডিজাইন","Calendar design")){calStyleChoice()}
  val hero=label("আজ • ${bn(LocalDate.now().dayOfMonth)} ${months[LocalDate.now().monthValue-1]} ${bn(LocalDate.now().year)}\n${regionalDate(LocalDate.now())}\n${regionLabel(LocalDate.now())}\n${seasonText(LocalDate.now())}",22f).apply {setTextColor(Color.WHITE);setPadding(dp(18),dp(20),dp(18),dp(20));background=gradient(calAccent)}
  val nav=LinearLayout(this);root.addView(nav);button("‹",nav){month=month.minusMonths(1);render()};button("${months[month.monthValue-1]} ${bn(month.year)}",nav){chooseCalendarMonth()};button("›",nav){month=month.plusMonths(1);render()}
  val header=LinearLayout(this);root.addView(header);for(s in if(english())listOf("Sun","Mon","Tue","Wed","Thu","Fri","Sat") else listOf("রবি","সোম","মঙ্গল","বুধ","বৃহঃ","শুক্র","শনি")){header.addView(TextView(this).apply{text=s;gravity=Gravity.CENTER;setTextColor(fg)},LinearLayout.LayoutParams(0,dp(32),1f))}
  val showTithi=prefs.getBoolean("grid_tithi",true);val gridCity=panjikaCity()
  button("তিথি: "+if(showTithi) "দেখানো হচ্ছে" else "লুকানো আছে"){prefs.edit().putBoolean("grid_tithi",!showTithi).apply();render()}
  val offset=month.atDay(1).dayOfWeek.value%7
  val annualForGrid=annualEvents().map{it.second}
  val today=LocalDate.now()
  for(w in 0 until ((offset+month.lengthOfMonth()+6)/7)){
   val row=LinearLayout(this);root.addView(row)
   for(c in 0..6){val n=w*7+c-offset+1;val d=if(n in 1..month.lengthOfMonth())month.atDay(n) else null
    val cell=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;setPadding(dp(1),dp(3),dp(1),dp(3))}
    row.addView(cell,LinearLayout.LayoutParams(0,dp(calCellHeight(if(showTithi)80 else 60)),1f).apply{setMargins(dp(2),dp(2),dp(2),dp(2))})
    if(d==null)continue
    val holiday=specialDays(d).isNotEmpty();val personal=events(d).length()>0 || annualForGrid.any{it.matches(d)}
    val regional=regionalDate(d);val tithi=if(showTithi)AstroPanjika.tithiShort(d,gridCity) else ""
    val chosen=d==selected;val isToday=d==today
    val highlight=if(dark)0xffffb4ab.toInt() else 0xffa8323e.toInt()
    cell.background=if(chosen)gradient(calAccent,13) else GradientDrawable().apply{setColor(calFill(holiday,false,isToday));cornerRadius=dp(if(calStyle==2)6 else 12).toFloat();if(isToday)setStroke(dp(2),calAccent)}
    fun cellText(value:String,size:Float,color:Int,bold:Boolean=false){cell.addView(TextView(this).apply{text=value;textSize=calTextSize(size);setTextColor(color);gravity=Gravity.CENTER;includeFontPadding=false;maxLines=1;if(bold)setTypeface(null,android.graphics.Typeface.BOLD)},LinearLayout.LayoutParams(-1,-2))}
    cellText(bn(n),18f,if(chosen)Color.WHITE else if(holiday || c==0)highlight else fg,true)
    cellText((if(regional=="তথ্য নেই") "—" else regional.substringBefore(' '))+(if(holiday) " ★" else "")+(if(personal) " •" else ""),11f,if(chosen)Color.WHITE else if(holiday)highlight else fg)
    if(showTithi)cellText(tithi,10f,if(chosen)Color.WHITE else if(tithi in listOf("পূ","অ","শু১১","কৃ১১")) {if(dark)0xffffc078.toInt() else 0xffa64b00.toInt()} else fg)
    cell.contentDescription="${dateText(d)} • $regional • $tithi"+(if(holiday) " • উৎসব" else "")+(if(personal) " • ব্যক্তিগত ইভেন্ট" else "")
    cell.setOnClickListener{selected=d;render()}
   }
  }
  val selectedCard=panel();selectedCard.background=rounded(tint(surface,calAccent,0.08f),20)
  label("নির্বাচিত দিন: ${bn(selected.dayOfMonth)} ${months[selected.monthValue-1]} ${bn(selected.year)}\n${regionalDate(selected)}\n${regionLabel()}",18f,selectedCard)
  label(seasonText(selected),15f,selectedCard)
  label("★ উৎসব / বিশেষ দিন   • ইভেন্ট",12f)
  if(prefs.getBoolean("west_bengal",true))label("বাংলা তারিখ: PAC / আমদানিকৃত / আনুমানিক; দিন নির্বাচন করে উৎস দেখুন।",12f)
  if(showTithi)label("শু = শুক্ল, কৃ = কৃষ্ণ; তিথি সংখ্যা ১–১৪; পূ = পূর্ণিমা, অ = অমাবস্যা। ${gridCity.name} • সূর্যোদয়ভিত্তিক আনুমানিক।",12f)
  label(AstroPanjika.summary(selected,gridCity).take(3).joinToString(" • "),15f,selectedCard)
  for((_,name) in specialDays(selected))label("★ $name",16f,selectedCard)
  for((_,e) in annualOn(selected))label("• ${e.kind}: ${e.title}",15f,selectedCard)
  val actions=panel();var actionRow=LinearLayout(this);var actionCount=0
  fun action(title:String,run:()->Unit){if(actionCount%2==0){actionRow=LinearLayout(this);actions.addView(actionRow)};button(title,actionRow,run);actionCount++}
  action("আজকের তারিখ"){selected=LocalDate.now();month=YearMonth.from(selected);render()}
  action("নির্বাচিত দিনের পঞ্জিকা"){page="পঞ্জিকা";render()}
  action("নির্বাচিত দিনের ইভেন্ট"){page="রিমাইন্ডার";render()}
  action("নির্বাচিত দিনের ডায়েরি"){page="ডায়েরি";render()}
  action("মাসিক ক্যালেন্ডার PDF"){exportMonth=month;pdfOut.launch("MR-Calendar-$month.pdf")}
  action("মাসিক পঞ্জিকা PDF"){monthlyPanjikaExport(month)}
  action("নির্বাচিত তারিখ শেয়ার"){val intent=android.content.Intent(android.content.Intent.ACTION_SEND).apply{type="text/plain";putExtra(android.content.Intent.EXTRA_TEXT,"${dateText(selected)}\n${regionalDate(selected)}\n${regionLabel()}${if(islamic()) "\n${hijri(selected)}" else ""}")};startActivity(android.content.Intent.createChooser(intent,"তারিখ শেয়ার"))}
  
  
 }
 private fun chooseCalendarMonth(){
  val fields=LinearLayout(this).apply{orientation=1;setPadding(dp(20),dp(8),dp(20),dp(8))}
  val year=android.widget.NumberPicker(this).apply{minValue=1900;maxValue=2100;value=month.year.coerceIn(1900,2100);wrapSelectorWheel=false}
  val mo=android.widget.NumberPicker(this).apply{minValue=1;maxValue=12;displayedValues=(if(english())java.time.Month.values().map{it.getDisplayName(java.time.format.TextStyle.FULL,java.util.Locale.ENGLISH)} else months.toList()).toTypedArray();value=month.monthValue}
  fields.addView(year);fields.addView(mo)
  android.app.AlertDialog.Builder(this).setTitle(if(english())"Choose month and year" else "মাস ও বছর নির্বাচন").setView(fields).setNegativeButton(tr("বাতিল"),null).setPositiveButton(tr("ঠিক আছে")){_,_->month=YearMonth.of(year.value,mo.value);selected=month.atDay(selected.dayOfMonth.coerceAtMost(month.lengthOfMonth()));render()}.show()
 }
 private fun monthlyPanjikaExport(target:YearMonth){
  if(target.year !in 2000..2050){Toast.makeText(this,if(english())"Supported years: 2000–2050" else "গণনার সীমা: ২০০০–২০৫০",Toast.LENGTH_LONG).show();return}
  val city=panjikaCity()
  dailyExportText=buildString{
   appendLine("PANJIKA_MONTH_V1")
   appendLine("${months[target.monthValue-1]} ${bn(target.year)} • ${city.name} • IST")
   for(n in 1..target.lengthOfMonth()){
    val d=target.atDay(n);val fields=AstroPanjika.summary(d,city);val end=AstroPanjika.changes(d,city).firstOrNull()?.minute
    val time=end?.let{SolarTimes.clock(it)+if(it>=1440) " +${it/1440}" else ""} ?: "—"
    appendLine(listOf(bn(n),regionalDate(d),fields.getOrNull(1)?.substringAfter(": ") ?: "—",time,fields.getOrNull(2)?.substringAfter(": ") ?: "—",SolarTimes.sunriseMinutes(d,city)?.let{SolarTimes.clock(it)} ?: "—",SolarTimes.sunsetMinutes(d,city)?.let{SolarTimes.clock(it)} ?: "—").joinToString(" | "){it.replace(" | "," / ").replace('\n',' ')})
   }
  }
  dailyPdfOut.launch("MR-Monthly-Panjika-$target.pdf")
 }
 private fun coverageDialog(){
  val data=runCatching{org.json.JSONObject(prefs.getString("panjika_import","{}") ?: "{}")}.getOrElse{org.json.JSONObject()}
  val year=selected.year
  val report=StringBuilder("${bn(year)} সালের উপলব্ধ তথ্য\nPAC, আমদানিকৃত ও আনুমানিক সৌর গণনা।\n\n")
  var total=0
  var full=0
  var estimated=0
  for(m in 1..12){
   val ym=YearMonth.of(year,m)
   var count=0
   for(n in 1..ym.lengthOfMonth()){
    val entry=localPanjika(ym.atDay(n)) ?: continue
    if(entry.optString("বাংলা তারিখ").isNotBlank()) count++
    if(importedPanjika().optJSONObject(ym.atDay(n).toString())==null && entry.optBoolean("estimated"))estimated++
    if(listOf("বাংলা তারিখ","তিথি","নক্ষত্র","যোগ","করণ","উৎস").all{entry.optString(it).isNotBlank()}) full++
   }
   total+=count
   report.append("${months[m-1]}: ${bn(count)}/${bn(ym.lengthOfMonth())} দিন\n")
  }
  report.append("\nবাংলা তারিখ: ${bn(total)} দিন\nআনুমানিক বাংলা তারিখ: ${bn(estimated)} দিন\nসম্পূর্ণ পঞ্জিকা ক্ষেত্র: ${bn(full)} দিন\nঅনুপস্থিত বাংলা তারিখ: ${bn(LocalDate.of(year,1,1).lengthOfYear()-total)} দিন")
  android.app.AlertDialog.Builder(this).setTitle(tr("পঞ্জিকা ডেটা Coverage")).setMessage(report.toString()).setPositiveButton(tr("বন্ধ"),null).show()
 }
 private fun specialDays(d:LocalDate):List<Pair<Int,String>> {
  val result=WbHolidays.on(d).toMutableList()
  val entry=importedPanjika().optJSONObject(d.toString())
  for((kind,key) in listOf(2 to "উৎসব",3 to "ছুটি")){val value=entry?.optString(key).orEmpty();if(value.isNotBlank() && value!="—" && result.none{it.second==value})result.add(kind to value)}
  return result
 }
 private fun upcomingDays(): List<Pair<LocalDate,String>> {
  val today=LocalDate.now()
  return (0L..366L).asSequence().flatMap { offset -> val d=today.plusDays(offset);specialDays(d).asSequence().map{d to it.second} }.take(5).toList()
 }
 private var manualSyncGeneration=0
 private fun syncDialog(){
  val input=EditText(this).apply{hint="https://…/panjika.json";setSingleLine();setText(prefs.getString("panjika_url",""))}
  android.app.AlertDialog.Builder(this).setTitle(tr("পঞ্জিকা JSON উৎস (HTTPS)")).setView(input).setNegativeButton(tr("বাতিল"),null).setPositiveButton(tr("আপডেট")){_,_->
   val url=input.text.toString().trim(); if(!url.startsWith("https://")){Toast.makeText(this,"HTTPS লিংক দিন",Toast.LENGTH_SHORT).show()}else{
    prefs.edit().putString("panjika_url",url).apply();DataSync.schedule(this)
    val token=++manualSyncGeneration
    Thread{try{
     val conn=java.net.URL(url).openConnection() as javax.net.ssl.HttpsURLConnection
     val bytes=try{conn.connectTimeout=15000;conn.readTimeout=15000;conn.instanceFollowRedirects=false;require(conn.responseCode==200);conn.inputStream.use{SafeInput.read(it,SafeInput.IMPORT_LIMIT)}}finally{conn.disconnect()}
     val incoming=org.json.JSONObject(String(bytes,Charsets.UTF_8));require(incoming.length()>0)
     for(k in incoming.keys()){require(LocalDate.parse(k).toString()==k);val row=incoming.getJSONObject(k);require(row.optString("উৎস").isNotBlank());require(row.optString("বাংলা তারিখ").isNotBlank())}
     runOnUiThread{if(token==manualSyncGeneration && prefs.getString("panjika_url","")==url && !isFinishing && !isDestroyed)try{val merged=org.json.JSONObject(prefs.getString("panjika_import","{}") ?: "{}");for(k in incoming.keys())merged.put(k,incoming.getJSONObject(k));prefs.edit().putString("panjika_import",merged.toString()).apply();render();Toast.makeText(this,"তথ্য আপডেট হয়েছে; স্বাধীনভাবে যাচাই করা হয়নি",Toast.LENGTH_LONG).show()}catch(e:Exception){Toast.makeText(this,"আপডেট ব্যর্থ",Toast.LENGTH_LONG).show()}}
    }catch(e:Exception){runOnUiThread{if(token==manualSyncGeneration && !isFinishing && !isDestroyed)Toast.makeText(this,"আপডেট ব্যর্থ; পুরোনো তথ্য অক্ষত",Toast.LENGTH_LONG).show()}}}.start()
   }
  }.show()
 }
 private var cachedPanjikaRaw:String?=null
 private var cachedPanjika=org.json.JSONObject()
 private fun importedPanjika():org.json.JSONObject {
  val raw=prefs.getString("panjika_import","{}").orEmpty()
  if(raw!=cachedPanjikaRaw){cachedPanjika=runCatching{org.json.JSONObject(raw)}.getOrElse{org.json.JSONObject()};cachedPanjikaRaw=raw}
  return cachedPanjika
 }
 private fun localPanjika(d:LocalDate):org.json.JSONObject? = importedPanjika().optJSONObject(d.toString()) ?: BundledPanjika.entry(d)
 private val ceremonyFields=listOf("অমৃতযোগ","মাহেন্দ্রযোগ","বিবাহ","অন্নপ্রাশন","গৃহপ্রবেশ","যাত্রা বিচার","দিকশূল")
 private fun ceremonyDetails(d:LocalDate):List<Pair<String,String>> {
  val entry=importedPanjika().optJSONObject(d.toString()) ?: return emptyList()
  return ceremonyFields.mapNotNull{key->entry.optString(key).trim().takeIf{it.isNotEmpty() && it!="—" && it!="null"}?.let{key to it}}
 }
 private fun ceremonySource(d:LocalDate)=importedPanjika().optJSONObject(d.toString())?.optString("উৎস").orEmpty()

 private val panjikaImport=registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()){uri ->
  if(uri!=null){try{
   val bytes=contentResolver.openInputStream(uri)?.use{SafeInput.read(it,SafeInput.IMPORT_LIMIT)} ?: error("Empty file")
   val incoming=org.json.JSONObject(String(bytes,Charsets.UTF_8));val merged=org.json.JSONObject(prefs.getString("panjika_import","{}") ?: "{}")
   val keys=incoming.keys();while(keys.hasNext()){val k=keys.next();require(LocalDate.parse(k).toString()==k);val row=incoming.getJSONObject(k);require(row.optString("উৎস").isNotBlank());require(row.optString("বাংলা তারিখ").isNotBlank());merged.put(k,row)}
   prefs.edit().putString("panjika_import",merged.toString()).apply();Toast.makeText(this,"আমদানিকৃত তথ্য; উৎস নিজে যাচাই করুন",Toast.LENGTH_LONG).show();render()
  }catch(e:Exception){Toast.makeText(this,"JSON আমদানি ব্যর্থ",Toast.LENGTH_LONG).show()}}
 }
 private fun annualEvents()=prefs.all.entries.mapNotNull{(key,value)->if(key.startsWith("annual_bengali_") && value is String) BengaliAnnual.decode(value)?.let{key to it} else null}
 private fun annualOn(d:LocalDate)=annualEvents().filter{it.second.matches(d)}
 private fun annualUpcoming(from:LocalDate)=annualEvents().mapNotNull{(key,e)->e.next(from)?.let{Triple(it,key,e)}}.sortedBy{it.first}
 private fun annualDate(e:BengaliAnnual.Event)="${bn(e.day)} ${bnMonths[e.month]} • ${if(e.west) "পশ্চিমবঙ্গ" else "বাংলাদেশ"}"
 private fun events(d:LocalDate):org.json.JSONArray = try { org.json.JSONArray(prefs.getString("event_$d","[]") ?: "[]") } catch(e:Exception){org.json.JSONArray()}
 private fun openSource(url:String){try{startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse(url)))}catch(e:Exception){Toast.makeText(this,"ব্রাউজার পাওয়া যায়নি",Toast.LENGTH_SHORT).show()}}
 private val prayerLocation by lazy { QiblaLocation(this) }
 private var prayerGpsAttempted=false
 private var prayerGpsStatus=""
 private var placeSearchGeneration=0
 private fun showPrayerPdf(report:String,theme:Int,name:String){
  if(!islamic())return

  runCatching {
   val file=PrayerPdfActions.create(this,report,theme,name)
   val bitmap=PrayerPdfActions.preview(file,resources.displayMetrics.widthPixels)
   val content=LinearLayout(this).apply{orientation=1;setPadding(dp(12),dp(8),dp(12),dp(8))}
   val image=ImageView(this).apply{setImageBitmap(bitmap);adjustViewBounds=true;scaleType=ImageView.ScaleType.FIT_CENTER;contentDescription=tr("PDF প্রিভিউ")}
   content.addView(ScrollView(this).apply{addView(image)},LinearLayout.LayoutParams(-1,0,1f))
   val dialog=android.app.Dialog(this)
   val actions=LinearLayout(this).apply{orientation=1};content.addView(actions);var actionRow=LinearLayout(this);actions.addView(actionRow)
   fun pdfButton(title:String, action:()->Unit){actionRow.addView(MaterialButton(this).apply{text=tr(title);isAllCaps=false;cornerRadius=dp(12);minHeight=dp(48);setOnClickListener{action()}},LinearLayout.LayoutParams(0,-2,1f).apply{setMargins(dp(3),dp(3),dp(3),dp(3))})}
   pdfButton("PDF সংরক্ষণ"){if(previewExportFile==null){previewExportFile=file.absolutePath;runCatching{previewPdfOut.launch(name)}.onFailure{previewExportFile=null;Toast.makeText(this,tr("PDF সংরক্ষণ ব্যর্থ"),Toast.LENGTH_SHORT).show()}}}
   pdfButton("PDF প্রিন্ট"){runCatching{PrayerPdfActions.print(this,file,name)}.onFailure{Toast.makeText(this,tr("PDF প্রিন্ট ব্যর্থ"),Toast.LENGTH_SHORT).show()}}
   actionRow=LinearLayout(this);actions.addView(actionRow)
   pdfButton("PDF শেয়ার"){runCatching{PrayerPdfActions.share(this,file,tr("PDF শেয়ার"))}.onFailure{Toast.makeText(this,tr("PDF শেয়ার ব্যর্থ"),Toast.LENGTH_SHORT).show()}}
   pdfButton(if(english()) "Close" else "বন্ধ"){dialog.dismiss()}
   for(i in 0 until actions.childCount)actions.getChildAt(i).layoutParams=LinearLayout.LayoutParams(-1,-2)
   dialog.setContentView(content);dialog.show();dialog.window?.setLayout(-1,(resources.displayMetrics.heightPixels*0.9).toInt())
   dialog.setOnDismissListener{image.setImageDrawable(null);bitmap.recycle()}
  }.onFailure{Toast.makeText(this,tr("PDF প্রিভিউ ব্যর্থ"),Toast.LENGTH_LONG).show()}
 }
 private fun monthlyPrayerPdf(ramadan:Boolean){
  if(!islamic())return
  val place=GeoPrayerStore.place(prefs) ?: run{Toast.makeText(this,tr("প্রথমে নামাজের অবস্থান নির্বাচন করুন"),Toast.LENGTH_LONG).show();return}
  val h=runCatching{java.time.chrono.HijrahDate.from(selected.plusDays(prefs.getInt("hijri_offset",0).toLong()))}.getOrNull()
  val start=if(ramadan){if(h==null)return;LocalDate.from(h.with(java.time.temporal.ChronoField.MONTH_OF_YEAR,9).with(java.time.temporal.ChronoField.DAY_OF_MONTH,1)).minusDays(prefs.getInt("hijri_offset",0).toLong())}else YearMonth.from(selected).atDay(1)
  val count=if(ramadan)30 else YearMonth.from(start).lengthOfMonth()
  val fields=LinearLayout(this).apply{orientation=1;setPadding(dp(20),dp(8),dp(20),dp(8))}
  val mosque=EditText(this).apply{hint=tr("মসজিদের নাম (ঐচ্ছিক)");setSingleLine();filters=arrayOf(android.text.InputFilter.LengthFilter(80));setText(prefs.getString("pdf_mosque",""))};fields.addView(mosque)
  val language=Spinner(this).apply{adapter=ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,listOf("বাংলা","English"));setSelection(prefs.getInt("pdf_language",if(english())1 else 0).coerceIn(0,1))};fields.addView(language)
  val colors=Spinner(this).apply{adapter=ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,if(ramadan)listOf("Emerald Gold","Royal Blue","Islamic Beige","Midnight Mosque") else listOf("Emerald","Royal Blue","Classic","Golden"));setSelection(prefs.getInt("pdf_color",0).coerceIn(0,3))};fields.addView(colors)
  android.app.AlertDialog.Builder(this).setTitle(tr("PDF সেটিংস")).setView(fields).setNegativeButton(tr("বাতিল"),null).setPositiveButton(tr("PDF তৈরি করুন")){_,_->
   if(!islamic())return@setPositiveButton
   val en=language.selectedItemPosition==1;val custom=mosque.text.toString().trim().replace(Regex("[\\r\\n]+")," ").replace(" | "," / ");prefs.edit().putInt("pdf_language",language.selectedItemPosition).putInt("pdf_color",colors.selectedItemPosition).putString("pdf_mosque",custom).apply()
   dailyExportText=buildString{
    appendLine(if(en){if(ramadan) "Ramadan • Sehri & Iftar" else "Monthly Prayer Timetable"}else{if(ramadan) "রমজান • সেহরি ও ইফতার" else "মাসিক নামাজের সময়সূচি"})
    appendLine(listOf(custom,place.name.replace(" | "," / "),"IST",start.toString()).filter{it.isNotBlank()}.joinToString(" • ").replace(Regex("[\\r\\n]+")," "))
    appendLine(if(en){if(ramadan) "Day | Date | Weekday | Sehri End | Iftar" else "Date | Weekday | Fajr | Dhuhr | Asr | Maghrib | Isha"}else{if(ramadan) "রমজান | তারিখ | বার | সেহরি শেষ | ইফতার" else "তারিখ | বার | ফজর | যোহর | আসর | মাগরিব | ইশা"})
    for(i in 0 until count){val d=start.plusDays(i.toLong());val times=GeoPrayer.calculate(d,place,prefs.getInt("prayer_method",1),prefs.getInt("prayer_school",1),GeoPrayerStore.offsets(prefs,place),prefs.getInt("hijri_offset",0));val keys=if(ramadan)listOf("ফজর","মাগরিব")else listOf("ফজর","যোহর","আসর","মাগরিব","ইশা");val weekday=if(en)d.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT,java.util.Locale.ENGLISH) else listOf("সোম","মঙ্গল","বুধ","বৃহঃ","শুক্র","শনি","রবি")[d.dayOfWeek.value-1];val row=(if(ramadan)listOf((i+1).toString()) else emptyList())+listOf(d.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM")),weekday)+keys.map{times[it]?.toString() ?: "—"};val line=row.joinToString(" | ");appendLine(if(en)line else line.map{if(it in '0'..'9') "০১২৩৪৫৬৭৮৯"[it-'0'] else it}.joinToString(""))}
    appendLine(if(ramadan) {if(en) "Estimated times. Day 30 is conditional on local moon sighting. Follow your local mosque." else "আনুমানিক সময়। ৩০তম রোজা স্থানীয় চাঁদ দেখার ওপর নির্ভরশীল। স্থানীয় মসজিদের সময় অনুসরণ করুন।"} else if(en) "Approximate calculation. Follow local mosque and moon sighting." else "আনুমানিক গণনা। স্থানীয় মসজিদের সময় ও চাঁদ দেখার তথ্য অনুসরণ করুন।")
   };showPrayerPdf(dailyExportText,colors.selectedItemPosition,"MR-${if(ramadan) "Ramadan" else "Prayer"}-$start.pdf")
  }.show()
 }
 private fun applyPrayerPlace(place:GeoPrayer.Place,auto:Boolean){
  if(!place.valid()){Toast.makeText(this,"ভারতের বৈধ স্থানাঙ্ক নির্বাচন করুন",Toast.LENGTH_LONG).show();return}
  if(!auto){prayerLocation.cancel();placeSearchGeneration++;prayerGpsStatus=""}
  GeoPrayerStore.save(prefs,place,auto);PrayerNotice.schedule(this)
  if(page in listOf("হোম","নামাজের সময়","রমজান ক্যালেন্ডার"))render() else {prayerDayCache.clear();CalendarWidget.refreshIfChanged(this);updatePrayerViews()}
 }
 private fun startPrayerGps(request:Boolean,force:Boolean=false){
  if(!islamic())return
  if(prayerGpsAttempted && !force)return
  prayerGpsAttempted=true
  prefs.edit().putBoolean("prayer_geo_auto",true).apply()
  if(!prayerLocation.permitted()){
   prayerGpsStatus="লোকেশন অনুমতি প্রয়োজন; আগের নির্বাচিত অবস্থান ব্যবহার হচ্ছে"
   if(request){prefs.edit().putBoolean("prayer_geo_asked",true).apply();requestPermissions(arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION,android.Manifest.permission.ACCESS_COARSE_LOCATION),46)}
   if(page=="নামাজের সময়")render()
   return
  }
  prayerGpsStatus="বর্তমান লোকেশন খোঁজা হচ্ছে…"
  prayerLocation.start({loc->
   val place=GeoPrayer.Place("বর্তমান GPS অবস্থান",loc.latitude,loc.longitude)
   if(place.valid()){val saved=GeoPrayerStore.place(prefs);val sameNamed=saved?.takeIf{it.lat==place.lat && it.lon==place.lon && it.name.isNotBlank() && it.name!="বর্তমান GPS অবস্থান"};prayerGpsStatus="GPS • আনুমানিক নির্ভুলতা ${loc.accuracy.toInt()} মিটার";if(sameNamed==null){applyPrayerPlace(place,true);Thread{val name=runCatching{android.location.Geocoder(this,java.util.Locale.getDefault()).getFromLocation(place.lat,place.lon,1)?.firstOrNull()?.let{a->listOfNotNull(a.subLocality ?: a.locality,a.subAdminArea,a.adminArea).distinct().joinToString(", ")}}.getOrNull();if(!name.isNullOrBlank())runOnUiThread{val current=GeoPrayerStore.place(prefs);if(!isDestroyed && islamic() && GeoPrayerStore.auto(prefs) && current?.lat==place.lat && current?.lon==place.lon)applyPrayerPlace(place.copy(name=name),true)}}.start()}}else prayerGpsStatus="ভারতের বাইরে বা অবৈধ স্থানাঙ্ক; আগের অবস্থান অপরিবর্তিত"
  },{msg->prayerGpsStatus=msg;if(page=="নামাজের সময়" && !isDestroyed && !isFinishing)render()})
 }
 private fun confirmPrayerPlaces(places:List<GeoPrayer.Place>){
  if(places.isEmpty()){Toast.makeText(this,"সঠিক অবস্থান পাওয়া যায়নি। GPS বা ম্যানুয়াল স্থানাঙ্ক ব্যবহার করুন।",Toast.LENGTH_LONG).show();return}
  android.app.AlertDialog.Builder(this).setTitle(tr("সঠিক স্থান নির্বাচন করুন")).setItems(places.map{"${it.name}\n${it.coordinates()}"}.toTypedArray()){_,i->applyPrayerPlace(places[i],false)}.setNegativeButton(tr("বাতিল"),null).show()
 }
 private fun searchPrayerPlace(){
  val input=EditText(this).apply{hint="Hariektala, Birbhum";setSingleLine()}
  android.app.AlertDialog.Builder(this).setTitle(tr("গ্রাম বা শহরের নাম")).setView(input).setNeutralButton(tr("অফলাইন তালিকা")){_,_->confirmPrayerPlaces(GeoPrayer.places)}.setNegativeButton(tr("বাতিল"),null).setPositiveButton(tr("অনুসন্ধান")){_,_->
   val name=input.text.toString().trim();if(name.isBlank())return@setPositiveButton
   val local=GeoPrayer.lookup(name);if(local!=null){confirmPrayerPlaces(listOf(local));return@setPositiveButton}
   val token=++placeSearchGeneration;Toast.makeText(this,"লোকেশন খোঁজা হচ্ছে…",Toast.LENGTH_SHORT).show()
   Thread{
    val results=runCatching{android.location.Geocoder(this,java.util.Locale.ENGLISH).getFromLocationName("$name, India",8).orEmpty().filter{it.hasLatitude() && it.hasLongitude() && it.countryCode.equals("IN",true)}.map{a->GeoPrayer.Place((0..a.maxAddressLineIndex).mapNotNull{a.getAddressLine(it)}.joinToString(", ").ifBlank{name},a.latitude,a.longitude)}.filter{it.valid()}.distinctBy{it.coordinates()}}.getOrDefault(emptyList())
    runOnUiThread{if(!isFinishing && !isDestroyed && token==placeSearchGeneration && page=="নামাজের সময়")confirmPrayerPlaces(results)}
   }.start()
  }.show()
 }
 private fun manualPrayerPlace(){
  val current=GeoPrayerStore.place(prefs);val fields=LinearLayout(this).apply{orientation=1;setPadding(dp(16),0,dp(16),0)}
  val name=EditText(this).apply{hint="স্থানের নাম";setText(current?.name.orEmpty())};val lat=EditText(this).apply{hint="Latitude";inputType=12290;setText(current?.lat?.toString().orEmpty())};val lon=EditText(this).apply{hint="Longitude";inputType=12290;setText(current?.lon?.toString().orEmpty())};fields.addView(name);fields.addView(lat);fields.addView(lon)
  val dialog=android.app.AlertDialog.Builder(this).setTitle(tr("ভারতের স্থানাঙ্ক • IST")).setView(fields).setNegativeButton(tr("বাতিল"),null).setPositiveButton(tr("সংরক্ষণ"),null).create()
  dialog.setOnShowListener{dialog.getButton(-1).setOnClickListener{val a=lat.text.toString().toDoubleOrNull();val b=lon.text.toString().toDoubleOrNull();val place=if(a!=null && b!=null)GeoPrayer.Place(name.text.toString().trim().ifBlank{"ম্যানুয়াল অবস্থান"},a,b) else null;if(place==null || !place.valid()){lat.error="ভারতের বৈধ স্থানাঙ্ক দিন"}else{dialog.dismiss();applyPrayerPlace(place,false)}}};dialog.show()
 }
 private fun prayerAdjustments(){
  val place=GeoPrayerStore.place(prefs) ?: run{Toast.makeText(this,"প্রথমে অবস্থান নির্বাচন করুন",Toast.LENGTH_SHORT).show();return}
  val fields=LinearLayout(this).apply{orientation=1;setPadding(dp(16),0,dp(16),0)};val current=GeoPrayerStore.offsets(prefs,place)
  val edits=GeoPrayer.names.associateWith{name->EditText(this).apply{hint="$name (+/- মিনিট)";inputType=4098;setText((current[name]?:0).toString());fields.addView(TextView(this@MainActivity).apply{text=name});fields.addView(this)}}
  val scroll=ScrollView(this).apply{addView(fields)};val dialog=android.app.AlertDialog.Builder(this).setTitle("${place.name} • ±৩০ মিনিট").setView(scroll).setNegativeButton(tr("বাতিল"),null).setNeutralButton("Reset"){_,_->val e=prefs.edit();GeoPrayer.names.forEach{e.remove(GeoPrayerStore.offsetKey(place,it))};e.apply();PrayerNotice.schedule(this);render()}.setPositiveButton(tr("সংরক্ষণ"),null).create()
  dialog.setOnShowListener{dialog.getButton(-1).setOnClickListener{val values=edits.mapValues{it.value.text.toString().toIntOrNull()};if(values.values.any{it==null || it !in -30..30}){Toast.makeText(this,"-৩০ থেকে +৩০ মিনিট দিন",Toast.LENGTH_SHORT).show()}else{val e=prefs.edit();values.forEach{(name,value)->e.putInt(GeoPrayerStore.offsetKey(place,name),value!!)};e.apply();dialog.dismiss();PrayerNotice.schedule(this);render()}}};dialog.show()
 }
 private fun prayerSettings(){
  val methods=intArrayOf(1,2,3,4,5)
  val names=arrayOf("Karachi","ISNA","Muslim World League","Umm al-Qura","Egyptian")
  val panel=LinearLayout(this).apply{orientation=1;setPadding(dp(20),dp(12),dp(20),dp(12))}
  val method=android.widget.Spinner(this);method.adapter=android.widget.ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,names);method.setSelection(methods.indexOf(prefs.getInt("prayer_method",1)).coerceAtLeast(0));panel.addView(method)
  val school=android.widget.Spinner(this);school.adapter=android.widget.ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,arrayOf("Shafi / Standard","Hanafi"));school.setSelection(prefs.getInt("prayer_school",1).coerceIn(0,1));panel.addView(school)
  android.app.AlertDialog.Builder(this).setTitle(tr("নামাজের সময় সেটিংস")).setView(panel).setNegativeButton(tr("বাতিল"),null).setPositiveButton(tr("সংরক্ষণ")){_,_->prefs.edit().putInt("prayer_method",methods[method.selectedItemPosition]).putInt("prayer_school",school.selectedItemPosition).apply();PrayerNotice.schedule(this);render()}.show()
 }
 private fun DatePickerDialogHelper(){android.app.DatePickerDialog(this,{_,y,m,d->selected=LocalDate.of(y,m+1,d);month=YearMonth.from(selected);render()},selected.year,selected.monthValue-1,selected.dayOfMonth).show()}
}
