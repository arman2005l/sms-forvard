package ir.bananabot.smsforwarder
import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.WindowManager
import android.widget.*
import androidx.core.app.ActivityCompat
import ir.bananabot.smsforwarder.data.Prefs
import ir.bananabot.smsforwarder.network.WebhookClient
import kotlinx.coroutines.*
class MainActivity:Activity(){private val scope=CoroutineScope(SupervisorJob()+Dispatchers.Main);override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.setFlags(WindowManager.LayoutParams.FLAG_SECURE,WindowManager.LayoutParams.FLAG_SECURE);val p=Prefs.get(this);val col=LinearLayout(this).apply{orientation=1;layoutDirection=2;setPadding(28,20,28,24)}
 fun edit(h:String,v:String,password:Boolean=false)=EditText(this).apply{hint=h;setText(v);if(password)inputType=InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD}
 val url=edit(getString(R.string.url),p.url);val port=edit(getString(R.string.port),p.port);val sec=edit(getString(R.string.secret),p.secret,true);val senders=edit(getString(R.string.senders),p.senders);listOf(url,port,sec,senders).forEach{col.addView(it)}
 val on=Switch(this).apply{text=getString(R.string.enabled);isChecked=p.enabled};val tls=Switch(this).apply{text=getString(R.string.https);isChecked=p.https};col.addView(on);col.addView(tls)
 val warn=TextView(this).apply{text=getString(R.string.warning);setTextColor(0xffc62828.toInt())};col.addView(warn);url.addTextChangedListener(object:android.text.TextWatcher{override fun beforeTextChanged(s:CharSequence?,st:Int,c:Int,a:Int){};override fun onTextChanged(s:CharSequence?,st:Int,b:Int,c:Int){warn.visibility=if(s.toString().trim().startsWith("http://",true))android.view.View.VISIBLE else android.view.View.GONE};override fun afterTextChanged(e:android.text.Editable?){} })
 val status=TextView(this).apply{text="وضعیت: ${p.status}"};col.addView(status)
 fun save():Boolean{if(url.text.isNullOrBlank()||senders.text.isNullOrBlank()){Toast.makeText(this,"نشانی و فهرست فرستنده‌ها الزامی است",Toast.LENGTH_LONG).show();return false};p.url=url.text.toString().trim();p.port=port.text.toString().trim();p.secret=sec.text.toString();p.senders=senders.text.toString();p.enabled=on.isChecked;p.https=tls.isChecked;p.status="تنظیمات ذخیره شد";status.text="وضعیت: ${p.status}";return true}
 col.addView(Button(this).apply{text=getString(R.string.save);setOnClickListener{save()}});col.addView(Button(this).apply{text=getString(R.string.permission);setOnClickListener{ActivityCompat.requestPermissions(this@MainActivity,arrayOf(Manifest.permission.RECEIVE_SMS),11)}})
 col.addView(Button(this).apply{text=getString(R.string.test);setOnClickListener{if(!save())return@setOnClickListener;status.text="در حال بررسی…";scope.launch{val result=withContext(Dispatchers.IO){val h=WebhookClient.healthCheck(p.url,p.port);if(p.https&&!p.url.startsWith("https://",true))"HTTPS الزامی است" else h+" | "+runCatching{WebhookClient.forward("test",p)}.getOrElse{"خطا: ${it.message}"}};p.status=result;status.text="وضعیت: $result"}}})
 col.addView(Button(this).apply{text=getString(R.string.battery);setOnClickListener{runCatching{startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:$packageName"))) }.onFailure{startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))}}});setContentView(ScrollView(this).apply{addView(col)})}
override fun onResume(){super.onResume()};override fun onDestroy(){scope.cancel();super.onDestroy()}}
