package com.mrvisiontech.banglacalendar
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.text.StaticLayout
import android.text.TextPaint
object PrayerPdfTable {
 fun draw(pdf:PdfDocument,report:String,theme:Int){
  val lines=report.lines().filter{it.isNotBlank()};require(lines.size>=5)
  val cols=lines[2].split(" | ");val rows=lines.drop(3).dropLast(1).map{it.split(" | ")};require(rows.size in 1..31 && rows.all{it.size==cols.size})
  if(cols.size==5){RamadanPremiumPdf.draw(pdf,lines,cols,rows,theme);return}
  val accent=listOf(0xff086b58.toInt(),0xff194d91.toInt(),0xff303030.toInt(),0xff927126.toInt())[theme.coerceIn(0,3)]
  val page=pdf.startPage(PdfDocument.PageInfo.Builder(595,842,1).create());val c=page.canvas;val p=Paint(Paint.ANTI_ALIAS_FLAG);c.drawColor(Color.WHITE)
  fun rect(l:Float,t:Float,r:Float,b:Float,color:Int){p.color=color;c.drawRect(l,t,r,b,p)}
  fun text(s:String,x:Float,y:Float,size:Float,color:Int,width:Int,bold:Boolean=false){val tp=TextPaint(Paint.ANTI_ALIAS_FLAG).apply{this.color=color;textSize=size;typeface=if(bold)Typeface.DEFAULT_BOLD else Typeface.DEFAULT};val layout=StaticLayout.Builder.obtain(s,0,s.length,tp,width).setMaxLines(2).setEllipsize(android.text.TextUtils.TruncateAt.END).build();c.save();c.translate(x,y);layout.draw(c);c.restore()}
  rect(0f,0f,595f,112f,accent);rect(0f,108f,595f,112f,0xffd6b56d.toInt());text(lines[0],26f,15f,23f,Color.WHITE,543,true);text(lines[1],26f,54f,12f,Color.WHITE,543);text("MR Bangla Calendar",26f,85f,11f,Color.WHITE,543)

  val w=543f/cols.size;rect(26f,122f,569f,150f,accent);cols.forEachIndexed{i,v->text(v,30f+i*w,127f,10f,Color.WHITE,(w-8).toInt(),true)}
  rows.forEachIndexed{r,row->val y=150f+r*19f;rect(26f,y,569f,y+19f,if(row.any{it=="শুক্র" || it=="Fri"})0xfffff1cf.toInt() else if(r%2==0)0xffeef4f2.toInt() else Color.WHITE);row.forEachIndexed{i,v->text(v,30f+i*w,y+2f,10f,Color.BLACK,(w-8).toInt())}}
  for(i in 0..cols.size){val x=26f+i*w;rect(x,150f,x+0.45f,150f+rows.size*19f,0xffd8e1de.toInt())}
  rect(26f,150f+rows.size*19f,569f,151f+rows.size*19f,accent)
  text(lines.last(),26f,750f,10f,Color.DKGRAY,543);text("Developed by MR VisionTech",26f,805f,11f,accent,543,true);pdf.finishPage(page)
 }
}
