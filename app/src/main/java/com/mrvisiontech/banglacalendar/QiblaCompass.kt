package com.mrvisiontech.banglacalendar

import android.content.Context
import android.graphics.*
import android.hardware.*
import android.view.View
import android.view.Surface

class QiblaCompass(context: Context, private val fg:Int, private val accent:Int, private val english:Boolean=false): View(context), SensorEventListener {
 private val manager=context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
 private val sensor=manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
 private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
 private var heading:Float?=null
 private var target:Float?=null
 private var declination=0f
 private var aligned=false
 private val matrix=FloatArray(9);private val adjusted=FloatArray(9);private val angles=FloatArray(3)
 private var accuracy=SensorManager.SENSOR_STATUS_UNRELIABLE
 fun setTarget(lat:Double,lon:Double,angle:Double){
  aligned=false;target=angle.toFloat();declination=GeomagneticField(lat.toFloat(),lon.toFloat(),0f,System.currentTimeMillis()).declination;invalidate()
 }
 private var listening=false
 private fun syncSensor(){
  val wanted=isAttachedToWindow && windowVisibility==VISIBLE && isShown && hasWindowFocus()
  if(wanted && !listening){sensor?.let{listening=manager.registerListener(this,it,SensorManager.SENSOR_DELAY_UI)}}
  else if(!wanted && listening){manager.unregisterListener(this);listening=false;aligned=false}
 }
 override fun onAttachedToWindow(){super.onAttachedToWindow();syncSensor()}
 override fun onDetachedFromWindow(){manager.unregisterListener(this);listening=false;aligned=false;super.onDetachedFromWindow()}
 override fun onWindowFocusChanged(hasWindowFocus:Boolean){super.onWindowFocusChanged(hasWindowFocus);syncSensor()}
 override fun onWindowVisibilityChanged(visibility:Int){super.onWindowVisibilityChanged(visibility);syncSensor()}
 override fun onVisibilityChanged(changedView:View,visibility:Int){super.onVisibilityChanged(changedView,visibility);if(isAttachedToWindow)syncSensor()}
 override fun onAccuracyChanged(sensor:Sensor?,value:Int){accuracy=value;invalidate()}
 override fun onSensorChanged(event:SensorEvent){
  SensorManager.getRotationMatrixFromVector(matrix,event.values)
  val axes=when(display?.rotation){Surface.ROTATION_90->SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X;Surface.ROTATION_180->SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y;Surface.ROTATION_270->SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X;else->SensorManager.AXIS_X to SensorManager.AXIS_Y}
  if(!SensorManager.remapCoordinateSystem(matrix,axes.first,axes.second,adjusted))return;SensorManager.getOrientation(adjusted,angles)
  if(!angles[0].isFinite())return;val raw=Math.toDegrees(angles[0].toDouble()).toFloat();val previous=heading;heading=if(previous==null)raw else (previous+0.22f*((raw-previous+540f)%360f-180f)+360f)%360f;val err=target?.let{IslamicTools.delta(it.toDouble(),(heading!!+declination).toDouble())};val now=err!=null && kotlin.math.abs(err)<=3 && accuracy>=2;if(now && !aligned)performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);aligned=now;invalidate()
 }
 override fun onDraw(c:Canvas){super.onDraw(c);val x=width/2f;val y=height*.43f;val r=minOf(width*.46f,height*.36f)
  if(r<=0f)return
  paint.style=Paint.Style.FILL;paint.shader=RadialGradient(x,y,r,intArrayOf(0xff245b4c.toInt(),0xff102b25.toInt()),null,Shader.TileMode.CLAMP);c.drawCircle(x,y,r,paint);paint.shader=null;paint.color=0xffd7b86d.toInt();paint.style=Paint.Style.STROKE;paint.strokeWidth=5f;c.drawCircle(x,y,r,paint);paint.style=Paint.Style.FILL;paint.textAlign=Paint.Align.CENTER;paint.textSize=14*resources.displayMetrics.scaledDensity
  val h=heading;val t=target
  val north=if(h==null)0f else (h+declination+360)%360
  c.save();c.rotate(-north,x,y);paint.color=0xffe5d6ac.toInt();paint.strokeWidth=2f
  for(i in 0 until 72){c.save();c.rotate(i*5f,x,y);c.drawLine(x,y-r,x,y-r+if(i%6==0)r*.10f else r*.04f,paint);c.restore()}
  paint.textSize=r*.14f;for((i,name) in listOf("N","NE","E","SE","S","SW","W","NW").withIndex()){val a=Math.toRadians(i*45.0);val px=x+(kotlin.math.sin(a)*r*.77).toFloat();val py=y-(kotlin.math.cos(a)*r*.77).toFloat();c.save();c.rotate(north,px,py);paint.color=if(name=="N")0xffff9b89.toInt() else 0xffe5d6ac.toInt();c.drawText(name,px,py+paint.textSize*.3f,paint);c.restore()};c.restore();paint.textSize=14*resources.displayMetrics.scaledDensity

  if(h!=null && t!=null){val trueHeading=(h+declination+360)%360;val delta=(t-trueHeading+360)%360;c.save();c.rotate(delta,x,y);paint.color=if(aligned)0xffa4f5be.toInt() else 0xffd7b86d.toInt();val arrow=Path();arrow.moveTo(x,y-r*.85f);arrow.lineTo(x-r*.18f,y+r*.15f);arrow.lineTo(x,y);arrow.lineTo(x+r*.18f,y+r*.15f);arrow.close();c.drawPath(arrow,paint);val k=r*.16f;val ky=y-r*.49f;paint.color=0xff101615.toInt();c.drawRoundRect(x-k,ky-k,x+k,ky+k,k*.12f,k*.12f,paint);paint.color=0xffd7b86d.toInt();c.drawRect(x-k,ky-k*.5f,x+k,ky-k*.15f,paint);c.drawRect(x+k*.25f,ky+k*.05f,x+k*.65f,ky+k*.85f,paint);c.restore();paint.color=fg;c.drawText(String.format(java.util.Locale.US,if(english) "Qibla %.1f° | Heading %.1f°" else "কিবলা %.1f° | দিক %.1f°",t,trueHeading),x,height*.82f,paint);val error=IslamicTools.delta(t.toDouble(),trueHeading.toDouble());paint.textSize=12*resources.displayMetrics.scaledDensity;paint.color=if(aligned)0xff16834c.toInt() else fg;c.drawText(if(accuracy<2) (if(english) "Calibrate first" else "আগে কম্পাস ক্যালিব্রেট করুন") else if(aligned) (if(english) "Aligned" else "কিবলার দিকে মিলেছে") else String.format(java.util.Locale.US,"%s %.1f°",if(error>0) (if(english) "Turn Right" else "ডানে ঘোরান") else (if(english) "Turn Left" else "বামে ঘোরান"),kotlin.math.abs(error)),x,height*.90f,paint)}
  paint.color=fg;c.drawText(when{sensor==null->if(english) "Compass Sensor Unavailable" else "কম্পাস সেন্সর নেই";t==null->if(english) "Waiting For Location" else "লোকেশনের অপেক্ষায়";h==null->if(english) "Waiting For Sensor" else "সেন্সরের অপেক্ষায়";accuracy<2->if(english) "Low Accuracy: Calibrate Compass" else "কম্পাস ক্যালিব্রেট করুন";else->if(english) "Keep Phone Flat" else "ফোন সমতল রাখুন"},x,height*.97f,paint)
 }
}
