package com.burhan.dictionary
import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.MediaStore
import android.view.Gravity
import android.view.View
import android.widget.*
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import org.json.JSONObject
import java.net.URL
import java.net.URLEncoder
import kotlin.concurrent.thread
class MainActivity : Activity() {
 private lateinit var prefs: SharedPreferences
 private lateinit var header: LinearLayout
 private lateinit var searchBtn: Button
 private lateinit var result: TextView
 private lateinit var input: EditText
 private var words = listOf<Pair<String,String>>()
 private val colors = listOf(0xFF00897B.toInt(),0xFF6A1B9A.toInt(),0xFF1565C0.toInt(),0xFF212121.toInt())
 override fun onCreate(b: Bundle?) {
  super.onCreate(b)
  prefs = getSharedPreferences("settings", MODE_PRIVATE)
  val root = LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(40,40,40,40);layoutDirection=View.LAYOUT_DIRECTION_RTL}
  header = LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;setPadding(30,60,30,60)}
  header.addView(TextView(this).apply{text="📖 قاموسي";textSize=34f;setTextColor(Color.WHITE);typeface=Typeface.DEFAULT_BOLD;gravity=Gravity.CENTER})
  header.addView(TextView(this).apply{text="إنجليزي ⇄ عربي • كتابة وكاميرا";textSize=16f;setTextColor(Color.WHITE);gravity=Gravity.CENTER})
  root.addView(header)
  val row = LinearLayout(this)
  row.addView(Button(this).apply{text="🎨 اللون";layoutParams=LinearLayout.LayoutParams(0,-2,1f);setOnClickListener{val n=(prefs.getInt("color",0)+1)%colors.size;prefs.edit().putInt("color",n).apply();applyColor()}})
  row.addView(Button(this).apply{text="🔠 الخط +";layoutParams=LinearLayout.LayoutParams(0,-2,1f);setOnClickListener{val s=prefs.getInt("font",20);prefs.edit().putInt("font",if(s>=30)18 else s+2).apply();result.textSize=prefs.getInt("font",20).toFloat()}})
  root.addView(row)
  input = EditText(this).apply{hint="اكتب أي كلمة أو جملة…";textSize=20f}
  root.addView(input)
  searchBtn = Button(this).apply{text="🔍 ترجمة";textSize=18f;setTextColor(Color.WHITE);setOnClickListener{doSearch()}}
  root.addView(searchBtn)
  root.addView(Button(this).apply{text="📷 ترجمة بالكاميرا";textSize=18f;setOnClickListener{startActivityForResult(Intent(MediaStore.ACTION_IMAGE_CAPTURE),1)}})
  result = TextView(this).apply{text="جاري التحميل…";textSize=prefs.getInt("font",20).toFloat();setPadding(20,30,20,20)}
  root.addView(ScrollView(this).apply{addView(result)})
  setContentView(root); applyColor(); loadWords()
 }
 override fun onActivityResult(req:Int,code:Int,data:Intent?){
  super.onActivityResult(req,code,data)
  if(req==1 && code==RESULT_OK){
   val bmp=data?.extras?.get("data") as? Bitmap
   if(bmp==null){result.text="ما وصلت الصورة، جرّب مرة ثانية";return}
   result.text="جاري قراءة الصورة…"
   val img=InputImage.fromBitmap(bmp,0)
   TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).process(img)
    .addOnSuccessListener{
     val t=it.text.trim()
     if(t.isEmpty()) result.text="ما قدرت أقرأ كلام بالصورة، قرّب الكاميرا من الكلمة"
     else {input.setText(t); doSearch()}
    }
    .addOnFailureListener{result.text="خطأ بقراءة الصورة: "+it.message}
  }
 }
 private fun applyColor(){val c=colors[prefs.getInt("color",0)];header.background=GradientDrawable().apply{cornerRadius=40f;setColor(c)};searchBtn.background=GradientDrawable().apply{cornerRadius=30f;setColor(c)}}
 private fun loadWords(){thread{val l=mutableListOf<Pair<String,String>>();try{assets.open("dictionary.tsv").bufferedReader().forEachLine{val p=it.split("\t");if(p.size>=2)l.add(p[0].trim() to p[1].trim())}}catch(e:Exception){};words=l;runOnUiThread{result.text="جاهز ✅ قاموس بدون نت: "+words.size+" كلمة\nوبالنت والكاميرا يترجم أي كلمة"}}}
 private fun doSearch(){
  val q=input.text.toString().trim(); if(q.isEmpty())return
  result.text="جاري الترجمة…"
  thread{
   var online=""
   try{
    val ar=q.any{it in '\u0600'..'\u06FF'}
    val pair=if(ar)"ar|en" else "en|ar"
    val url="https://api.mymemory.translated.net/get?q="+URLEncoder.encode(q,"UTF-8")+"&langpair="+pair
    online=JSONObject(URL(url).readText()).getJSONObject("responseData").getString("translatedText")
   }catch(e:Exception){online="ما فيه إنترنت، هذي نتيجة القاموس:"}
   val found=words.filter{it.first.lowercase()==q.lowercase()||it.second==q}.take(20)
   val d=if(found.isEmpty())"" else "\n\n📚 من القاموس:\n"+found.joinToString("\n"){it.first+" = "+it.second}
   runOnUiThread{result.text=q+"\n\n✅ "+online+d}
  }
 }
}
