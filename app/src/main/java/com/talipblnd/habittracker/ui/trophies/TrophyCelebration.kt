package com.talipblnd.habittracker.ui.trophies

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.talipblnd.habittracker.R
import com.talipblnd.habittracker.domain.GlobalTrophy
import com.talipblnd.habittracker.domain.TrophyUnlock
import com.talipblnd.habittracker.ui.locale.findComponentActivity
import com.talipblnd.habittracker.ui.theme.HabitColors
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val CelebrationAmber = Color(0xFFFF9F43)
private val CelebrationCoral = Color(0xFFFF6B6B)
private val CelebrationGold = Color(0xFFFFD54F)

@HiltViewModel
class TrophyCelebrationViewModel @Inject constructor() : ViewModel() {
    private val _unlock = MutableStateFlow<TrophyUnlock?>(null)
    val unlock: StateFlow<TrophyUnlock?> = _unlock.asStateFlow()

    fun show(unlock: TrophyUnlock) {
        _unlock.value = unlock
    }

    fun dismiss() {
        _unlock.value = null
    }
}

@Composable
fun rememberTrophyCelebration(): TrophyCelebrationViewModel {
    val activity = LocalContext.current.findComponentActivity()
    return hiltViewModel(viewModelStoreOwner = activity)
}

@Composable
fun TrophyCelebrationHost(
    viewModel: TrophyCelebrationViewModel = rememberTrophyCelebration()
) {
    val unlock by viewModel.unlock.collectAsStateWithLifecycle()
    unlock?.let { current ->
        TrophyCelebrationOverlay(
            unlock = current,
            onDismiss = viewModel::dismiss
        )
    }
}

@Composable
fun TrophyCelebrationOverlay(
    unlock: TrophyUnlock,
    onDismiss: () -> Unit
) {
    val title = stringResource(trophyTitleRes(unlock))
    val body = stringResource(trophyUnlockedBodyRes(unlock))
    val visual = remember(unlock) { trophyVisual(unlock) }
    val isDarkTheme = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val backdropAlpha = remember { Animatable(0f) }
    val cardScale = remember { Animatable(0.84f) }
    val cardAlpha = remember { Animatable(0f) }
    val lockCharge = remember { Animatable(0f) }
    val lockRattle = remember { Animatable(0f) }
    val shackleOpen = remember { Animatable(0f) }
    val medalFlipY = remember { Animatable(0f) }
    val medalScale = remember { Animatable(0.72f) }
    val tapBounce = remember { Animatable(1f) }
    val shockwave = remember { Animatable(0f) }
    val unlockFlash = remember { Animatable(0f) }
    val confettiElapsedSec = remember { Animatable(0f) }
    val eyebrowReveal = remember { Animatable(0f) }
    val titleReveal = remember { Animatable(0f) }
    val bodyReveal = remember { Animatable(0f) }
    val ctaReveal = remember { Animatable(0f) }

    var dismissing by remember(unlock) { mutableStateOf(false) }
    var medalCenterInRoot by remember { mutableStateOf<Offset?>(null) }
    var canvasOriginInRoot by remember { mutableStateOf(Offset.Zero) }

    fun requestDismiss() {
        if (dismissing) return
        dismissing = true
        scope.launch {
            launch { cardScale.animateTo(0.88f, tween(190, easing = FastOutSlowInEasing)) }
            launch { cardAlpha.animateTo(0f, tween(180)) }
            launch { backdropAlpha.animateTo(0f, tween(210)) }
            delay(215)
            onDismiss()
        }
    }

    val infinite = rememberInfiniteTransition(label = "trophyLive")
    val orbitSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8_500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitSpin"
    )
    val floatPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "floatPhase"
    )
    val sheenCycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sheenCycle"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    val seed = remember(unlock) { unlock.key.hashCode() }
    val confetti = remember(seed) { TrophyCelebrationMotion.generateConfetti(seed) }
    val orbitSparkles = remember(seed) { TrophyCelebrationMotion.generateOrbitSparkles(seed) }
    val shards = remember { TrophyCelebrationMotion.generateUnlockShards() }
    val confettiPalette = remember(visual) {
        listOf(
            visual.accent,
            visual.accentDeep,
            HabitColors.Primary,
            CelebrationAmber,
            CelebrationCoral,
            CelebrationGold
        )
    }

    LaunchedEffect(unlock) {
        dismissing = false
        backdropAlpha.snapTo(0f)
        cardScale.snapTo(0.84f)
        cardAlpha.snapTo(0f)
        lockCharge.snapTo(0f)
        lockRattle.snapTo(0f)
        shackleOpen.snapTo(0f)
        medalFlipY.snapTo(0f)
        medalScale.snapTo(0.72f)
        tapBounce.snapTo(1f)
        shockwave.snapTo(0f)
        unlockFlash.snapTo(0f)
        confettiElapsedSec.snapTo(0f)
        eyebrowReveal.snapTo(0f)
        titleReveal.snapTo(0f)
        bodyReveal.snapTo(0f)
        ctaReveal.snapTo(0f)

        // Entry: soft scrim + buoyant floating card
        launch { backdropAlpha.animateTo(1f, tween(240)) }
        launch { cardAlpha.animateTo(1f, tween(200)) }
        launch {
            cardScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            medalScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }

        // Phase 1: Lock anticipation charge + rattle
        delay(100)
        launch { lockCharge.animateTo(1f, tween(340, easing = FastOutSlowInEasing)) }
        launch { lockRattle.animateTo(1f, tween(330, easing = LinearEasing)) }
        launch { medalScale.animateTo(1.07f, tween(320, easing = FastOutSlowInEasing)) }

        // Unlock snap moment
        delay(320)
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        launch {
            shackleOpen.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }

        // Phase 2: 3D coin flip reveal + shockwaves + flash + two-wave confetti
        delay(95)
        launch {
            medalFlipY.animateTo(
                targetValue = 180f,
                animationSpec = spring(
                    dampingRatio = 0.62f,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            medalScale.animateTo(1.16f, tween(130, easing = FastOutSlowInEasing))
            medalScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch { shockwave.animateTo(1f, tween(820, easing = FastOutSlowInEasing)) }
        launch {
            unlockFlash.animateTo(1f, tween(130))
            unlockFlash.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
        }
        launch {
            confettiElapsedSec.animateTo(
                targetValue = 3.6f,
                animationSpec = tween(durationMillis = 3_600, easing = LinearEasing)
            )
        }

        // Staggered card text & CTA reveal
        launch {
            delay(130)
            eyebrowReveal.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch {
            delay(210)
            titleReveal.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch {
            delay(280)
            bodyReveal.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        }
        launch {
            delay(350)
            ctaReveal.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }

        // Gentle auto-dismiss if user does not tap
        delay(5_500)
        requestDismiss()
    }

    val scrimBase = if (isDarkTheme) Color(0xFF040A08) else Color(0xFF0F241C)
    val scrimMaxAlpha = if (isDarkTheme) 0.74f else 0.50f
    val accentBorderColor = visual.accent.copy(alpha = if (isDarkTheme) 0.36f else 0.26f)
    val eyebrowContainer = visual.accent.copy(alpha = if (isDarkTheme) 0.22f else 0.14f)
    val eyebrowContent = if (isDarkTheme) visual.accent else visual.accentDeep
    val medalFrontVisible = TrophyCelebrationMotion.isMedalFrontVisible(medalFlipY.value)
    val idleBobPx = with(density) { (sin(floatPhase) * 4.5f).dp.toPx() }
    val idleTiltDeg = sin(floatPhase * 0.5f) * 2.2f
    val lockRattleDeg = TrophyCelebrationMotion.lockShakeRotationDeg(lockRattle.value)
    val activeTiltDeg = if (medalFrontVisible) idleTiltDeg else lockRattleDeg

    Dialog(
        onDismissRequest = ::requestDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scrimBase.copy(alpha = scrimMaxAlpha * backdropAlpha.value))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = ::requestDismiss
                ),
            contentAlignment = Alignment.Center
        ) {
            // Themed floating celebration card matching HabitConfirmPanel & TodayProgressCard
            Surface(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = cardScale.value
                        scaleY = cardScale.value
                        alpha = cardAlpha.value
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, accentBorderColor),
                shadowElevation = 18.dp
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Subtle accent wash at the top of the card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        visual.accent.copy(alpha = if (isDarkTheme) 0.20f else 0.13f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Eyebrow pill (MetaPill style)
                        Box(
                            modifier = Modifier.graphicsLayer {
                                alpha = eyebrowReveal.value.coerceIn(0f, 1f)
                                translationY = (1f - eyebrowReveal.value) * 14f
                                val s = 0.88f + 0.12f * eyebrowReveal.value
                                scaleX = s
                                scaleY = s
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(eyebrowContainer)
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = eyebrowContent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = stringResource(R.string.trophy_celebration_eyebrow),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = eyebrowContent
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Concentric Medallion Stage: lock-break + 3D flip + arcs + sparkles
                        Box(
                            modifier = Modifier
                                .size(204.dp)
                                .onGloballyPositioned { coords ->
                                    val topLeft = coords.positionInRoot()
                                    medalCenterInRoot = Offset(
                                        x = topLeft.x + coords.size.width / 2f,
                                        y = topLeft.y + coords.size.height / 2f
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            MedallionBackdropCanvas(
                                accent = visual.accent,
                                accentDeep = visual.accentDeep,
                                isDarkTheme = isDarkTheme,
                                unlocked = medalFrontVisible,
                                shockwave = shockwave.value,
                                unlockFlash = unlockFlash.value,
                                orbitSpin = orbitSpin,
                                floatPhase = floatPhase,
                                glowPulse = glowPulse,
                                orbitSparkles = orbitSparkles,
                                shards = shards,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Interactive 3D flipping medallion
                            val combinedScale = medalScale.value * tapBounce.value
                            Box(
                                modifier = Modifier
                                    .size(136.dp)
                                    .graphicsLayer {
                                        translationY = if (medalFrontVisible) idleBobPx else 0f
                                        rotationZ = activeTiltDeg
                                        rotationY = medalFlipY.value
                                        scaleX = combinedScale
                                        scaleY = combinedScale
                                        cameraDistance = 14f * density.density
                                    }
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        enabled = medalFrontVisible
                                    ) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        scope.launch {
                                            tapBounce.snapTo(0.90f)
                                            tapBounce.animateTo(
                                                targetValue = 1f,
                                                animationSpec = spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = Spring.StiffnessMedium
                                                )
                                            )
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (!medalFrontVisible) {
                                    LockedSealFace(
                                        accent = visual.accent,
                                        chargeProgress = lockCharge.value,
                                        shackleOpen = shackleOpen.value,
                                        isDarkTheme = isDarkTheme
                                    )
                                } else {
                                    UnlockedMedalFace(
                                        visual = visual,
                                        sheenCycle = sheenCycle,
                                        modifier = Modifier.graphicsLayer {
                                            rotationY = TrophyCelebrationMotion
                                                .medalContentCorrectionRotationY(medalFlipY.value)
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        // Trophy title
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.graphicsLayer {
                                alpha = titleReveal.value.coerceIn(0f, 1f)
                                translationY = (1f - titleReveal.value) * 18f
                            }
                        )

                        Spacer(Modifier.height(8.dp))

                        // Trophy description
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.graphicsLayer {
                                alpha = bodyReveal.value.coerceIn(0f, 1f)
                                translationY = (1f - bodyReveal.value) * 14f
                            }
                        )

                        Spacer(Modifier.height(24.dp))

                        // Primary Mint CTA button matching TodayProgressCard & HabitFloatingSaveButton
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .graphicsLayer {
                                    alpha = ctaReveal.value.coerceIn(0f, 1f)
                                    translationY = (1f - ctaReveal.value) * 16f
                                    val s = 0.92f + 0.08f * ctaReveal.value
                                    scaleX = s
                                    scaleY = s
                                }
                                .clip(MaterialTheme.shapes.large)
                                .background(HabitColors.PrimaryGradient)
                                .clickable(onClick = ::requestDismiss),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.trophy_celebration_continue),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Full-screen foreground ballistic confetti & ribbons bursting from the medallion center
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { coords ->
                        canvasOriginInRoot = coords.positionInRoot()
                    }
            ) {
                val elapsed = confettiElapsedSec.value
                if (elapsed <= 0f) return@Canvas
                val origin = medalCenterInRoot?.let { it - canvasOriginInRoot }
                    ?: Offset(size.width / 2f, size.height * 0.42f)
                val dpToPx = density.density
                val overallFade = backdropAlpha.value

                confetti.forEach { particle ->
                    val frame = TrophyCelebrationMotion.evaluateParticle(particle, elapsed)
                        ?: return@forEach
                    val alpha = (frame.alpha * overallFade).coerceIn(0f, 1f)
                    if (alpha <= 0.01f) return@forEach

                    val color = confettiPalette[particle.colorIndex % confettiPalette.size]
                        .copy(alpha = alpha)
                    val pos = Offset(
                        x = origin.x + frame.offsetXDp * dpToPx,
                        y = origin.y + frame.offsetYDp * dpToPx
                    )
                    val radiusPx = particle.sizeDp * dpToPx

                    when (particle.shape) {
                        ConfettiShape.RIBBON -> {
                            val w = radiusPx * 2.1f * frame.scaleX
                            val h = radiusPx * 0.85f * frame.scaleY
                            rotate(frame.rotationDeg, pos) {
                                drawRoundRect(
                                    color = color,
                                    topLeft = Offset(pos.x - w / 2f, pos.y - h / 2f),
                                    size = Size(w, h),
                                    cornerRadius = CornerRadius(h * 0.45f, h * 0.45f)
                                )
                            }
                        }

                        ConfettiShape.CIRCLE -> {
                            drawCircle(
                                color = color,
                                radius = radiusPx * 0.65f * frame.scaleX,
                                center = pos
                            )
                        }

                        ConfettiShape.DIAMOND -> {
                            val rx = radiusPx * frame.scaleX
                            val ry = radiusPx * frame.scaleY
                            rotate(frame.rotationDeg, pos) {
                                drawPath(
                                    path = Path().apply {
                                        moveTo(pos.x, pos.y - ry)
                                        lineTo(pos.x + rx * 0.72f, pos.y)
                                        lineTo(pos.x, pos.y + ry)
                                        lineTo(pos.x - rx * 0.72f, pos.y)
                                        close()
                                    },
                                    color = color
                                )
                            }
                        }

                        ConfettiShape.SPARKLE -> {
                            rotate(frame.rotationDeg, pos) {
                                drawFourPointStar(
                                    center = pos,
                                    outerRadius = radiusPx * 1.15f * frame.scaleX,
                                    innerRadius = radiusPx * 0.34f * frame.scaleX,
                                    color = color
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
private fun MedallionBackdropCanvas(
    accent: Color,
    accentDeep: Color,
    isDarkTheme: Boolean,
    unlocked: Boolean,
    shockwave: Float,
    unlockFlash: Float,
    orbitSpin: Float,
    floatPhase: Float,
    glowPulse: Float,
    orbitSparkles: List<OrbitSparkle>,
    shards: List<UnlockShard>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)

        // Soft ambient breathing glow behind the medallion
        val glowAlpha = if (unlocked) {
            if (isDarkTheme) 0.36f else 0.24f
        } else {
            if (isDarkTheme) 0.16f else 0.10f
        }
        val glowRadius = size.minDimension * 0.48f * glowPulse
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = glowAlpha), Color.Transparent),
                center = center,
                radius = glowRadius
            ),
            radius = glowRadius,
            center = center
        )

        // Rotating rounded orbital arcs (echoing OnboardingIllustrations SyncFloatingBadges)
        if (unlocked) {
            val arcDiameter = 166.dp.toPx()
            val arcTopLeft = Offset(
                center.x - arcDiameter / 2f,
                center.y - arcDiameter / 2f
            )
            val arcSize = Size(arcDiameter, arcDiameter)
            val strokePx = 3.dp.toPx()

            drawArc(
                color = accent.copy(alpha = if (isDarkTheme) 0.55f else 0.45f),
                startAngle = orbitSpin,
                sweepAngle = 82f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = HabitColors.Primary.copy(alpha = if (isDarkTheme) 0.48f else 0.38f),
                startAngle = orbitSpin + 150f,
                sweepAngle = 64f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = CelebrationAmber.copy(alpha = if (isDarkTheme) 0.42f else 0.34f),
                startAngle = orbitSpin + 265f,
                sweepAngle = 44f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Triple expanding shockwave rings on unlock snap
        if (shockwave > 0f && shockwave < 1f) {
            for (i in 0..2) {
                val t = ((shockwave - i * 0.14f) / (1f - i * 0.14f)).coerceIn(0f, 1f)
                if (t > 0f) {
                    val radius = (44f + t * (56f + i * 16f)).dp.toPx()
                    val ringAlpha = (1f - t) * (0.55f - i * 0.12f)
                    drawCircle(
                        color = (if (i == 1) HabitColors.Primary else accent).copy(alpha = ringAlpha),
                        radius = radius,
                        center = center,
                        style = Stroke(width = (3.4f - i * 0.8f).dp.toPx())
                    )
                }
            }

            // Radial lock-break luminous shards
            val shardT = (shockwave / 0.72f).coerceIn(0f, 1f)
            if (shardT < 1f) {
                val shardAlpha = (1f - shardT) * 0.85f
                shards.forEach { shard ->
                    val startDist = (46f + shardT * (shard.distanceDp - 36f)).dp.toPx()
                    val segLen = (shard.lengthDp * (1f - shardT * 0.55f)).dp.toPx()
                    val dx = cos(shard.angleRad)
                    val dy = sin(shard.angleRad)
                    drawLine(
                        color = accent.copy(alpha = shardAlpha),
                        start = Offset(center.x + dx * startDist, center.y + dy * startDist),
                        end = Offset(
                            center.x + dx * (startDist + segLen),
                            center.y + dy * (startDist + segLen)
                        ),
                        strokeWidth = shard.thicknessDp.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // Brief bright unlock flash at coin-flip peak
        if (unlockFlash > 0.01f) {
            val flashRadius = 92.dp.toPx() * (0.85f + 0.3f * unlockFlash)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.65f * unlockFlash),
                        accent.copy(alpha = 0.35f * unlockFlash),
                        Color.Transparent
                    ),
                    center = center,
                    radius = flashRadius
                ),
                radius = flashRadius,
                center = center
            )
        }

        // Twinkling orbiting 4-point sparkles once unlocked
        if (unlocked) {
            orbitSparkles.forEachIndexed { index, sparkle ->
                val angleRad = Math.toRadians(
                    (sparkle.baseAngleDeg + orbitSpin * 0.22f * sparkle.speedMultiplier).toDouble()
                )
                val twinkle = (sin(floatPhase * 2f + sparkle.phase) + 1f) / 2f
                val r = (sparkle.radiusDp + twinkle * 5f).dp.toPx()
                val pos = Offset(
                    x = center.x + (cos(angleRad) * r).toFloat(),
                    y = center.y + (sin(angleRad) * r).toFloat()
                )
                val starColor = when (index % 3) {
                    0 -> accent
                    1 -> CelebrationGold
                    else -> accentDeep
                }.copy(alpha = 0.32f + 0.68f * twinkle)
                val outerR = (sparkle.sizeDp * (0.65f + 0.45f * twinkle)).dp.toPx()
                drawFourPointStar(
                    center = pos,
                    outerRadius = outerR,
                    innerRadius = outerR * 0.30f,
                    color = starColor
                )
            }
        }
    }
}

@Composable
private fun LockedSealFace(
    accent: Color,
    chargeProgress: Float,
    shackleOpen: Float,
    isDarkTheme: Boolean
) {
    val sealSurface = MaterialTheme.colorScheme.surfaceVariant
    val sealInner = MaterialTheme.colorScheme.surface
    val lockTint = if (isDarkTheme) Color(0xFFD5E2DC) else Color(0xFF4A6358)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(sealSurface)
            .border(
                width = 2.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val inset = 5.dp.toPx()
            val stroke = 4.dp.toPx()
            // Charging unlock ring sweeping around the sealed badge
            drawArc(
                color = accent,
                startAngle = -90f,
                sweepAngle = 360f * chargeProgress.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(size.width - inset * 2f, size.height - inset * 2f),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }

        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(sealInner.copy(alpha = 0.72f)),
            contentAlignment = Alignment.Center
        ) {
            AnimatedPadlockGlyph(
                shackleOpen = shackleOpen,
                chargeProgress = chargeProgress,
                baseColor = lockTint,
                accentColor = accent,
                modifier = Modifier.size(54.dp)
            )
        }
    }
}

@Composable
private fun AnimatedPadlockGlyph(
    shackleOpen: Float,
    chargeProgress: Float,
    baseColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = w * 0.115f

        // Shackle lifts and pivots open around right hinge
        val shackleW = w * 0.42f
        val shackleH = h * 0.34f
        val shackleLeft = (w - shackleW) / 2f
        val shackleTop = h * 0.13f - shackleOpen * h * 0.10f
        val hinge = Offset(shackleLeft + shackleW, shackleTop + shackleH)

        rotate(degrees = shackleOpen * 34f, pivot = hinge) {
            val shacklePath = Path().apply {
                moveTo(shackleLeft, shackleTop + shackleH)
                lineTo(shackleLeft, shackleTop + shackleW / 2f)
                arcTo(
                    rect = Rect(
                        left = shackleLeft,
                        top = shackleTop,
                        right = shackleLeft + shackleW,
                        bottom = shackleTop + shackleW
                    ),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = false
                )
                lineTo(shackleLeft + shackleW, shackleTop + shackleH)
            }
            drawPath(
                path = shacklePath,
                color = if (shackleOpen > 0.15f) accentColor else baseColor,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
        }

        // Padlock body
        val bodyW = w * 0.66f
        val bodyH = h * 0.46f
        val bodyLeft = (w - bodyW) / 2f
        val bodyTop = h * 0.44f
        val bodyColor = androidx.compose.ui.graphics.lerp(
            baseColor,
            accentColor,
            (chargeProgress * 0.85f).coerceIn(0f, 1f)
        )
        drawRoundRect(
            color = bodyColor,
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = CornerRadius(w * 0.13f, w * 0.13f)
        )

        // Keyhole dot + slot
        val keyholeCenter = Offset(w / 2f, bodyTop + bodyH * 0.44f)
        drawCircle(
            color = Color.White.copy(alpha = 0.92f),
            radius = w * 0.065f,
            center = keyholeCenter
        )
        drawLine(
            color = Color.White.copy(alpha = 0.92f),
            start = keyholeCenter,
            end = Offset(w / 2f, bodyTop + bodyH * 0.72f),
            strokeWidth = w * 0.055f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun UnlockedMedalFace(
    visual: TrophyVisual,
    sheenCycle: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(visual.accent, visual.accentDeep),
                    start = Offset.Zero,
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(visual.artworkRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle inner rim gloss + luminous outer bezel
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    width = 3.5.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.85f),
                            visual.accent.copy(alpha = 0.55f),
                            Color.White.copy(alpha = 0.45f)
                        )
                    ),
                    shape = CircleShape
                )
        )

        // Periodic glossy diagonal sheen sweep
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sweep = TrophyCelebrationMotion.sheenSweepProgress(sheenCycle) ?: return@Canvas
            val bandW = size.width * 0.44f
            val x = -bandW + sweep * (size.width + bandW * 2f)
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.36f),
                        Color.Transparent
                    ),
                    start = Offset(x, 0f),
                    end = Offset(x + bandW, size.height * 0.85f)
                )
            )
        }
    }
}

private fun DrawScope.drawFourPointStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(center.x, center.y - outerRadius)
        lineTo(center.x + innerRadius, center.y - innerRadius)
        lineTo(center.x + outerRadius, center.y)
        lineTo(center.x + innerRadius, center.y + innerRadius)
        lineTo(center.x, center.y + outerRadius)
        lineTo(center.x - innerRadius, center.y + innerRadius)
        lineTo(center.x - outerRadius, center.y)
        lineTo(center.x - innerRadius, center.y - innerRadius)
        close()
    }
    drawPath(path = path, color = color)
}

fun trophyTitleRes(unlock: TrophyUnlock): Int = when (unlock) {
    is TrophyUnlock.Global -> when (unlock.id) {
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
}

fun trophyUnlockedBodyRes(unlock: TrophyUnlock): Int = when (unlock) {
    is TrophyUnlock.Global -> when (unlock.id) {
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
}
