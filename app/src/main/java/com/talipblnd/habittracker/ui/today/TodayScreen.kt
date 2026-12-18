package com.talipblnd.habittracker.ui.today

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.domain.HabitWithStatus
import com.talipblnd.habittracker.ui.components.HabitTopBar
import com.talipblnd.habittracker.ui.components.TodayHabitRow
import com.talipblnd.habittracker.ui.components.TodayProgressCard
import com.talipblnd.habittracker.ui.locale.AppLanguage
import com.talipblnd.habittracker.ui.trophies.rememberTrophyCelebration
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    onOpenDetail: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenRescue: (Long) -> Unit = {},
    viewModel: TodayViewModel = hiltViewModel()
) {
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val trophyCelebration = rememberTrophyCelebration()
    LaunchedEffect(Unit) {
        viewModel.trophyUnlock.collect { unlock ->
            trophyCelebration.show(unlock)
        }
    }
    val pending = habits.filter { !it.completedToday }
    val completed = habits.filter { it.completedToday }
    val dateLabel = AppLanguage.formatTodayDate(
        LocalDate.now(),
        LocalConfiguration.current.locales[0]
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HabitTopBar(
                title = {
                    Column {
                        Text(
                            stringResource(R.string.today_title),
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            dateLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenAchievements) {
                        Icon(
                            Icons.Outlined.EmojiEvents,
                            contentDescription = stringResource(R.string.achievements_open),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.nav_settings)
                        )
                    }
                }
            )
        }
    ) { padding ->
        when {
            habits.isEmpty() -> {
                TodayEmptyState(
                    icon = Icons.Outlined.Inbox,
                    title = stringResource(R.string.today_empty_title),
                    body = stringResource(R.string.today_empty_body),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(24.dp)
                )
            }

            pending.isEmpty() && completed.isEmpty() -> {
                TodayEmptyState(
                    icon = Icons.Outlined.EventBusy,
                    title = null,
                    body = stringResource(R.string.today_none_scheduled),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(24.dp)
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    item {
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(350)) + slideInVertically(
                                animationSpec = tween(350)
                            ) { -it / 4 }
                        ) {
                            TodayProgressCard(
                                completed = completed.size,
                                total = habits.size
                            )
                        }
                    }
                    if (pending.isNotEmpty()) {
                        item {
                            TodayHabitSection(
                                title = stringResource(R.string.today_pending_section),
                                items = pending,
                                onToggle = { id, done -> viewModel.toggle(id, done) },
                                onOpenDetail = onOpenDetail,
                                onOpenRescue = onOpenRescue
                            )
                        }
                    }
                    if (completed.isNotEmpty()) {
                        item {
                            TodayHabitSection(
                                title = stringResource(R.string.today_completed_section),
                                items = completed,
                                onToggle = { id, done -> viewModel.toggle(id, done) },
                                onOpenDetail = onOpenDetail,
                                onOpenRescue = onOpenRescue
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayHabitSection(
    title: String,
    items: List<HabitWithStatus>,
    onToggle: (Long, Boolean) -> Unit,
    onOpenDetail: (Long) -> Unit,
    onOpenRescue: (Long) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(animationSpec = tween(280)),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Column {
                items.forEachIndexed { index, item ->
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn(tween(220, delayMillis = index * 40)) +
                            slideInVertically(tween(220, delayMillis = index * 40)) { it / 6 }
                    ) {
                        Column {
                            TodayHabitRow(
                                item = item,
                                onToggle = { onToggle(item.habit.id, item.completedToday) },
                                onClick = { onOpenDetail(item.habit.id) },
                                onRescue = item.rescueGapDays
                                    .takeIf { it > 0 }
                                    ?.let { { onOpenRescue(item.habit.id) } }
                            )
                            if (index < items.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 78.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayEmptyState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String?,
    body: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(40.dp)
        )
        Spacer(Modifier.height(12.dp))
        if (title != null) {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
        }
        Text(
            body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
