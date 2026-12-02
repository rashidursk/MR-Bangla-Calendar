package com.mrvisiontech.banglacalendar

import android.graphics.*
import android.graphics.drawable.Drawable

/** Lightweight offline silhouette overlay; text and controls remain native views. */
class HeroArtwork(private val base: Drawable, private val motif: Int): Drawable() {
 private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
 override fun draw(canvas: Canvas) {
  base.bounds=bounds; base.draw(canvas)
  val b=bounds; if(b.width()<=0 || b.height()<=0)return
  val save=canvas.save()
  val clip=Path().apply {addRoundRect(RectF(b),b.height()*0.12f,b.height()*0.12f,Path.Direction.CW)}
  canvas.clipPath(clip)
  canvas.translate(b.left+b.width()*0.56f,b.top.toFloat())
  canvas.scale(b.width()*0.44f/160f,b.height()/130f)
  paint.color=0x19FFFFFF
  canvas.drawCircle(119f,33f,23f,paint)
  paint.color=0x13FFFFFF
  val hills=Path().apply {moveTo(0f,130f);quadTo(43f,69f,85f,105f);quadTo(121f,66f,160f,91f);lineTo(160f,130f);close()}
  canvas.drawPath(hills,paint)
  paint.color=0x20FFFFFF
  if(motif==1){
   canvas.drawRect(70f,87f,135f,130f,paint)
   val dome=Path().apply {moveTo(70f,87f);cubicTo(68f,67f,93f,63f,102f,49f);cubicTo(111f,63f,137f,67f,135f,87f);close()};canvas.drawPath(dome,paint)
   for(x in floatArrayOf(51f,145f)){canvas.drawRect(x,54f,x+8f,130f,paint);canvas.drawOval(x-2f,46f,x+10f,57f,paint)}
  }else if(motif==0){
   for(x in floatArrayOf(48f,139f)){canvas.drawRect(x,80f,x+4f,130f,paint);for(j in 0..4){val leaf=Path().apply{moveTo(x+2f,81f);quadTo(x-24f+j*12f,62f-j%2*9f,x-30f+j*15f,86f);quadTo(x-9f+j*5f,77f,x+2f,81f)};canvas.drawPath(leaf,paint)}}
   val roof=Path().apply{moveTo(75f,102f);lineTo(103f,80f);lineTo(131f,102f);close()};canvas.drawPath(roof,paint);canvas.drawRect(81f,102f,125f,130f,paint)
  }else{for(i in 0..8)canvas.drawCircle(15f+i*16f,12f+(i*17%43),1.5f,paint)}
  canvas.restoreToCount(save)
 }
 override fun setAlpha(alpha:Int){base.alpha=alpha;invalidateSelf()}
 override fun setColorFilter(colorFilter:ColorFilter?){base.colorFilter=colorFilter;invalidateSelf()}
 @Deprecated("Deprecated in Android") override fun getOpacity():Int=PixelFormat.TRANSLUCENT
}
