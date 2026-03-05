@file:Suppress("DEPRECATION")

package com.japri.pay.libs

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import androidx.core.content.edit

object BiometricHelper {
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "KEY_MEMBER_CODE"
    private const val PREF_NAME = "bio_prefs"
    private const val KEY_IV = "iv"
    private const val KEY_CT = "ct"

    /** Cek device support biometrik (bukan status enable fitur) */
    fun isAvailable(context: Context): Boolean {
        val res = BiometricManager.from(context)
            .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        return res == BiometricManager.BIOMETRIC_SUCCESS
    }

    /** Cek apakah login biometrik SUDAH diaktifkan (ada blob tersimpan) */
    fun isEnabled(context: Context): Boolean {
        val pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return pref.getString(KEY_IV, null) != null &&
                pref.getString(KEY_CT, null) != null
    }

    /** Aktifkan: encrypt codeMember → simpan blob */
    fun enableBiometric(
        activity: FragmentActivity,
        codeMember: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val cipher = getEncryptCipher()
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Aktifkan Login Biometrik")
            .setSubtitle("Gunakan sidik jari/wajah untuk login cepat")
            .setNegativeButtonText("Batal")
            .build()

        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    try {
                        val crypto = result.cryptoObject?.cipher!!
                        val ct = crypto.doFinal(codeMember.toByteArray(Charsets.UTF_8))
                        val iv = crypto.iv
                        saveBlob(activity, iv, ct)
                        onSuccess()
                    } catch (e: Exception) {
                        onError(e.message ?: "Error")
                    }
                }
                override fun onAuthenticationError(code: Int, err: CharSequence) {
                    onError(err.toString())
                }
            }
        )

        prompt.authenticate(promptInfo, BiometricPrompt.CryptoObject(cipher))
    }

    /** Nonaktifkan: hapus blob + (opsional) hapus key di Keystore */
    fun disableBiometric(context: Context) {
        // hapus blob
        val pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        pref.edit { clear() }

        // (opsional) hapus key agar bener-bener reset
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        if (ks.containsAlias(KEY_ALIAS)) ks.deleteEntry(KEY_ALIAS)
    }

    /** Login: decrypt blob → dapat codeMember */
    fun biometricLogin(
        activity: FragmentActivity,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val blob = loadBlob(activity) ?: return onError("Belum diaktifkan")
        val cipher = getDecryptCipher(blob.first)

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Login Biometrik")
            .setSubtitle("Gunakan sidik jari/wajah")
            .setNegativeButtonText("Batal")
            .build()

        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    try {
                        val crypto = result.cryptoObject?.cipher!!
                        val plain = crypto.doFinal(blob.second)
                        val codeMember = String(plain, Charsets.UTF_8)
                        onSuccess(codeMember)
                    } catch (e: Exception) {
                        onError(e.message ?: "Error")
                    }
                }
                override fun onAuthenticationError(code: Int, err: CharSequence) {
                    onError(err.toString())
                }
            }
        )
        prompt.authenticate(promptInfo, BiometricPrompt.CryptoObject(cipher))
    }

    // ----------------- internal utils ----------------- //
    private fun getOrCreateKey(): SecretKey {
        val ks = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        ks.getKey(KEY_ALIAS, null)?.let { return it as SecretKey }

        val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        ).run {
            setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            setUserAuthenticationRequired(true)           // wajib autentikasi user (biometrik/device cred)
            setUserAuthenticationValidityDurationSeconds(0) // 0 = harus autentik tiap kali
            // Opsional: invalid kalau sidik jari ditambah
            setInvalidatedByBiometricEnrollment(true)
            build()
        }
        keyGen.init(spec)
        return keyGen.generateKey()
    }

    private fun getEncryptCipher(): Cipher {
        val key = getOrCreateKey()
        return Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.ENCRYPT_MODE, key)
        }
    }

    private fun getDecryptCipher(iv: ByteArray): Cipher {
        val key = getOrCreateKey()
        return Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        }
    }

    private fun saveBlob(context: Context, iv: ByteArray, ct: ByteArray) {
        val pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        pref.edit {
            putString(KEY_IV, Base64.encodeToString(iv, Base64.NO_WRAP))
            putString(KEY_CT, Base64.encodeToString(ct, Base64.NO_WRAP))
        }
    }

    private fun loadBlob(context: Context): Pair<ByteArray, ByteArray>? {
        val pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val iv = pref.getString(KEY_IV, null) ?: return null
        val ct = pref.getString(KEY_CT, null) ?: return null
        return Pair(
            Base64.decode(iv, Base64.NO_WRAP),
            Base64.decode(ct, Base64.NO_WRAP)
        )
    }
}