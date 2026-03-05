package com.japri.pay.libs

import android.content.Context
import android.content.Intent
import android.webkit.JavascriptInterface
import com.japri.pay.api.updateMigrasi
import com.japri.pay.ui.activity.HomeActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MyJavaScriptInterface(private val context: Context) {
    @JavascriptInterface
    fun goHome() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val code = context.getCodeMember().trim()
                if (code.isNotBlank() && code != "null") {
                    updateMigrasi(code)
                }
            } catch (_: Exception) {
                // Keep navigation working even if migrasi update fails.
            } finally {
                val intent = Intent(context, HomeActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            }
        }
    }
}
