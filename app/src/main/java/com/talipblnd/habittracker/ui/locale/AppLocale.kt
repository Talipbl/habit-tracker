package com.talipblnd.habittracker.ui.locale

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.view.ContextThemeWrapper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.data.preferences.AppLanguageStore
import com.talipblnd.habittracker.domain.AppLanguageMode
import java.util.Locale

object AppLocale {
    fun wrap(base: Context): Context {
        val systemLocale = deviceSystemLocale(base)
        val mode = AppLanguageStore.read(base)
        return wrap(base, mode, systemLocale)
    }

    fun wrap(base: Context, mode: AppLanguageMode, systemLocale: Locale): Context {
        val locale = AppLanguage.resolvedLocale(mode, systemLocale)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
    }

    /**
     * Resolves the real device/per-app system locale without being affected by
     * in-app [createConfigurationContext] overrides or [Locale.setDefault].
     */
    fun deviceSystemLocale(context: Context? = null): Locale {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && context != null) {
            val appLocales = runCatching {
                context.getSystemService(LocaleManager::class.java)?.applicationLocales
            }.getOrNull()
            if (appLocales != null && !appLocales.isEmpty) {
                return appLocales[0]
            }
        }
        val systemLocales = runCatching {
            Resources.getSystem().configuration.locales
        }.getOrNull()
        if (systemLocales != null && !systemLocales.isEmpty) {
            return systemLocales[0]
        }
        val contextLocales = context?.resources?.configuration?.locales
        if (contextLocales != null && !contextLocales.isEmpty) {
            return contextLocales[0]
        }
        return Locale.getDefault()
    }

    fun primaryLocale(configuration: Configuration): Locale {
        val locales = configuration.locales
        return if (locales.isEmpty) Locale.getDefault() else locales[0]
    }
}

@Composable
fun ProvideAppLocale(
    languageMode: AppLanguageMode,
    content: @Composable () -> Unit
) {
    val baseContext = LocalContext.current
    val baseConfig = LocalConfiguration.current
    val systemLocale = AppLocale.deviceSystemLocale(baseContext)
    val resolvedLocale = AppLanguage.resolvedLocale(languageMode, systemLocale)

    SideEffect {
        Locale.setDefault(resolvedLocale)
    }

    val localizedConfig = remember(baseConfig, resolvedLocale) {
        Configuration(baseConfig).apply {
            setLocale(resolvedLocale)
            setLayoutDirection(resolvedLocale)
        }
    }
    val localizedContext = remember(baseContext, resolvedLocale, baseConfig) {
        ContextThemeWrapper(baseContext, R.style.Theme_HabitTracker).apply {
            applyOverrideConfiguration(
                Configuration().apply {
                    setLocale(resolvedLocale)
                    setLayoutDirection(resolvedLocale)
                }
            )
        }
    }

    CompositionLocalProvider(
        LocalConfiguration provides localizedConfig,
        LocalContext provides localizedContext,
        content = content
    )
}

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun Context.findComponentActivity(): ComponentActivity =
    findActivity() as? ComponentActivity
        ?: error("ComponentActivity not found in context hierarchy: $this")
