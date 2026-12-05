package ir.bananabot.smsforwarder
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.*
import ir.bananabot.smsforwarder.data.Prefs
class DisclosureActivity:Activity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);val p=Prefs.get(this);if(p.firstRunDone){startActivity(Intent(this,MainActivity::class.java));finish();return};val box=LinearLayout(this).apply{orientation=1;layoutDirection=2;setPadding(32,32,32,32)};box.addView(TextView(this).apply{text=getString(R.string.disclosure);textSize=18f});box.addView(Button(this).apply{text=getString(R.string.agree);setOnClickListener{p.firstRunDone=true;startActivity(Intent(this@DisclosureActivity,MainActivity::class.java));finish()}});setContentView(ScrollView(this).apply{addView(box)})}}