package it.pizzeria.common
import java.net.HttpURLConnection
import java.net.URL
object Net {
 fun request(base:String, token:String, path:String, method:String="GET", body:ByteArray?=null):ByteArray {
 val c=URL(base.trimEnd('/')+path).openConnection() as HttpURLConnection
 try { c.connectTimeout=5000; c.readTimeout=15000; c.requestMethod=method; c.setRequestProperty("Authorization","Bearer $token")
 if(body!=null){ c.doOutput=true; c.setRequestProperty("Content-Type","application/octet-stream"); c.outputStream.use{it.write(body)} }
 check(c.responseCode in 200..299){"HTTP ${c.responseCode}"}; return c.inputStream.use{it.readBytes()}
 } finally {c.disconnect()}
 }
}
