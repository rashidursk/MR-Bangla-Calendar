package com.mrvisiontech.banglacalendar
import android.content.Context
import android.graphics.*
import android.view.View
class PrayerRing(context:Context,private val accent:Int,private val foreground:Int):View(context){
 private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
 private var progress=0f;private var available=false;private var clock="—"
 fun update(fraction:Float,valid:Boolean,time:String){if(progress==fraction&&available==valid&&clock==time)return;progress=fraction;available=valid;clock=time;invalidate()}
 init { importantForAccessibility=IMPORTANT_FOR_ACCESSIBILITY_NO }
 override fun onDraw(canvas:Canvas){super.onDraw(canvas);val cx=width/2f;val cy=height/2f;val r=minOf(cx,cy)*.83f
  if(r<=0f)return
  paint.style=Paint.Style.STROKE;paint.strokeWidth=r*.11f;paint.strokeCap=Paint.Cap.ROUND;paint.color=accent;paint.alpha=45;canvas.drawCircle(cx,cy,r,paint)
  paint.alpha=255;if(available)canvas.drawArc(cx-r,cy-r,cx+r,cy+r,-90f,progress*360f,false,paint)
  paint.style=Paint.Style.FILL;paint.color=foreground;paint.textAlign=Paint.Align.CENTER;paint.typeface=Typeface.DEFAULT_BOLD;paint.textSize=r*.30f;canvas.drawText(clock,cx,cy-(paint.ascent()+paint.descent())/2,paint)
 }
}
