package com.talipblnd.habittracker.ui.habits

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.domain.Habit
import com.talipblnd.habittracker.ui.components.HabitConfirmPanel
import com.talipblnd.habittracker.ui.components.HabitIcon
import com.talipblnd.habittracker.ui.components.HabitTopBar
import com.talipblnd.habittracker.ui.components.habitFrequencyLabel
import com.talipblnd.habittracker.ui.feedback.rememberUserFeedback

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(
    onEditHabit: (Long) -> Unit,
    onOpenDetail: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: HabitsViewModel = hiltViewModel()
) {
    val active by viewModel.active.collectAsStateWithLifecycle()
    val archived by viewModel.archived.collectAsStateWithLifecycle()
    var tab by remember { mutableIntStateOf(0) }
    var pendingDelete by remember { mutableStateOf<Habit?>(null) }
    val list = if (tab == 0) active else archived
    val feedback = rememberUserFeedback()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HabitTopBar(
                title = stringResource(R.string.habits_title),
                actions = {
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            SecondaryTabRow(
                selectedTabIndex = tab,
                containerColor = MaterialTheme.colorScheme.background
            ) {
                Tab(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    text = {
                        Text(
                            stringResource(R.string.habits_tab_active_count, active.size)
                        )
                    }
                )
                Tab(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    text = {
                        Text(
                            stringResource(R.string.habits_tab_archived_count, archived.size)
                        )
                    }
                )
            }

            if (list.isEmpty()) {
                HabitsEmptyState(
                    archivedTab = tab == 1,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    item {
                        Text(
                            text = stringResource(
                                if (tab == 0) R.string.habits_active else R.string.habits_archived
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 1.dp
                        ) {
                            Column {
                                list.forEachIndexed { index, habit ->
                                    HabitListRow(
                                        habit = habit,
                                        archivedTab = tab == 1,
                                        onOpen = { onOpenDetail(habit.id) },
                                        onEdit = { onEditHabit(habit.id) },
                                        onArchive = {
                                            viewModel.archive(habit.id)
                                            feedback.show(R.string.snackbar_habit_archived)
                                        },
                                        onUnarchive = {
                                            viewModel.unarchive(habit.id)
                                            feedback.show(R.string.snackbar_habit_unarchived)
                                        },
                                        onDelete = { pendingDelete = habit }
                                    )
                                    if (index < list.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(start = 72.dp),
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
    }

    pendingDelete?.let { habit ->
        HabitConfirmPanel(
            title = stringResource(R.string.delete_habit_title),
            body = stringResource(R.string.delete_habit_body),
            confirmLabel = stringResource(R.string.delete),
            dismissLabel = stringResource(R.string.cancel),
            onConfirm = {
                viewModel.delete(habit.id)
                pendingDelete = null
                feedback.show(R.string.snackbar_habit_deleted)
            },
            onDismiss = { pendingDelete = null },
            destructive = true,
            icon = Icons.Outlined.Delete
        )
    }
}

@Composable
private fun HabitsEmptyState(
    archivedTab: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Outlined.Inbox,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(40.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(
                if (archivedTab) R.string.habits_empty_archived else R.string.habits_empty
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun HabitListRow(
    habit: Habit,
    archivedTab: Boolean,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
    onUnarchive: () -> Unit,
    onDelete: () -> Unit
) {
    val color = Color(habit.colorArgb)
    val actionTint = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(MaterialTheme.shapes.small)
                .background(color.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            HabitIcon(habit.iconKey, color, Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(habit.title, style = MaterialTheme.typography.titleMedium)
            Text(
                habitFrequencyLabel(habit),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = onEdit) {
            Icon(
                Icons.Outlined.Edit,
                contentDescription = stringResource(R.string.edit),
                tint = actionTint
            )
        }
        if (archivedTab) {
            IconButton(onClick = onUnarchive) {
                Icon(
                    Icons.Outlined.Unarchive,
                    contentDescription = stringResource(R.string.unarchive),
                    tint = actionTint
                )
            }
        } else {
            IconButton(onClick = onArchive) {
                Icon(
                    Icons.Outlined.Archive,
                    contentDescription = stringResource(R.string.archive),
                    tint = actionTint
                )
            }
        }
        IconButton(onClick = onDelete) {
            Icon(
                Icons.Outlined.Delete,
                contentDescription = stringResource(R.string.delete),
                tint = actionTint
            )
        }
    }
}
