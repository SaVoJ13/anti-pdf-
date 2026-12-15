package com.savoj.volumpdf.ui.common

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate

/**
 * Налаштування вигляду застосунку. Поки одне: «Кольори зі шпалер» (Material You, Android 12+).
 * За замовчуванням ВИМКНЕНО: палітра Concept F (основний #006194 / #38BDF8) лишається основною (design/approved).
 * Пароль і вміст документів тут не зберігаються.
 */
class AppearancePreferences(context: Context) {

    // Лениво: створення об'єкта не торкається сховища. В ізольованому процесі (сервіс androidx.pdf,
    // isolatedProcess=true) getSharedPreferences кидає IllegalStateException; об'єкт там має бути безпечним.
    private val prefs: SharedPreferences by lazy {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    var dynamicColorsEnabled: Boolean
        get() = prefs.getBoolean(KEY_DYNAMIC_COLORS, DYNAMIC_COLORS_DEFAULT)
        set(value) {
            prefs.edit().putBoolean(KEY_DYNAMIC_COLORS, value).apply()
        }

    /** Вибір теми: за системою (за замовчуванням), завжди світла або завжди темна. */
    var themeMode: ThemeMode
        get() = ThemeMode.fromKey(prefs.getString(KEY_THEME_MODE, null))
        set(value) {
            prefs.edit().putString(KEY_THEME_MODE, value.key).apply()
        }

    companion object {
        const val PREFS_NAME = "appearance_preferences"
        const val KEY_DYNAMIC_COLORS = "dynamic_colors"
        const val KEY_THEME_MODE = "theme_mode"
        const val DYNAMIC_COLORS_DEFAULT = false
    }
}


/** Режим теми застосунку. [key] зберігається в налаштуваннях, [nightMode] — значення AppCompatDelegate. */
enum class ThemeMode(val key: String, val nightMode: Int) {
    SYSTEM("system", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM),
    LIGHT("light", AppCompatDelegate.MODE_NIGHT_NO),
    DARK("dark", AppCompatDelegate.MODE_NIGHT_YES);

    companion object {
        /** Невідоме або порожнє значення означає «як у системі». */
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}
