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
 private var page = "হোম"
 private val palette = intArrayOf(0xff087f68.toInt(),0xff3949ab.toInt(),0xff8e2470.toInt(),0xffad541c.toInt(),0xff455a64.toInt(),0xff55752b.toInt(),0xff006064.toInt(),0xff512da8.toInt(),0xffad1457.toInt(),0xff37474f.toInt(),0xff795548.toInt(),0xff1565c0.toInt())
 private val accent get() = palette[prefs.getInt("color",0).coerceIn(0,palette.lastIndex)]
 private fun hijri(d:LocalDate):String = try { java.time.chrono.HijrahDate.from(d.plusDays(prefs.getInt("hijri_offset",0).toLong())).let { h -> val names=listOf("মহরম","সফর","রবিউল আউয়াল","রবিউস সানি","জমাদিউল আউয়াল","জমাদিউস সানি","রজব","শাবান","রমজান","শাওয়াল","জিলকদ","জিলহজ"); "${bn(h.get(java.time.temporal.ChronoField.DAY_OF_MONTH))} ${names[h.get(java.time.temporal.ChronoField.MONTH_OF_YEAR)-1]} ${bn(h.get(java.time.temporal.ChronoField.YEAR))} হিজরি" } } catch(e:Exception){ "তারিখ উপলব্ধ নয়" }
 private var month = YearMonth.now()
 private var selected = LocalDate.now()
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
 private fun bangla(d:LocalDate):String {
  val startYear = if(d.isBefore(LocalDate.of(d.year,4,14))) d.year-1 else d.year
  var days = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.of(startYear,4,14),d).toInt()
  val lengths = listOf(31,31,31,31,31,31,30,30,30,30,if(java.time.Year.isLeap((startYear+1).toLong()))30 else 29,30)
  var m=0; while(m<11 && days>=lengths[m]) {days-=lengths[m];m++}
  return "${bn(days+1)} ${bnMonths[m]} ${bn(startYear-593)}"
 }
 override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); AppCompatDelegate.setDefaultNightMode(prefs.getInt("theme",AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)); render() }
 private fun dp(n:Int)=(n*resources.displayMetrics.density).toInt()
 private fun dateText(d:LocalDate) = "${bn(d.dayOfMonth)} ${months[d.monthValue-1]} ${bn(d.year)}"
 private fun rounded(c:Int,r:Int=16)=GradientDrawable().apply{setColor(c);cornerRadius=dp(r).toFloat()}
 private fun render(){
  val dark = resources.configuration.uiMode and 48 == 32
  val black = dark && prefs.getBoolean("amoled",false)
  val fg=if(dark) Color.WHITE else Color.rgb(22,45,48)
  val root=LinearLayout(this).apply {orientation=1;setPadding(dp(16),dp(12),dp(16),dp(16));setBackgroundColor(if(black)Color.BLACK else if(dark)0xff121b24.toInt() else 0xffeff7f5.toInt())}
  val shell=LinearLayout(this).apply{orientation=1;setBackgroundColor(if(black)Color.BLACK else if(dark)0xff121b24.toInt() else 0xffeff7f5.toInt())}
  window.statusBarColor=Color.TRANSPARENT; window.navigationBarColor=Color.TRANSPARENT
  androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window,false)
  androidx.core.view.WindowCompat.getInsetsController(window,window.decorView).apply {isAppearanceLightStatusBars=!dark;isAppearanceLightNavigationBars=!dark}
  val scroll=ScrollView(this).apply {addView(root);isFillViewport=true};shell.addView(scroll,LinearLayout.LayoutParams(-1,0,1f));setContentView(shell)
  androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(shell){v,insets->val bars=insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars() or androidx.core.view.WindowInsetsCompat.Type.displayCutout());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);insets};androidx.core.view.ViewCompat.requestApplyInsets(shell)
  val bottom=LinearLayout(this);shell.addView(bottom)
  val navItems=listOf("হোম" to "⌂","ক্যালেন্ডার" to "▦","পঞ্জিকা" to "▤","আরও" to "⋯")
  for((item,symbol) in navItems){bottom.addView(LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;contentDescription=item;val active=page==item;addView(TextView(this@MainActivity).apply{text=symbol;textSize=24f;gravity=Gravity.CENTER;setTextColor(if(active)accent else fg);if(active)background=rounded(if(dark)0xff35434a.toInt() else 0xffd6eee5.toInt(),20)},LinearLayout.LayoutParams(dp(56),dp(32)));addView(TextView(this@MainActivity).apply{text=item;textSize=11f;gravity=Gravity.CENTER;setTextColor(fg)});setOnClickListener{page=item;render()}},LinearLayout.LayoutParams(0,dp(68),1f))}
  fun label(s:String,size:Float, parent:LinearLayout=root):TextView=TextView(this).apply{text=s;textSize=size;typeface=android.graphics.Typeface.create(listOf("sans-serif","sans-serif","serif")[prefs.getInt("font_style",0).coerceIn(0,2)],0);setTextColor(fg);setPadding(dp(6),dp(8),dp(6),dp(8));parent.addView(this)}
  fun button(s:String,parent:LinearLayout=root, action:()->Unit){parent.addView(MaterialButton(this).apply{text=s;setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));setOnClickListener{action()}},if(parent===root) LinearLayout.LayoutParams(-1,-2) else LinearLayout.LayoutParams(0,-2,1f))}
  val top=LinearLayout(this);root.addView(top);button("☰  MR Bangla Calendar",top){val items=arrayOf("হোম","ক্যালেন্ডার","পঞ্জিকা","হিজরি","Date Converter","বয়স গণনা","দিন গণনা","ডায়েরি","রিমাইন্ডার","উৎসব ও ছুটি","নামাজের সময়","সেটিংস","About App");val dialog=android.app.Dialog(this);val menu=LinearLayout(this).apply{orientation=1;setPadding(dp(16),dp(24),dp(16),dp(24));setBackgroundColor(if(dark)0xff25323b.toInt() else Color.WHITE)};label("MR Bangla Calendar",22f,menu);for(item in items){label(item,18f,menu).setOnClickListener{dialog.dismiss();page=item;render()}};dialog.setContentView(ScrollView(this).apply{addView(menu)});dialog.show();dialog.window?.apply{setBackgroundDrawableResource(android.R.color.transparent);setLayout((resources.displayMetrics.widthPixels*0.82).toInt(),-1);setGravity(Gravity.START or Gravity.TOP)}}
  if(page!="ক্যালেন্ডার"){
   when(page){
    "হোম","আরও" -> {
     if(page=="হোম") label("আজ • ${dateText(LocalDate.now())}\n${bangla(LocalDate.now())} (বাংলাদেশ)\n${hijri(LocalDate.now())}",22f).apply{setTextColor(Color.WHITE);background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(accent,0xff4338ca.toInt())).apply{cornerRadius=dp(20).toFloat()};setPadding(dp(20),dp(24),dp(20),dp(24))}
     val items=listOf("ক্যালেন্ডার","পঞ্জিকা","হিজরি","Date Converter","বয়স গণনা","দিন গণনা","ডায়েরি","রিমাইন্ডার","উৎসব ও ছুটি","নামাজের সময়","সেটিংস","About App")
     label("প্রয়োজনীয় পরিষেবা",19f)
     val symbols=listOf("▦","▤","☾","⇄","⌛","✎","✦","♧","◷","◴","⚙","ⓘ")
     for(group in items.withIndex().toList().chunked(3)){val r=LinearLayout(this);root.addView(r);for((i,item) in group){val color=palette[i%palette.size];r.addView(LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;setPadding(dp(4),dp(10),dp(4),dp(10));background=rounded(if(dark)0xff25323b.toInt() else Color.WHITE);contentDescription=item;addView(TextView(this@MainActivity).apply{text=symbols[i];textSize=25f;gravity=Gravity.CENTER;setTextColor(Color.WHITE);background=rounded(color,14)},LinearLayout.LayoutParams(dp(44),dp(44)));addView(TextView(this@MainActivity).apply{text=item;textSize=12f;gravity=Gravity.CENTER;setTextColor(fg);setPadding(0,dp(6),0,0)});setOnClickListener{page=item;render()}},LinearLayout.LayoutParams(0,dp(105),1f).apply{setMargins(dp(4),dp(4),dp(4),dp(4))})};repeat(3-group.size){r.addView(android.view.View(this),LinearLayout.LayoutParams(0,1,1f))}}

    }
    "পঞ্জিকা" -> {label("পশ্চিমবঙ্গের পঞ্জিকা",24f);label(dateText(selected),18f);button("তারিখ নির্বাচন"){DatePickerDialogHelper()};label("যাচাইকৃত স্থানীয় বাংলা তারিখ ও তিথির ডেটাবেস এখনও নেই। সরকারি রাষ্ট্রীয় পঞ্চাঙ্গ দেখুন।",16f);button("সরকারি পঞ্চাঙ্গ • PAC"){openSource("https://packolkata.imd.gov.in/")}}
    "উৎসব ও ছুটি" -> {label("জাতীয় দিবস • ${bn(selected.year)}",24f);for((m,d,name) in listOf(Triple(1,26,"প্রজাতন্ত্র দিবস"),Triple(8,15,"স্বাধীনতা দিবস"),Triple(10,2,"গান্ধী জয়ন্তী"))){label("${dateText(LocalDate.of(selected.year,m,d))} • $name",18f)};button("বছর নির্বাচন"){DatePickerDialogHelper()};label("এটি সম্পূর্ণ সরকারি ছুটির তালিকা নয়। পরিবর্তনশীল উৎসবের তারিখ এখনও যাচাই করা হয়নি।",15f);button("পশ্চিমবঙ্গ সরকারের ছুটির তালিকা"){openSource("https://par.wb.gov.in/")}}
    "নামাজের সময়" -> {label("নামাজের সময়",24f);label(dateText(selected),18f);button("তারিখ নির্বাচন"){DatePickerDialogHelper()};val city=EditText(this).apply{hint="City (English)";setSingleLine();setText(prefs.getString("prayer_city","Kolkata"))};root.addView(city);val result=label(prefs.getString("prayer_${selected}_${city.text}","শহর নির্বাচন করে সময় সংগ্রহ করুন।") ?: "",18f);button("সময় সংগ্রহ / আপডেট"){val name=city.text.toString().trim();if(name.isNotEmpty()){prefs.edit().putString("prayer_city",name).apply();loadPrayer(name,selected,result)}};label("AlAdhan • Karachi method, Hanafi Asr। স্থানীয় মসজিদের সময়ের সঙ্গে পার্থক্য হতে পারে। সংরক্ষিত সময় অফলাইনে দেখা যায়।",14f)}
    "হিজরি","Date Converter","বয়স গণনা" -> {label(page,24f);label("${selected}\n${bangla(selected)} (বাংলাদেশ)\n${hijri(selected)}\nহিজরি: গণনাভিত্তিক, স্থানীয় চাঁদ দেখার সঙ্গে পার্থক্য হতে পারে।",18f);button("তারিখ নির্বাচন"){DatePickerDialogHelper()};if(page=="বয়স গণনা"){val today=LocalDate.now();label(if(selected.isAfter(today)) "ভবিষ্যতের জন্মতারিখ গ্রহণযোগ্য নয়" else java.time.Period.between(selected,today).let{"${bn(it.years)} বছর ${bn(it.months)} মাস ${bn(it.days)} দিন"},20f)}}
    "দিন গণনা" -> {label("দুটি তারিখের ব্যবধান",24f);label("শুরু: $rangeStart",18f);button("শুরুর তারিখ"){android.app.DatePickerDialog(this,{_,y,m,d->rangeStart=LocalDate.of(y,m+1,d);render()},rangeStart.year,rangeStart.monthValue-1,rangeStart.dayOfMonth).show()};label("শেষ: $selected",18f);button("শেষের তারিখ"){DatePickerDialogHelper()};val days=java.time.temporal.ChronoUnit.DAYS.between(rangeStart,selected);label("ব্যবধান: ${bn(kotlin.math.abs(days).toInt())} দিন (শুরুর দিন বাদে)",22f)}
    "রিমাইন্ডার" -> {
     label("ব্যক্তিগত ইভেন্ট ও রিমাইন্ডার",24f);label(dateText(selected),18f);button("তারিখ নির্বাচন"){DatePickerDialogHelper()}
     val edit=EditText(this).apply{hint="ইভেন্টের নাম";setSingleLine()};root.addView(edit)
     button("ইভেন্ট যোগ করুন"){val name=edit.text.toString().trim();if(name.isNotEmpty()){val key="event_$selected";val list=events(selected);list.put(name);prefs.edit().putString(key,list.toString()).apply();render()}}
     val list=events(selected);for(i in 0 until list.length()){label(list.getString(i),18f);button("মুছুন • ${list.getString(i)}"){android.app.AlertDialog.Builder(this).setMessage("ইভেন্টটি মুছে ফেলবেন?").setPositiveButton("হ্যাঁ"){_,_->list.remove(i);prefs.edit().putString("event_$selected",list.toString()).apply();render()}.setNegativeButton("না",null).show()}}
     label("আসন্ন ইভেন্ট",20f);val today=LocalDate.now();val dates=prefs.all.keys.filter{it.startsWith("event_")}.mapNotNull{runCatching{LocalDate.parse(it.removePrefix("event_"))}.getOrNull()}.filter{!it.isBefore(today)}.sorted();for(d in dates){val entries=events(d);if(entries.length()>0){label(dateText(d),16f).setOnClickListener{selected=d;render()};for(i in 0 until entries.length())label(entries.getString(i),15f)}};label("ইভেন্ট অফলাইনে সংরক্ষিত। নির্ধারিত সময়ে স্বয়ংক্রিয় নোটিফিকেশন এখনও নেই।",14f)
    }
    "ডায়েরি" -> {label("ব্যক্তিগত ডায়েরি • $selected",20f);button("তারিখ নির্বাচন"){DatePickerDialogHelper()};val edit=EditText(this).apply{setText(prefs.getString("diary_$selected",""));hint="নোট লিখুন";minLines=5};root.addView(edit);button("সংরক্ষণ"){prefs.edit().putString("diary_$selected",edit.text.toString()).apply();Toast.makeText(this,"সংরক্ষিত",Toast.LENGTH_SHORT).show()}}
    "সেটিংস" -> {label("থিম ও রং",24f);button("হিজরি সংশোধন: ${prefs.getInt("hijri_offset",0)} দিন"){val opts=arrayOf("-2","-1","0","+1","+2");android.app.AlertDialog.Builder(this).setTitle("হিজরি তারিখ সংশোধন").setSingleChoiceItems(opts,prefs.getInt("hijri_offset",0)+2){dialog,i->prefs.edit().putInt("hijri_offset",i-2).apply();dialog.dismiss();render()}.show()};for((i,name) in listOf("সবুজ","নীল","গোলাপি","কমলা","স্লেট","অলিভ","টিল","বেগুনি","ম্যাজেন্টা","চারকোল","বাদামি","রয়্যাল ব্লু").withIndex())button(name){prefs.edit().putInt("color",i).apply();render()};button("AMOLED Black: "+if(prefs.getBoolean("amoled",false)) "ON" else "OFF"){prefs.edit().putBoolean("amoled",!prefs.getBoolean("amoled",false)).apply();if(!dark) {prefs.edit().putInt("theme",AppCompatDelegate.MODE_NIGHT_YES).apply();AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)} else render()};button("ফন্টের ধরন"){val names=arrayOf("System","Sans Serif","Serif");android.app.AlertDialog.Builder(this).setItems(names){_,i->prefs.edit().putInt("font_style",i).apply();render()}.show()};button("Light / Dark"){val mode=if(dark)AppCompatDelegate.MODE_NIGHT_NO else AppCompatDelegate.MODE_NIGHT_YES;prefs.edit().putInt("theme",mode).apply();AppCompatDelegate.setDefaultNightMode(mode)};label("পশ্চিমবঙ্গের তথ্য যাচাইাধীন; বাংলাদেশ নাগরিক ক্যালেন্ডার আলাদাভাবে চিহ্নিত।",14f)}
    "About App" -> {root.addView(ImageView(this).apply{setImageResource(R.drawable.calendar_icon);scaleType=ImageView.ScaleType.FIT_CENTER},LinearLayout.LayoutParams(-1,dp(160)));label("MR Bangla Calendar v1.8.0\nDeveloped by MR VisionTech\nOffline • No Ads",20f).apply{gravity=Gravity.CENTER;background=rounded(if(dark)0xff25323b.toInt() else Color.WHITE)}}
    else -> label("$page\nযাচাইকৃত তথ্য এখনও যুক্ত হয়নি।",20f)
   };return
  }
  val hero=label("আজ • ${bn(LocalDate.now().dayOfMonth)} ${months[LocalDate.now().monthValue-1]} ${bn(LocalDate.now().year)}\n${bangla(LocalDate.now())}\nবাংলাদেশ নাগরিক ক্যালেন্ডার",22f).apply {setTextColor(Color.WHITE);setPadding(dp(18),dp(20),dp(18),dp(20));background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(0xff087f68.toInt(),0xff4338ca.toInt())).apply{cornerRadius=dp(20).toFloat()}}
  val nav=LinearLayout(this);root.addView(nav);button("‹",nav){month=month.minusMonths(1);render()};button("${months[month.monthValue-1]} ${bn(month.year)}",nav){DatePickerDialogHelper()};button("›",nav){month=month.plusMonths(1);render()}
  val header=LinearLayout(this);root.addView(header);for(s in listOf("রবি","সোম","মঙ্গল","বুধ","বৃহঃ","শুক্র","শনি")){header.addView(TextView(this).apply{text=s;gravity=Gravity.CENTER;setTextColor(fg)},LinearLayout.LayoutParams(0,dp(32),1f))}
  val offset=month.atDay(1).dayOfWeek.value%7
  for(w in 0 until ((offset+month.lengthOfMonth()+6)/7)){val row=LinearLayout(this);root.addView(row);for(c in 0..6){val n=w*7+c-offset+1;val valid=n in 1..month.lengthOfMonth();val d=if(valid)month.atDay(n) else null;row.addView(TextView(this).apply{gravity=Gravity.CENTER;textSize=13f;setTextColor(if(c==0)0xffd34c55.toInt() else fg);if(d!=null){text="${bn(n)}\n${bangla(d).substringBefore(' ')}"+(if(events(d).length()>0) " •" else "");if(d==selected){background=GradientDrawable().apply{setColor(accent);cornerRadius=dp(18).toFloat()};setTextColor(Color.WHITE)};setOnClickListener{selected=d;render()}}},LinearLayout.LayoutParams(0,dp(46),1f))}}
  label("নির্বাচিত দিন: ${bn(selected.dayOfMonth)} ${months[selected.monthValue-1]} ${bn(selected.year)}\n${bangla(selected)} (বাংলাদেশ)",18f)
  label("পশ্চিমবঙ্গের পঞ্জিকা: যাচাইকৃত তথ্য এখনও যুক্ত হয়নি।",14f)
  button("নির্বাচিত দিনের ইভেন্ট"){page="রিমাইন্ডার";render()}
  button("নির্বাচিত দিনের ডায়েরি"){page="ডায়েরি";render()}
  button("আজকের দিন"){selected=LocalDate.now();month=YearMonth.from(selected);render()}
  button("থিম পরিবর্তন"){val mode=if(dark)AppCompatDelegate.MODE_NIGHT_NO else AppCompatDelegate.MODE_NIGHT_YES;prefs.edit().putInt("theme",mode).apply();AppCompatDelegate.setDefaultNightMode(mode)}
  label("MR VisionTech • v1.8.0\nOffline • No Ads",13f)
 }
 private fun events(d:LocalDate):org.json.JSONArray = try { org.json.JSONArray(prefs.getString("event_$d","[]") ?: "[]") } catch(e:Exception){org.json.JSONArray()}
 private fun openSource(url:String){try{startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,android.net.Uri.parse(url)))}catch(e:Exception){Toast.makeText(this,"ব্রাউজার পাওয়া যায়নি",Toast.LENGTH_SHORT).show()}}
 private fun loadPrayer(city:String,date:LocalDate,result:TextView){
  val key="prayer_${date}_${city}";result.text="সময় সংগ্রহ হচ্ছে…"
  Thread { var connection:java.net.HttpURLConnection?=null
   try { val encoded=java.net.URLEncoder.encode(city,"UTF-8");val formatted=date.format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy"));val url="https://api.aladhan.com/v1/timingsByCity/$formatted?city=$encoded&country=India&method=1&school=1";val conn=java.net.URL(url).openConnection() as java.net.HttpURLConnection;connection=conn;conn.connectTimeout=12000;conn.readTimeout=12000;val json=org.json.JSONObject(conn.inputStream.bufferedReader().use{it.readText()});val timings=json.getJSONObject("data").getJSONObject("timings");val pairs=listOf("Fajr" to "ফজর","Sunrise" to "সূর্যোদয়","Dhuhr" to "যোহর","Asr" to "আসর","Sunset" to "সূর্যাস্ত","Maghrib" to "মাগরিব","Isha" to "ইশা");val output="$city • ${dateText(date)}\n"+pairs.joinToString("\n"){(k,v)->"$v : "+timings.getString(k)};prefs.edit().putString(key,output).apply();runOnUiThread{result.text=output}
   }catch(e:Exception){runOnUiThread{result.text=prefs.getString(key,null)?.let{"সংরক্ষিত তথ্য\n$it"} ?: "সময় পাওয়া যায়নি। ইন্টারনেট ও শহরের নাম পরীক্ষা করুন।"}}finally{connection?.disconnect()}
  }.start()
 }
 private fun DatePickerDialogHelper(){android.app.DatePickerDialog(this,{_,y,m,d->selected=LocalDate.of(y,m+1,d);month=YearMonth.from(selected);render()},selected.year,selected.monthValue-1,selected.dayOfMonth).show()}
}
