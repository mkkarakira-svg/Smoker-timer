package com.smokertimer.app
import android.app.*
import android.os.*
import android.content.*
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.provider.Settings
import android.view.Gravity
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity: Activity(){
 fun smokingDayKey(ms:Long=System.currentTimeMillis()):String{
  val cal=Calendar.getInstance().apply{timeInMillis=ms;add(Calendar.HOUR_OF_DAY,-4)}
  return SimpleDateFormat("yyyyMMdd",Locale.US).format(cal.time)
 }
 fun dayTimes(key:String):List<Long> = (prefs.getString("times_"+key,"") ?: "").split(",").mapNotNull { value -> value.toLongOrNull() }
 fun currentDayCount():Int=dayTimes(smokingDayKey()).size
 fun currentMonthTotal():Int{
  val mk=smokingDayKey().take(6);var total=0
  prefs.all.keys.filter{it.startsWith("times_")&&it.removePrefix("times_").startsWith(mk)}.forEach{key->total+=(prefs.getString(key,"")?:"").split(",").count{it.toLongOrNull()!=null}}
  return total
 }
 lateinit var count:TextView; lateinit var monthCount:TextView; lateinit var timer:TextView; lateinit var last:TextView; lateinit var status:TextView; lateinit var muteBtn:Button
 var interval=60; var end=0L; var n=0; var lastMs=0L; val h=Handler(Looper.getMainLooper())
 val prefs by lazy{getSharedPreferences("smoke",MODE_PRIVATE)}
 override fun onCreate(b:Bundle?){super.onCreate(b);val today=smokingDayKey();if(prefs.getString("day","")!=today){val old=prefs.getInt("count",0);val month=SimpleDateFormat("yyyyMM",Locale.US).format(Date());prefs.edit().putInt("day_"+prefs.getString("day",""),old).putInt("month_"+month,prefs.getInt("month_"+month,0)+old).putInt("count",0).putString("day",today).putLong("end",0).putLong("last",0).apply()};n=currentDayCount();prefs.edit().putInt("count",n).apply();end=prefs.getLong("end",0);lastMs=prefs.getLong("last",0);interval=prefs.getInt("interval",60)
 if(Build.VERSION.SDK_INT>=31){val am=getSystemService(ALARM_SERVICE) as AlarmManager;if(!am.canScheduleExactAlarms())try{startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))}catch(_:Exception){}}
 if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=PackageManager.PERMISSION_GRANTED)requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"),9)
 fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 val scroll=ScrollView(this).apply{isFillViewport=true;setBackgroundColor(Color.rgb(250,243,229))}
 val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(18),dp(12),dp(18),dp(18));setBackgroundColor(Color.rgb(250,243,229))}
 scroll.addView(root)
 fun tv(t:String,s:Float)=TextView(this).apply{text=t;textSize=s;setTextColor(Color.rgb(45,66,57));gravity=Gravity.CENTER}
 fun buttonBg(color:Int)=GradientDrawable().apply{setColor(color);cornerRadius=dp(16).toFloat();setStroke(dp(1),Color.rgb(205,213,190))}
 fun pretty(b:Button,color:Int=Color.rgb(235,239,222)){b.setTextColor(if(color==Color.rgb(48,100,78)) Color.WHITE else Color.rgb(45,66,57));b.textSize=14f;b.isAllCaps=false;b.background=buttonBg(color);b.backgroundTintList=null;b.stateListAnimator=null;b.minHeight=0;b.minimumHeight=0;b.minWidth=0;b.minimumWidth=0;b.setPadding(dp(8),0,dp(8),0);b.gravity=Gravity.CENTER;b.includeFontPadding=false}
 fun fixBtn(b:Button){b.setPadding(dp(8),0,dp(8),0);b.gravity=Gravity.CENTER;b.includeFontPadding=false;b.minHeight=0;b.minimumHeight=0}
 root.background=GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,intArrayOf(Color.rgb(245,225,198),Color.rgb(250,243,229)))
 root.addView(tv("A little better",26f).apply{setPadding(0,dp(18),0,dp(8))})
 root.addView(tv("Every extra minute is progress",14f))
 val hero=FrameLayout(this)
 val landscape=object:android.view.View(this){
 val p=android.graphics.Paint(3)
 override fun onDraw(c:android.graphics.Canvas){
 val w=width.toFloat();val h=height.toFloat()
 p.shader=android.graphics.LinearGradient(0f,0f,0f,h,intArrayOf(Color.rgb(248,211,167),Color.rgb(255,242,210)),null,android.graphics.Shader.TileMode.CLAMP);c.drawRoundRect(0f,0f,w,h,dp(24).toFloat(),dp(24).toFloat(),p);p.shader=null
 p.color=Color.rgb(255,246,207);c.drawCircle(w*.78f,h*.25f,h*.16f,p)
 fun ridge(color:Int,points:FloatArray){p.color=color;val path=android.graphics.Path();path.moveTo(0f,h);for(i in points.indices step 2)path.lineTo(points[i]*w,points[i+1]*h);path.lineTo(w,h);path.close();c.drawPath(path,p)}
 ridge(Color.rgb(159,184,155),floatArrayOf(0f,.68f,.2f,.43f,.42f,.73f,.65f,.47f,1f,.72f))
 ridge(Color.rgb(87,135,110),floatArrayOf(0f,.83f,.24f,.66f,.52f,.87f,.8f,.64f,1f,.78f))
 ridge(Color.rgb(48,100,78),floatArrayOf(0f,.91f,.33f,.82f,.62f,.94f,1f,.85f))
 }}
 hero.addView(landscape,FrameLayout.LayoutParams(-1,-1))
 val overlay=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.TOP or Gravity.CENTER_HORIZONTAL;setPadding(0,dp(18),0,0)}
 overlay.addView(tv("YOUR NEXT MOMENT",12f))
 timer=tv("Ready",52f);timer.typeface=android.graphics.Typeface.create("sans-serif-light",0);overlay.addView(timer)
 hero.addView(overlay,FrameLayout.LayoutParams(-1,-1))
 root.addView(hero,LinearLayout.LayoutParams(-1,dp(200)).apply{setMargins(0,dp(10),0,dp(10))})
 count=tv(n.toString()+" cigarettes today",20f);root.addView(count)
 monthCount=tv("This month  •  "+currentMonthTotal()+" cigarettes",13f)
 count.visibility=if(prefs.getBoolean("hide_count",false)) android.view.View.GONE else android.view.View.VISIBLE
 last=tv(if(lastMs>0)"Last cigarette  •  "+SimpleDateFormat("HH:mm",Locale.getDefault()).format(Date(lastMs)) else "Last cigarette  •  —",13f);root.addView(last)
 muteBtn=Button(this).apply{text=if(prefs.getBoolean("muted",false)) "MUTE • OFF" else "SOUND • ON";pretty(this);setOnClickListener{val m=!prefs.getBoolean("muted",false);prefs.edit().putBoolean("muted",m).apply();text=if(m)"MUTE • OFF" else "SOUND • ON"}}
 
 root.addView(muteBtn,2,LinearLayout.LayoutParams(-1,dp(48)))
 root.addView(Button(this).apply{text="Log a cigarette";textSize=18f;setOnClickListener{smoked()};pretty(this,Color.rgb(48,100,78))},LinearLayout.LayoutParams(-1,dp(58)).apply{setMargins(0,dp(6),0,dp(6))})
 val settings=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;visibility=android.view.View.GONE}
 settings.addView(Button(this).apply{text="◷  LOG EARLIER";pretty(this);setOnClickListener{val cal=Calendar.getInstance();TimePickerDialog(this@MainActivity,{_,hh,mm->val t=Calendar.getInstance().apply{set(Calendar.HOUR_OF_DAY,hh);set(Calendar.MINUTE,mm);set(Calendar.SECOND,0);set(Calendar.MILLISECOND,0)}.timeInMillis;if(t<=System.currentTimeMillis()){n++;lastMs=t;end=t+interval*60000L;val dk=smokingDayKey(t);val tk="times_"+dk;val oldTimes=prefs.getString(tk,"")?:"";prefs.edit().putInt("count",n).putInt("day_"+dk,n).putString(tk,if(oldTimes.isEmpty())t.toString() else oldTimes+","+t).putLong("last",t).putLong("end",end).apply();count.text=n.toString()+" cigarettes today";n=currentDayCount();count.text=n.toString()+" cigarettes today";monthCount.text="This month  •  "+currentMonthTotal()+" cigarettes";last.text="Last cigarette  •  "+SimpleDateFormat("HH:mm",Locale.getDefault()).format(Date(t));if(end>System.currentTimeMillis())schedule();status.text="✓ Earlier cigarette logged"}else Toast.makeText(this@MainActivity,"Choose an earlier time",Toast.LENGTH_SHORT).show()},cal.get(Calendar.HOUR_OF_DAY),cal.get(Calendar.MINUTE),true).show()}},LinearLayout.LayoutParams(-1,dp(58)).apply{setMargins(0,dp(2),0,dp(8))})
 val intervalLabel=tv("Alarm interval: "+interval+" min",15f);root.addView(intervalLabel);root.addView(tv("CHOOSE INTERVAL",12f).apply{setPadding(0,dp(8),0,dp(5))});val row=LinearLayout(this);listOf(30,45,60,90).forEach{minutes->row.addView(Button(this).apply{text=minutes.toString()+"M";pretty(this,if(interval==minutes)Color.rgb(48,100,78) else Color.rgb(235,239,222));setOnClickListener{interval=minutes;intervalLabel.text="Alarm interval: "+interval+" min";val now=System.currentTimeMillis();end=now+minutes.toLong()*60000L;prefs.edit().putInt("interval",minutes).putLong("end",end).apply();schedule();timer.text=String.format(Locale.US,"%02d:00",minutes);status.text="✓ "+minutes+" minute timer started"}},LinearLayout.LayoutParams(0,dp(56),1f).apply{setMargins(dp(2),0,dp(2),0)})};root.addView(row)
 root.addView(Button(this).apply{text="Custom interval";pretty(this);setOnClickListener{
 val field=EditText(this@MainActivity).apply{inputType=android.text.InputType.TYPE_CLASS_NUMBER;setText(interval.toString())}
 val dialog=AlertDialog.Builder(this@MainActivity).setTitle("Minutes between cigarettes").setView(field).setNegativeButton("Cancel",null).setPositiveButton("Save",null).create()
 dialog.setOnShowListener{dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener{
 val m=field.text.toString().toIntOrNull()
 if(m==null||m !in 1..1440){field.error="Enter 1–1440 minutes"}else{interval=m;intervalLabel.text="Alarm interval: "+interval+" min";end=System.currentTimeMillis()+m*60000L;prefs.edit().putInt("interval",m).putLong("end",end).apply();schedule();status.text="Interval: "+m+" minutes";dialog.dismiss()}
 }};dialog.show()
 }},LinearLayout.LayoutParams(-1,dp(48)))
 val extras=LinearLayout(this)
 root.addView(Button(this).apply{text="+ 5 minutes";pretty(this);setOnClickListener{if(end>0){end=maxOf(end,System.currentTimeMillis())+5*60000L;prefs.edit().putLong("end",end).apply();schedule();status.text="Five extra minutes"}else Toast.makeText(this@MainActivity,"Log a cigarette first",Toast.LENGTH_SHORT).show()}},LinearLayout.LayoutParams(-1,dp(52)).apply{setMargins(0,dp(4),0,dp(4))})
 root.addView(Button(this).apply{text="History · Day by day";pretty(this,Color.rgb(235,239,222));setOnClickListener{val fmt=SimpleDateFormat("yyyyMMdd",Locale.US);val label=SimpleDateFormat("EEE dd MMM",Locale.getDefault());val clock=SimpleDateFormat("HH:mm",Locale.getDefault());val cal=Calendar.getInstance().apply{add(Calendar.HOUR_OF_DAY,-4)};val lines=mutableListOf<String>();for(i in 0..364){val key=fmt.format(cal.time);val raw=prefs.getString("times_"+key,"")?:"";val times=raw.split(",").mapNotNull{it.toLongOrNull()}.sorted();val saved=prefs.getInt("day_"+key,-1);val v=if(times.isNotEmpty()) times.size else saved;if(v>=0||i==0){var best=0L;for(x in 1 until times.size)best=maxOf(best,times[x]-times[x-1]);val gap=if(best>0)"  ⭐ Best gap "+(best/3600000)+"h "+((best/60000)%60)+"m" else "";val detail=if(times.isNotEmpty())"\n"+times.mapIndexed{idx,tm->"   🚬 "+(idx+1)+"   •   "+clock.format(Date(tm))}.joinToString("\n") else "";lines.add("━━━━━━━━━━━━━━━━\n"+label.format(cal.time)+"   •   "+maxOf(v,0)+" cigarettes"+gap+detail)};cal.add(Calendar.DAY_OF_YEAR,-1)};AlertDialog.Builder(this@MainActivity).setTitle("📅 Smoking History").setMessage(if(lines.isEmpty())"No history yet" else lines.joinToString("\n\n")).setPositiveButton("CLOSE",null).show()}},LinearLayout.LayoutParams(-1,dp(48)).apply{setMargins(dp(2),dp(4),dp(2),0)})

 val actions=LinearLayout(this);actions.addView(Button(this).apply{text="↶  UNDO";pretty(this);setOnClickListener{val dk=smokingDayKey();val remaining=dayTimes(dk).dropLast(1);n=remaining.size;prefs.edit().putString("times_"+dk,remaining.joinToString(",")).putInt("day_"+dk,n).apply();monthCount.text="This month  •  "+currentMonthTotal()+" cigarettes";end=0;lastMs=0;(getSystemService(ALARM_SERVICE) as AlarmManager).cancel(PendingIntent.getBroadcast(this@MainActivity,7,Intent(this@MainActivity,AlarmReceiver::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE));prefs.edit().putInt("count",n).putLong("end",0).putLong("last",0).apply();count.text=n.toString()+" cigarettes today";last.text="Last cigarette  •  —"}},LinearLayout.LayoutParams(0,dp(58),1f).apply{setMargins(dp(2),dp(4),dp(2),0)});actions.addView(Button(this).apply{text="☀  NEW DAY";pretty(this,Color.rgb(235,239,222));setOnClickListener{val dk=smokingDayKey();prefs.edit().remove("times_"+dk).putInt("day_"+dk,0).apply();n=0;end=0;lastMs=0;(getSystemService(ALARM_SERVICE) as AlarmManager).cancel(PendingIntent.getBroadcast(this@MainActivity,7,Intent(this@MainActivity,AlarmReceiver::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE));prefs.edit().putInt("count",0).putLong("end",0).putLong("last",0).apply();count.text="0 cigarettes today";last.text="Last cigarette  •  —";status.text="New day started"}},LinearLayout.LayoutParams(0,dp(58),1f).apply{setMargins(dp(2),dp(4),dp(2),0)});settings.addView(actions)
 
 settings.addView(monthCount)
 settings.addView(Button(this).apply{text="Show / hide totals";pretty(this);setOnClickListener{val hide=count.visibility==android.view.View.VISIBLE;count.visibility=if(hide)android.view.View.GONE else android.view.View.VISIBLE;prefs.edit().putBoolean("hide_count",hide).apply()}},LinearLayout.LayoutParams(-1,dp(48)))
 root.addView(Button(this).apply{text="History & tools  ···";pretty(this);setOnClickListener{settings.visibility=if(settings.visibility==android.view.View.VISIBLE)android.view.View.GONE else android.view.View.VISIBLE}},LinearLayout.LayoutParams(-1,dp(48)).apply{setMargins(0,dp(12),0,0)})
 settings.addView(Button(this).apply{text="Test alarm";pretty(this);setOnClickListener{sendBroadcast(Intent(this@MainActivity,AlarmReceiver::class.java));Toast.makeText(this@MainActivity,if(prefs.getBoolean("muted",false))"Sound is muted" else "Alarm test sent",Toast.LENGTH_SHORT).show()}},LinearLayout.LayoutParams(-1,dp(48)))
 root.addView(Button(this).apply{text="+ 10 minutes";pretty(this);setOnClickListener{end=maxOf(end,System.currentTimeMillis())+600000L;prefs.edit().putLong("end",end).apply();schedule();status.text="Ten extra minutes"}},LinearLayout.LayoutParams(-1,dp(44)))
 val stats=tv("",14f);root.addView(stats)
 fun refreshStats(){val yesterday=dayTimes(smokingDayKey(System.currentTimeMillis()-86400000L)).size;val avg=(0..6).map{dayTimes(smokingDayKey(System.currentTimeMillis()-it*86400000L)).size}.average();stats.text="Yesterday: "+yesterday+"  •  7-day average: "+String.format(Locale.US,"%.1f",avg)+"\nDaily goal: "+prefs.getInt("goal",20)}
 refreshStats()
 settings.addView(Button(this).apply{text="Daily goal";pretty(this);setOnClickListener{val field=EditText(this@MainActivity).apply{inputType=2;setText(prefs.getInt("goal",20).toString())};AlertDialog.Builder(this@MainActivity).setTitle("Daily cigarette goal").setView(field).setPositiveButton("Save"){_,_->val g=field.text.toString().toIntOrNull();if(g!=null&&g in 1..200){prefs.edit().putInt("goal",g).apply();refreshStats()}}.setNegativeButton("Cancel",null).show()}},LinearLayout.LayoutParams(-1,dp(48)))
 root.addView(settings)
status=tv("Ready",12f).apply{setPadding(0,dp(10),0,dp(4))};root.addView(status)
 root.addView(tv("Smoker Timer • v3.0.0",11f).apply{setTextColor(Color.rgb(120,145,175));setPadding(0,dp(8),0,dp(10))})
 setContentView(scroll);tick()}
 fun smoked(){
  val now=System.currentTimeMillis()
  val dk=smokingDayKey(now)
  val times=dayTimes(dk)+now
  val nextEnd=now+interval*60000L
  val saved=prefs.edit().putString("day",dk).putInt("count",times.size).putInt("day_"+dk,times.size).putString("times_"+dk,times.joinToString(",")).putLong("end",nextEnd).putLong("last",now).commit()
  if(!saved){status.text="Could not save cigarette. Please try again.";return}
  n=times.size;end=nextEnd;lastMs=now
  count.text=n.toString()+" cigarettes today"
  monthCount.text="This month  •  "+currentMonthTotal()+" cigarettes"
  last.text="Last cigarette  •  "+SimpleDateFormat("HH:mm",Locale.getDefault()).format(Date(now))
  schedule();status.text="✓ Logged"
 }
 fun schedule(){val am=getSystemService(ALARM_SERVICE) as AlarmManager;val pi=PendingIntent.getBroadcast(this,7,Intent(this,AlarmReceiver::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE);try{if(Build.VERSION.SDK_INT>=31&&am.canScheduleExactAlarms())am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,end,pi) else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,end,pi)}catch(e:Exception){am.set(AlarmManager.RTC_WAKEUP,end,pi)}}
 override fun onDestroy(){h.removeCallbacksAndMessages(null);super.onDestroy()}
 fun tick(){if(n!=currentDayCount()){n=currentDayCount();count.text=n.toString()+" cigarettes today"};val d=end-System.currentTimeMillis();timer.text=if(end==0L)"Ready" else if(d<=0)"Done" else String.format(Locale.US,"%02d:%02d",d/60000,(d/1000)%60);h.postDelayed({tick()},1000)}
}