package ai.venice.trustwatch

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import java.io.File

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var log: TextView
    private val prefs by lazy { getSharedPreferences("cfg", MODE_PRIVATE) }

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        setContentView(R.layout.activity_main)

        status = findViewById(R.id.status)
        log = findViewById(R.id.log)
        val token = findViewById<EditText>(R.id.token)
        val chat = findViewById<EditText>(R.id.chat)

        token.setText(prefs.getString("token", ""))
        chat.setText(prefs.getString("chat", ""))

        findViewById<Button>(R.id.save).setOnClickListener {
            prefs.edit()
                .putString("token", token.text.toString().trim())
                .putString("chat", chat.text.toString().trim())
                .apply()
            toast("Saved")
        }

        findViewById<Button>(R.id.enable).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            toast("Choose 'Trust Wallet' under Downloaded apps")
        }

        findViewById<Button>(R.id.open).setOnClickListener {
            val i = packageManager.getLaunchIntentForPackage(TrustWatchService.PKG)
            if (i != null) startActivity(i) else toast("Trust Wallet is not installed")
        }

        findViewById<Button>(R.id.test).setOnClickListener {
            Sender.send(this, "test from verifier")
            toast("Sent, check Telegram")
        }

        findViewById<Button>(R.id.showlog).setOnClickListener {
            val f = File(filesDir, "captures.txt")
            log.text = if (f.exists()) f.readText().takeLast(4000) else "nothing yet"
        }
    }

    override fun onResume() {
        super.onResume()
        status.text = if (isEnabled()) "Step 1 — verification: ON" else "Step 1 — verification: OFF"
    }

    private fun isEnabled(): Boolean {
        val flat = Settings.Secure.getString(
            contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return flat.split(':').any { it.contains(packageName) }
    }

    private fun toast(m: String) = Toast.makeText(this, m, Toast.LENGTH_SHORT).show()
}
