package com.example.upispeaker

import android.content.Context
import android.content.SharedPreferences

object Prefs {
    private const val PREF_FILE = "upi_announcer_prefs"
    private const val KEY_SENDER = "sender_id"

    private fun prefs(ctx: Context): SharedPreferences {
        return ctx.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE)
    }

    fun saveSenderId(ctx: Context, sender: String) {
        prefs(ctx).edit().putString(KEY_SENDER, sender.trim()).apply()
    }

    fun getSenderId(ctx: Context): String {
        return prefs(ctx).getString(KEY_SENDER, "") ?: ""
    }
}
