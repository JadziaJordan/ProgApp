package com.example.prog7312part2ui.net

import android.content.Context
import android.content.SharedPreferences

object TokenStore {
    private const val PREF = "auth_prefs"
    private const val KEY = "jwt_token"

    fun save(context: Context, token: String) {
        prefs(context).edit().putString(KEY, token).apply()
    }

    fun get(context: Context): String? = prefs(context).getString(KEY, null)

    fun clear(context: Context) {
        prefs(context).edit().remove(KEY).apply()
    }

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
}
