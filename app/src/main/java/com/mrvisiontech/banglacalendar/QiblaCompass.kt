package com.mrvisiontech.banglacalendar

import android.content.Context
import android.graphics.*
import android.hardware.*
import android.view.View
import android.view.Surface

class QiblaCompass(context: Context, private val fg:Int, private val accent:Int): View(context), SensorEventListener {
 private val manager=context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
 private val sensor=manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
 private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
 private var heading:Float?=null
 private var target:Float?=null
 private var declination=0f
 private var accuracy=SensorManager.SENSOR_STATUS_UNRELIABLE
 fun setTarget(lat:Double,lon:Double,angle:Double){
  target=angle.toFloat();declination=GeomagneticField(lat.toFloat(),lon.toFloat(),0f,System.currentTimeMillis()).declination;invalidate()
 }
 override fun onAttachedToWindow(){super.onAttachedToWindow();sensor?.let{manager.registerListener(this,it,SensorManager.SENSOR_DELAY_UI)}}
 override fun onDetachedFromWindow(){manager.unregisterListener(this);super.onDetachedFromWindow()}
 override fun onWindowVisibilityChanged(visibility:Int){super.onWindowVisibilityChanged(visibility);if(visibility==VISIBLE && isAttachedToWindow){sensor?.let{manager.registerListener(this,it,SensorManager.SENSOR_DELAY_UI)}}else{manager.unregisterListener(this)}}
 override fun onAccuracyChanged(sensor:Sensor?,value:Int){accuracy=value;invalidate()}
 override fun onSensorChanged(event:SensorEvent){
  val matrix=FloatArray(9);val adjusted=FloatArray(9);val angles=FloatArray(3)
  SensorManager.getRotationMatrixFromVector(matrix,event.values)
  val axes=when(display?.rotation){Surface.ROTATION_90->SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X;Surface.ROTATION_180->SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y;Surface.ROTATION_270->SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X;else->SensorManager.AXIS_X to SensorManager.AXIS_Y}
  if(!SensorManager.remapCoordinateSystem(matrix,axes.first,axes.second,adjusted))return;SensorManager.getOrientation(adjusted,angles)
  if(!angles[0].isFinite())return;val raw=Math.toDegrees(angles[0].toDouble()).toFloat();val previous=heading;heading=if(previous==null)raw else (previous+0.22f*((raw-previous+540f)%360f-180f)+360f)%360f;invalidate()
 }
 override fun onDraw(c:Canvas){super.onDraw(c);val x=width/2f;val y=height*.43f;val r=minOf(width*.36f,height*.32f)
  paint.color=fg;paint.style=Paint.Style.STROKE;paint.strokeWidth=3f;c.drawCircle(x,y,r,paint);paint.style=Paint.Style.FILL;paint.textAlign=Paint.Align.CENTER;paint.textSize=14*resources.displayMetrics.scaledDensity
  val h=heading;val t=target
  val north=if(h==null)0f else (h+declination+360)%360
  c.save();c.rotate(-north,x,y);paint.color=fg;paint.strokeWidth=2f
  for(i in 0 until 72){c.save();c.rotate(i*5f,x,y);c.drawLine(x,y-r,x,y-r+if(i%6==0)r*.10f else r*.04f,paint);c.restore()}
  paint.textSize=r*.14f;for((i,name) in listOf("N","NE","E","SE","S","SW","W","NW").withIndex()){val a=Math.toRadians(i*45.0);val px=x+(kotlin.math.sin(a)*r*.77).toFloat();val py=y-(kotlin.math.cos(a)*r*.77).toFloat();c.save();c.rotate(north,px,py);c.drawText(name,px,py+paint.textSize*.3f,paint);c.restore()};c.restore();paint.textSize=14*resources.displayMetrics.scaledDensity

  if(h!=null && t!=null){val trueHeading=(h+declination+360)%360;val delta=(t-trueHeading+360)%360;c.save();c.rotate(delta,x,y);paint.color=accent;val arrow=Path();arrow.moveTo(x,y-r*.85f);arrow.lineTo(x-r*.18f,y+r*.15f);arrow.lineTo(x,y);arrow.lineTo(x+r*.18f,y+r*.15f);arrow.close();c.drawPath(arrow,paint);val k=r*.16f;val ky=y-r*.49f;paint.color=Color.BLACK;c.drawRect(x-k,ky-k,x+k,ky+k,paint);paint.color=0xffd7b86d.toInt();c.drawRect(x-k,ky-k*.5f,x+k,ky-k*.15f,paint);c.restore();paint.color=fg;c.drawText(String.format(java.util.Locale.US,"Qibla %.1f° | Heading %.1f°",t,trueHeading),x,height*.86f,paint)}
  paint.color=fg;c.drawText(when{sensor==null->"Compass sensor unavailable";t==null->"Waiting for location";h==null->"Waiting for sensor";accuracy<2->"Low accuracy: calibrate compass";else->"Keep phone flat"},x,height*.97f,paint)
 }
}
