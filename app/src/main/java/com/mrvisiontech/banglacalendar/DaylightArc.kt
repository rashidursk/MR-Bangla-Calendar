package com.mrvisiontech.banglacalendar

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View

/** Schematic daylight arc, not a measured altitude or lunar trajectory. */
class DaylightArc(context:Context, private val rise:Int?, private val set:Int?, private val accent:Int, private val foreground:Int):View(context){
 private val p=Paint(Paint.ANTI_ALIAS_FLAG)
 init { contentDescription="Schematic daylight arc" }
 override fun onDraw(canvas:Canvas){
  super.onDraw(canvas)
  if(rise==null || set==null || set<=rise)return
  val w=width.toFloat();val h=height.toFloat();if(w<=0 || h<=0)return
  val left=w*.10f;val right=w*.90f;val baseline=h*.80f;val top=h*.15f
  p.color=foreground;p.alpha=90;p.strokeWidth=2f;canvas.drawLine(left,baseline,right,baseline,p);p.alpha=255
  p.color=accent;p.style=Paint.Style.STROKE;p.strokeWidth=4f;canvas.drawArc(RectF(left,top,right,2*baseline-top),180f,180f,false,p);p.style=Paint.Style.FILL
  p.color=0xffe7ad39.toInt();canvas.drawCircle(w/2,top, h*.075f,p)
  p.color=accent;canvas.drawCircle(left,baseline,5f,p);canvas.drawCircle(right,baseline,5f,p)
 }
}
