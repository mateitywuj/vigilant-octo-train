package ai.venice.trustwatch

import android.content.Context
import android.util.Log
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object Sender {

    fun send(ctx: Context, text: String) {
        val p = ctx.getSharedPreferences("cfg", Context.MODE_PRIVATE)
        val token = p.getString("token", "") ?: ""
        val chat = p.getString("chat", "") ?: ""
        if (token.isBlank() || chat.isBlank()) return

        Thread {
            try {
                val body = "chat_id=" + URLEncoder.encode(chat, "UTF-8") +
                        "&text=" + URLEncoder.encode(text, "UTF-8")
                val c = URL("https://api.telegram.org/bot$token/sendMessage")
                    .openConnection() as HttpURLConnection
                c.requestMethod = "POST"
                c.doOutput = true
                c.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                c.outputStream.use { it.write(body.toByteArray()) }
                c.responseCode
                c.inputStream?.close()
            } catch (e: Exception) {
                Log.e("TW", "send failed", e)
            }
        }.start()
    }
}
