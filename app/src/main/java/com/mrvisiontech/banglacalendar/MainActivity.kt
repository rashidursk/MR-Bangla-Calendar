package com.mrvisiontech.banglacalendar

import android.os.Bundle
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.button.MaterialButton
import java.time.LocalDate
import java.time.YearMonth

class MainActivity : AppCompatActivity() {
 private var exportMonth = YearMonth.now()
 private val pdfOut=registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/pdf")){ uri ->
  if(uri!=null) runCatching { contentResolver.openOutputStream(uri)?.use { out ->
   val pdf=android.graphics.pdf.PdfDocument()
   try {
    val page=pdf.startPage(android.graphics.pdf.PdfDocument.PageInfo.Builder(595,842,1).create())
    val canvas=page.canvas
    canvas.drawColor(Color.WHITE)
    val paint=android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
    paint.color=0xff087f68.toInt();canvas.drawRect(0f,0f,595f,105f,paint)
    fun line(text:String,x:Float,y:Float,size:Float,color:Int=Color.BLACK){
     val tp=android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG);tp.color=color;tp.textSize=size
     val layout=android.text.StaticLayout.Builder.obtain(text,0,text.length,tp,540).setIncludePad(false).build()
     canvas.save();canvas.translate(x,y);layout.draw(canvas);canvas.restore()
    }
    line("MR Bangla Calendar",28f,20f,25f,Color.WHITE)
    line("${months[exportMonth.monthValue-1]} ${bn(exportMonth.year)}",28f,60f,22f,Color.WHITE)
    val days=listOf("রবি","সোম","মঙ্গল","বুধ","বৃহঃ","শুক্র","শনি")
    for(c in 0..6) line(days[c],30f+c*77f,125f,14f)
    val offset=exportMonth.atDay(1).dayOfWeek.value%7
    for(i in 0..41){val x=28f+(i%7)*77f;val y=155f+(i/7)*85f;paint.color=0xffdddddd.toInt();paint.style=android.graphics.Paint.Style.STROKE;canvas.drawRect(x,y,x+77f,y+85f,paint);paint.style=android.graphics.Paint.Style.FILL
     val n=i-offset+1;if(n in 1..exportMonth.lengthOfMonth()){val d=exportMonth.atDay(n);line(bn(n),x+7f,y+8f,22f,if(i%7==0)0xffb91c1c.toInt() else Color.BLACK);line(regionalDate(d).let{if(it=="তথ্য নেই") "—" else it.substringBefore(' ')},x+7f,y+40f,15f)}
    }
    line(regionLabel(),28f,690f,15f)
    line("MR VisionTech • Offline • No Ads",28f,755f,14f)
    pdf.finishPage(page);pdf.writeTo(out)
   } finally {pdf.close()}
  } ?: error("Cannot open output") }.onSuccess{Toast.makeText(this,"PDF সংরক্ষিত",Toast.LENGTH_LONG).show()}.onFailure{Toast.makeText(this,"PDF সংরক্ষণ ব্যর্থ",Toast.LENGTH_LONG).show()}
 }
 private val backupOut=registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json")){ uri -> if(uri!=null) runCatching { val obj=org.json.JSONObject();for((k,v) in prefs.all) if(k.startsWith("diary_") || k.startsWith("event_")) obj.put(k,v);contentResolver.openOutputStream(uri)!!.bufferedWriter().use{it.write(obj.toString())} }.onSuccess{Toast.makeText(this,"Backup saved",Toast.LENGTH_SHORT).show()}.onFailure{Toast.makeText(this,"Backup failed",Toast.LENGTH_SHORT).show()} }
 private val backupIn=registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()){ uri -> if(uri!=null) runCatching { val obj=org.json.JSONObject(contentResolver.openInputStream(uri)!!.bufferedReader().use{it.readText()});val editor=prefs.edit();for(k in obj.keys()){if((k.startsWith("diary_") || k.startsWith("event_")) && !prefs.contains(k)){LocalDate.parse(k.substringAfter("_"));val value=obj.getString(k);if(k.startsWith("event_")) org.json.JSONArray(value);editor.putString(k,value)}};editor.apply() }.onSuccess{render();Toast.makeText(this,"Restore complete (existing entries kept)",Toast.LENGTH_LONG).show()}.onFailure{Toast.makeText(this,"Invalid backup",Toast.LENGTH_SHORT).show()} }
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
 private fun bn(n:Int) = n.toString().map { if(it in '0'..'9') "০১২৩৪৫৬৭৮৯"[it-'0'] else it }.joinToString("")
 // Bangladesh revised civil calendar, NOT a West Bengal panjika.
 private fun regionalDate(d:LocalDate):String = if(prefs.getBoolean("west_bengal",true)) localPanjika(d)?.optString("বাংলা তারিখ")?.takeIf{it.isNotBlank()} ?: "তথ্য নেই" else bangla(d)
 private fun regionLabel():String = if(prefs.getBoolean("west_bengal",true)) "পশ্চিমবঙ্গ • PAC / আমদানিকৃত তথ্য" else "বাংলাদেশ নাগরিক ক্যালেন্ডার"
 private fun bangla(d:LocalDate):String {
  val startYear = if(d.isBefore(LocalDate.of(d.year,4,14))) d.year-1 else d.year
  var days = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.of(startYear,4,14),d).toInt()
  val lengths = listOf(31,31,31,31,31,31,30,30,30,30,if(java.time.Year.isLeap((startYear+1).toLong()))30 else 29,30)
  var m=0; while(m<11 && days>=lengths[m]) {days-=lengths[m];m++}
  return "${bn(days+1)} ${bnMonths[m]} ${bn(startYear-593)}"
 }
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); AppCompatDelegate.setDefaultNightMode(prefs.getInt("theme",AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)); render(); ReminderReceiver.schedule(this); DataSync.schedule(this) }
 private fun dp(n:Int)=(n*resources.displayMetrics.density).toInt()
 private fun dateText(d:LocalDate) = "${bn(d.dayOfMonth)} ${months[d.monthValue-1]} ${bn(d.year)}"
 private fun rounded(c:Int,r:Int=16)=GradientDrawable().apply{setColor(c);cornerRadius=dp(r).toFloat()}
 private var lastRenderedPage = ""
 private fun render(){
  val changedPage = lastRenderedPage != page
  lastRenderedPage = page
  CalendarWidget.refresh(this)
  val dark = resources.configuration.uiMode and 48 == 32
  val black = dark && prefs.getBoolean("amoled",false)
  val fg=if(dark) Color.WHITE else Color.rgb(22,45,48)
  val root=LinearLayout(this).apply {orientation=1;setPadding(dp(16),dp(4),dp(16),dp(16));setBackgroundColor(if(black)Color.BLACK else if(dark)0xff121b24.toInt() else 0xffeff7f5.toInt())}
  val shell=LinearLayout(this).apply{orientation=1;setBackgroundColor(if(black)Color.BLACK else if(dark)0xff121b24.toInt() else 0xffeff7f5.toInt())}
  window.statusBarColor=Color.TRANSPARENT; window.navigationBarColor=Color.TRANSPARENT
  androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window,false)
  androidx.core.view.WindowCompat.getInsetsController(window,window.decorView).apply {isAppearanceLightStatusBars=!dark;isAppearanceLightNavigationBars=!dark}
  val scroll=ScrollView(this).apply {addView(root);isFillViewport=true};shell.addView(scroll,LinearLayout.LayoutParams(-1,0,1f));setContentView(shell);if(changedPage){root.alpha=0f;root.translationY=dp(8).toFloat();root.animate().alpha(1f).translationY(0f).setDuration(180).start()}
  androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(shell){v,insets->val bars=insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars() or androidx.core.view.WindowInsetsCompat.Type.displayCutout());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);insets};androidx.core.view.ViewCompat.requestApplyInsets(shell)
  val bottom=LinearLayout(this).apply{setBackgroundColor(if(black) Color.BLACK else if(dark) 0xff25323b.toInt() else Color.WHITE)};shell.addView(bottom)
  val navItems=listOf("হোম" to "⌂","ক্যালেন্ডার" to "▦","পঞ্জিকা" to "▤","আরও" to "⋯")
  for((index,entry) in navItems.withIndex()){bottom.addView(LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;contentDescription=entry.first;val item=entry.first;val active=page==item;addView(ImageView(this@MainActivity).apply{setImageResource(listOf(R.drawable.nav_0,R.drawable.nav_1,R.drawable.nav_2,R.drawable.nav_3)[index]);setColorFilter(if(active && !dark)accent else fg);setPadding(dp(16),dp(4),dp(16),dp(4));if(active)background=rounded(if(dark)0xff35434a.toInt() else 0xffd6eee5.toInt(),20)},LinearLayout.LayoutParams(dp(56),dp(32)));addView(TextView(this@MainActivity).apply{text=item;textSize=11f;gravity=Gravity.CENTER;setTextColor(fg)});setOnClickListener{page=item;render()}},LinearLayout.LayoutParams(0,dp(68),1f))}
  fun label(s:String,size:Float, parent:LinearLayout=root):TextView=TextView(this).apply{text=s;textSize=size;typeface=android.graphics.Typeface.create(listOf("sans-serif","sans-serif","serif")[prefs.getInt("font_style",0).coerceIn(0,2)],0);setTextColor(fg);setPadding(dp(8),dp(6),dp(8),dp(6));if(size>=19f)setTypeface(typeface,android.graphics.Typeface.BOLD);parent.addView(this)}
  fun button(s:String,parent:LinearLayout=root, action:()->Unit){parent.addView(MaterialButton(this).apply{text=s;isAllCaps=false;textSize=14f;cornerRadius=dp(12);minimumHeight=dp(48);minHeight=dp(48);insetTop=dp(3);insetBottom=dp(3);setTextColor(Color.WHITE);setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));setOnClickListener{action()}},if(parent===root) LinearLayout.LayoutParams(-1,-2) else LinearLayout.LayoutParams(0,-2,1f))}
  val top=LinearLayout(this);root.addView(top);button("☰  MR Bangla Calendar",top){val items=arrayOf("হোম","ক্যালেন্ডার","পঞ্জিকা","হিজরি","বাংলা মাস","Date Converter","বয়স গণনা","দিন গণনা","ডায়েরি","রিমাইন্ডার","উৎসব ও ছুটি","নামাজের সময়","সেটিংস","About App","রমজান ক্যালেন্ডার","কিবলা");val dialog=android.app.Dialog(this);val menu=LinearLayout(this).apply{orientation=1;setPadding(dp(16),dp(24),dp(16),dp(24));setBackgroundColor(if(dark)0xff25323b.toInt() else Color.WHITE)};label("MR Bangla Calendar",22f,menu);label("বাংলা • ইংরেজি • হিজরি",13f,menu);for((i,item) in items.withIndex()){val row=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;setPadding(dp(12),0,dp(8),0);background=rounded(if(item==page) (if(dark) 0xff35434a.toInt() else 0xffd6eee5.toInt()) else Color.TRANSPARENT,14)};menu.addView(row,LinearLayout.LayoutParams(-1,dp(48)));row.addView(ImageView(this).apply{setImageResource(listOf(R.drawable.nav_0,R.drawable.nav_1,R.drawable.nav_2,R.drawable.nav_4,R.drawable.nav_1,R.drawable.nav_5,R.drawable.nav_6,R.drawable.nav_1,R.drawable.nav_7,R.drawable.nav_8,R.drawable.nav_9,R.drawable.nav_10,R.drawable.nav_11,R.drawable.nav_12,R.drawable.nav_4,R.drawable.nav_10)[i]);setColorFilter(if(item==page && !dark)accent else fg)},LinearLayout.LayoutParams(dp(22),dp(22)));label(item,16f,row);row.setOnClickListener{dialog.dismiss();page=item;render()}};dialog.setContentView(ScrollView(this).apply{addView(menu)});dialog.show();dialog.window?.apply{setBackgroundDrawableResource(android.R.color.transparent);setLayout((resources.displayMetrics.widthPixels*0.82).toInt(),-1);setGravity(Gravity.START or Gravity.TOP)}}
  if(page!="ক্যালেন্ডার"){
   when(page){
    "হোম","আরও" -> {
     if(page=="হোম") label("আজ • ${dateText(LocalDate.now())}\n${regionalDate(LocalDate.now())}\n${regionLabel()}\n${hijri(LocalDate.now())}",22f).apply{setTextColor(Color.WHITE);background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(accent,0xff4338ca.toInt())).apply{cornerRadius=dp(20).toFloat()};setPadding(dp(18),dp(16),dp(18),dp(16))}
     if(page=="হোম") {
      label("আসন্ন উৎসব ও বিশেষ দিন",19f)
      for((d,name) in upcomingDays()) {
       val days=java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(),d)
       label("$name • ${dateText(d)} • ${if(days==0L) "আজ" else "${bn(days.toInt())} দিন বাকি"}",16f).apply{background=rounded(if(dark)0xff25323b.toInt() else Color.WHITE);setOnClickListener{selected=d;month=YearMonth.from(d);page="পঞ্জিকা";render()}}
      }
      label("জাতীয় দিবস ও আমদানিকৃত তথ্য; সম্পূর্ণ যাচাইকৃত ছুটির তালিকা নয়।",12f)
     }
     val items=listOf("ক্যালেন্ডার","পঞ্জিকা","হিজরি","Date Converter","বয়স গণনা","দিন গণনা","ডায়েরি","রিমাইন্ডার","উৎসব ও ছুটি","নামাজের সময়","সেটিংস","About App","রমজান ক্যালেন্ডার","কিবলা")
     label("প্রয়োজনীয় পরিষেবা",19f)
     val symbols=listOf("▦","▤","☾","⇄","⌛","✎","✦","♧","◷","◴","⚙","ⓘ")
     for(group in items.withIndex().toList().chunked(3)){val r=LinearLayout(this);root.addView(r);for((i,item) in group){val color=palette[i%palette.size];r.addView(LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;setPadding(dp(4),dp(10),dp(4),dp(10));background=rounded(if(dark)0xff25323b.toInt() else Color.WHITE);contentDescription=item;addView(ImageView(this@MainActivity).apply{setImageResource(listOf(R.drawable.nav_1,R.drawable.nav_2,R.drawable.nav_4,R.drawable.nav_5,R.drawable.nav_6,R.drawable.nav_1,R.drawable.nav_7,R.drawable.nav_8,R.drawable.nav_9,R.drawable.nav_10,R.drawable.nav_11,R.drawable.nav_12,R.drawable.nav_4,R.drawable.nav_10)[i]);setColorFilter(Color.WHITE);setPadding(dp(10),dp(10),dp(10),dp(10));background=rounded(color,14)},LinearLayout.LayoutParams(dp(38),dp(38)));addView(TextView(this@MainActivity).apply{text=item;textSize=12f;gravity=Gravity.CENTER;setTextColor(fg);setPadding(0,dp(6),0,0)});setOnClickListener{page=item;render()}},LinearLayout.LayoutParams(0,dp(88),1f).apply{setMargins(dp(4),dp(4),dp(4),dp(4))})};repeat(3-group.size){r.addView(android.view.View(this),LinearLayout.LayoutParams(0,1,1f))}}

    }
    "পঞ্জিকা" -> {label("পশ্চিমবঙ্গের পঞ্জিকা",24f);label(dateText(selected),18f);button("তারিখ নির্বাচন"){DatePickerDialogHelper()};val entry=localPanjika(selected);if(entry==null){label("এই দিনের যাচাইকৃত পঞ্জিকা এখনও আমদানি করা হয়নি।",16f)}else{label(if(entry.optBoolean("bundled")) "PAC মাসের সূচনা থেকে গণনা • পূর্ণ পঞ্জিকা নয়" else "ব্যবহারকারীর আমদানিকৃত তথ্য • স্বাধীনভাবে যাচাই করা হয়নি",14f);for(key in listOf("বাংলা তারিখ","তিথি","নক্ষত্র","যোগ","করণ","উৎসব","ছুটি","উৎস")){label("$key: ${entry.optString(key,"—")}",17f)}};label("সূর্যোদয় ও সূর্যাস্ত • আনুমানিক",19f);label(SolarTimes.summary(selected),16f);label("কলকাতা (IST) • গণনাভিত্তিক, সরকারি পঞ্জিকা নয়",13f);button("পঞ্জিকা ডেটা Coverage"){coverageDialog()};button("অনলাইন পঞ্জিকা আপডেট"){syncDialog()};button("পঞ্জিকা JSON আমদানি"){panjikaImport.launch(arrayOf("application/json","text/plain"))};button("সরকারি পঞ্চাঙ্গ • PAC"){openSource("https://packolkata.imd.gov.in/")}}
    "উৎসব ও ছুটি" -> {
     label("উৎসব ও ছুটি • ${bn(selected.year)}",24f)
     val search=EditText(this).apply{hint="উৎসব খুঁজুন";setSingleLine();setTextColor(fg);setHintTextColor(fg)};root.addView(search)
     val filters=android.widget.Spinner(this);filters.adapter=android.widget.ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,listOf("সব","জাতীয় দিবস","উৎসব","ছুটি"));root.addView(filters)
     val results=LinearLayout(this).apply{orientation=1};root.addView(results)
     fun refreshList(){results.removeAllViews();val q=search.text.toString().trim();val filter=filters.selectedItemPosition;var count=0
      for(i in 1..LocalDate.of(selected.year,1,1).lengthOfYear()){val d=LocalDate.ofYearDay(selected.year,i);for((kind,name) in specialDays(d)){if((filter==0 || kind==filter) && (name.contains(q,true) || dateText(d).contains(q,true))){count++;label("${dateText(d)} • $name",16f,results).apply{background=rounded(if(dark)0xff25323b.toInt() else Color.WHITE,12);setOnClickListener{selected=d;month=YearMonth.from(d);page="পঞ্জিকা";render()}}}}};if(count==0)label("কোনো তথ্য পাওয়া যায়নি",16f,results)
     }
     search.addTextChangedListener(object:android.text.TextWatcher{override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){};override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){refreshList()};override fun afterTextChanged(s:android.text.Editable?){} })
     filters.onItemSelectedListener=object:android.widget.AdapterView.OnItemSelectedListener{override fun onItemSelected(parent:android.widget.AdapterView<*>?,view:android.view.View?,position:Int,id:Long){refreshList()};override fun onNothingSelected(parent:android.widget.AdapterView<*>?){} }
     refreshList();button("বছর নির্বাচন"){DatePickerDialogHelper()};label("জাতীয় দিবস ও আমদানিকৃত তথ্য • সম্পূর্ণ সরকারি ছুটির তালিকা নয়।",14f);button("পশ্চিমবঙ্গ সরকারের ছুটির তালিকা"){openSource("https://par.wb.gov.in/")}
    }
    "রমজান ক্যালেন্ডার" -> {
     label("রমজান • গণনাভিত্তিক হিজরি তারিখ",24f)
     val offset=prefs.getInt("hijri_offset",0).toLong()
     val hy=java.time.chrono.HijrahDate.from(selected.plusDays(offset)).get(java.time.temporal.ChronoField.YEAR)
     label("${bn(hy)} হিজরি • ${prefs.getString("prayer_city","Kolkata")}",18f)
     button("বছর নির্বাচন (ইংরেজি তারিখ)"){DatePickerDialogHelper()}
     val first=java.time.chrono.HijrahDate.of(hy,9,1)
     val ramadanCity=prefs.getString("prayer_city","Kolkata") ?: "Kolkata"
     val start=LocalDate.from(first).minusDays(offset)
     val status=label("সম্পূর্ণ মাসের সময় অফলাইনে সংরক্ষণ করুন",14f)
     button("পুরো রমজানের সময় সংগ্রহ"){loadRamadan(ramadanCity,start,first.lengthOfMonth(),status)}
     for(i in 0 until first.lengthOfMonth()){
      val d=LocalDate.from(first.plus(i.toLong(),java.time.temporal.ChronoUnit.DAYS)).minusDays(offset)
      val city=prefs.getString("prayer_city","Kolkata") ?: "Kolkata"
      val cached=prefs.getString(prayerKey(city,d),null)
      val times=cached?.lines()?.filter{it.startsWith("ফজর :") || it.startsWith("মাগরিব :")}?.joinToString(" • ") ?: "সময় সংগ্রহ করতে দিনটি চাপুন"
      label("${bn(i+1)} রমজান • ${dateText(d)}\n$times",16f).setOnClickListener{selected=d;page="নামাজের সময়";render()}
     }
     label("ফজর শুরুর আগে সেহরি শেষ করুন; মাগরিবে ইফতার। স্থানীয় চাঁদ দেখা ও মসজিদের সময় অনুসরণ করুন।",14f)
    }
    "কিবলা" -> {
     label("কিবলার দিক",24f)
     label("নিজের অক্ষাংশ ও দ্রাঘিমাংশ লিখুন। উত্তর থেকে ঘড়ির কাঁটার দিকে কোণ দেখানো হবে।",16f)
     val lat=EditText(this).apply{hint="Latitude";inputType=12290;setText(prefs.getString("qibla_lat",""))};root.addView(lat)
     val lon=EditText(this).apply{hint="Longitude";inputType=12290;setText(prefs.getString("qibla_lon",""))};root.addView(lon)
     val result=label("",22f)
     val compass=QiblaCompass(this,fg,accent);root.addView(compass,LinearLayout.LayoutParams(-1,dp(260)))
     button("দিক গণনা"){val a=lat.text.toString().toDoubleOrNull();val b=lon.text.toString().toDoubleOrNull();if(a==null || b==null || a !in -90.0..90.0 || b !in -180.0..180.0){result.text="সঠিক স্থানাঙ্ক লিখুন"}else{val p1=Math.toRadians(a);val p2=Math.toRadians(21.4225);val dl=Math.toRadians(39.8262-b);val angle=(Math.toDegrees(kotlin.math.atan2(kotlin.math.sin(dl),kotlin.math.cos(p1)*kotlin.math.tan(p2)-kotlin.math.sin(p1)*kotlin.math.cos(dl)))+360)%360;compass.setTarget(a,b,angle);result.text=String.format(java.util.Locale.US,"%.1f° (True North)",angle);prefs.edit().putString("qibla_lat",a.toString()).putString("qibla_lon",b.toString()).apply()}}
     label("ফোন সমতল রাখুন। ধাতব বস্তু থেকে দূরে থাকুন। সেন্সর না থাকলে শুধু গণিতের কোণ ব্যবহার করুন।",14f)
    }
    "নামাজের সময়" -> {label("নামাজের সময়",24f);label(dateText(selected),18f);button("তারিখ নির্বাচন"){DatePickerDialogHelper()};val city=EditText(this).apply{hint="City (English)";setSingleLine();setText(prefs.getString("prayer_city","Kolkata"))};root.addView(city);button("Calculation Method ও Asr Settings"){prayerSettings()};val result=label(prefs.getString(prayerKey(city.text.toString(),selected),"শহর নির্বাচন করে সময় সংগ্রহ করুন।") ?: "",18f);button("সময় সংগ্রহ / আপডেট"){val name=city.text.toString().trim();if(name.isNotEmpty()){prefs.edit().putString("prayer_city",name).apply();loadPrayer(name,selected,result)}};label("AlAdhan • নির্বাচিত Calculation Method ও Asr Settings। স্থানীয় মসজিদের সময়ের সঙ্গে পার্থক্য হতে পারে। সংরক্ষিত সময় অফলাইনে দেখা যায়।",14f)}
    "বাংলা মাস" -> {
     label("বাংলা মাসভিত্তিক ক্যালেন্ডার",24f)
     label(regionLabel(),14f)
     val current=regionalDate(banglaMonthAnchor)
     val parts=current.trim().split(Regex("\\s+"))
     val key=parts.drop(1).joinToString(" ")
     val dates=if(parts.size<3 || parts[1] !in bnMonths) emptyList() else (-31L..31L).map{banglaMonthAnchor.plusDays(it)}.filter{regionalDate(it).trim().split(Regex("\\s+")).drop(1).joinToString(" ")==key}
     button("তারিখ নির্বাচন"){android.app.DatePickerDialog(this,{_,y,m,d->banglaMonthAnchor=LocalDate.of(y,m+1,d);render()},banglaMonthAnchor.year,banglaMonthAnchor.monthValue-1,banglaMonthAnchor.dayOfMonth).show()}
     if(dates.isEmpty()){label("এই মাসের বাংলা তারিখের তথ্য নেই। পঞ্জিকা আমদানি করুন।",16f);button("পঞ্জিকা"){page="পঞ্জিকা";render()}}
     else {
      label(key,22f)
      val controls=LinearLayout(this);root.addView(controls)
      button("আগের মাস",controls){banglaMonthAnchor=dates.first().minusDays(1);render()}
      button("পরের মাস",controls){banglaMonthAnchor=dates.last().plusDays(1);render()}
      for(d in dates){label("${regionalDate(d)} • ${dateText(d)}",17f).apply{if(d==LocalDate.now()){background=rounded(accent);setTextColor(Color.WHITE)};setOnClickListener{selected=d;month=YearMonth.from(d);page="পঞ্জিকা";render()}}}
      label("উপলব্ধ দিন: ${bn(dates.size)}। আমদানিকৃত তথ্য অসম্পূর্ণ হতে পারে।",14f)
     }
    }
    "হিজরি" -> {
     label("মাসিক হিজরি ক্যালেন্ডার",24f);label(hijri(selected),20f)
     val controls=LinearLayout(this);root.addView(controls)
     button("‹",controls){selected=selected.minusDays(30);render()};button("তারিখ",controls){DatePickerDialogHelper()};button("›",controls){selected=selected.plusDays(30);render()}
     val h=runCatching{java.time.chrono.HijrahDate.from(selected.plusDays(prefs.getInt("hijri_offset",0).toLong()))}.getOrNull()
     if(h!=null){val first=h.with(java.time.temporal.ChronoField.DAY_OF_MONTH,1);val start=LocalDate.from(first).minusDays(prefs.getInt("hijri_offset",0).toLong());label(hijri(start),18f);val offset=start.dayOfWeek.value%7
      val header=LinearLayout(this);root.addView(header);for(day in listOf("রবি","সোম","মঙ্গল","বুধ","বৃহঃ","শুক্র","শনি")){header.addView(TextView(this).apply{text=day;gravity=Gravity.CENTER;setTextColor(fg)},LinearLayout.LayoutParams(0,dp(32),1f))}
      for(w in 0 until (offset+h.lengthOfMonth()+6)/7){val row=LinearLayout(this);root.addView(row);for(c in 0..6){val n=w*7+c-offset+1;row.addView(TextView(this).apply{gravity=Gravity.CENTER;setTextColor(fg);if(n in 1..h.lengthOfMonth()){val d=start.plusDays((n-1).toLong());text="${bn(n)}\n${bn(d.dayOfMonth)}";if(d==selected){background=rounded(accent);setTextColor(Color.WHITE)};setOnClickListener{selected=d;render()}}},LinearLayout.LayoutParams(0,dp(54),1f))}}
     };label("উপরে হিজরি, নিচে ইংরেজি দিন। গণনাভিত্তিক; স্থানীয় চাঁদ দেখার সঙ্গে পার্থক্য হতে পারে।",14f)
    }
    "Date Converter","বয়স গণনা" -> {label(page,24f);label("${selected}\n${regionalDate(selected)}\n${regionLabel()}\n${hijri(selected)}\nহিজরি: গণনাভিত্তিক, স্থানীয় চাঁদ দেখার সঙ্গে পার্থক্য হতে পারে।",18f);button("তারিখ নির্বাচন"){DatePickerDialogHelper()};if(page=="বয়স গণনা"){val today=LocalDate.now();label(if(selected.isAfter(today)) "ভবিষ্যতের জন্মতারিখ গ্রহণযোগ্য নয়" else java.time.Period.between(selected,today).let{"${bn(it.years)} বছর ${bn(it.months)} মাস ${bn(it.days)} দিন"},20f)}}
    "দিন গণনা" -> {label("দুটি তারিখের ব্যবধান",24f);label("শুরু: $rangeStart",18f);button("শুরুর তারিখ"){android.app.DatePickerDialog(this,{_,y,m,d->rangeStart=LocalDate.of(y,m+1,d);render()},rangeStart.year,rangeStart.monthValue-1,rangeStart.dayOfMonth).show()};label("শেষ: $selected",18f);button("শেষের তারিখ"){DatePickerDialogHelper()};val days=java.time.temporal.ChronoUnit.DAYS.between(rangeStart,selected);label("ব্যবধান: ${bn(kotlin.math.abs(days).toInt())} দিন (শুরুর দিন বাদে)",22f)}
    "রিমাইন্ডার" -> {
     label("ব্যক্তিগত ইভেন্ট ও রিমাইন্ডার",24f);label(dateText(selected),18f);button("তারিখ নির্বাচন"){DatePickerDialogHelper()}
     val edit=EditText(this).apply{hint="ইভেন্টের নাম";setSingleLine()};root.addView(edit)
     button("ইভেন্ট যোগ করুন"){val name=edit.text.toString().trim();if(name.isNotEmpty()){val key="event_$selected";val list=events(selected);list.put(name);prefs.edit().putString(key,list.toString()).apply();render()}}
     val list=events(selected);for(i in 0 until list.length()){label(list.getString(i),18f);button("মুছুন • ${list.getString(i)}"){android.app.AlertDialog.Builder(this).setMessage("ইভেন্টটি মুছে ফেলবেন?").setPositiveButton("হ্যাঁ"){_,_->list.remove(i);prefs.edit().putString("event_$selected",list.toString()).apply();render()}.setNegativeButton("না",null).show()}}
     label("আসন্ন ইভেন্ট",20f);val today=LocalDate.now();val dates=prefs.all.keys.filter{it.startsWith("event_")}.mapNotNull{runCatching{LocalDate.parse(it.removePrefix("event_"))}.getOrNull()}.filter{!it.isBefore(today)}.sorted();for(d in dates){val entries=events(d);if(entries.length()>0){label(dateText(d),16f).setOnClickListener{selected=d;render()};for(i in 0 until entries.length())label(entries.getString(i),15f)}};label("ইভেন্ট অফলাইনে সংরক্ষিত। সেটিংসে দৈনিক নোটিফিকেশন চালু করুন। বার্ষিক অপশন চালু করলে সব ইভেন্ট প্রতি বছর স্মরণ করাবে।",14f)
    }
    "ডায়েরি" -> {label("ব্যক্তিগত ডায়েরি • $selected",20f);button("তারিখ নির্বাচন"){DatePickerDialogHelper()};val edit=EditText(this).apply{setText(prefs.getString("diary_$selected",""));hint="নোট লিখুন";minLines=5};root.addView(edit);button("সংরক্ষণ"){prefs.edit().putString("diary_$selected",edit.text.toString()).apply();Toast.makeText(this,"সংরক্ষিত",Toast.LENGTH_SHORT).show()}}
    "সেটিংস" -> {label("সেটিংস",24f);label("নোটিফিকেশন",18f);button("দৈনিক নোটিফিকেশন: "+if(prefs.getBoolean("daily_notice",false)) "ON" else "OFF"){val enabled=!prefs.getBoolean("daily_notice",false);prefs.edit().putBoolean("daily_notice",enabled).apply();if(enabled && android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED) requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),42);ReminderReceiver.schedule(this);render()};button("বার্ষিক ইভেন্ট রিমাইন্ডার: "+if(prefs.getBoolean("annual_notice",false)) "ON" else "OFF"){prefs.edit().putBoolean("annual_notice",!prefs.getBoolean("annual_notice",false)).apply();render()};label("ক্যালেন্ডার",18f);button("অঞ্চল: "+if(prefs.getBoolean("west_bengal",true)) "পশ্চিমবঙ্গ" else "বাংলাদেশ"){prefs.edit().putBoolean("west_bengal",!prefs.getBoolean("west_bengal",true)).apply();render()};button("হিজরি সংশোধন: ${prefs.getInt("hijri_offset",0)} দিন"){val opts=arrayOf("-2","-1","0","+1","+2");android.app.AlertDialog.Builder(this).setTitle("হিজরি তারিখ সংশোধন").setSingleChoiceItems(opts,prefs.getInt("hijri_offset",0)+2){dialog,i->prefs.edit().putInt("hijri_offset",i-2).apply();dialog.dismiss();render()}.show()};val names=listOf("সবুজ","নীল","গোলাপি","কমলা","স্লেট","অলিভ","টিল","বেগুনি","ম্যাজেন্টা","চারকোল","বাদামি","রয়্যাল ব্লু");label("পছন্দের রং",18f);for(group in names.withIndex().toList().chunked(3)){val r=LinearLayout(this);root.addView(r);for((i,name) in group){r.addView(MaterialButton(this).apply{text=(if(prefs.getInt("color",0)==i) "✓ " else "")+name;setTextColor(Color.WHITE);setBackgroundTintList(android.content.res.ColorStateList.valueOf(palette[i]));setOnClickListener{prefs.edit().putInt("color",i).apply();render()}},LinearLayout.LayoutParams(0,dp(54),1f).apply{setMargins(dp(2),0,dp(2),0)})}};button("AMOLED Black: "+if(prefs.getBoolean("amoled",false)) "ON" else "OFF"){prefs.edit().putBoolean("amoled",!prefs.getBoolean("amoled",false)).apply();if(!dark) {prefs.edit().putInt("theme",AppCompatDelegate.MODE_NIGHT_YES).apply();AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)} else render()};button("ফন্টের ধরন"){val names=arrayOf("System","Sans Serif","Serif");android.app.AlertDialog.Builder(this).setItems(names){_,i->prefs.edit().putInt("font_style",i).apply();render()}.show()};button("Light / Dark"){val mode=if(dark)AppCompatDelegate.MODE_NIGHT_NO else AppCompatDelegate.MODE_NIGHT_YES;prefs.edit().putInt("theme",mode).apply();AppCompatDelegate.setDefaultNightMode(mode)};label("ডেটা ও ব্যাকআপ",18f);button("পঞ্জিকা আপডেট উৎস"){syncDialog()};button("স্বয়ংক্রিয় পঞ্জিকা আপডেট: "+if(prefs.getBoolean("auto_sync",false)) "ON" else "OFF"){prefs.edit().putBoolean("auto_sync",!prefs.getBoolean("auto_sync",false)).apply();DataSync.schedule(this);render()};label("সর্বশেষ Sync: "+(prefs.getString("sync_status","এখনও হয়নি") ?: ""),14f);button("ডায়েরি ও ইভেন্ট Backup"){backupOut.launch("MR-Calendar-backup.json")};button("Backup Restore"){backupIn.launch(arrayOf("application/json","text/plain"))};label("পশ্চিমবঙ্গের তথ্য যাচাইাধীন; বাংলাদেশ নাগরিক ক্যালেন্ডার আলাদাভাবে চিহ্নিত।",14f)}
    "About App" -> {root.addView(ImageView(this).apply{setImageResource(R.drawable.calendar_icon);scaleType=ImageView.ScaleType.FIT_CENTER},LinearLayout.LayoutParams(-1,dp(160)));label("MR Bangla Calendar v3.7.0\nDeveloped by MR VisionTech\nOffline • No Ads",20f).apply{gravity=Gravity.CENTER;background=rounded(if(dark)0xff25323b.toInt() else Color.WHITE)};label("বাংলা, ইংরেজি ও হিজরি ক্যালেন্ডার\nব্যক্তিগত ডায়েরি • রিমাইন্ডার • PDF",16f);label("তথ্যসূত্র: PAC ও AlAdhan\nপশ্চিমবঙ্গের পঞ্জিকা যাচাইাধীন।",14f)}
    else -> label("$page\nযাচাইকৃত তথ্য এখনও যুক্ত হয়নি।",20f)
   };return
  }
  button("বাংলা মাসভিত্তিক ক্যালেন্ডার"){banglaMonthAnchor=selected;page="বাংলা মাস";render()}
  val hero=label("আজ • ${bn(LocalDate.now().dayOfMonth)} ${months[LocalDate.now().monthValue-1]} ${bn(LocalDate.now().year)}\n${regionalDate(LocalDate.now())}\n${regionLabel()}",22f).apply {setTextColor(Color.WHITE);setPadding(dp(18),dp(20),dp(18),dp(20));background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(0xff087f68.toInt(),0xff4338ca.toInt())).apply{cornerRadius=dp(20).toFloat()}}
  val nav=LinearLayout(this);root.addView(nav);button("‹",nav){month=month.minusMonths(1);render()};button("${months[month.monthValue-1]} ${bn(month.year)}",nav){DatePickerDialogHelper()};button("›",nav){month=month.plusMonths(1);render()}
  val header=LinearLayout(this);root.addView(header);for(s in listOf("রবি","সোম","মঙ্গল","বুধ","বৃহঃ","শুক্র","শনি")){header.addView(TextView(this).apply{text=s;gravity=Gravity.CENTER;setTextColor(fg)},LinearLayout.LayoutParams(0,dp(32),1f))}
  val offset=month.atDay(1).dayOfWeek.value%7
  for(w in 0 until ((offset+month.lengthOfMonth()+6)/7)){val row=LinearLayout(this);root.addView(row);for(c in 0..6){val n=w*7+c-offset+1;val valid=n in 1..month.lengthOfMonth();val d=if(valid)month.atDay(n) else null;row.addView(TextView(this).apply{gravity=Gravity.CENTER;textSize=13f;setTextColor(if(c==0)0xffd34c55.toInt() else fg);if(d!=null){background=rounded(if(black) 0xff171717.toInt() else if(dark) 0xff25323b.toInt() else Color.WHITE,10);text="${bn(n)}\n${regionalDate(d).let{if(it=="তথ্য নেই") "—" else it.substringBefore(' ')}}"+(if(events(d).length()>0) " •" else "")+(if(specialDays(d).isNotEmpty()) " ★" else "");if(d==LocalDate.now() && d!=selected){background=rounded(if(dark)0xff35434a.toInt() else 0xffd6eee5.toInt(),12);setTypeface(null,android.graphics.Typeface.BOLD)};if(d==selected){background=GradientDrawable().apply{setColor(accent);cornerRadius=dp(18).toFloat()};setTextColor(Color.WHITE)};setOnClickListener{selected=d;render()}}},LinearLayout.LayoutParams(0,dp(52),1f).apply{setMargins(dp(2),dp(2),dp(2),dp(2))})}}
  label("নির্বাচিত দিন: ${bn(selected.dayOfMonth)} ${months[selected.monthValue-1]} ${bn(selected.year)}\n${regionalDate(selected)}\n${regionLabel()}",18f)
  label("★ উৎসব / বিশেষ দিন   • ইভেন্ট",12f)
  for((_,name) in specialDays(selected))label("★ $name",16f)
  button("আজকের তারিখ"){selected=LocalDate.now();month=YearMonth.from(selected);render()}
  button("নির্বাচিত দিনের পঞ্জিকা"){page="পঞ্জিকা";render()}
  button("পঞ্জিকা ডেটা Coverage"){coverageDialog()}
  button("নির্বাচিত দিনের ইভেন্ট"){page="রিমাইন্ডার";render()}
  button("নির্বাচিত দিনের ডায়েরি"){page="ডায়েরি";render()}
  button("মাসিক ক্যালেন্ডার PDF"){exportMonth=month;pdfOut.launch("MR-Calendar-$month.pdf")}
  button("নির্বাচিত তারিখ শেয়ার"){val intent=android.content.Intent(android.content.Intent.ACTION_SEND).apply{type="text/plain";putExtra(android.content.Intent.EXTRA_TEXT,"${dateText(selected)}\n${regionalDate(selected)}\n${regionLabel()}\n${hijri(selected)}")};startActivity(android.content.Intent.createChooser(intent,"তারিখ শেয়ার"))}
  
  button("থিম পরিবর্তন"){val mode=if(dark)AppCompatDelegate.MODE_NIGHT_NO else AppCompatDelegate.MODE_NIGHT_YES;prefs.edit().putInt("theme",mode).apply();AppCompatDelegate.setDefaultNightMode(mode)}
  label("MR VisionTech • v3.7.0\nOffline • No Ads",13f)
 }
 private fun coverageDialog(){
  val data=runCatching{org.json.JSONObject(prefs.getString("panjika_import","{}") ?: "{}")}.getOrElse{org.json.JSONObject()}
  val year=selected.year
  val report=StringBuilder("${bn(year)} সালের উপলব্ধ তথ্য\nPAC ও আমদানিকৃত তথ্য।\n\n")
  var total=0
  var full=0
  for(m in 1..12){
   val ym=YearMonth.of(year,m)
   var count=0
   for(n in 1..ym.lengthOfMonth()){
    val entry=localPanjika(ym.atDay(n)) ?: continue
    if(entry.optString("বাংলা তারিখ").isNotBlank()) count++
    if(listOf("বাংলা তারিখ","তিথি","নক্ষত্র","যোগ","করণ","উৎস").all{entry.optString(it).isNotBlank()}) full++
   }
   total+=count
   report.append("${months[m-1]}: ${bn(count)}/${bn(ym.lengthOfMonth())} দিন\n")
  }
  report.append("\nবাংলা তারিখ: ${bn(total)} দিন\nসম্পূর্ণ পঞ্জিকা ক্ষেত্র: ${bn(full)} দিন\nঅনুপস্থিত বাংলা তারিখ: ${bn(LocalDate.of(year,1,1).lengthOfYear()-total)} দিন")
  android.app.AlertDialog.Builder(this).setTitle("পঞ্জিকা ডেটা Coverage").setMessage(report.toString()).setPositiveButton("বন্ধ",null).show()
 }
 private fun specialDays(d:LocalDate):List<Pair<Int,String>> {
  val result=mutableListOf<Pair<Int,String>>()
  val fixed=when(d.monthValue to d.dayOfMonth){(1 to 26)->"প্রজাতন্ত্র দিবস";(8 to 15)->"স্বাধীনতা দিবস";(10 to 2)->"গান্ধী জয়ন্তী";else->""}
  if(fixed.isNotBlank())result.add(1 to fixed)
  val entry=localPanjika(d)
  for((kind,key) in listOf(2 to "উৎসব",3 to "ছুটি")){val value=entry?.optString(key).orEmpty();if(value.isNotBlank() && value!="—")result.add(kind to value)}
  return result
 }
 private fun upcomingDays(): List<Pair<LocalDate,String>> {
  val today=LocalDate.now()
  val data=runCatching{org.json.JSONObject(prefs.getString("panjika_import","{}") ?: "{}")}.getOrElse{org.json.JSONObject()}
  return (0L..366L).flatMap { offset ->
   val d=today.plusDays(offset)
   val fixed=when(d.monthValue to d.dayOfMonth){ (1 to 26)->"প্রজাতন্ত্র দিবস"; (8 to 15)->"স্বাধীনতা দিবস"; (10 to 2)->"গান্ধী জয়ন্তী"; else->"" }
   val entry=data.optJSONObject(d.toString())
   listOf(fixed,entry?.optString("উৎসব").orEmpty(),entry?.optString("ছুটি").orEmpty()).filter{it.isNotBlank()}.distinct().map{d to it}
  }.take(5)
 }
 private fun syncDialog(){
  val input=EditText(this).apply{hint="https://…/panjika.json";setSingleLine();setText(prefs.getString("panjika_url",""))}
  android.app.AlertDialog.Builder(this).setTitle("পঞ্জিকা JSON উৎস (HTTPS)").setView(input).setNegativeButton("বাতিল",null).setPositiveButton("আপডেট"){_,_->
   val url=input.text.toString().trim(); if(!url.startsWith("https://")){Toast.makeText(this,"HTTPS লিংক দিন",Toast.LENGTH_SHORT).show()}else{
    prefs.edit().putString("panjika_url",url).apply();DataSync.schedule(this)
    Thread{try{
     val conn=java.net.URL(url).openConnection() as javax.net.ssl.HttpsURLConnection
     val bytes=try{conn.connectTimeout=15000;conn.readTimeout=15000;conn.instanceFollowRedirects=false;require(conn.responseCode==200);conn.inputStream.use{stream->val out=java.io.ByteArrayOutputStream();val buf=ByteArray(8192);while(true){val n=stream.read(buf);if(n<0)break;require(out.size()+n<=2000000);out.write(buf,0,n)};out.toByteArray()}}finally{conn.disconnect()}
     val incoming=org.json.JSONObject(String(bytes,Charsets.UTF_8));require(incoming.length()>0)
     for(k in incoming.keys()){require(LocalDate.parse(k).toString()==k);val row=incoming.getJSONObject(k);require(row.optString("উৎস").isNotBlank());require(row.optString("বাংলা তারিখ").isNotBlank())}
     runOnUiThread{try{val merged=org.json.JSONObject(prefs.getString("panjika_import","{}") ?: "{}");for(k in incoming.keys())merged.put(k,incoming.getJSONObject(k));prefs.edit().putString("panjika_import",merged.toString()).apply();render();Toast.makeText(this,"তথ্য আপডেট হয়েছে; স্বাধীনভাবে যাচাই করা হয়নি",Toast.LENGTH_LONG).show()}catch(e:Exception){Toast.makeText(this,"আপডেট ব্যর্থ",Toast.LENGTH_LONG).show()}}
    }catch(e:Exception){runOnUiThread{Toast.makeText(this,"আপডেট ব্যর্থ; পুরোনো তথ্য অক্ষত",Toast.LENGTH_LONG).show()}}}.start()
   }
  }.show()
 }
 private fun localPanjika(d:LocalDate):org.json.JSONObject? = try {org.json.JSONObject(prefs.getString("panjika_import","{}") ?: "{}").optJSONObject(d.toString()) ?: BundledPanjika.entry(d)} catch(e:Exception){BundledPanjika.entry(d)}
 private val panjikaImport=registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.OpenDocument()){uri ->
  if(uri!=null){try{
   val bytes=contentResolver.openInputStream(uri)?.use{it.readBytes()} ?: error("Empty file")
   require(bytes.size<=2000000)
   val incoming=org.json.JSONObject(String(bytes,Charsets.UTF_8));val merged=org.json.JSONObject(prefs.getString("panjika_import","{}") ?: "{}")
   val keys=incoming.keys();while(keys.hasNext()){val k=keys.next();require(LocalDate.parse(k).toString()==k);val row=incoming.getJSONObject(k);require(row.optString("উৎস").isNotBlank());require(row.optString("বাংলা তারিখ").isNotBlank());merged.put(k,row)}
   prefs.edit().putString("panjika_import",merged.toString()).apply();Toast.makeText(this,"আমদানিকৃত তথ্য; উৎস নিজে যাচাই করুন",Toast.LENGTH_LONG).show();render()
  }catch(e:Exception){Toast.makeText(this,"JSON আমদানি ব্যর্থ",Toast.LENGTH_LONG).show()}}
 }
 private fun events(d:LocalDate):org.json.JSONArray = try { org.json.JSONArray(prefs.getString("event_$d","[]") ?: "[]") } catch(e:Exception){org.json.JSONArray()}
 private fun openSource(url:String){try{startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse(url)))}catch(e:Exception){Toast.makeText(this,"ব্রাউজার পাওয়া যায়নি",Toast.LENGTH_SHORT).show()}}
 private fun prayerKey(city:String,date:LocalDate,method:Int=prefs.getInt("prayer_method",1),school:Int=prefs.getInt("prayer_school",1)):String = if(method==1 && school==1) "prayer_${date}_${city}" else "prayer_${date}_${city}_${method}_${school}"
 private fun prayerSettings(){
  val methods=intArrayOf(1,2,3,4,5)
  val names=arrayOf("Karachi","ISNA","Muslim World League","Umm al-Qura","Egyptian")
  val panel=LinearLayout(this).apply{orientation=1;setPadding(dp(20),dp(12),dp(20),dp(12))}
  val method=android.widget.Spinner(this);method.adapter=android.widget.ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,names);method.setSelection(methods.indexOf(prefs.getInt("prayer_method",1)).coerceAtLeast(0));panel.addView(method)
  val school=android.widget.Spinner(this);school.adapter=android.widget.ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,arrayOf("Shafi / Standard","Hanafi"));school.setSelection(prefs.getInt("prayer_school",1).coerceIn(0,1));panel.addView(school)
  android.app.AlertDialog.Builder(this).setTitle("নামাজের সময় সেটিংস").setView(panel).setNegativeButton("বাতিল",null).setPositiveButton("সংরক্ষণ"){_,_->prefs.edit().putInt("prayer_method",methods[method.selectedItemPosition]).putInt("prayer_school",school.selectedItemPosition).apply();render()}.show()
 }
 private fun loadRamadan(city:String,start:LocalDate,count:Int,status:TextView){
  val method=prefs.getInt("prayer_method",1);val school=prefs.getInt("prayer_school",1)
  status.text="সময় সংগ্রহ হচ্ছে…"
  Thread {
   var saved=0
   try {
    val encoded=java.net.URLEncoder.encode(city,"UTF-8")
    val months=(0 until count).map{YearMonth.from(start.plusDays(it.toLong()))}.distinct()
    val pairs=listOf("Fajr" to "ফজর","Sunrise" to "সূর্যোদয়","Dhuhr" to "যোহর","Asr" to "আসর","Sunset" to "সূর্যাস্ত","Maghrib" to "মাগরিব","Isha" to "ইশা")
    for(m in months){
     val conn=java.net.URL("https://api.aladhan.com/v1/calendarByCity/${m.year}/${m.monthValue}?city=$encoded&country=India&method=$method&school=$school").openConnection() as java.net.HttpURLConnection
     try {
      conn.connectTimeout=15000;conn.readTimeout=15000
      val data=org.json.JSONObject(conn.inputStream.bufferedReader().use{it.readText()}).getJSONArray("data")
      val edit=prefs.edit();var batch=0
      for(i in 0 until data.length()){
       val item=data.getJSONObject(i);val d=LocalDate.parse(item.getJSONObject("date").getJSONObject("gregorian").getString("date"),java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy"))
       if(d.isBefore(start)|| !d.isBefore(start.plusDays(count.toLong())))continue
       val timings=item.getJSONObject("timings");val output="$city • ${dateText(d)}\n"+pairs.joinToString("\n"){(k,v)->"$v : "+timings.getString(k)}
       edit.putString(prayerKey(city,d,method,school),output);batch++
      }
      edit.apply();saved+=batch
     }finally{conn.disconnect()}
    }
   }catch(e:Exception){ }
   runOnUiThread{if(!isFinishing && !isDestroyed){Toast.makeText(this,"সংরক্ষিত: $saved / $count দিন",Toast.LENGTH_LONG).show();if(page=="রমজান ক্যালেন্ডার")render()}}
  }.start()
 }
 private fun loadPrayer(city:String,date:LocalDate,result:TextView){
  val method=prefs.getInt("prayer_method",1);val school=prefs.getInt("prayer_school",1);val key=prayerKey(city,date,method,school);result.text="সময় সংগ্রহ হচ্ছে…"
  Thread { var connection:java.net.HttpURLConnection?=null
   try { val encoded=java.net.URLEncoder.encode(city,"UTF-8");val formatted=date.format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy"));val url="https://api.aladhan.com/v1/timingsByCity/$formatted?city=$encoded&country=India&method=$method&school=$school";val conn=java.net.URL(url).openConnection() as java.net.HttpURLConnection;connection=conn;conn.connectTimeout=12000;conn.readTimeout=12000;val json=org.json.JSONObject(conn.inputStream.bufferedReader().use{it.readText()});val timings=json.getJSONObject("data").getJSONObject("timings");val pairs=listOf("Fajr" to "ফজর","Sunrise" to "সূর্যোদয়","Dhuhr" to "যোহর","Asr" to "আসর","Sunset" to "সূর্যাস্ত","Maghrib" to "মাগরিব","Isha" to "ইশা");val output="$city • ${dateText(date)}\n"+pairs.joinToString("\n"){(k,v)->"$v : "+timings.getString(k)};prefs.edit().putString(key,output).apply();runOnUiThread{result.text=output}
   }catch(e:Exception){runOnUiThread{result.text=prefs.getString(key,null)?.let{"সংরক্ষিত তথ্য\n$it"} ?: "সময় পাওয়া যায়নি। ইন্টারনেট ও শহরের নাম পরীক্ষা করুন।"}}finally{connection?.disconnect()}
  }.start()
 }
 private fun DatePickerDialogHelper(){android.app.DatePickerDialog(this,{_,y,m,d->selected=LocalDate.of(y,m+1,d);month=YearMonth.from(selected);render()},selected.year,selected.monthValue-1,selected.dayOfMonth).show()}
}
