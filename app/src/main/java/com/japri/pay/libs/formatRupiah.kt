@file:Suppress("DEPRECATION")

package com.japri.pay.libs

import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.widget.TextView
import java.security.MessageDigest
import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(amount: String): String {
    val amountDouble = amount.toDoubleOrNull()
    val format = NumberFormat.getNumberInstance(Locale("in", "ID"))
    return "Rp. "+format.format(amountDouble)
}
fun md5(input: String): String {
    val bytes = MessageDigest.getInstance("MD5").digest(input.toByteArray())
    return bytes.joinToString("") { "%02x".format(it) }
}

fun TextView.setRequiredLabel(label: String) {
    val fullText = "$label *"
    val spannable = SpannableString(fullText)
    spannable.setSpan(
        ForegroundColorSpan(Color.RED),
        fullText.length - 1,
        fullText.length,
        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
    )
    this.text = spannable
}