package com.dragonfish.autopro
import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.max
/** Samples only the calibrated curved-gauge ROI, never the fishing line. */
class GaugeAnalyzer {
 data class Result(val color:GaugeColor,val confidence:Float,val green:Float,val yellow:Float,val red:Float)
 fun analyze(bitmap:Bitmap,left:Float,top:Float,width:Float,height:Float):Result {
  val l=(left.coerceIn(0f,.99f)*bitmap.width).toInt().coerceIn(0,bitmap.width-1)
  val t=(top.coerceIn(0f,.99f)*bitmap.height).toInt().coerceIn(0,bitmap.height-1)
  val r=((left+width).coerceIn(.01f,1f)*bitmap.width).toInt().coerceIn(l+1,bitmap.width)
  val b=((top+height).coerceIn(.01f,1f)*bitmap.height).toInt().coerceIn(t+1,bitmap.height)
  var g=0;var y=0;var rd=0; val sx=max(1,(r-l)/80);val sy=max(1,(b-t)/50);val hsv=FloatArray(3)
  var yy=t
  while(yy<b){var xx=l;while(xx<r){Color.colorToHSV(bitmap.getPixel(xx,yy),hsv)
   if(hsv[1]>=.38f&&hsv[2]>=.25f) when {hsv[0] in 75f..165f->g++;hsv[0] in 35f..74.9f->y++;hsv[0]>=345f||hsv[0]<=18f->rd++}
   xx+=sx};yy+=sy}
  val n=g+y+rd;if(n<8)return Result(GaugeColor.UNKNOWN,0f,0f,0f,0f)
  val gf=g.toFloat()/n;val yf=y.toFloat()/n;val rf=rd.toFloat()/n;val best=max(gf,max(yf,rf))
  val c=when{best<.42f->GaugeColor.UNKNOWN;best==gf->GaugeColor.GREEN;best==yf->GaugeColor.YELLOW;else->GaugeColor.RED}
  return Result(c,best,gf,yf,rf)
 }
}
