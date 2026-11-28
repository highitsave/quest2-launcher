package com.example.quest2launcher

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.*
import android.view.*
import android.widget.*
import android.graphics.drawable.GradientDrawable
import android.media.AudioTrack
import android.media.AudioFormat
import android.media.AudioManager
import kotlin.concurrent.thread
import kotlin.math.*

class MainActivity : Activity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); window.decorView.systemUiVisibility=(View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE); setContentView(Intro(this){ showHome() }); chime() }
 private fun chime(){ thread { try { val sr=22050; val n=sr*2/3; val data=ShortArray(n); for(i in 0 until n){val t=i.toDouble()/sr; val f=if(t<.28)523.25 else 659.25; val env=min(1.0,(n-i).toDouble()/3000); data[i]=(sin(2*PI*f*t)*2600*env).toInt().toShort()}; val a=AudioTrack(AudioManager.STREAM_MUSIC,sr,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT,n*2,AudioTrack.MODE_STATIC); a.write(data,0,n); a.play(); Thread.sleep(900); a.release() }catch(_:Exception){} } }
 private fun showHome(){ val base=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL; setPadding(38,20,38,24); setBackgroundColor(Color.rgb(13,14,17))}; val top=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL}; val title=TextView(this).apply{text="Library";textSize=25f;setTextColor(Color.WHITE); setTypeface(null,1)}; top.addView(title,LinearLayout.LayoutParams(0,60,1f)); val status=TextView(this).apply{textSize=16f;setTextColor(Color.LTGRAY)}; top.addView(status); val settings=TextView(this).apply{text="  ⚙  ";textSize=24f;setTextColor(Color.WHITE);setOnClickListener{ startActivity(Intent(android.provider.Settings.ACTION_SETTINGS)) }}; top.addView(settings); base.addView(top)
 val sc=ScrollView(this); val grid=GridLayout(this).apply{columnCount=4; useDefaultMargins=true}; sc.addView(grid); base.addView(sc,LinearLayout.LayoutParams(-1,0,1f)); val pm=packageManager
 val apps=try { pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),PackageManager.MATCH_ALL).map{it.activityInfo.packageName}.distinct().filter{it!=packageName}.sortedBy{pm.getApplicationLabel(pm.getApplicationInfo(it,0)).toString().lowercase()} }catch(_:Exception){ emptyList() }
 for(pkg in apps){ try{val ai=pm.getApplicationInfo(pkg,0); val tile=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;setPadding(12,12,12,12);background=bg(0xff25282f.toInt(),22)}; val icon=ImageView(this).apply{setImageDrawable(pm.getApplicationIcon(ai));scaleType=ImageView.ScaleType.FIT_CENTER}; tile.addView(icon,LinearLayout.LayoutParams(76,76)); val name=TextView(this).apply{text=pm.getApplicationLabel(ai);textSize=14f;gravity=Gravity.CENTER;setTextColor(Color.WHITE);maxLines=2}; tile.addView(name,LinearLayout.LayoutParams(-1,48)); tile.setOnClickListener{try{startActivity(pm.getLaunchIntentForPackage(pkg))}catch(_:Exception){}}; grid.addView(tile,GridLayout.LayoutParams().apply{width=0;height=145;columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);setMargins(8,12,8,12)})}catch(_:Exception){} }
 if(apps.isEmpty()) { val empty=TextView(this).apply{text="No launchable apps found";textSize=20f;setTextColor(Color.LTGRAY);setPadding(18,30,18,18)};grid.addView(empty) }; status.text="   ${java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT).format(java.util.Date())}   ▰ "; setContentView(base)
 }
 private fun bg(color:Int,r:Float)=GradientDrawable().apply{setColor(color);cornerRadius=r}
}
private class Intro(c:android.content.Context,val done:()->Unit):View(c){val start=System.currentTimeMillis(); val p=Paint(3); init{setBackgroundColor(Color.BLACK);postInvalidateOnAnimation()}; override fun onDraw(c:Canvas){super.onDraw(c);val t=(System.currentTimeMillis()-start)/1000f; val cx=width/2f;val cy=height/2f; p.color=Color.WHITE;p.style=Paint.Style.STROKE;p.strokeWidth=4f; val pulse=1f+0.04f*sin(t*3); c.drawCircle(cx,cy,48*pulse,p); p.style=Paint.Style.FILL; for(i in 0..2){val a=t*1.6f+i*2.1f; c.drawCircle(cx+cos(a)*68,cy+sin(a)*22,5f,p)}; if(t<2.7f)postInvalidateOnAnimation() else if(t<3.35f){alpha=1f-(t-2.7f)/.65f;postInvalidateOnAnimation()}else done() }
}
