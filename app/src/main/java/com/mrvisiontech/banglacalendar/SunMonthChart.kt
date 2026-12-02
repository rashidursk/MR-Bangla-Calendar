package com.mrvisiontech.banglacalendar
import android.content.Context
import android.graphics.*
import android.view.View
class SunMonthChart(context:Context,private val rows:List<AstronomyMonth.Day>,private val fg:Int,private val accent:Int):View(context){
 private val p=Paint(Paint.ANTI_ALIAS_FLAG)
 override fun onDraw(c:Canvas){super.onDraw(c);if(rows.size<2)return;val left=width*.14f;val right=width*.96f;val top=height*.12f;val bottom=height*.83f
  fun y(m:Int)=bottom-(bottom-top)*m/1440f
  fun x(i:Int)=left+(right-left)*i/(rows.size-1)
  p.textSize=height*.065f;p.color=fg;p.strokeWidth=1f
  for(h in listOf(0,6,12,18,24)){c.drawText("$h:00",0f,y(h*60),p);c.drawLine(left,y(h*60),right,y(h*60),p)}
  fun series(color:Int,get:(AstronomyMonth.Day)->Int?){p.color=color;p.strokeWidth=3f;for(i in 1 until rows.size){val a=get(rows[i-1]);val b=get(rows[i]);if(a!=null&&b!=null)c.drawLine(x(i-1),y(a),x(i),y(b),p)}}
  series(accent){it.sunRise};series(0xffc58a35.toInt()){it.sunSet};p.color=fg;c.drawText("1",left,bottom+height*.08f,p);c.drawText(rows.size.toString(),right-height*.1f,bottom+height*.08f,p);p.color=accent;c.drawText("Sunrise",left,height*.98f,p);p.color=0xffc58a35.toInt();c.drawText("Sunset",width*.56f,height*.98f,p)
 }
}
