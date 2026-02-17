package com.example.ekavacha

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class LinkHandlerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val url = intent?.data?.toString() ?: return finish()

        if (isSafeUrl(url)) {
            openInChrome(url)
        } else {
            showWarning(url)
        }

        finish()
    }

    private fun isSafeUrl(url: String): Boolean {
        return !url.contains("facebook") // replace with real checks
    }

    private fun openInChrome(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        intent.setPackage("com.android.chrome")
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }

    private fun showWarning(url: String) {
        val intent = Intent(applicationContext, UnsafeLinkDialogActivity::class.java).apply {
            putExtra("url", url)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        applicationContext.startActivity(intent)
    }
}
