package com.mrvisiontech.banglacalendar

import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.text.StaticLayout
import android.text.TextPaint

/** Single-page A4 calendar. All date and event data come from the same on-screen calculation. */
object HijriPdfTable {
 fun accepts(report:String)=report.startsWith("Monthly Hijri Calendar\n") || report.startsWith("মাসিক হিজরি ক্যালেন্ডার\n")
 fun draw(pdf:PdfDocument,report:String,theme:Int){
  val lines=report.lines(); require(lines.size>=5)
  val en=lines[0].startsWith("Monthly")
  val offset=lines[2].toInt();require(offset in 0..6)
  val rows=lines.drop(3).dropLast(1).map{it.split(" | ",limit=3)};require(rows.size in 29..30 && rows.all{it.size==3})
  val accent=listOf(0xff086b58.toInt(),0xff194d91.toInt(),0xff303030.toInt(),0xff927126.toInt())[theme.coerceIn(0,3)]
  val page=pdf.startPage(PdfDocument.PageInfo.Builder(595,842,1).create());val c=page.canvas;val p=Paint(Paint.ANTI_ALIAS_FLAG);c.drawColor(Color.WHITE)
  fun rect(x:Float,y:Float,w:Float,h:Float,color:Int){p.color=color;c.drawRoundRect(x,y,x+w,y+h,5f,5f,p)}
  fun text(s:String,x:Float,y:Float,w:Int,size:Float,color:Int,bold:Boolean=false){val tp=TextPaint(Paint.ANTI_ALIAS_FLAG).apply{this.color=color;textSize=size;typeface=if(bold)Typeface.DEFAULT_BOLD else Typeface.DEFAULT};val l=StaticLayout.Builder.obtain(s,0,s.length,tp,w).setIncludePad(false).build();c.save();c.translate(x,y);l.draw(c);c.restore()}
  rect(20f,20f,555f,94f,accent);text(lines[0],34f,30f,527,24f,Color.WHITE,true);text(lines[1],34f,63f,527,16f,Color.WHITE);text("MR Bangla Calendar",34f,89f,527,11f,Color.WHITE)
  val days=if(en)listOf("Sun","Mon","Tue","Wed","Thu","Fri","Sat") else listOf("রবি","সোম","মঙ্গল","বুধ","বৃহঃ","শুক্র","শনি")
  for(i in 0..6){val x=20f+i*79f;rect(x,124f,76f,25f,accent);text(days[i],x+5,130f,66,11f,Color.WHITE,true)}
  val weeks=(offset+rows.size+6)/7
  rows.forEachIndexed{i,r->val pos=i+offset;val x=20f+(pos%7)*79f;val y=155f+(pos/7)*51f;val special=r[2].isNotBlank();rect(x,y,76f,47f,if(special)0xffffedbd.toInt() else if(pos%7==5)0xffdff3e8.toInt() else 0xffeef4f2.toInt());text(r[0]+if(special)" ★" else "",x+5,y+3,66,16f,accent,true);text(r[1],x+5,y+25,66,10f,Color.DKGRAY)}
  var y=155f+weeks*51f+8f;text(if(en)"Important days (★)" else "গুরুত্বপূর্ণ দিন (★)",20f,y,555,15f,accent,true);y+=24f
  // Two columns of event descriptions; every marked date is retained.
  val specials=rows.filter{it[2].isNotBlank()};specials.forEachIndexed{i,r->val x=20f+(i%2)*278f;val top=y+(i/2)*30f;text(r[0]+" • "+r[2],x,top,270,10f,Color.BLACK)}
  text(lines.last(),20f,765f,555,10f,Color.DKGRAY);text("Developed by MR VisionTech",20f,811f,555,11f,accent,true);pdf.finishPage(page)
 }
}
