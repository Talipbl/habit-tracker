package com.talipblnd.habittracker.ui.trophies

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

internal enum class ConfettiShape {
    RIBBON,
    CIRCLE,
    DIAMOND,
    SPARKLE
}

internal data class ConfettiParticle(
    val angleRad: Float,
    val speedDp: Float,
    val drag: Float,
    val gravityDp: Float,
    val swayAmpDp: Float,
    val swayFreq: Float,
    val swayPhase: Float,
    val sizeDp: Float,
    val shape: ConfettiShape,
    val colorIndex: Int,
    val initialSpinDeg: Float,
    val spinDegPerSec: Float,
    val tumbleFreq: Float,
    val tumblePhase: Float,
    val launchDelaySec: Float,
    val lifetimeSec: Float
)

internal data class ParticleFrame(
    val offsetXDp: Float,
    val offsetYDp: Float,
    val alpha: Float,
    val rotationDeg: Float,
    val scaleX: Float,
    val scaleY: Float
)

internal data class OrbitSparkle(
    val baseAngleDeg: Float,
    val radiusDp: Float,
    val sizeDp: Float,
    val phase: Float,
    val speedMultiplier: Float
)

internal data class UnlockShard(
    val angleRad: Float,
    val distanceDp: Float,
    val lengthDp: Float,
    val thicknessDp: Float
)

internal object TrophyCelebrationMotion {

    const val PALETTE_SIZE: Int = 6

    fun generateConfetti(
        seed: Int,
        waveOneCount: Int = 46,
        waveTwoCount: Int = 24
    ): List<ConfettiParticle> {
        val random = Random(seed)
        val result = ArrayList<ConfettiParticle>(waveOneCount + waveTwoCount)

        // Wave 1: 360-degree stratified burst with slight upward lift
        val step1 = (2.0 * PI) / waveOneCount.coerceAtLeast(1)
        for (i in 0 until waveOneCount) {
            val baseAngle = i * step1 + (random.nextDouble() - 0.5) * step1 * 0.65
            val shape = pickShape(random.nextFloat())
            result += ConfettiParticle(
                angleRad = baseAngle.toFloat(),
                speedDp = 170f + random.nextFloat() * 230f,
                drag = 1.65f + random.nextFloat() * 0.9f,
                gravityDp = 240f + random.nextFloat() * 140f,
                swayAmpDp = 6f + random.nextFloat() * 14f,
                swayFreq = 3.2f + random.nextFloat() * 3.8f,
                swayPhase = random.nextFloat() * (2f * PI.toFloat()),
                sizeDp = when (shape) {
                    ConfettiShape.RIBBON -> 5.5f + random.nextFloat() * 4.5f
                    ConfettiShape.SPARKLE -> 5f + random.nextFloat() * 4f
                    ConfettiShape.DIAMOND -> 4.5f + random.nextFloat() * 3.5f
                    ConfettiShape.CIRCLE -> 3.2f + random.nextFloat() * 3.2f
                },
                shape = shape,
                colorIndex = i % PALETTE_SIZE,
                initialSpinDeg = random.nextFloat() * 360f,
                spinDegPerSec = (if (random.nextBoolean()) 1f else -1f) * (140f + random.nextFloat() * 260f),
                tumbleFreq = 3.5f + random.nextFloat() * 4.5f,
                tumblePhase = random.nextFloat() * (2f * PI.toFloat()),
                launchDelaySec = random.nextFloat() * 0.06f,
                lifetimeSec = 2.0f + random.nextFloat() * 1.15f
            )
        }

        // Wave 2: Secondary upward celebration fountain
        for (i in 0 until waveTwoCount) {
            val spread = -155.0 + (130.0 * i / (waveTwoCount - 1).coerceAtLeast(1)) +
                (random.nextDouble() - 0.5) * 14.0
            val angleRad = Math.toRadians(spread).toFloat()
            val shape = pickShape(random.nextFloat())
            result += ConfettiParticle(
                angleRad = angleRad,
                speedDp = 220f + random.nextFloat() * 200f,
                drag = 1.4f + random.nextFloat() * 0.7f,
                gravityDp = 220f + random.nextFloat() * 120f,
                swayAmpDp = 8f + random.nextFloat() * 16f,
                swayFreq = 3.0f + random.nextFloat() * 3.5f,
                swayPhase = random.nextFloat() * (2f * PI.toFloat()),
                sizeDp = when (shape) {
                    ConfettiShape.RIBBON -> 5f + random.nextFloat() * 4.5f
                    ConfettiShape.SPARKLE -> 4.5f + random.nextFloat() * 4f
                    ConfettiShape.DIAMOND -> 4f + random.nextFloat() * 3.5f
                    ConfettiShape.CIRCLE -> 3f + random.nextFloat() * 3f
                },
                shape = shape,
                colorIndex = (i + 2) % PALETTE_SIZE,
                initialSpinDeg = random.nextFloat() * 360f,
                spinDegPerSec = (if (random.nextBoolean()) 1f else -1f) * (120f + random.nextFloat() * 240f),
                tumbleFreq = 4f + random.nextFloat() * 4f,
                tumblePhase = random.nextFloat() * (2f * PI.toFloat()),
                launchDelaySec = 0.16f + random.nextFloat() * 0.14f,
                lifetimeSec = 2.1f + random.nextFloat() * 1.1f
            )
        }

        return result
    }

    fun evaluateParticle(particle: ConfettiParticle, elapsedSec: Float): ParticleFrame? {
        val localT = elapsedSec - particle.launchDelaySec
        if (localT < 0f || localT > particle.lifetimeSec || particle.lifetimeSec <= 0f) {
            return null
        }

        val lifeProgress = (localT / particle.lifetimeSec).coerceIn(0f, 1f)
        val dragFactor = if (particle.drag > 0.001f) {
            (1f - exp(-particle.drag * localT)) / particle.drag
        } else {
            localT
        }

        val vx = cos(particle.angleRad) * particle.speedDp
        val vy = sin(particle.angleRad) * particle.speedDp
        val swayRamp = (localT * 2.2f).coerceIn(0f, 1f)
        val swayX = sin(localT * particle.swayFreq + particle.swayPhase) * particle.swayAmpDp * swayRamp

        val offsetX = vx * dragFactor + swayX
        val offsetY = vy * dragFactor + 0.5f * particle.gravityDp * localT * localT

        val fadeIn = (lifeProgress / 0.06f).coerceIn(0f, 1f)
        val fadeOut = ((1f - lifeProgress) / 0.36f).coerceIn(0f, 1f)
        val alpha = (fadeIn * fadeOut).coerceIn(0f, 1f)

        val tumble = cos(localT * particle.tumbleFreq + particle.tumblePhase)
        val scaleY = when (particle.shape) {
            ConfettiShape.RIBBON -> 0.28f + 0.72f * abs(tumble)
            ConfettiShape.DIAMOND -> 0.45f + 0.55f * abs(tumble)
            else -> 1f
        }
        val popScale = 0.7f + 0.3f * (lifeProgress * 5f).coerceIn(0f, 1f)

        return ParticleFrame(
            offsetXDp = offsetX,
            offsetYDp = offsetY,
            alpha = alpha,
            rotationDeg = particle.initialSpinDeg + particle.spinDegPerSec * localT,
            scaleX = popScale,
            scaleY = popScale * scaleY
        )
    }

    fun generateOrbitSparkles(seed: Int, count: Int = 10): List<OrbitSparkle> {
        val random = Random(seed xor 0x5F3759DF)
        val angleStep = 360f / count.coerceAtLeast(1)
        return List(count) { i ->
            OrbitSparkle(
                baseAngleDeg = i * angleStep + (random.nextFloat() - 0.5f) * angleStep * 0.45f,
                radiusDp = 64f + random.nextFloat() * 32f,
                sizeDp = 4.5f + random.nextFloat() * 5.5f,
                phase = random.nextFloat() * (2f * PI.toFloat()),
                speedMultiplier = if (i % 2 == 0) 1f else -0.7f
            )
        }
    }

    fun generateUnlockShards(count: Int = 12): List<UnlockShard> {
        val step = (2.0 * PI) / count.coerceAtLeast(1)
        return List(count) { i ->
            val longRay = i % 2 == 0
            UnlockShard(
                angleRad = (i * step).toFloat(),
                distanceDp = if (longRay) 86f else 66f,
                lengthDp = if (longRay) 16f else 10f,
                thicknessDp = if (longRay) 3.2f else 2.4f
            )
        }
    }

    fun isMedalFrontVisible(flipAngleDeg: Float): Boolean {
        val normalized = ((flipAngleDeg % 360f) + 360f) % 360f
        return normalized > 90f && normalized < 270f
    }

    fun medalContentCorrectionRotationY(flipAngleDeg: Float): Float =
        if (isMedalFrontVisible(flipAngleDeg)) 180f else 0f

    /**
     * Builds quick escalating rattle for the locked seal right before snapping open.
     */
    fun lockShakeRotationDeg(phase: Float): Float {
        val p = phase.coerceIn(0f, 1f)
        val envelope = sin(p * PI).toFloat()
        return sin(p * 6f * PI).toFloat() * 11f * envelope
    }

    /**
     * Damped horizontal rattle when a user taps a locked achievement row.
     */
    fun lockedRowShakeOffsetDp(progress: Float): Float {
        val p = progress.coerceIn(0f, 1f)
        val decay = 1f - p
        return sin(p * 5f * PI).toFloat() * 7.5f * decay * decay
    }

    /**
     * Maps a 0..1 repeating cycle to a periodic diagonal gloss sweep (-0.35..1.35)
     * active during the first 34% of the cycle and resting off-surface otherwise.
     */
    fun sheenSweepProgress(cycleProgress: Float): Float? {
        val p = cycleProgress.coerceIn(0f, 1f)
        val activeWindow = 0.34f
        if (p > activeWindow) return null
        val t = p / activeWindow
        return -0.35f + t * 1.70f
    }

    private fun pickShape(roll: Float): ConfettiShape = when {
        roll < 0.48f -> ConfettiShape.RIBBON
        roll < 0.72f -> ConfettiShape.CIRCLE
        roll < 0.88f -> ConfettiShape.DIAMOND
        else -> ConfettiShape.SPARKLE
    }
}
