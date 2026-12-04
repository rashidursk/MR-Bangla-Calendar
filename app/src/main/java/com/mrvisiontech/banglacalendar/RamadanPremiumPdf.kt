package com.mrvisiontech.banglacalendar

import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint

/** Offline vector artwork; all timetable text remains independent of decoration. */
object RamadanPremiumPdf {
 fun draw(pdf:PdfDocument, lines:List<String>, cols:List<String>, rows:List<List<String>>, theme:Int){
  val base=listOf(0xff064e3b,0xff142c65,0xff73552c,0xff14232e)[theme.coerceIn(0,3)].toInt()
  val gold=0xffd8b56b.toInt(); val cream=0xfffffbef.toInt(); val ink=0xff172c28.toInt()
  val page=pdf.startPage(PdfDocument.PageInfo.Builder(595,842,1).create());val c=page.canvas;val p=Paint(Paint.ANTI_ALIAS_FLAG)
  fun rect(l:Float,t:Float,r:Float,b:Float,color:Int){p.color=color;c.drawRect(l,t,r,b,p)}
  fun text(s:String,x:Float,y:Float,w:Int,size:Float,color:Int,bold:Boolean=false,max:Int=1){
   val tp=TextPaint(Paint.ANTI_ALIAS_FLAG).apply{this.color=color;textSize=size;typeface=if(bold)Typeface.DEFAULT_BOLD else Typeface.DEFAULT}
   val layout=StaticLayout.Builder.obtain(s,0,s.length,tp,w).setAlignment(Layout.Alignment.ALIGN_CENTER).setIncludePad(false).setMaxLines(max).setEllipsize(android.text.TextUtils.TruncateAt.END).build()
   c.save();c.translate(x,y);layout.draw(c);c.restore()
  }
  fun mosque(x:Float,y:Float,k:Float,color:Int){c.save();c.translate(x,y);c.scale(k,k);p.color=color
   c.drawRect(-36f,-25f,36f,0f,p);val dome=Path().apply{moveTo(-36f,-25f);cubicTo(-38f,-47f,-12f,-49f,0f,-65f);cubicTo(12f,-49f,38f,-47f,36f,-25f);close()};c.drawPath(dome,p)
   for(a in listOf(-53f,53f)){c.drawRect(a-4,-69f,a+4,0f,p);c.drawRect(a-7,-52f,a+7,-48f,p);val roof=Path().apply{moveTo(a-7,-69f);lineTo(a,-82f);lineTo(a+7,-69f);close()};c.drawPath(roof,p)};c.restore()
  }
  fun lantern(x:Float,y:Float){p.color=gold;p.strokeWidth=1f;c.drawLine(x,8f,x,y,p);c.drawCircle(x,y+3,3f,p);c.drawRoundRect(x-7,y+7,x+7,y+29,3f,3f,p);p.color=0xffffe5a4.toInt();c.drawRect(x-4,y+10,x+4,y+25,p);p.color=gold;c.drawCircle(x,y+31,2f,p)}
  c.drawColor(cream);p.shader=LinearGradient(0f,0f,595f,170f,base,0xff091f28.toInt(),Shader.TileMode.CLAMP);c.drawRect(0f,0f,595f,158f,p);p.shader=null
  mosque(53f,157f,.88f,0xffb7a66e.toInt());mosque(542f,157f,.88f,0xffb7a66e.toInt());lantern(28f,31f);lantern(566f,31f)
  p.color=gold;c.drawCircle(520f,29f,14f,p);p.color=base;c.drawCircle(526f,24f,12f,p)
  val arch=Path().apply{moveTo(103f,151f);lineTo(103f,65f);cubicTo(103f,37f,235f,38f,297.5f,9f);cubicTo(360f,38f,492f,37f,492f,65f);lineTo(492f,151f);close()};p.color=base;c.drawPath(arch,p);p.style=Paint.Style.STROKE;p.color=gold;p.strokeWidth=2f;c.drawPath(arch,p);p.style=Paint.Style.FILL
  val en=cols.first()=="Day";text(if(en)"Ramadan Mubarak" else "রমজান মোবারক",110f,38f,375,27f,gold,true)
  text(if(en)"Sehri & Iftar Timetable" else "সেহরি ও ইফতারের সময়সূচি",110f,73f,375,19f,Color.WHITE,true)
  text(lines[1],110f,103f,375,11f,Color.WHITE,false,2);text("MR Bangla Calendar",110f,136f,375,10f,gold,true)
  val left=22f;val right=573f;val w=(right-left)/cols.size;val top=165f;val rh=19.5f;val header=27f
  rect(left,top,right,top+header,base);cols.forEachIndexed{i,v->text(v,left+i*w+2,top+6,(w-4).toInt(),12f,Color.WHITE,true)}
  rows.forEachIndexed{r,row->val y=top+header+r*rh;val conditional=r==29;rect(left,y,right,y+rh,if(conditional)0xfff5e4b9.toInt() else if(row.any{it=="Fri"||it=="শুক্র"})0xffffedc0.toInt() else if(r%2==0)0xffeaf1ed.toInt() else Color.WHITE);row.forEachIndexed{i,v->text(if(conditional&&i==0)"$v*" else v,left+i*w+2,y+2,(w-4).toInt(),12f,ink,i>=3)}}
  val bottom=top+header+rows.size*rh;for(i in 0..cols.size){val x=left+i*w;rect(x,top+header,x+.5f,bottom,0xffc9d4cd.toInt())};rect(left,bottom,right,bottom+1,gold)
  text(lines.last(),30f,bottom+7,535,10f,ink,false,2);text("Developed by MR VisionTech",30f,817f,535,10f,base,true)
  p.style=Paint.Style.STROKE;p.color=gold;p.strokeWidth=1.5f;c.drawRoundRect(8f,8f,587f,834f,9f,9f,p);p.style=Paint.Style.FILL;pdf.finishPage(page)
 }
}
