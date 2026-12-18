package com.dragonfish.autopro

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Bitmap
import android.graphics.Path
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.accessibility.AccessibilityEvent

/** Captures the active display through Android Accessibility (Android 11+). */
class FishingAccessibilityService : AccessibilityService() {
 private val handler=Handler(Looper.getMainLooper())
 private val analyzer=GaugeAnalyzer()
 private val controller=FishingController()
 private var lastColor=GaugeColor.UNKNOWN
 private var stableFrames=0
 private var capturePending=false
 private var captureFailures=0
 private var lastHoldAt=0L
 private var lastPulseAt=0L
 private val loop=object:Runnable { override fun run(){
  if(!AutoRuntime.running){handler.postDelayed(this,300);return}
  if(Build.VERSION.SDK_INT<30||capturePending){handler.postDelayed(this,350);return}
  val prefs=getSharedPreferences(PREFS,MODE_PRIVATE)
  if(!prefs.getBoolean("calibrated",false)){AutoRuntime.running=false;handler.postDelayed(this,350);return}
  capturePending=true
  takeScreenshot(Display.DEFAULT_DISPLAY,mainExecutor,object:TakeScreenshotCallback{
   override fun onSuccess(result:ScreenshotResult){capturePending=false;captureFailures=0
    val wrapped=Bitmap.wrapHardwareBuffer(result.hardwareBuffer,result.colorSpace)
    val bitmap=wrapped?.copy(Bitmap.Config.ARGB_8888,false);wrapped?.recycle()
    if(bitmap!=null){try{processFrame(bitmap,prefs)}finally{bitmap.recycle()}}
    result.hardwareBuffer.close();handler.postDelayed(loop,250)
   }
   override fun onFailure(errorCode:Int){capturePending=false;lastColor=GaugeColor.UNKNOWN;stableFrames=0;captureFailures++;if(captureFailures>=3)AutoRuntime.running=false;handler.postDelayed(loop,700)}
  })
 }}
 override fun onServiceConnected(){super.onServiceConnected();handler.post(loop)}
 override fun onAccessibilityEvent(event:AccessibilityEvent?)=Unit
 override fun onInterrupt(){AutoRuntime.running=false}
 private fun processFrame(bitmap:Bitmap,p:android.content.SharedPreferences){
  val roi=analyzer.analyze(bitmap,p.getFloat("roi_x",0f),p.getFloat("roi_y",0f),p.getFloat("roi_w",0f),p.getFloat("roi_h",0f))
  if(roi.confidence<.48f||roi.color==GaugeColor.UNKNOWN){stableFrames=0;lastColor=GaugeColor.UNKNOWN;return}
  if(roi.color==lastColor)stableFrames++ else {lastColor=roi.color;stableFrames=1}
  if(stableFrames<2)return
  val decision=controller.decide(FishingInput(roi.color,0f,p.getFloat("release_threshold",.88f)))
  val x=p.getFloat("button_x",.5f)*bitmap.width;val y=p.getFloat("button_y",.8f)*bitmap.height
  when(decision.action){
   TouchAction.HOLD->{if(System.currentTimeMillis()-lastHoldAt>850){gesture(x,y,850);lastHoldAt=System.currentTimeMillis()}}
   TouchAction.PULSE->{if(System.currentTimeMillis()-lastPulseAt>250){gesture(x,y,100);lastPulseAt=System.currentTimeMillis()}}
   TouchAction.RELEASE,TouchAction.NONE->Unit // gestures are finite and end by themselves
  }
 }
 private fun gesture(x:Float,y:Float,duration:Long){val path=Path().apply{moveTo(x,y)}
  val stroke=GestureDescription.StrokeDescription(path,0,duration,false)
  dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(),null,null)
 }
 override fun onDestroy(){AutoRuntime.running=false;handler.removeCallbacks(loop);super.onDestroy()}
 companion object{const val PREFS="dragon_fish_settings"}
}
