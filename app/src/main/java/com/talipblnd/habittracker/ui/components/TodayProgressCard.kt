package com.talipblnd.habittracker.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.ui.theme.HabitColors
import kotlinx.coroutines.launch

@Composable
fun TodayProgressCard(
    completed: Int,
    total: Int,
    modifier: Modifier = Modifier
) {
    val targetProgress = if (total == 0) 0f else completed.toFloat() / total.toFloat()
    val progress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "todayProgress"
    )
    val allDone = total > 0 && completed == total
    val useHero = allDone

    val titleColor by animateColorAsState(
        targetValue = if (useHero) Color.White.copy(alpha = 0.92f)
        else MaterialTheme.colorScheme.primary,
        animationSpec = tween(400),
        label = "progressTitleColor"
    )
    val valueColor by animateColorAsState(
        targetValue = if (useHero) Color.White else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(400),
        label = "progressValueColor"
    )
    val bodyColor by animateColorAsState(
        targetValue = if (useHero) Color.White.copy(alpha = 0.88f)
        else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(400),
        label = "progressBodyColor"
    )

    val ringPulse = remember { Animatable(1f) }
    val checkSpin = remember { Animatable(0f) }
    LaunchedEffect(allDone) {
        if (!allDone) {
            ringPulse.snapTo(1f)
            checkSpin.snapTo(0f)
            return@LaunchedEffect
        }
        launch {
            ringPulse.snapTo(0.82f)
            ringPulse.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
        launch {
            checkSpin.snapTo(-35f)
            checkSpin.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = if (useHero) Color.Transparent else MaterialTheme.colorScheme.surface,
        shadowElevation = if (useHero) 0.dp else 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (useHero) {
                        Modifier
                            .clip(MaterialTheme.shapes.large)
                            .background(HabitColors.PrimaryGradient)
                    } else {
                        Modifier
                    }
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.today_progress_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = titleColor
                    )
                    Text(
                        text = stringResource(R.string.today_progress_count, completed, total),
                        style = MaterialTheme.typography.headlineMedium,
                        color = valueColor
                    )
                    Text(
                        text = stringResource(
                            if (allDone) R.string.today_progress_all_done
                            else R.string.today_progress_keep_going
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = bodyColor
                    )
                }
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .graphicsLayer {
                            scaleX = ringPulse.value
                            scaleY = ringPulse.value
                        },
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.size(72.dp),
                        color = if (useHero) Color.White else MaterialTheme.colorScheme.primary,
                        trackColor = if (useHero) {
                            Color.White.copy(alpha = 0.28f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        strokeWidth = 7.dp
                    )
                    androidx.compose.animation.AnimatedVisibility(
                        visible = allDone,
                        enter = fadeIn(tween(180)) + scaleIn(
                            initialScale = 0.4f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        ),
                        exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.6f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .size(30.dp)
                                .graphicsLayer { rotationZ = checkSpin.value }
                        )
                    }
                }
            }
        }
    }
}
