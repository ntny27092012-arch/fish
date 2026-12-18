package com.dragonfish.autopro

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.widget.ScrollView

class MainActivity:Activity(){
 private lateinit var roiX:EditText;private lateinit var roiY:EditText;private lateinit var roiW:EditText;private lateinit var roiH:EditText
 private lateinit var btnX:EditText;private lateinit var btnY:EditText;private lateinit var status:TextView
 private val prefs by lazy{getSharedPreferences(FishingAccessibilityService.PREFS,MODE_PRIVATE)}
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
  val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(28,30,28,24);gravity=Gravity.TOP}
  root.addView(TextView(this).apply{text="DRAGON FISH AUTO PRO V1.0";textSize=23f;setTextColor(0xff176b45.toInt())})
  root.addView(TextView(this).apply{text="Tự động đọc màu thanh cong phía trên nút tròn hình cá. Không đọc màu dây câu.\nXANH: giữ chạm  |  VÀNG: chạm ngắn  |  ĐỎ: nhả\nKhông rõ màu: đứng yên an toàn.";textSize=14f;setPadding(0,18,0,18)})
  root.addView(Button(this).apply{text="1. MỞ CÀI ĐẶT TRỢ NĂNG";setOnClickListener{startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))}})
  root.addView(TextView(this).apply{text="2. HIỆU CHUẨN THEO TỶ LỆ MÀN HÌNH (%)";textSize=16f;setPadding(0,18,0,8)})
  roiX=field(root,"Thanh cong - mép trái X (%)", "28");roiY=field(root,"Thanh cong - mép trên Y (%)", "71")
  roiW=field(root,"Thanh cong - chiều rộng (%)", "41");roiH=field(root,"Thanh cong - chiều cao (%)", "6")
  btnX=field(root,"Tâm nút cá - X (%)", "50");btnY=field(root,"Tâm nút cá - Y (%)", "88")
  root.addView(Button(this).apply{text="LƯU HIỆU CHUẨN";setOnClickListener{saveCalibration()}})
  root.addView(Button(this).apply{text="BẮT ĐẦU AUTO";setOnClickListener{if(!prefs.getBoolean("calibrated",false)){toast("Cần lưu hiệu chuẩn trước.")}else if(Build.VERSION.SDK_INT<30){toast("Cần Android 11 trở lên để đọc màn hình.")}else{AutoRuntime.running=true;status.text="ĐANG CHẠY — đưa game ra màn hình trước.";toast("AUTO đã bật")}}})
  root.addView(Button(this).apply{text="DỪNG AUTO";setOnClickListener{AutoRuntime.running=false;status.text="ĐÃ DỪNG";toast("Đã dừng AUTO")}})
  status=TextView(this).apply{text="CHƯA CHẠY";textSize=14f;setPadding(0,12,0,0)};root.addView(status)
  root.addView(TextView(this).apply{text="Tọa độ gợi ý đã điền theo ảnh Hiếu gửi: ROI thanh cong X=28%, Y=71%, rộng=41%, cao=6%; tâm nút cá X=50%, Y=88%. Đây là ước lượng theo ảnh 658×1536, cần kiểm tra lại trên máy thực tế trước khi bật AUTO. ROI chỉ ôm thanh cong, không lấy dây câu hoặc nút cá.";textSize=12f;setPadding(0,18,0,0)})
  setContentView(ScrollView(this).apply{addView(root)})
  loadCalibration()
 }
 private fun field(root:LinearLayout,label:String,value:String):EditText{
  root.addView(TextView(this).apply{text=label;textSize=12f})
  val e=EditText(this).apply{setSingleLine(true);inputType=8194;hint="0–100";setText(value);textSize=14f}
  root.addView(e,LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,52));return e
 }
 private fun loadCalibration(){roiX.setText(pct("roi_x"));roiY.setText(pct("roi_y"));roiW.setText(pct("roi_w"));roiH.setText(pct("roi_h"));btnX.setText(pct("button_x"));btnY.setText(pct("button_y"))}
 private fun pct(key:String):String{val v=prefs.getFloat(key,-1f);return if(v<0)"" else "${(v*100).toInt()}"}
 private fun saveCalibration(){
  val vals=listOf(roiX,roiY,roiW,roiH,btnX,btnY).map{it.text.toString().trim().toFloatOrNull()}
  if(vals.any{it==null||it<0f||it>100f}){toast("Nhập đủ 6 giá trị từ 0 đến 100.");return}
  val (x,y,w,h,bx,by)=vals.map{it!!}
  if(w<1||h<1||x+w>100||y+h>100){toast("Kích thước/vị trí ROI không hợp lệ.");return}
  prefs.edit().putFloat("roi_x",x/100).putFloat("roi_y",y/100).putFloat("roi_w",w/100).putFloat("roi_h",h/100)
   .putFloat("button_x",bx/100).putFloat("button_y",by/100).putBoolean("calibrated",true).apply()
  toast("Đã lưu hiệu chuẩn. Hãy kiểm tra đúng vùng thanh cong.")
 }
 private fun toast(s:String)=Toast.makeText(this,s,Toast.LENGTH_LONG).show()
 override fun onResume(){super.onResume();if(::status.isInitialized)status.text=if(AutoRuntime.running)"ĐANG CHẠY" else "CHƯA CHẠY"}
}
