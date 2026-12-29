package com.example.pacefuly.core.session

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Menyimpan status sesi secara lokal supaya pengguna yang sudah masuk tidak
 * perlu login ulang setiap kali aplikasi dibuka.
 */
object SessionStore {

    private const val PREFS = "pacefuly_session"
    private const val KEY_SIGNED_IN = "signed_in"
    private const val KEY_DISPLAY_NAME = "display_name"

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        }
    }

    fun isSignedIn(): Boolean = prefs?.getBoolean(KEY_SIGNED_IN, false) ?: false

    fun displayName(): String? = prefs?.getString(KEY_DISPLAY_NAME, null)

    fun signIn(displayName: String? = null) {
        prefs?.edit {
            putBoolean(KEY_SIGNED_IN, true)
            if (!displayName.isNullOrBlank()) putString(KEY_DISPLAY_NAME, displayName)
        }
    }

    fun signOut() {
        prefs?.edit {
            remove(KEY_SIGNED_IN)
            remove(KEY_DISPLAY_NAME)
        }
    }
}
