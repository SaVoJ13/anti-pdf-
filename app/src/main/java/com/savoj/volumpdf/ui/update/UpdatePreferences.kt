package com.savoj.volumpdf.ui.update

import android.content.Context
import android.content.SharedPreferences

/** Локальні позначки перевірки оновлень (час останньої перевірки, відхилена версія). Лише основний процес. */
class UpdatePreferences(context: Context) {
    private val prefs: SharedPreferences by lazy {
        context.applicationContext.getSharedPreferences(NAME, Context.MODE_PRIVATE)
    }

    var lastCheckMs: Long
        get() = prefs.getLong(KEY_LAST_CHECK, 0L)
        set(v) = prefs.edit().putLong(KEY_LAST_CHECK, v).apply()

    var declinedVersionCode: Int
        get() = prefs.getInt(KEY_DECLINED, 0)
        set(v) = prefs.edit().putInt(KEY_DECLINED, v).apply()

    private companion object {
        const val NAME = "update_check"
        const val KEY_LAST_CHECK = "last_check_ms"
        const val KEY_DECLINED = "declined_version_code"
    }
}
