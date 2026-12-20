package com.jarvisx.app.data

import android.content.Context

class Settings(ctx: Context) {
    private val p = ctx.getSharedPreferences("jarvis", Context.MODE_PRIVATE)

    var mode: String
        get() = p.getString("mode", "offline") ?: "offline"
        set(v) = p.edit().putString("mode", v).apply()

    var backendUrl: String
        get() = p.getString("url", "") ?: ""
        set(v) = p.edit().putString("url", v.trim().trimEnd('/')).apply()

    var backendToken: String
        get() = p.getString("token", "") ?: ""
        set(v) = p.edit().putString("token", v.trim()).apply()

    var saveHistory: Boolean
        get() = p.getBoolean("save", true)
        set(v) = p.edit().putBoolean("save", v).apply()

    var maleVoice: Boolean
        get() = p.getBoolean("male", true)
        set(v) = p.edit().putBoolean("male", v).apply()

    fun habit(day: String, i: Int): Boolean = p.getBoolean("h_${day}_$i", false)
    fun setHabit(day: String, i: Int, v: Boolean) = p.edit().putBoolean("h_${day}_$i", v).apply()
}
