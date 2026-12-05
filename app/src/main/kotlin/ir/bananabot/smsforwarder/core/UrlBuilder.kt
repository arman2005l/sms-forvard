package ir.bananabot.smsforwarder.core
import java.net.URI
private fun compose(base:String,port:String,path:String):String { val t=base.trim().trimEnd('/'); require(t.isNotEmpty()); val u=URI(t); require(u.scheme=="http"||u.scheme=="https"); require(u.host!=null); val p=port.trim().takeIf{it.isNotEmpty()}?.also{require(it.all(Char::isDigit)&&it.toInt() in 1..65535)}?.toInt()?:u.port; return URI(u.scheme,u.userInfo,u.host,p,u.path?.trimEnd('/')?.takeIf{it.isNotEmpty()},null,null).toASCIIString().trimEnd('/')+path }
fun buildWebhookUrl(baseUrl:String,port:String) = compose(baseUrl,port,"/webhook/payment/")
fun buildHealthUrl(baseUrl:String,port:String)=compose(baseUrl,port,"/")
object UrlBuilder { fun webhook(raw:String,port:String="")=buildWebhookUrl(raw,port); fun health(raw:String,port:String="")=buildHealthUrl(raw,port); fun base(raw:String,port:String="")=buildHealthUrl(raw,port).trimEnd('/') }