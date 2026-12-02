package com.mrvisiontech.banglacalendar

import android.content.Context
import android.graphics.*
import android.view.View
import kotlin.math.*

/** Orthographic, schematic moon disc; not a sky-orientation prediction. */
class MoonPhaseView(context:Context,private val phase:MoonTimes.Phase):View(context){
 private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
 override fun onDraw(canvas:Canvas){super.onDraw(canvas);val r=min(width,height)*0.43f;val cx=width/2f;val cy=height/2f;if(r<=0f)return
  paint.color=0xff293747.toInt();canvas.drawCircle(cx,cy,r,paint)
  val lit=(1-2*phase.illuminated).coerceIn(-1.0,1.0);val waxing=phase.angle<180;val path=Path()
  for(i in 0..100){val y=-1+2*i/100.0;val x=sqrt((1-y*y).coerceAtLeast(0.0));val px=cx+(if(waxing)x else -x).toFloat()*r;val py=cy+y.toFloat()*r;if(i==0)path.moveTo(px,py) else path.lineTo(px,py)}
  for(i in 100 downTo 0){val y=-1+2*i/100.0;val x=sqrt((1-y*y).coerceAtLeast(0.0))*lit;path.lineTo(cx+(if(waxing)x else -x).toFloat()*r,cy+y.toFloat()*r)}
  path.close();paint.color=0xfff1e5bd.toInt();canvas.drawPath(path,paint)
 }
}
