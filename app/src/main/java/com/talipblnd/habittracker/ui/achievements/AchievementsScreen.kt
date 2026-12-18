package com.talipblnd.habittracker.ui.achievements

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Stars
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.domain.GlobalTrophy
import com.talipblnd.habittracker.domain.TrophyUnlock
import com.talipblnd.habittracker.ui.components.HabitTopBar
import com.talipblnd.habittracker.ui.theme.HabitColors
import com.talipblnd.habittracker.ui.trophies.TrophyCelebrationMotion
import com.talipblnd.habittracker.ui.trophies.rememberTrophyCelebration
import com.talipblnd.habittracker.ui.trophies.trophyVisual
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(
    onBack: () -> Unit,
    viewModel: AchievementsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val unlockedCount = state.globals.count { it.unlocked }
    val totalCount = state.globals.size
    val trophyCelebration = rememberTrophyCelebration()

    // Shared sheen cycle across all unlocked medallions
    val infinite = rememberInfiniteTransition(label = "achievementsLive")
    val sheenCycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "badgeSheen"
    )

    val summaryReveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        summaryReveal.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HabitTopBar(
                title = stringResource(R.string.achievements_title),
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
            AchievementsSummaryCard(
                unlockedCount = unlockedCount,
                totalCount = totalCount,
                tokenBalance = state.tokenBalance,
                modifier = Modifier.graphicsLayer {
                    alpha = summaryReveal.value
                    translationY = (1f - summaryReveal.value) * -20f
                }
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.achievements_global),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 1.dp
                ) {
                    Column {
                        state.globals.forEachIndexed { index, trophy ->
                            TrophyRow(
                                id = trophy.id,
                                index = index,
                                title = stringResource(globalTitle(trophy.id)),
                                subtitle = stringResource(
                                    if (trophy.unlocked) {
                                        globalUnlocked(trophy.id)
                                    } else {
                                        globalLocked(trophy.id)
                                    }
                                ),
                                unlocked = trophy.unlocked,
                                sheenCycle = (sheenCycle + index * 0.11f) % 1f,
                                onReplayCelebration = {
                                    trophyCelebration.show(TrophyUnlock.Global(trophy.id))
                                }
                            )
                            if (index < state.globals.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 84.dp),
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
private fun AchievementsSummaryCard(
    unlockedCount: Int,
    totalCount: Int,
    tokenBalance: Int,
    modifier: Modifier = Modifier
) {
    val allUnlocked = totalCount > 0 && unlockedCount == totalCount
    val targetFraction = if (totalCount == 0) 0f else unlockedCount.toFloat() / totalCount.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing),
        label = "achievementsProgress"
    )
    val ringPulse = remember { Animatable(1f) }
    LaunchedEffect(allUnlocked) {
        if (allUnlocked) {
            ringPulse.snapTo(0.84f)
            ringPulse.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        } else {
            ringPulse.snapTo(1f)
        }
    }

    val labelColor by animateColorAsState(
        targetValue = if (allUnlocked) Color.White.copy(alpha = 0.88f)
        else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(360),
        label = "summaryLabelColor"
    )
    val valueColor by animateColorAsState(
        targetValue = if (allUnlocked) Color.White else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(360),
        label = "summaryValueColor"
    )
    val iconTint by animateColorAsState(
        targetValue = if (allUnlocked) Color.White else MaterialTheme.colorScheme.primary,
        animationSpec = tween(360),
        label = "summaryIconTint"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = if (allUnlocked) Color.Transparent else MaterialTheme.colorScheme.surface,
        shadowElevation = if (allUnlocked) 0.dp else 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (allUnlocked) {
                        Modifier
                            .clip(MaterialTheme.shapes.large)
                            .background(HabitColors.PrimaryGradient)
                    } else {
                        Modifier
                    }
                )
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SummaryStat(
                icon = {
                    Icon(
                        Icons.Outlined.EmojiEvents,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                },
                label = stringResource(R.string.achievements_progress_label),
                value = stringResource(
                    R.string.achievements_progress_value,
                    unlockedCount,
                    totalCount
                ),
                labelColor = labelColor,
                valueColor = valueColor,
                modifier = Modifier.weight(1f)
            )
            SummaryStat(
                icon = {
                    Icon(
                        Icons.Outlined.Stars,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                },
                label = stringResource(R.string.tokens_label),
                value = tokenBalance.toString(),
                labelColor = labelColor,
                valueColor = valueColor,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .graphicsLayer {
                        scaleX = ringPulse.value
                        scaleY = ringPulse.value
                    },
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.size(60.dp),
                    color = if (allUnlocked) Color.White else MaterialTheme.colorScheme.primary,
                    trackColor = if (allUnlocked) {
                        Color.White.copy(alpha = 0.28f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    strokeWidth = 6.dp,
                    strokeCap = StrokeCap.Round
                )
                Icon(
                    imageVector = if (allUnlocked) Icons.Rounded.Check else Icons.Outlined.EmojiEvents,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun SummaryStat(
    icon: @Composable () -> Unit,
    label: String,
    value: String,
    labelColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            icon()
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = labelColor
            )
        }
        Text(value, style = MaterialTheme.typography.titleLarge, color = valueColor)
    }
}

@Composable
private fun TrophyRow(
    id: GlobalTrophy,
    index: Int,
    title: String,
    subtitle: String,
    unlocked: Boolean,
    sheenCycle: Float,
    onReplayCelebration: () -> Unit
) {
    val visual = remember(id) { trophyVisual(id) }
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val rowReveal = remember(id) { Animatable(0f) }
    val badgePop = remember(id) { Animatable(1f) }
    val lockShake = remember(id) { Animatable(0f) }

    LaunchedEffect(id) {
        delay((index * 42L).coerceAtMost(320L))
        rowReveal.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
        )
    }

    LaunchedEffect(unlocked) {
        if (unlocked && rowReveal.value > 0.5f) {
            badgePop.snapTo(0.76f)
            badgePop.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    val shakeOffsetPx = with(density) {
        TrophyCelebrationMotion.lockedRowShakeOffsetDp(lockShake.value).dp.toPx()
    }
    val lockBadgeTilt = TrophyCelebrationMotion.lockShakeRotationDeg(lockShake.value) * 1.4f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = rowReveal.value
                translationY = (1f - rowReveal.value) * 22f
            }
            .clickable {
                if (unlocked) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    scope.launch {
                        badgePop.snapTo(0.86f)
                        badgePop.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                    onReplayCelebration()
                } else {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    scope.launch {
                        lockShake.snapTo(0f)
                        lockShake.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 420, easing = LinearEasing)
                        )
                        lockShake.snapTo(0f)
                    }
                }
            }
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .graphicsLayer {
                    scaleX = badgePop.value
                    scaleY = badgePop.value
                    translationX = shakeOffsetPx
                },
            contentAlignment = Alignment.Center
        ) {
            val lockedColorFilter = remember {
                ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
            }
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(
                        width = if (unlocked) 2.dp else 1.dp,
                        color = if (unlocked) visual.accent.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(visual.artworkRes),
                    contentDescription = stringResource(
                        if (unlocked) R.string.trophy_unlocked else R.string.trophy_locked
                    ),
                    contentScale = ContentScale.Crop,
                    colorFilter = if (unlocked) null else lockedColorFilter,
                    alpha = if (unlocked) 1f else 0.36f,
                    modifier = Modifier.fillMaxSize()
                )

                if (unlocked) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val sweep = TrophyCelebrationMotion.sheenSweepProgress(sheenCycle)
                            ?: return@Canvas
                        val bandW = size.width * 0.5f
                        val x = -bandW + sweep * (size.width + bandW * 2f)
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.32f),
                                    Color.Transparent
                                ),
                                start = Offset(x, 0f),
                                end = Offset(x + bandW, size.height)
                            )
                        )
                    }
                }
            }

            if (!unlocked) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(20.dp)
                        .graphicsLayer { rotationZ = lockBadgeTilt }
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f),
                        modifier = Modifier.size(12.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(1.5.dp)
                        .clip(CircleShape)
                        .background(HabitColors.Primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = if (unlocked) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (unlocked) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(visual.accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = stringResource(R.string.trophy_replay_hint),
                    tint = visual.accent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private fun globalTitle(id: GlobalTrophy): Int = when (id) {
    GlobalTrophy.FIRST_CHECK_IN -> R.string.trophy_first_check_in
    GlobalTrophy.FIVE_HABITS -> R.string.trophy_five_habits
    GlobalTrophy.TEN_HABITS -> R.string.trophy_ten_habits
    GlobalTrophy.PERFECT_DAY -> R.string.trophy_perfect_day
    GlobalTrophy.DOUBLE_PERFECT -> R.string.trophy_double_perfect
    GlobalTrophy.THREE_IN_ONE_DAY -> R.string.trophy_three_in_one_day
    GlobalTrophy.ACTIVE_DAYS_7 -> R.string.trophy_active_days_7
    GlobalTrophy.ACTIVE_DAYS_30 -> R.string.trophy_active_days_30
    GlobalTrophy.WEEKLY_CHAMPION -> R.string.trophy_weekly_champion
}

private fun globalLocked(id: GlobalTrophy): Int = when (id) {
    GlobalTrophy.FIRST_CHECK_IN -> R.string.trophy_first_check_in_locked
    GlobalTrophy.FIVE_HABITS -> R.string.trophy_five_habits_locked
    GlobalTrophy.TEN_HABITS -> R.string.trophy_ten_habits_locked
    GlobalTrophy.PERFECT_DAY -> R.string.trophy_perfect_day_locked
    GlobalTrophy.DOUBLE_PERFECT -> R.string.trophy_double_perfect_locked
    GlobalTrophy.THREE_IN_ONE_DAY -> R.string.trophy_three_in_one_day_locked
    GlobalTrophy.ACTIVE_DAYS_7 -> R.string.trophy_active_days_7_locked
    GlobalTrophy.ACTIVE_DAYS_30 -> R.string.trophy_active_days_30_locked
    GlobalTrophy.WEEKLY_CHAMPION -> R.string.trophy_weekly_champion_locked
}

private fun globalUnlocked(id: GlobalTrophy): Int = when (id) {
    GlobalTrophy.FIRST_CHECK_IN -> R.string.trophy_first_check_in_unlocked
    GlobalTrophy.FIVE_HABITS -> R.string.trophy_five_habits_unlocked
    GlobalTrophy.TEN_HABITS -> R.string.trophy_ten_habits_unlocked
    GlobalTrophy.PERFECT_DAY -> R.string.trophy_perfect_day_unlocked
    GlobalTrophy.DOUBLE_PERFECT -> R.string.trophy_double_perfect_unlocked
    GlobalTrophy.THREE_IN_ONE_DAY -> R.string.trophy_three_in_one_day_unlocked
    GlobalTrophy.ACTIVE_DAYS_7 -> R.string.trophy_active_days_7_unlocked
    GlobalTrophy.ACTIVE_DAYS_30 -> R.string.trophy_active_days_30_unlocked
    GlobalTrophy.WEEKLY_CHAMPION -> R.string.trophy_weekly_champion_unlocked
}
