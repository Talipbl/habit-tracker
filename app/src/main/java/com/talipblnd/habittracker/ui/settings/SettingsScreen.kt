package com.talipblnd.habittracker.ui.settings

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarViewWeek
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.data.sync.SyncStatus
import com.talipblnd.habittracker.domain.AppLanguageMode
import com.talipblnd.habittracker.domain.FirstDayOfWeek
import com.talipblnd.habittracker.domain.ThemeMode
import com.talipblnd.habittracker.ui.components.HabitTopBar
import com.talipblnd.habittracker.ui.legal.LegalDocumentType
import com.talipblnd.habittracker.ui.locale.findActivity

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    onBack: (() -> Unit)? = null,
    onOpenLegal: (LegalDocumentType) -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val languageMode by viewModel.languageMode.collectAsStateWithLifecycle()
    val authUser by viewModel.authUser.collectAsStateWithLifecycle()
    val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()
    val authBusy by viewModel.authBusy.collectAsStateWithLifecycle()
    val authMessage by viewModel.authMessage.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val appVersion = remember {
        context.packageManager.getPackageInfo(context.packageName, 0)
            .versionName
            ?.takeIf { it.isNotBlank() }
            ?: "—"
    }

    var permissionGranted by remember {
        mutableStateOf(hasNotificationPermission(context))
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> permissionGranted = granted }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HabitTopBar(
                title = stringResource(R.string.settings_title),
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SettingsSection(title = stringResource(R.string.settings_section_account)) {
                if (authUser == null) {
                    SettingsClickRow(
                        title = stringResource(R.string.settings_sign_in_google),
                        subtitle = authMessage
                            ?: stringResource(R.string.settings_sign_in_body),
                        icon = Icons.Outlined.AccountCircle,
                        onClick = {
                            if (!authBusy) {
                                activity?.let(viewModel::signIn)
                            }
                        }
                    )
                } else {
                    val label = authUser?.email
                        ?: authUser?.displayName
                        ?: authUser?.uid.orEmpty()
                    SettingsInfoRow(
                        title = stringResource(R.string.settings_signed_in_as, label),
                        subtitle = syncStatusLabel(syncStatus),
                        icon = Icons.Outlined.CloudSync,
                        showDivider = true
                    )
                    SettingsClickRow(
                        title = stringResource(R.string.settings_sign_out),
                        subtitle = stringResource(R.string.settings_sign_in_body),
                        icon = Icons.AutoMirrored.Outlined.Logout,
                        onClick = {
                            if (!authBusy) viewModel.signOut()
                        }
                    )
                }
            }

            SettingsSection(title = stringResource(R.string.settings_section_appearance)) {
                SettingsInfoRow(
                    title = stringResource(R.string.theme_title),
                    subtitle = stringResource(R.string.settings_theme_subtitle),
                    icon = Icons.Outlined.DarkMode,
                    showDivider = true
                )
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { viewModel.setTheme(mode) },
                            label = {
                                Text(
                                    stringResource(
                                        when (mode) {
                                            ThemeMode.SYSTEM -> R.string.theme_system
                                            ThemeMode.LIGHT -> R.string.theme_light
                                            ThemeMode.DARK -> R.string.theme_dark
                                        }
                                    )
                                )
                            }
                        )
                    }
                }
                SettingsInfoRow(
                    title = stringResource(R.string.first_day_of_week),
                    subtitle = stringResource(R.string.settings_first_day_subtitle),
                    icon = Icons.Outlined.CalendarViewWeek,
                    showDivider = true
                )
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = settings.firstDayOfWeek == FirstDayOfWeek.MONDAY,
                        onClick = { viewModel.setFirstDay(FirstDayOfWeek.MONDAY) },
                        label = { Text(stringResource(R.string.first_day_monday)) }
                    )
                    FilterChip(
                        selected = settings.firstDayOfWeek == FirstDayOfWeek.SUNDAY,
                        onClick = { viewModel.setFirstDay(FirstDayOfWeek.SUNDAY) },
                        label = { Text(stringResource(R.string.first_day_sunday)) }
                    )
                }
                SettingsInfoRow(
                    title = stringResource(R.string.language_title),
                    subtitle = stringResource(R.string.settings_language_subtitle),
                    icon = Icons.Outlined.Language,
                    showDivider = true
                )
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguageMode.entries.forEach { mode ->
                        FilterChip(
                            selected = languageMode == mode,
                            onClick = {
                                if (languageMode != mode) {
                                    viewModel.setLanguage(mode)
                                }
                            },
                            label = {
                                Text(
                                    stringResource(
                                        when (mode) {
                                            AppLanguageMode.SYSTEM -> R.string.language_system
                                            AppLanguageMode.TURKISH -> R.string.language_turkish
                                            AppLanguageMode.ENGLISH -> R.string.language_english
                                        }
                                    )
                                )
                            }
                        )
                    }
                }
            }

            SettingsSection(title = stringResource(R.string.settings_section_notifications)) {
                SettingsClickRow(
                    title = stringResource(R.string.notifications_title),
                    subtitle = stringResource(
                        if (permissionGranted) R.string.notifications_permission_granted
                        else R.string.notifications_permission_needed
                    ),
                    icon = Icons.Outlined.Notifications,
                    onClick = {
                        if (!permissionGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            openAppNotificationSettings(context)
                        }
                    },
                    showDivider = true
                )
                SettingsClickRow(
                    title = stringResource(R.string.settings_open_system_notifications),
                    subtitle = stringResource(R.string.settings_open_system_notifications_body),
                    icon = Icons.Outlined.NotificationsActive,
                    onClick = { openAppNotificationSettings(context) },
                    showDivider = true
                )

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
                    val exactGranted = alarmManager.canScheduleExactAlarms()
                    SettingsClickRow(
                        title = stringResource(R.string.settings_exact_alarm_title),
                        subtitle = stringResource(
                            if (exactGranted) R.string.exact_alarm_granted
                            else R.string.exact_alarm_needed
                        ),
                        icon = Icons.Outlined.Alarm,
                        onClick = {
                            if (!exactGranted) {
                                context.startActivity(
                                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                )
                            }
                        },
                        showDivider = true
                    )
                }

                SettingsSwitchRow(
                    title = stringResource(R.string.streak_evening_enabled),
                    subtitle = stringResource(R.string.streak_evening_body),
                    icon = Icons.Outlined.Schedule,
                    checked = settings.streakEveningEnabled,
                    onCheckedChange = viewModel::setStreakEveningEnabled,
                    showDivider = settings.streakEveningEnabled
                )
                if (settings.streakEveningEnabled) {
                    val evening = settings.streakEveningTime
                    SettingsClickRow(
                        title = stringResource(R.string.streak_evening_time_label, formatSettingsTime(evening)),
                        subtitle = stringResource(R.string.settings_pick_time_subtitle),
                        icon = Icons.Outlined.Schedule,
                        onClick = {
                            context.showNativeTimePicker(evening) { hour, minute ->
                                viewModel.setStreakEveningTime(hour, minute)
                            }
                        }
                    )
                }
            }

            SettingsSection(title = stringResource(R.string.settings_section_support)) {
                SettingsInfoRow(
                    title = stringResource(R.string.settings_version),
                    subtitle = appVersion,
                    icon = Icons.Outlined.Info
                )
            }

            SettingsSection(title = stringResource(R.string.settings_section_legal)) {
                SettingsClickRow(
                    title = stringResource(R.string.settings_privacy_title),
                    subtitle = stringResource(R.string.settings_privacy_policy_body),
                    icon = Icons.Outlined.PrivacyTip,
                    onClick = { onOpenLegal(LegalDocumentType.PRIVACY_POLICY) },
                    trailing = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    showDivider = true
                )
                SettingsClickRow(
                    title = stringResource(R.string.settings_terms_title),
                    subtitle = stringResource(R.string.settings_terms_body),
                    icon = Icons.Outlined.Description,
                    onClick = { onOpenLegal(LegalDocumentType.TERMS_OF_SERVICE) },
                    trailing = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun syncStatusLabel(status: SyncStatus): String = when (status) {
    SyncStatus.Idle -> stringResource(R.string.settings_sync_idle)
    SyncStatus.Syncing -> stringResource(R.string.settings_sync_syncing)
    is SyncStatus.Success -> stringResource(R.string.settings_sync_success)
    is SyncStatus.Error -> stringResource(R.string.settings_sync_error, status.message)
}

private fun hasNotificationPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

private fun openAppNotificationSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    }
    context.startActivity(intent)
}
