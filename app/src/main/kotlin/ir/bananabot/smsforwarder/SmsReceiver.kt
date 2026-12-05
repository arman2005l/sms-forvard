package ir.bananabot.smsforwarder
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import ir.bananabot.smsforwarder.core.*
import ir.bananabot.smsforwarder.data.Prefs
class SmsReceiver:BroadcastReceiver(){override fun onReceive(context:Context,intent:Intent){if(intent.action!=Telephony.Sms.Intents.SMS_RECEIVED_ACTION)return;val p=Prefs.get(context);if(!p.enabled)return;val msgs=Telephony.Sms.Intents.getMessagesFromIntent(intent);if(msgs.isEmpty())return;val sender=msgs.first().originatingAddress?:return;val body=msgs.joinToString(""){it.messageBody.orEmpty()};if(!AllowList.matches(sender,p.senders)||OtpFilter.isOtp(body))return;ForwardWorker.enqueue(context,body,sender,msgs.first().timestampMillis)}}