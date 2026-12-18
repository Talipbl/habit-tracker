package com.talipblnd.habittracker

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import com.talipblnd.habittracker.ui.locale.AppLocale
import com.talipblnd.habittracker.ui.locale.ProvideAppLocale
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.talipblnd.habittracker.ads.AppOpenAdCoordinator
import com.talipblnd.habittracker.ui.navigation.AppNavigation
import com.talipblnd.habittracker.ui.settings.SettingsViewModel
import com.talipblnd.habittracker.ui.theme.HabitTrackerTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var appOpenAdCoordinator: AppOpenAdCoordinator

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocale.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
            val languageMode by settingsViewModel.languageMode.collectAsStateWithLifecycle()
            ProvideAppLocale(languageMode = languageMode) {
                HabitTrackerTheme(themeMode = settings.themeMode) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        AppNavigation(settingsViewModel = settingsViewModel)
                    }
                }
            }
            // App Open only on cold start when onboarding is already done (not mid-session finish).
            LaunchedEffect(Unit) {
                val completed = settingsViewModel.onboardingCompleted.first { it != null }
                if (completed != true) return@LaunchedEffect
                appOpenAdCoordinator.onColdStart()
            }
        }
    }
}
