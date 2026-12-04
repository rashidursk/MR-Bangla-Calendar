package com.mrvisiontech.banglacalendar
import android.content.Context
import android.graphics.*
import android.view.View
import android.animation.ValueAnimator
class TasbihRing(context:Context):View(context){
 private val p=Paint(Paint.ANTI_ALIAS_FLAG)
 private var count=0;private var goal=33;private var progress=0f;private var hint="";private var animator:ValueAnimator?=null
 fun update(n:Int,target:Int,tap:String,complete:String){count=n;goal=target;hint=if(n>=target)complete else tap;contentDescription="$n / $target. $hint";animator?.cancel();animator=ValueAnimator.ofFloat(progress,(n.toFloat()/target).coerceIn(0f,1f)).apply{duration=140;addUpdateListener{progress=it.animatedValue as Float;invalidate()};start()};invalidate()}
 override fun onDetachedFromWindow(){animator?.cancel();super.onDetachedFromWindow()}
 override fun onDraw(c:Canvas){super.onDraw(c);val x=width/2f;val y=height/2f;val r=minOf(x,y)*.84f;if(r<=0)return
 p.style=Paint.Style.FILL;p.color=0x22ffffff;c.drawCircle(x,y,r*.82f,p)
 for(i in 0 until 33){val a=i*2*Math.PI/33-Math.PI/2;p.color=if(i<progress*33)0xffffd780.toInt() else 0x55ffffff;c.drawCircle(x+r*kotlin.math.cos(a).toFloat(),y+r*kotlin.math.sin(a).toFloat(),r*.045f,p)}
 p.color=Color.WHITE;p.textAlign=Paint.Align.CENTER;p.typeface=Typeface.DEFAULT_BOLD;p.textSize=r*.48f;c.drawText(count.toString(),x,y+r*.06f,p);p.typeface=Typeface.DEFAULT;p.textSize=r*.15f;c.drawText("/ $goal",x,y+r*.29f,p);p.textSize=r*.12f;c.drawText(hint,x,y+r*.49f,p)
 }
}
