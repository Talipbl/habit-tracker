package com.talipblnd.habittracker.data.preferences

import android.content.Context
import android.content.SharedPreferences
import com.talipblnd.habittracker.domain.AppLanguageMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Device-local language preference. SharedPreferences is used so Application/Activity
 * can read the choice synchronously in attachBaseContext.
 */
@Singleton
class AppLanguageStore internal constructor(
    private val prefs: SharedPreferences?
) {
    @Inject
    constructor(@ApplicationContext context: Context) : this(
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    )

    private val _mode = MutableStateFlow(read(prefs))
    val mode: StateFlow<AppLanguageMode> = _mode.asStateFlow()

    fun current(): AppLanguageMode = _mode.value

    fun setLanguageMode(mode: AppLanguageMode) {
        prefs?.edit()?.putString(KEY_MODE, mode.name)?.apply()
        _mode.value = mode
    }

    companion object {
        const val PREFS_NAME = "app_language"
        const val KEY_MODE = "language_mode"

        fun inMemory(): AppLanguageStore = AppLanguageStore(prefs = null)

        fun read(context: Context): AppLanguageMode =
            read(context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE))

        fun read(prefs: SharedPreferences?): AppLanguageMode {
            val raw = prefs?.getString(KEY_MODE, null) ?: return AppLanguageMode.SYSTEM
            return runCatching { AppLanguageMode.valueOf(raw) }.getOrDefault(AppLanguageMode.SYSTEM)
        }
    }
}
