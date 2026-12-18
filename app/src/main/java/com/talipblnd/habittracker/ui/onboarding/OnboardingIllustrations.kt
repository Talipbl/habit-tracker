package com.talipblnd.habittracker.ui.onboarding

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.ui.theme.HabitColors
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private data class OnboardingSceneSpec(
    @DrawableRes val drawableRes: Int,
    val skyColor: Color
)

private val SceneSpecs = listOf(
    OnboardingSceneSpec(
        drawableRes = R.drawable.onboarding_scene_daily,
        skyColor = Color(0xFFE8F9F3)
    ),
    OnboardingSceneSpec(
        drawableRes = R.drawable.onboarding_scene_streak,
        skyColor = Color(0xFFE1F4F2)
    ),
    OnboardingSceneSpec(
        drawableRes = R.drawable.onboarding_scene_sync,
        skyColor = Color(0xFFEDF8F4)
    )
)

private val CoralAccent = Color(0xFFFF6B6B)
private val WarmAmber = Color(0xFFFF9F43)
private val SoftCardBorder = Color(0xFFE3EFEA)

internal fun onboardingSkyColorFor(
    currentPage: Int,
    pageOffsetFraction: Float
): Color {
    val safePage = currentPage.coerceIn(0, SceneSpecs.lastIndex)
    val nextPage = when {
        pageOffsetFraction > 0f -> (safePage + 1).coerceAtMost(SceneSpecs.lastIndex)
        pageOffsetFraction < 0f -> (safePage - 1).coerceAtLeast(0)
        else -> safePage
    }
    return lerp(
        SceneSpecs[safePage].skyColor,
        SceneSpecs[nextPage].skyColor,
        abs(pageOffsetFraction).coerceIn(0f, 1f)
    )
}

@Composable
fun OnboardingHeroScene(
    page: Int,
    pageOffset: Float,
    modifier: Modifier = Modifier
) {
    val spec = SceneSpecs[page.coerceIn(0, SceneSpecs.lastIndex)]
    val surfaceColor = MaterialTheme.colorScheme.surface
    val isDarkTheme = surfaceColor.luminance() < 0.5f
    val density = LocalDensity.current

    val transition = rememberInfiniteTransition(label = "onboardingHero")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val breathe by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.018f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spin"
    )

    val absOffset = abs(pageOffset).coerceIn(0f, 1f)
    val sceneScale = (1f - absOffset * 0.055f) * breathe
    val sceneParallaxPx = with(density) { (pageOffset * -28.dp.toPx()) }
    val badgeParallaxPx = with(density) { (pageOffset * -84.dp.toPx()) }
    val badgeAlpha = (1f - absOffset * 1.45f).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(spec.skyColor)
            .clipToBounds()
    ) {
        // Full-scene editorial vector illustration
        Image(
            painter = painterResource(spec.drawableRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = sceneParallaxPx
                    scaleX = sceneScale
                    scaleY = sceneScale
                    alpha = (1f - absOffset * 0.22f).coerceIn(0.65f, 1f)
                }
        )

        // Subtle dark-mode softening veil so illustrations blend smoothly in night theme
        if (isDarkTheme) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.14f))
            )
        }

        // Seamless transition into the bottom surface
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(if (isDarkTheme) 72.dp else 28.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, surfaceColor)
                    )
                )
        )

        // Floating animated micro-story badges in a separate parallax plane
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .graphicsLayer {
                    translationX = badgeParallaxPx
                    alpha = badgeAlpha
                }
        ) {
            when (page) {
                0 -> DailyFloatingBadges(phase = phase, isDarkTheme = isDarkTheme)
                1 -> StreakFloatingBadges(phase = phase, pulse = pulse, isDarkTheme = isDarkTheme)
                else -> SyncFloatingBadges(phase = phase, spin = spin, pulse = pulse, isDarkTheme = isDarkTheme)
            }
        }
    }
}

@Composable
private fun DailyFloatingBadges(
    phase: Float,
    isDarkTheme: Boolean
) {
    var thirdDone by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1500L)
            thirdDone = !thirdDone
        }
    }

    val cardBob = sin(phase) * 5.5f
    val badgeBob = sin(phase + 1.8f) * 6.5f
    val cardContainer = if (isDarkTheme) Color(0xF01C2622) else Color(0xF5FFFFFF)
    val cardBorder = if (isDarkTheme) Color(0xFF2F4039) else SoftCardBorder

    Box(modifier = Modifier.fillMaxSize()) {
        // Mini self-checking habit card (top-left)
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 20.dp, top = 16.dp)
                .graphicsLayer {
                    translationY = cardBob
                    rotationZ = -2.2f + sin(phase * 0.5f) * 1.1f
                },
            shape = RoundedCornerShape(16.dp),
            color = cardContainer,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                MiniHabitRow(done = true, barWidthFraction = 1f, isDarkTheme = isDarkTheme)
                MiniHabitRow(done = true, barWidthFraction = 0.78f, isDarkTheme = isDarkTheme)
                MiniHabitRow(done = thirdDone, barWidthFraction = 0.9f, isDarkTheme = isDarkTheme)
            }
        }

        // Floating morning rhythm / timer pill (top-right, below language switcher)
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 22.dp, top = 68.dp)
                .graphicsLayer {
                    translationY = badgeBob
                    rotationZ = 3f - sin(phase) * 1.5f
                },
            shape = CircleShape,
            color = cardContainer,
            shadowElevation = 6.dp
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .border(1.dp, cardBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(CoralAccent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = CoralAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniHabitRow(
    done: Boolean,
    barWidthFraction: Float,
    isDarkTheme: Boolean
) {
    val dotScale by animateFloatAsState(
        targetValue = if (done) 1f else 0.88f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "checkScale"
    )
    val dotColor by animateColorAsState(
        targetValue = if (done) {
            HabitColors.Primary
        } else if (isDarkTheme) {
            Color(0xFF33443D)
        } else {
            Color(0xFFDCE7E1)
        },
        animationSpec = tween(280),
        label = "dotColor"
    )
    val barColor by animateColorAsState(
        targetValue = if (done) {
            if (isDarkTheme) Color(0xFF285846) else HabitColors.PrimaryContainer
        } else {
            if (isDarkTheme) Color(0xFF2B3833) else Color(0xFFEAF0EC)
        },
        animationSpec = tween(280),
        label = "barColor"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .graphicsLayer {
                    scaleX = dotScale
                    scaleY = dotScale
                }
                .clip(CircleShape)
                .background(dotColor),
            contentAlignment = Alignment.Center
        ) {
            if (done) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
        Box(
            modifier = Modifier
                .width((54 * barWidthFraction).dp)
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(barColor)
        )
    }
}

@Composable
private fun StreakFloatingBadges(
    phase: Float,
    pulse: Float,
    isDarkTheme: Boolean
) {
    val bellBob = sin(phase) * 5.5f
    val bellSwing = sin(phase * 2f) * 9f
    val flameBob = sin(phase + 2.1f) * 6f
    val cardContainer = if (isDarkTheme) Color(0xF01C2622) else Color(0xF5FFFFFF)
    val cardBorder = if (isDarkTheme) Color(0xFF2F4039) else SoftCardBorder

    Box(modifier = Modifier.fillMaxSize()) {
        // Ringing reminder bell with expanding pulse ring (top-left)
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 18.dp, top = 16.dp)
                .size(64.dp)
                .graphicsLayer { translationY = bellBob },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val maxRadius = size.minDimension * 0.48f
                val ringRadius = maxRadius * (0.62f + 0.38f * pulse)
                val ringAlpha = (1f - pulse).coerceIn(0f, 1f) * 0.45f
                drawCircle(
                    color = HabitColors.Primary.copy(alpha = ringAlpha),
                    radius = ringRadius,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
            Surface(
                shape = CircleShape,
                color = cardContainer,
                shadowElevation = 6.dp
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .border(1.dp, cardBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = HabitColors.Primary,
                        modifier = Modifier
                            .size(22.dp)
                            .graphicsLayer { rotationZ = bellSwing }
                    )
                }
            }
        }

        // Streak flame + mini streak chain pill (top-right, below language switcher)
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 20.dp, top = 68.dp)
                .graphicsLayer {
                    translationY = flameBob
                    rotationZ = 2.5f
                },
            shape = RoundedCornerShape(20.dp),
            color = cardContainer,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .border(1.dp, cardBorder, RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(WarmAmber, CoralAccent))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .size(17.dp)
                            .graphicsLayer {
                                val flameScale = 0.94f + 0.12f * ((sin(phase * 2f) + 1f) / 2f)
                                scaleX = flameScale
                                scaleY = flameScale
                            }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(4) { index ->
                        val active = index < 3 || pulse < 0.7f
                        Box(
                            modifier = Modifier
                                .size(if (index == 3) 8.dp else 7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) WarmAmber
                                    else WarmAmber.copy(alpha = 0.28f)
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncFloatingBadges(
    phase: Float,
    spin: Float,
    pulse: Float,
    isDarkTheme: Boolean
) {
    val cloudBob = sin(phase) * 5.5f
    val deviceBob = sin(phase + 2.4f) * 5f
    val cardContainer = if (isDarkTheme) Color(0xF01C2622) else Color(0xF5FFFFFF)
    val cardBorder = if (isDarkTheme) Color(0xFF2F4039) else SoftCardBorder

    Box(modifier = Modifier.fillMaxSize()) {
        // Multi-device harmony badge (top-left)
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 20.dp, top = 22.dp)
                .graphicsLayer {
                    translationY = deviceBob
                    rotationZ = -2.5f
                },
            shape = RoundedCornerShape(18.dp),
            color = cardContainer,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .border(1.dp, cardBorder, RoundedCornerShape(18.dp))
                    .padding(horizontal = 11.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Devices,
                    contentDescription = null,
                    tint = HabitColors.PrimaryDeep,
                    modifier = Modifier.size(18.dp)
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(
                            HabitColors.Primary.copy(
                                alpha = 0.45f + 0.55f * ((sin(phase * 2f) + 1f) / 2f)
                            )
                        )
                )
            }
        }

        // Animated cloud backup badge with rotating sync arc (top-right, below language switcher)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 20.dp, top = 68.dp)
                .size(64.dp)
                .graphicsLayer { translationY = cloudBob },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 2.5.dp.toPx()
                val arcAlpha = 0.35f + 0.45f * (1f - abs(pulse * 2f - 1f))
                drawArc(
                    color = HabitColors.Primary.copy(alpha = arcAlpha),
                    startAngle = spin,
                    sweepAngle = 110f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    color = CoralAccent.copy(alpha = arcAlpha * 0.7f),
                    startAngle = spin + 180f,
                    sweepAngle = 70f,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
            Surface(
                shape = CircleShape,
                color = cardContainer,
                shadowElevation = 6.dp
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .border(1.dp, cardBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudDone,
                        contentDescription = null,
                        tint = HabitColors.Primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
