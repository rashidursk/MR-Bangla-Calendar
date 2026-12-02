package com.mrvisiontech.banglacalendar

import android.graphics.*
import android.graphics.drawable.Drawable

/** Lightweight offline silhouette overlay; text and controls remain native views. */
class HeroArtwork(private val base: Drawable, private val motif: Int, private val period: Int = -1): Drawable() {
 private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
 override fun draw(canvas: Canvas) {
  base.bounds=bounds; base.draw(canvas)
  val b=bounds; if(b.width()<=0 || b.height()<=0)return
  val save=canvas.save()
  val clip=Path().apply {addRoundRect(RectF(b),b.height()*0.12f,b.height()*0.12f,Path.Direction.CW)}
  canvas.clipPath(clip)
  canvas.translate(b.left+b.width()*0.56f,b.top.toFloat())
  canvas.scale(b.width()*0.44f/160f,b.height()/130f)
  paint.color=when(period){0->0x29FFF2BA;1->0x25FFFFFF;2->0x35FFC18A;3->0x30D1E7FF;else->0x19FFFFFF}
  if(period==3 || motif==2 || motif==10){val moon=Path().apply{addCircle(119f,33f,21f,Path.Direction.CW);addCircle(128f,26f,19f,Path.Direction.CCW);fillType=Path.FillType.EVEN_ODD};canvas.drawPath(moon,paint)}else canvas.drawCircle(119f,33f,23f,paint)
  paint.color=0x13FFFFFF
  val hills=Path().apply {moveTo(0f,130f);quadTo(43f,69f,85f,105f);quadTo(121f,66f,160f,91f);lineTo(160f,130f);close()}
  canvas.drawPath(hills,paint)
  paint.color=0x20FFFFFF
  if(motif==1 || motif==10){
   canvas.drawRect(70f,87f,135f,130f,paint)
   val dome=Path().apply {moveTo(70f,87f);cubicTo(68f,67f,93f,63f,102f,49f);cubicTo(111f,63f,137f,67f,135f,87f);close()};canvas.drawPath(dome,paint)
   for(x in floatArrayOf(51f,145f)){canvas.drawRect(x,54f,x+8f,130f,paint);canvas.drawOval(x-2f,46f,x+10f,57f,paint)}
     if(motif==10){paint.color=0x44FFE4A0;for(x in floatArrayOf(18f,43f)){canvas.drawLine(x,0f,x,24f,paint);canvas.drawRoundRect(x-5f,24f,x+5f,43f,3f,3f,paint);canvas.drawCircle(x,23f,3f,paint)}}
  }else if(motif==0 || motif in 3..8){
   for(x in floatArrayOf(48f,139f)){canvas.drawRect(x,80f,x+4f,130f,paint);for(j in 0..4){val leaf=Path().apply{moveTo(x+2f,81f);quadTo(x-24f+j*12f,62f-j%2*9f,x-30f+j*15f,86f);quadTo(x-9f+j*5f,77f,x+2f,81f)};canvas.drawPath(leaf,paint)}}
   val roof=Path().apply{moveTo(75f,102f);lineTo(103f,80f);lineTo(131f,102f);close()};canvas.drawPath(roof,paint);canvas.drawRect(81f,102f,125f,130f,paint)
  }else{for(i in 0..8)canvas.drawCircle(15f+i*16f,12f+(i*17%43),1.5f,paint)}
  when(motif){
   3->{paint.color=0x38FFD1E3;for(i in 0..8){val x=12f+i*17f;val y=14f+(i*29%52);for(k in 0..3)canvas.drawCircle(x+(if(k%2==0) -3f else 3f),y+(if(k<2)-3f else 3f),3f,paint)}}
   4->{paint.color=0x32FFE3A0;for(i in 0..5)canvas.drawLine(8f+i*25f,115f,21f+i*25f,130f,paint)}
   5->{paint.color=0x38D4EBFF;paint.strokeWidth=1.8f;for(i in 0..13){val x=6f+i*12f;val y=12f+(i*19%66);canvas.drawLine(x,y,x-5f,y+13f,paint)}}
   6->{paint.color=0x35FFFFFF;for(i in 0..8){val x=6f+i*19f;canvas.drawLine(x,130f,x,100f-i%3*5f,paint);canvas.drawOval(x-3f,91f-i%3*5f,x+3f,103f-i%3*5f,paint)}}
   7->{paint.color=0x40FFE3A0;for(i in 0..12){val x=4f+i*13f;canvas.drawLine(x,130f,x,109f,paint);canvas.drawOval(x-3f,100f,x+3f,113f,paint)}}
   8->{paint.color=0x24FFFFFF;for(i in 0..3)canvas.drawRoundRect(0f,78f+i*13f,160f,83f+i*13f,3f,3f,paint)}
   9->{for(i in 0..15){paint.color=if(i%2==0)0x48FFE2A1 else 0x38FFFFFF;val x=8f+i*10f;val y=10f+(i*23%95);canvas.drawCircle(x,y,2.5f,paint)}}
  }
  canvas.restoreToCount(save)
 }
 override fun setAlpha(alpha:Int){base.alpha=alpha;invalidateSelf()}
 override fun setColorFilter(colorFilter:ColorFilter?){base.colorFilter=colorFilter;invalidateSelf()}
 @Deprecated("Deprecated in Android") override fun getOpacity():Int=PixelFormat.TRANSLUCENT
}
