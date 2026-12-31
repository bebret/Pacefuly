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
    private const val KEY_SENSORY_FRIENDLY = "sensory_friendly"
    private const val KEY_ONBOARDING_SEEN = "onboarding_seen"

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        }
    }

    fun isSignedIn(): Boolean = prefs?.getBoolean(KEY_SIGNED_IN, false) ?: false

    fun displayName(): String? = prefs?.getString(KEY_DISPLAY_NAME, null)

    /** Pilihan "ramah sensorik" dari layar Register; default aktif. */
    fun sensoryFriendly(): Boolean = prefs?.getBoolean(KEY_SENSORY_FRIENDLY, true) ?: true

    fun setSensoryFriendly(value: Boolean) {
        prefs?.edit { putBoolean(KEY_SENSORY_FRIENDLY, value) }
    }

    fun onboardingSeen(): Boolean = prefs?.getBoolean(KEY_ONBOARDING_SEEN, false) ?: false

    fun markOnboardingSeen() {
        prefs?.edit { putBoolean(KEY_ONBOARDING_SEEN, true) }
    }

    fun signIn(displayName: String? = null, sensoryFriendly: Boolean? = null) {
        prefs?.edit {
            putBoolean(KEY_SIGNED_IN, true)
            if (!displayName.isNullOrBlank()) putString(KEY_DISPLAY_NAME, displayName)
            if (sensoryFriendly != null) putBoolean(KEY_SENSORY_FRIENDLY, sensoryFriendly)
        }
    }

    fun signOut() {
        prefs?.edit {
            remove(KEY_SIGNED_IN)
            remove(KEY_DISPLAY_NAME)
        }
    }
}
