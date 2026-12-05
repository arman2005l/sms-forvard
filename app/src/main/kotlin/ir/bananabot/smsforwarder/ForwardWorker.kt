package ir.bananabot.smsforwarder
import android.content.Context
import androidx.work.*
import ir.bananabot.smsforwarder.data.Prefs
import ir.bananabot.smsforwarder.network.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
class ForwardWorker(c:Context,p:WorkerParameters):CoroutineWorker(c,p){ override suspend fun doWork():Result {val prefs=Prefs.get(applicationContext);if(!prefs.enabled)return Result.success();val body=inputData.getString("body")?:return Result.failure();return when(val r=WebhookClient.forward(body,prefs)){is ForwardResult.Success->{prefs.status="تحویل شد: ${r.message}";Result.success()};is ForwardResult.NoRetry->{prefs.status=r.message;Result.failure()};is ForwardResult.Error->{prefs.status=r.message;Result.failure()};is ForwardResult.Retry->{if(runAttemptCount>=29){prefs.status="پس از تلاش‌های مکرر: ${r.message}";Result.failure()}else Result.retry()}} }
 companion object {fun enqueue(c:Context,body:String,sender:String,time:Long){val d=workDataOf("body" to body,"sender" to sender,"timestamp" to time);val q=OneTimeWorkRequestBuilder<ForwardWorker>().setInputData(d).setBackoffCriteria(BackoffPolicy.EXPONENTIAL,30,TimeUnit.SECONDS).build();WorkManager.getInstance(c).enqueue(q)}}
}