package com.example.ekavacha

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class UnsafeLinkDialogActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_unsafe_link)

        val url = intent.getStringExtra("url") ?: return finish()

        findViewById<TextView>(R.id.warningDescription).text = "The following link may be potentially dangerous:\n$url\n\nDo you still want to proceed?"

        findViewById<Button>(R.id.cancelBtn).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.proceedBtn).setOnClickListener {
            val chromeIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                setPackage("com.android.chrome")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                startActivity(chromeIntent)
            } catch (e: Exception) {
                // If Chrome is not installed, use default browser
                val defaultIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(defaultIntent)
            }
            finish()
        }
    }
}
