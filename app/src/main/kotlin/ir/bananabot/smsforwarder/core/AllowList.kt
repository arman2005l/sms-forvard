package ir.bananabot.smsforwarder.core
fun matches(sender:String,allowListCsv:String):Boolean { val s=sender.trim(); return allowListCsv.split(',').map{it.trim()}.filter{it.isNotEmpty()}.any{e->s.equals(e,true)||(e.all{it.isDigit()}&&s.endsWith(e,true))} }
object AllowList { fun matches(sender:String,allowListCsv:String)=ir.bananabot.smsforwarder.core.matches(sender,allowListCsv) }