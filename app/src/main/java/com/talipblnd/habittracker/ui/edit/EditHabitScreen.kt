package com.talipblnd.habittracker.ui.edit

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.domain.FrequencyType
import com.talipblnd.habittracker.domain.HabitColors
import com.talipblnd.habittracker.domain.HabitIcons
import com.talipblnd.habittracker.domain.WeekdayMask
import com.talipblnd.habittracker.notifications.AndroidReminderPermissionChecker
import com.talipblnd.habittracker.notifications.ReminderPermissionStep
import com.talipblnd.habittracker.notifications.appNotificationSettingsIntent
import com.talipblnd.habittracker.notifications.exactAlarmSettingsIntent
import com.talipblnd.habittracker.notifications.isReady
import com.talipblnd.habittracker.ui.components.ColorSwatch
import com.talipblnd.habittracker.ui.components.HabitFloatingSaveButton
import com.talipblnd.habittracker.ui.components.HabitTopBar
import com.talipblnd.habittracker.ui.components.IconChoice
import com.talipblnd.habittracker.ui.feedback.rememberUserFeedback
import com.talipblnd.habittracker.ui.settings.SettingsClickRow
import com.talipblnd.habittracker.ui.settings.formatSettingsTime
import com.talipblnd.habittracker.ui.settings.showNativeTimePicker
import com.talipblnd.habittracker.ui.trophies.rememberTrophyCelebration
import java.time.DayOfWeek
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHabitScreen(
    onDone: () -> Unit,
    onBack: () -> Unit,
    viewModel: EditHabitViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val feedback = rememberUserFeedback()
    val trophyCelebration = rememberTrophyCelebration()

    LaunchedEffect(state.saved) {
        if (state.saved) {
            val unlock = state.announcement
            if (unlock != null) trophyCelebration.show(unlock)
            else feedback.show(R.string.snackbar_habit_saved)
            onDone()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HabitTopBar(
                title = stringResource(
                    if (state.habitId == null) R.string.create_habit_title
                    else R.string.edit_habit_title
                ),
                onBack = onBack
            )
        }
    ) { padding ->
        if (state.isLoading) return@Scaffold

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            EditHabitForm(
                state = state,
                viewModel = viewModel,
                onFeedback = feedback::show,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 100.dp)
            )
            HabitFloatingSaveButton(
                label = stringResource(R.string.save),
                onClick = {
                    viewModel.save(
                        reminderHour = state.reminderHour,
                        reminderMinute = state.reminderMinute
                    )
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun EditHabitForm(
    state: EditHabitUiState,
    viewModel: EditHabitViewModel,
    onFeedback: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val permissionChecker = remember(context) { AndroidReminderPermissionChecker(context) }
    var hadNotificationRationaleBefore by rememberSaveable { mutableStateOf(false) }
    var awaitingSettingsResult by rememberSaveable { mutableStateOf(false) }

    val exactAlarmSettingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        awaitingSettingsResult = false
        when (permissionChecker.nextStep()) {
            ReminderPermissionStep.Ready -> viewModel.onReminderEnabled(true)
            ReminderPermissionStep.RequestExactAlarm -> {
                viewModel.onReminderEnabled(false)
                onFeedback(R.string.exact_alarm_needed)
            }
            ReminderPermissionStep.RequestNotifications -> {
                viewModel.onReminderEnabled(false)
                onFeedback(R.string.notifications_permission_needed)
            }
        }
    }

    fun launchExactAlarmSettings() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            viewModel.onReminderEnabled(true)
            return
        }
        awaitingSettingsResult = true
        runCatching {
            exactAlarmSettingsLauncher.launch(exactAlarmSettingsIntent(context))
        }.onFailure {
            awaitingSettingsResult = false
            viewModel.onReminderEnabled(false)
            onFeedback(R.string.exact_alarm_needed)
        }
    }

    val notificationSettingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        awaitingSettingsResult = false
        when (permissionChecker.nextStep()) {
            ReminderPermissionStep.Ready -> viewModel.onReminderEnabled(true)
            ReminderPermissionStep.RequestExactAlarm -> launchExactAlarmSettings()
            ReminderPermissionStep.RequestNotifications -> {
                viewModel.onReminderEnabled(false)
                onFeedback(R.string.notifications_permission_needed)
            }
        }
    }

    fun launchNotificationSettings() {
        awaitingSettingsResult = true
        runCatching {
            notificationSettingsLauncher.launch(appNotificationSettingsIntent(context))
        }.onFailure {
            awaitingSettingsResult = false
            viewModel.onReminderEnabled(false)
            onFeedback(R.string.notifications_permission_needed)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            when (permissionChecker.nextStep()) {
                ReminderPermissionStep.Ready -> viewModel.onReminderEnabled(true)
                ReminderPermissionStep.RequestExactAlarm -> launchExactAlarmSettings()
                ReminderPermissionStep.RequestNotifications -> {
                    viewModel.onReminderEnabled(false)
                    onFeedback(R.string.notifications_permission_needed)
                }
            }
        } else {
            viewModel.onReminderEnabled(false)
            val showRationaleAfter =
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    activity != null &&
                    ActivityCompat.shouldShowRequestPermissionRationale(
                        activity,
                        Manifest.permission.POST_NOTIFICATIONS
                    )
            onFeedback(R.string.notifications_permission_needed)
            if (!hadNotificationRationaleBefore && !showRationaleAfter) {
                launchNotificationSettings()
            }
        }
    }

    fun requestPermissionsThenEnable() {
        when (permissionChecker.nextStep()) {
            ReminderPermissionStep.Ready -> viewModel.onReminderEnabled(true)
            ReminderPermissionStep.RequestNotifications -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    hadNotificationRationaleBefore = activity != null &&
                        ActivityCompat.shouldShowRequestPermissionRationale(
                            activity,
                            Manifest.permission.POST_NOTIFICATIONS
                        )
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    viewModel.onReminderEnabled(true)
                }
            }
            ReminderPermissionStep.RequestExactAlarm -> launchExactAlarmSettings()
        }
    }

    var initialPermissionCheckHandled by rememberSaveable(state.habitId) { mutableStateOf(false) }
    LaunchedEffect(state.habitId) {
        if (!initialPermissionCheckHandled) {
            initialPermissionCheckHandled = true
            if (state.reminderEnabled && !permissionChecker.isReady()) {
                viewModel.onReminderEnabled(false)
                requestPermissionsThenEnable()
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val currentReminderEnabled by rememberUpdatedState(state.reminderEnabled)
    DisposableEffect(lifecycleOwner) {
        var wasPaused = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> wasPaused = true
                Lifecycle.Event.ON_RESUME -> {
                    if (wasPaused) {
                        wasPaused = false
                        if (!awaitingSettingsResult &&
                            currentReminderEnabled &&
                            !permissionChecker.isReady()
                        ) {
                            viewModel.onReminderEnabled(false)
                        }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val ringtonePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val uri = pickedRingtoneUri(result.data)
        val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        viewModel.onReminderSoundUri(
            if (uri == null || uri == defaultUri) null else uri.toString()
        )
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        EditSection(title = stringResource(R.string.edit_section_basics)) {
            OutlinedTextField(
                value = state.title,
                onValueChange = viewModel::onTitleChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                label = { Text(stringResource(R.string.habit_name)) },
                isError = state.titleError,
                supportingText = if (state.titleError) {
                    { Text(stringResource(R.string.habit_name_required)) }
                } else {
                    null
                },
                singleLine = true
            )
        }

        EditSection(title = stringResource(R.string.habit_color)) {
            FlowRow(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HabitColors.palette.forEach { color ->
                    ColorSwatch(
                        colorArgb = color,
                        selected = state.colorArgb == color,
                        onClick = { viewModel.onColorChange(color) }
                    )
                }
            }
        }

        EditSection(title = stringResource(R.string.habit_icon)) {
            FlowRow(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HabitIcons.keys.forEach { key ->
                    IconChoice(
                        iconKey = key,
                        selected = state.iconKey == key,
                        onClick = { viewModel.onIconChange(key) }
                    )
                }
            }
        }

        EditSection(title = stringResource(R.string.frequency)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = state.frequencyType == FrequencyType.DAILY,
                        onClick = { viewModel.onFrequencyChange(FrequencyType.DAILY) },
                        label = { Text(stringResource(R.string.frequency_daily)) }
                    )
                    FilterChip(
                        selected = state.frequencyType == FrequencyType.WEEKLY_CUSTOM,
                        onClick = { viewModel.onFrequencyChange(FrequencyType.WEEKLY_CUSTOM) },
                        label = { Text(stringResource(R.string.frequency_custom)) }
                    )
                }

                if (state.frequencyType == FrequencyType.WEEKLY_CUSTOM) {
                    val days = listOf(
                        DayOfWeek.MONDAY to R.string.weekday_mon,
                        DayOfWeek.TUESDAY to R.string.weekday_tue,
                        DayOfWeek.WEDNESDAY to R.string.weekday_wed,
                        DayOfWeek.THURSDAY to R.string.weekday_thu,
                        DayOfWeek.FRIDAY to R.string.weekday_fri,
                        DayOfWeek.SATURDAY to R.string.weekday_sat,
                        DayOfWeek.SUNDAY to R.string.weekday_sun
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        days.forEach { (day, label) ->
                            FilterChip(
                                selected = WeekdayMask.contains(state.weekdaysMask, day),
                                onClick = { viewModel.onToggleDay(day) },
                                label = { Text(stringResource(label)) }
                            )
                        }
                    }
                    if (state.daysError) {
                        Text(
                            stringResource(R.string.select_at_least_one_day),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        EditSection(title = stringResource(R.string.reminder)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.reminder_enabled),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium
                )
                Switch(
                    checked = state.reminderEnabled,
                    onCheckedChange = { enabled ->
                        if (enabled) {
                            requestPermissionsThenEnable()
                        } else {
                            viewModel.onReminderEnabled(false)
                        }
                    }
                )
            }
            if (state.reminderEnabled) {
                val reminderTime = LocalTime.of(state.reminderHour, state.reminderMinute)
                SettingsClickRow(
                    title = stringResource(
                        R.string.edit_reminder_time_value,
                        formatSettingsTime(reminderTime)
                    ),
                    subtitle = stringResource(R.string.settings_pick_time_subtitle),
                    icon = Icons.Outlined.Schedule,
                    onClick = {
                        context.showNativeTimePicker(reminderTime) { hour, minute ->
                            viewModel.onReminderTime(hour, minute)
                        }
                    },
                    showDivider = true
                )
                SettingsClickRow(
                    title = stringResource(R.string.reminder_sound),
                    subtitle = reminderSoundLabel(state.reminderSoundUri),
                    icon = Icons.Outlined.MusicNote,
                    onClick = {
                        ringtonePicker.launch(
                            ringtonePickerIntent(
                                currentUri = state.reminderSoundUri,
                                title = context.getString(R.string.reminder_sound)
                            )
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun EditSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp,
            content = { Column(content = content) }
        )
    }
}

private fun ringtonePickerIntent(currentUri: String?, title: String): Intent {
    val existing = currentUri?.let { Uri.parse(it) }
        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
    return Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
        putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
        putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, title)
        putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existing)
    }
}

@Suppress("DEPRECATION")
private fun pickedRingtoneUri(data: Intent?): Uri? {
    if (data == null) return null
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
    } else {
        data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
    }
}

@Composable
private fun reminderSoundLabel(soundUri: String?): String {
    val defaultLabel = stringResource(R.string.reminder_sound_default)
    if (soundUri.isNullOrBlank()) return defaultLabel
    val context = LocalContext.current
    val title = runCatching {
        RingtoneManager.getRingtone(context, Uri.parse(soundUri))?.getTitle(context)
    }.getOrNull()
    return title?.takeIf { it.isNotBlank() } ?: defaultLabel
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
