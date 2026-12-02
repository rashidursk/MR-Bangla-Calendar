package com.mrvisiontech.banglacalendar

import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.text.StaticLayout
import android.text.TextPaint

/** A4 landscape, sunrise tithi and its estimated end. No inferred auspicious dates. */
object AstronomyPdf {
 fun draw(pdf:PdfDocument,report:String,theme:Int){
  val lines=report.trimEnd().lines();require(lines.first()=="ASTRO_MONTH_V1")
  val rows=lines.drop(3).map{it.split(" | ")};require(rows.size in 28..31 && rows.all{it.size==7})
  val accent=listOf(0xff086b58.toInt(),0xff194d91.toInt(),0xff303030.toInt(),0xff927126.toInt())[theme.coerceIn(0,3)]
  val page=pdf.startPage(PdfDocument.PageInfo.Builder(842,595,1).create());val c=page.canvas;val p=Paint(Paint.ANTI_ALIAS_FLAG);c.drawColor(Color.WHITE)
  fun rect(x:Float,y:Float,w:Float,h:Float,col:Int){p.color=col;c.drawRect(x,y,x+w,y+h,p)}
  fun text(s:String,x:Float,y:Float,w:Int,size:Float,col:Int,bold:Boolean=false){val tp=TextPaint(Paint.ANTI_ALIAS_FLAG).apply{color=col;textSize=size;typeface=if(bold)Typeface.DEFAULT_BOLD else Typeface.DEFAULT};val l=StaticLayout.Builder.obtain(s,0,s.length,tp,w).setIncludePad(false).setMaxLines(1).setEllipsize(android.text.TextUtils.TruncateAt.END).build();c.save();c.translate(x,y);l.draw(c);c.restore()}
  rect(0f,0f,842f,64f,accent);text(if(lines[2]=="en") "Monthly Astronomy • MR Bangla Calendar" else "মাসিক জ্যোতির্বিজ্ঞান • MR Bangla Calendar",22f,10f,798,21f,Color.WHITE,true);text(lines[1],22f,38f,798,13f,Color.WHITE)
  val widths=listOf(65,122,122,122,122,122,123);val headers=if(lines[2]=="en")listOf("Day","Sunrise","Sunset","Moonrise","Moonset","Daylight","Illumination") else listOf("দিন","সূর্যোদয়","সূর্যাস্ত","চন্দ্রোদয়","চন্দ্রাস্ত","দিনের দৈর্ঘ্য","আলোকিত অংশ")
  rect(22f,70f,798f,20f,accent);var x=22f;headers.forEachIndexed{i,v->text(v,x+4,73f,widths[i]-8,11f,Color.WHITE,true);x+=widths[i]}
  rows.forEachIndexed{r,row->val y=90f+r*14.5f;rect(22f,y,798f,14.5f,if(r%2==0)0xffeef4f2.toInt() else Color.WHITE);var left=22f;row.forEachIndexed{i,v->text(v,left+4,y+1,widths[i]-8,10f,Color.BLACK);left+=widths[i]}}
  text(if(lines[2]=="en") "Approximate IST estimates; moon illumination at noon. Dash means unavailable/no event." else "আনুমানিক IST গণনা; দুপুরের চন্দ্রকলা। ড্যাশ = তথ্য বা ঘটনা নেই।",22f,550f,798,10f,Color.DKGRAY)
  text("MR VisionTech",22f,570f,798,10f,accent,true);pdf.finishPage(page)
 }
}
