package com.talipblnd.habittracker.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Hotel
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.domain.HabitWithStatus
import com.talipblnd.habittracker.ui.theme.HabitColors

@Composable
fun HabitIcon(iconKey: String, tint: Color, modifier: Modifier = Modifier) {
    Icon(
        imageVector = iconForKey(iconKey),
        contentDescription = null,
        tint = tint,
        modifier = modifier
    )
}

fun iconForKey(key: String): ImageVector = when (key) {
    "fitness" -> Icons.Outlined.FitnessCenter
    "book" -> Icons.Outlined.Book
    "water" -> Icons.Outlined.WaterDrop
    "meditation" -> Icons.Outlined.SelfImprovement
    "walk" -> Icons.AutoMirrored.Outlined.DirectionsWalk
    "code" -> Icons.Outlined.Code
    "music" -> Icons.Outlined.MusicNote
    "food" -> Icons.Outlined.Restaurant
    "sleep" -> Icons.Outlined.Hotel
    else -> Icons.Outlined.Check
}

@Composable
fun MetaPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = contentColor,
        modifier = modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
fun TodayHabitRow(
    item: HabitWithStatus,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    onRescue: (() -> Unit)? = null
) {
    val color = Color(item.habit.colorArgb)
    val completed = item.completedToday
    val checkScale by animateFloatAsState(
        targetValue = if (completed) 1f else 0.92f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 400f),
        label = "checkScale"
    )
    val checkFill by animateColorAsState(
        targetValue = if (completed) HabitColors.Primary else Color.Transparent,
        animationSpec = tween(220),
        label = "checkFill"
    )
    val checkBorder by animateColorAsState(
        targetValue = if (completed) HabitColors.Primary else MaterialTheme.colorScheme.outline,
        animationSpec = tween(220),
        label = "checkBorder"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(MaterialTheme.shapes.small)
                .background(color.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            HabitIcon(item.habit.iconKey, color, Modifier.size(24.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.habit.title, style = MaterialTheme.typography.titleMedium)
            Text(
                buildString {
                    append(habitFrequencyLabel(item.habit))
                    if (item.currentStreak > 0) {
                        append(" · ")
                        append(
                            pluralStringResource(
                                R.plurals.days_count,
                                item.currentStreak,
                                item.currentStreak
                            )
                        )
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (item.rescueGapDays > 0 && onRescue != null) {
                TextButton(
                    onClick = onRescue,
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp)
                ) {
                    Text(
                        pluralStringResource(
                            R.plurals.rescue_cta,
                            item.rescueGapDays,
                            item.rescueGapDays
                        )
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .graphicsLayer {
                    scaleX = checkScale
                    scaleY = checkScale
                }
                .clip(CircleShape)
                .background(checkFill)
                .border(width = 2.dp, color = checkBorder, shape = CircleShape)
                .clickable(onClick = onToggle),
            contentAlignment = Alignment.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = completed,
                    enter = fadeIn() + scaleIn(initialScale = 0.6f),
                    exit = fadeOut() + scaleOut(targetScale = 0.6f)
                ) {
                    Icon(
                        Icons.Outlined.Check,
                        contentDescription = stringResource(R.string.mark_incomplete),
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ColorSwatch(
    colorArgb: Long,
    selected: Boolean,
    onClick: () -> Unit
) {
    val color = Color(colorArgb)
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(color)
            .then(
                if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                else Modifier
            )
            .clickable(onClick = onClick)
    )
}

@Composable
fun IconChoice(
    iconKey: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(MaterialTheme.shapes.small)
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        HabitIcon(
            iconKey = iconKey,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(value, style = MaterialTheme.typography.headlineMedium)
        }
    }
}
