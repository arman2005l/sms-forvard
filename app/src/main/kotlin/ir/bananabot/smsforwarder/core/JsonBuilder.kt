package ir.bananabot.smsforwarder.core
import org.json.JSONObject
fun buildPayload(smsBody:String)=JSONObject().put("sms_body",smsBody).toString()
object JsonBuilder { fun buildPayload(smsBody:String)=ir.bananabot.smsforwarder.core.buildPayload(smsBody) }