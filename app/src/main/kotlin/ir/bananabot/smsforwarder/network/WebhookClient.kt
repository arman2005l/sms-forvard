package ir.bananabot.smsforwarder.network
import ir.bananabot.smsforwarder.core.*
import ir.bananabot.smsforwarder.data.Prefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.io.IOException
sealed class ForwardResult { data class Success(val message:String):ForwardResult(); data class NoRetry(val message:String):ForwardResult(); data class Retry(val message:String):ForwardResult(); data class Error(val message:String):ForwardResult() }
object WebhookClient {
 private fun request(url:String,method:String,secret:String?,body:String?):Pair<Int,String>{ val c=URL(url).openConnection() as HttpURLConnection; try { c.requestMethod=method;c.connectTimeout=15000;c.readTimeout=30000;c.setRequestProperty("Accept","application/json"); if(secret!=null){c.doOutput=true;c.setRequestProperty("Content-Type","application/json; charset=utf-8");c.setRequestProperty("X-Webhook-Secret",secret);c.outputStream.use{it.write(body!!.toByteArray(Charsets.UTF_8))}};val code=c.responseCode;val stream=if(code>=400)c.errorStream else c.inputStream;return code to (stream?.bufferedReader(Charsets.UTF_8)?.use{it.readText()}?:"") } finally { c.disconnect() } }
 suspend fun forward(body:String,prefs:Prefs):ForwardResult=withContext(Dispatchers.IO){ try { val url=buildWebhookUrl(prefs.url,prefs.port);if(prefs.https&&!url.startsWith("https://",true))return@withContext ForwardResult.Error("HTTPS required");val (code,text)=request(url,"POST",prefs.secret,buildPayload(body));when(code){200->ForwardResult.Success(runCatching{JSONObject(text).optString("error").takeIf{it.isNotBlank()&&it!="null"}?:"ok"}.getOrDefault("ok"));401->ForwardResult.NoRetry("401 wrong secret");403->ForwardResult.NoRetry("403 not configured");404->ForwardResult.NoRetry("404 wrong path");400->ForwardResult.NoRetry("400 invalid body");429->ForwardResult.Retry("HTTP 429");in 500..599->ForwardResult.Retry("HTTP $code");else->ForwardResult.NoRetry("HTTP $code")} }catch(e:IOException){ForwardResult.Retry("Network error")}catch(e:Exception){ForwardResult.Error(e.message?:"Request error")} }
 suspend fun healthCheck(baseUrl:String,port:String):String=withContext(Dispatchers.IO){try{val(code,body)=request(buildHealthUrl(baseUrl,port),"GET");"HTTP $code: ${body.take(200)}"}catch(e:Exception){"خطا: ${e.message?:"اتصال ناموفق"}"}}
}