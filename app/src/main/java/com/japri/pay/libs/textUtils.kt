package com.japri.pay.libs

import android.annotation.SuppressLint
import android.content.ContentResolver
import android.content.Context
import android.util.Base64
import android.widget.ImageView
import com.japri.pay.R
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import androidx.core.content.edit
import android.provider.Settings

fun formatIso(isoString: String): String {
    val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
    inputFormat.timeZone = TimeZone.getTimeZone("UTC")

    val outputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    outputFormat.timeZone = TimeZone.getTimeZone("Asia/Jakarta")

    val date = inputFormat.parse(isoString)
    return outputFormat.format(date!!)
}
fun getOperator(newText: String,imageViews: ImageView? = null) : String {
    if (newText.length >= 4) {
        val prefix = newText.take(4).filter { it.isDigit() }
        if (prefix.length == 4) {
            val provider = when {
                Regex("^(0811|0812|0813|0821|0822|0823|0851|0852|0853)").containsMatchIn(prefix) -> "TELKOMSEL"
                Regex("^(0814|0815|0816|0855|0856|0857|0858)").containsMatchIn(prefix) -> "INDOSAT"
                Regex("^(0817|0818|0819|0859|0877|0878)").containsMatchIn(prefix) -> "XL"
                Regex("^(0895|0896|0897|0898|0899)").containsMatchIn(prefix) -> "TRI"
                Regex("^(0881|0882|0883|0884|0885|0886|0887)").containsMatchIn(prefix) -> "SMARTFREN"
                Regex("^(0831|0832|0833|0838)").containsMatchIn(prefix) -> "AXIS"
                else -> ""
            }
            when(provider){
                "TELKOMSEL"->{
                    imageViews?.setImageResource(R.drawable.telkomsel)
                }
                "INDOSAT"->{
                    imageViews?.setImageResource(R.drawable.indosat)
                }
                "XL"->{
                    imageViews?.setImageResource(R.drawable.xl)
                }
                "TRI"->{
                    imageViews?.setImageResource(R.drawable.three)
                }
                "SMARTFREN"->{
                    imageViews?.setImageResource(R.drawable.smartfren)
                }
                "AXIS"->{
                    imageViews?.setImageResource(R.drawable.axis)
                }
            }
            return provider
        }
    }
    return ""
}
private const val ALGORITHM = "AES/CBC/PKCS5Padding"
private const val KEY_SIZE = 32

private fun getKey(key: String): SecretKeySpec {
    val paddedKey = key.padEnd(KEY_SIZE, '0').substring(0, KEY_SIZE)
    return SecretKeySpec(paddedKey.toByteArray(), "AES")
}
fun encrypt(plainText: String, secret: String): String {
    val cipher = Cipher.getInstance(ALGORITHM)
    val keySpec = getKey(secret)
    val iv = ByteArray(16)
    SecureRandom().nextBytes(iv)
    cipher.init(Cipher.ENCRYPT_MODE, keySpec, IvParameterSpec(iv))
    val encrypted = cipher.doFinal(plainText.toByteArray())
    val result = iv + encrypted
    return Base64.encodeToString(result, Base64.DEFAULT)
}

fun decrypt(encryptedBase64: String, secret: String): String {
    val data = Base64.decode(encryptedBase64, Base64.DEFAULT)
    val iv = data.copyOfRange(0, 16)
    val encrypted = data.copyOfRange(16, data.size)
    val cipher = Cipher.getInstance(ALGORITHM)
    val keySpec = getKey(secret)
    cipher.init(Cipher.DECRYPT_MODE, keySpec, IvParameterSpec(iv))
    val decrypted = cipher.doFinal(encrypted)
    return String(decrypted)
}

@SuppressLint("HardwareIds")
fun getDeviceId(contentResolver: ContentResolver): String {
    return Settings.Secure.getString(
        contentResolver,
        Settings.Secure.ANDROID_ID
    )
}
