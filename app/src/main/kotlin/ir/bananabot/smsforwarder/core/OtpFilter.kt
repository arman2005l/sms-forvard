package ir.bananabot.smsforwarder.core
val OTP_KEYWORDS=listOf("رمز پویا","رمز یکبار مصرف","رمز دوم","کد تایید","کد ورود","otp","cvv2","verification code","one-time","one time password","رمز عبور یکبار","پین","pin code")
fun isOtp(body:String)=OTP_KEYWORDS.any{body.contains(it,true)}
object OtpFilter { val OTP_KEYWORDS=get() ; private fun get()=ir.bananabot.smsforwarder.core.OTP_KEYWORDS; fun isOtp(body:String)=ir.bananabot.smsforwarder.core.isOtp(body) }