package com.japri.pay.libs

import android.content.Context
import androidx.core.content.edit

private const val PREF_NAME = "app_session"
private const val KEY_FIRST_INSTALL = "is_first_install"
private const val KEY_LOGIN = "is_login"
private const val KEY_PHONE = "code"

fun Context.isFirstInstall(): Boolean {
    val pref = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    return pref.getBoolean(KEY_FIRST_INSTALL, true)
}

fun Context.setFirstInstall(value: Boolean) {
    val pref = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    pref.edit { putBoolean(KEY_FIRST_INSTALL, value) }
}

fun Context.isLogin(): Boolean {
    val pref = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    return pref.getBoolean(KEY_LOGIN, false)
}

fun Context.saveSession(phone: String) {
    val pref = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    pref.edit { putBoolean(KEY_LOGIN, true) }
    pref.edit { putString(KEY_PHONE, phone) }
}

fun Context.getCodeMember(): String {
    val pref = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    return pref.getString(KEY_PHONE, "") ?: ""
}

fun Context.clearSession() {
    val pref = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    pref.edit { putBoolean(KEY_LOGIN, false) }
    pref.edit { putString(KEY_PHONE, null) }
}
