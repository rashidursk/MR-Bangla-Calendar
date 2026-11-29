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
  val root=LinearLayout(this).apply {orientation=1;setPadding(dp(16),dp(36),dp(16),dp(24));setBackgroundColor(if(dark)0xff121b24.toInt() else 0xffeff7f5.toInt())}
  val scroll=ScrollView(this).apply {addView(root);isFillViewport=true};setContentView(scroll)
  fun label(s:String,size:Float, parent:LinearLayout=root):TextView=TextView(this).apply{text=s;textSize=size;setTextColor(fg);setPadding(dp(6),dp(8),dp(6),dp(8));parent.addView(this)}
  fun button(s:String,parent:LinearLayout=root, action:()->Unit){parent.addView(MaterialButton(this).apply{text=s;setOnClickListener{action()}},if(parent===root) LinearLayout.LayoutParams(-1,-2) else LinearLayout.LayoutParams(0,-2,1f))}
  label("MR Bangla Calendar",24f)
  val hero=label("আজ • ${bn(LocalDate.now().dayOfMonth)} ${months[LocalDate.now().monthValue-1]} ${bn(LocalDate.now().year)}\n${bangla(LocalDate.now())}\nবাংলাদেশ নাগরিক ক্যালেন্ডার",22f).apply {setTextColor(Color.WHITE);setPadding(dp(18),dp(20),dp(18),dp(20));background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(0xff087f68.toInt(),0xff4338ca.toInt())).apply{cornerRadius=dp(20).toFloat()}}
  val nav=LinearLayout(this);root.addView(nav);button("‹",nav){month=month.minusMonths(1);render()};button("${months[month.monthValue-1]} ${bn(month.year)}",nav){DatePickerDialogHelper()};button("›",nav){month=month.plusMonths(1);render()}
  val header=LinearLayout(this);root.addView(header);for(s in listOf("রবি","সোম","মঙ্গল","বুধ","বৃহঃ","শুক্র","শনি")){header.addView(TextView(this).apply{text=s;gravity=Gravity.CENTER;setTextColor(fg)},LinearLayout.LayoutParams(0,dp(32),1f))}
  val offset=month.atDay(1).dayOfWeek.value%7
  for(w in 0..5){val row=LinearLayout(this);root.addView(row);for(c in 0..6){val n=w*7+c-offset+1;val valid=n in 1..month.lengthOfMonth();val d=if(valid)month.atDay(n) else null;row.addView(TextView(this).apply{gravity=Gravity.CENTER;textSize=13f;setTextColor(if(c==0)0xffd34c55.toInt() else fg);if(d!=null){text="${bn(n)}\n${bangla(d).substringBefore(' ')}";if(d==selected){setBackgroundColor(0xff087f68.toInt());setTextColor(Color.WHITE)};setOnClickListener{selected=d;render()}}},LinearLayout.LayoutParams(0,dp(54),1f))}}
  label("নির্বাচিত দিন: ${bn(selected.dayOfMonth)} ${months[selected.monthValue-1]} ${bn(selected.year)}\n${bangla(selected)} (বাংলাদেশ)",18f)
  label("পশ্চিমবঙ্গের পঞ্জিকা: যাচাইকৃত তথ্য এখনও যুক্ত হয়নি।",14f)
  button("আজকের দিন"){selected=LocalDate.now();month=YearMonth.from(selected);render()}
  button("থিম পরিবর্তন"){val mode=if(dark)AppCompatDelegate.MODE_NIGHT_NO else AppCompatDelegate.MODE_NIGHT_YES;prefs.edit().putInt("theme",mode).apply();AppCompatDelegate.setDefaultNightMode(mode)}
  label("MR VisionTech • v1.0.0\nOffline • No Ads",13f)
 }
 private fun DatePickerDialogHelper(){android.app.DatePickerDialog(this,{_,y,m,d->selected=LocalDate.of(y,m+1,d);month=YearMonth.from(selected);render()},month.year,month.monthValue-1,1).show()}
}
