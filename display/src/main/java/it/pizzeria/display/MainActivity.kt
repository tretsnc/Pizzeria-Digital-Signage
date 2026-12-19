package it.pizzeria.display
import android.app.*
import android.os.*
import android.view.*
import android.widget.*
import android.graphics.Color
import android.net.Uri
import org.json.*
import it.pizzeria.common.Net
import java.io.File
import java.util.concurrent.Executors
class MainActivity:Activity(){
 private val h=Handler(Looper.getMainLooper()); private val worker=Executors.newSingleThreadExecutor()
 private lateinit var root:FrameLayout; private var slides=JSONArray(); private var index=0; private var paused=false; private var video:VideoView?=null; private var active=true
 private val prefs by lazy {getSharedPreferences("config",0)}
 private val cache by lazy {File(filesDir,"playlist.json")}
 private val advance=Runnable{showNext()}
 override fun onCreate(b:Bundle?){super.onCreate(b); window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON); root=FrameLayout(this);setContentView(root); immersive(); if(cache.exists())try{applyPlaylist(JSONObject(cache.readText()))}catch(_:Exception){}; if(!prefs.contains("id")) settings(); poll()}
 private fun immersive(){window.decorView.systemUiVisibility=5894}
 override fun onKeyDown(k:Int,e:KeyEvent):Boolean{if(k==KeyEvent.KEYCODE_MENU || k==KeyEvent.KEYCODE_DPAD_CENTER){settings();return true};return super.onKeyDown(k,e)}
 private fun settings(){val l=LinearLayout(this);l.orientation=1; val fields=listOf("local","remote","token","id").map{key->EditText(this).apply{hint=key;setText(prefs.getString(key,if(key=="id") "tv1" else ""));l.addView(this)}};AlertDialog.Builder(this).setTitle("Configurazione TV: URL locale, URL remoto, chiave, ID").setView(l).setPositiveButton("Salva"){_,_->val ed=prefs.edit();listOf("local","remote","token","id").forEachIndexed{i,k->ed.putString(k,fields[i].text.toString())};ed.apply();immersive()}.setNegativeButton("Annulla",null).show()}
 private fun poll(){if(!active)return;worker.execute{try{val id=prefs.getString("id","tv1")!!;require(id.matches(Regex("[A-Za-z0-9_-]+")));val token=prefs.getString("token","")!!; for(base in listOf("local","remote").map{prefs.getString(it,"")!!}.filter{it.isNotBlank()}){try{val raw=Net.request(base,token,"/screens/$id");val obj=JSONObject(String(raw));val arr=obj.getJSONArray("slides");for(i in 0 until arr.length()){val media=arr.getJSONObject(i).optString("media");if(media.matches(Regex("[a-f0-9]{64}"))){val f=File(filesDir,media);if(!f.exists()){val tmp=File(filesDir,"$media.tmp");tmp.writeBytes(Net.request(base,token,"/media/$media"));check(tmp.renameTo(f))}}};if(!cache.exists()||cache.readText()!=String(raw)){cache.writeText(String(raw));h.post{applyPlaylist(obj)}};break}catch(_:Exception){}}}finally{h.postDelayed({poll()},5000)}}}
 private fun applyPlaylist(o:JSONObject){slides=o.getJSONArray("slides");paused=o.optBoolean("paused");index=0;showNext()}
 private fun showNext(){h.removeCallbacks(advance);video?.stopPlayback();video=null;root.removeAllViews();root.setBackgroundColor(Color.BLACK);if(slides.length()==0){root.addView(TextView(this).apply{text="Pizzeria Display • OK per configurare";textSize=26f;gravity=17});return};val s=slides.getJSONObject(index%slides.length());val media=s.optString("media");val f=File(filesDir,media);if(media.isNotBlank()&&f.isFile){if(s.optString("type")=="video"){video=VideoView(this).apply{setVideoURI(Uri.fromFile(f));setOnPreparedListener{it.isLooping=true;if(!paused)start()}};root.addView(video,FrameLayout.LayoutParams(-1,-1,Gravity.CENTER))}else{root.addView(ImageView(this).apply{scaleType=ImageView.ScaleType.FIT_CENTER;setImageURI(Uri.fromFile(f))},FrameLayout.LayoutParams(-1,-1))}};val text=listOf(s.optString("title"),s.optString("text"),s.optString("price")).filter{it.isNotBlank()}.joinToString("\n");if(text.isNotBlank())root.addView(TextView(this).apply{this.text=text;textSize=36f;setTextColor(Color.WHITE);setBackgroundColor(0xBB000000.toInt());gravity=17;setPadding(24,16,24,16)},FrameLayout.LayoutParams(-1,if(media.isBlank()) -1 else -2,Gravity.BOTTOM));if(!paused){index++;h.postDelayed(advance,s.optLong("seconds",10).coerceIn(2,3600)*1000)}}
 override fun onDestroy(){active=false;h.removeCallbacksAndMessages(null);video?.stopPlayback();worker.shutdownNow();super.onDestroy()}
}
