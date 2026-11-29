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
 private val palette = intArrayOf(0xff087f68.toInt(),0xff3949ab.toInt(),0xff8e2470.toInt(),0xffad541c.toInt(),0xff455a64.toInt(),0xff55752b.toInt())
 private val accent get() = palette[prefs.getInt("color",0).coerceIn(0,5)]
 private fun hijri(d:LocalDate):String = try { java.time.chrono.HijrahDate.from(d).toString() } catch(e:Exception){ "তারিখ উপলব্ধ নয়" }
 private var month = YearMonth.now()
 private var selected = LocalDate.now()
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
 private fun render(){
  val dark = resources.configuration.uiMode and 48 == 32
  val fg=if(dark) Color.WHITE else Color.rgb(22,45,48)
  val root=LinearLayout(this).apply {orientation=1;setPadding(dp(16),dp(12),dp(16),dp(16));setBackgroundColor(if(dark)0xff121b24.toInt() else 0xffeff7f5.toInt())}
  val shell=LinearLayout(this).apply{orientation=1;fitsSystemWindows=true;setBackgroundColor(if(dark)0xff121b24.toInt() else 0xffeff7f5.toInt())}
  window.statusBarColor=accent; window.navigationBarColor=accent
  window.decorView.systemUiVisibility=0
  val scroll=ScrollView(this).apply {addView(root);isFillViewport=true};shell.addView(scroll,LinearLayout.LayoutParams(-1,0,1f));setContentView(shell)
  val bottom=LinearLayout(this);shell.addView(bottom)
  for(item in listOf("হোম","ক্যালেন্ডার","পঞ্জিকা","আরও")){bottom.addView(MaterialButton(this).apply{text=item;textSize=11f;setPadding(0,0,0,0);setBackgroundTintList(android.content.res.ColorStateList.valueOf(if(page==item)accent else 0xff546e7a.toInt()));setOnClickListener{page=item;render()}},LinearLayout.LayoutParams(0,dp(52),1f))}
  fun label(s:String,size:Float, parent:LinearLayout=root):TextView=TextView(this).apply{text=s;textSize=size;setTextColor(fg);setPadding(dp(6),dp(8),dp(6),dp(8));parent.addView(this)}
  fun button(s:String,parent:LinearLayout=root, action:()->Unit){parent.addView(MaterialButton(this).apply{text=s;setBackgroundTintList(android.content.res.ColorStateList.valueOf(accent));setOnClickListener{action()}},if(parent===root) LinearLayout.LayoutParams(-1,-2) else LinearLayout.LayoutParams(0,-2,1f))}
  val top=LinearLayout(this);root.addView(top);button("☰  MR Bangla Calendar",top){val items=arrayOf("হোম","ক্যালেন্ডার","পঞ্জিকা","হিজরি","Date Converter","বয়স গণনা","ডায়েরি","উৎসব ও ছুটি","নামাজের সময়","সেটিংস","About App");android.app.AlertDialog.Builder(this).setItems(items){_,i->page=items[i];render()}.show()}
  if(page!="ক্যালেন্ডার"){
   when(page){
    "হোম","আরও" -> {
     if(page=="হোম") label("আজ • ${LocalDate.now()}\n${bangla(LocalDate.now())} (বাংলাদেশ)\n${hijri(LocalDate.now())}",22f).apply{setTextColor(Color.WHITE);background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(accent,0xff4338ca.toInt())).apply{cornerRadius=dp(20).toFloat()};setPadding(dp(20),dp(24),dp(20),dp(24))}
     val items=listOf("ক্যালেন্ডার","পঞ্জিকা","হিজরি","Date Converter","বয়স গণনা","ডায়েরি","উৎসব ও ছুটি","নামাজের সময়","সেটিংস","About App")
     for(pair in items.chunked(2)){val r=LinearLayout(this);root.addView(r);for(item in pair)button(item,r){page=item;render()}}
    }
    "পঞ্জিকা" -> label("পশ্চিমবঙ্গের পঞ্জিকা\nযাচাইকৃত তিথি, নক্ষত্র ও বাংলা তারিখ এখনও যুক্ত হয়নি।",20f)
    "হিজরি","Date Converter","বয়স গণনা" -> {label(page,24f);label("${selected}\n${bangla(selected)} (বাংলাদেশ)\n${hijri(selected)}\nহিজরি: গণনাভিত্তিক, স্থানীয় চাঁদ দেখার সঙ্গে পার্থক্য হতে পারে।",18f);button("তারিখ নির্বাচন"){DatePickerDialogHelper()};if(page=="বয়স গণনা"){val today=LocalDate.now();label(if(selected.isAfter(today)) "ভবিষ্যতের জন্মতারিখ গ্রহণযোগ্য নয়" else java.time.Period.between(selected,today).let{"${bn(it.years)} বছর ${bn(it.months)} মাস ${bn(it.days)} দিন"},20f)}}
    "ডায়েরি" -> {label("ব্যক্তিগত ডায়েরি • $selected",20f);button("তারিখ নির্বাচন"){DatePickerDialogHelper()};val edit=EditText(this).apply{setText(prefs.getString("diary_$selected",""));hint="নোট লিখুন";minLines=5};root.addView(edit);button("সংরক্ষণ"){prefs.edit().putString("diary_$selected",edit.text.toString()).apply();Toast.makeText(this,"সংরক্ষিত",Toast.LENGTH_SHORT).show()}}
    "সেটিংস" -> {label("থিম ও রং",24f);for((i,name) in listOf("সবুজ","নীল","গোলাপি","কমলা","স্লেট","অলিভ").withIndex())button(name){prefs.edit().putInt("color",i).apply();render()};button("Light / Dark"){val mode=if(dark)AppCompatDelegate.MODE_NIGHT_NO else AppCompatDelegate.MODE_NIGHT_YES;prefs.edit().putInt("theme",mode).apply();AppCompatDelegate.setDefaultNightMode(mode)};label("পশ্চিমবঙ্গের তথ্য যাচাইাধীন; বাংলাদেশ নাগরিক ক্যালেন্ডার আলাদাভাবে চিহ্নিত।",14f)}
    "About App" -> {root.addView(ImageView(this).apply{setImageResource(R.drawable.calendar_icon);scaleType=ImageView.ScaleType.FIT_CENTER},LinearLayout.LayoutParams(-1,dp(160)));label("MR Bangla Calendar v1.1.0\nDeveloped by MR VisionTech\nOffline • No Ads",20f)}
    else -> label("$page\nযাচাইকৃত তথ্য এখনও যুক্ত হয়নি।",20f)
   };return
  }
  val hero=label("আজ • ${bn(LocalDate.now().dayOfMonth)} ${months[LocalDate.now().monthValue-1]} ${bn(LocalDate.now().year)}\n${bangla(LocalDate.now())}\nবাংলাদেশ নাগরিক ক্যালেন্ডার",22f).apply {setTextColor(Color.WHITE);setPadding(dp(18),dp(20),dp(18),dp(20));background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(0xff087f68.toInt(),0xff4338ca.toInt())).apply{cornerRadius=dp(20).toFloat()}}
  val nav=LinearLayout(this);root.addView(nav);button("‹",nav){month=month.minusMonths(1);render()};button("${months[month.monthValue-1]} ${bn(month.year)}",nav){DatePickerDialogHelper()};button("›",nav){month=month.plusMonths(1);render()}
  val header=LinearLayout(this);root.addView(header);for(s in listOf("রবি","সোম","মঙ্গল","বুধ","বৃহঃ","শুক্র","শনি")){header.addView(TextView(this).apply{text=s;gravity=Gravity.CENTER;setTextColor(fg)},LinearLayout.LayoutParams(0,dp(32),1f))}
  val offset=month.atDay(1).dayOfWeek.value%7
  for(w in 0 until ((offset+month.lengthOfMonth()+6)/7)){val row=LinearLayout(this);root.addView(row);for(c in 0..6){val n=w*7+c-offset+1;val valid=n in 1..month.lengthOfMonth();val d=if(valid)month.atDay(n) else null;row.addView(TextView(this).apply{gravity=Gravity.CENTER;textSize=13f;setTextColor(if(c==0)0xffd34c55.toInt() else fg);if(d!=null){text="${bn(n)}\n${bangla(d).substringBefore(' ')}";if(d==selected){background=GradientDrawable().apply{setColor(accent);cornerRadius=dp(18).toFloat()};setTextColor(Color.WHITE)};setOnClickListener{selected=d;render()}}},LinearLayout.LayoutParams(0,dp(54),1f))}}
  label("নির্বাচিত দিন: ${bn(selected.dayOfMonth)} ${months[selected.monthValue-1]} ${bn(selected.year)}\n${bangla(selected)} (বাংলাদেশ)",18f)
  label("পশ্চিমবঙ্গের পঞ্জিকা: যাচাইকৃত তথ্য এখনও যুক্ত হয়নি।",14f)
  button("আজকের দিন"){selected=LocalDate.now();month=YearMonth.from(selected);render()}
  button("থিম পরিবর্তন"){val mode=if(dark)AppCompatDelegate.MODE_NIGHT_NO else AppCompatDelegate.MODE_NIGHT_YES;prefs.edit().putInt("theme",mode).apply();AppCompatDelegate.setDefaultNightMode(mode)}
  label("MR VisionTech • v1.1.0\nOffline • No Ads",13f)
 }
 private fun DatePickerDialogHelper(){android.app.DatePickerDialog(this,{_,y,m,d->selected=LocalDate.of(y,m+1,d);month=YearMonth.from(selected);render()},month.year,month.monthValue-1,1).show()}
}
