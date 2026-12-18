package com.talipblnd.habittracker.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object HabitColors {
    // Plant-inspired mint primary
    val Primary = Color(0xFF12B886)
    val PrimaryDeep = Color(0xFF0B8F6A)
    val OnPrimary = Color(0xFFFFFFFF)
    val PrimaryContainer = Color(0xFFD3F9E8)
    val OnPrimaryContainer = Color(0xFF003825)

    val Secondary = Color(0xFF4A6358)
    val OnSecondary = Color(0xFFFFFFFF)
    val SecondaryContainer = Color(0xFFCFE9DC)
    val OnSecondaryContainer = Color(0xFF0F241C)

    val Tertiary = Color(0xFF2F6B4F)
    val OnTertiary = Color(0xFFFFFFFF)
    val TertiaryContainer = Color(0xFFB7E4CB)
    val OnTertiaryContainer = Color(0xFF002113)

    val BackgroundLight = Color(0xFFF3F7F5)
    val OnBackgroundLight = Color(0xFF1A1F1C)
    val SurfaceLight = Color(0xFFFFFFFF)
    val OnSurfaceLight = Color(0xFF1A1F1C)
    val SurfaceVariantLight = Color(0xFFE4EBE6)
    val OnSurfaceVariantLight = Color(0xFF6B7A72)
    val OutlineLight = Color(0xFFD5E0DA)

    val BackgroundDark = Color(0xFF0F1412)
    val OnBackgroundDark = Color(0xFFE2E8E4)
    val SurfaceDark = Color(0xFF1A211E)
    val OnSurfaceDark = Color(0xFFE2E8E4)
    val SurfaceVariantDark = Color(0xFF2C3832)
    val OnSurfaceVariantDark = Color(0xFF9AABA2)
    val OutlineDark = Color(0xFF2C3832)

    val PrimaryDark = Color(0xFF5EE0A8)
    val OnPrimaryDark = Color(0xFF003826)
    val PrimaryContainerDark = Color(0xFF0B8F6A)
    val OnPrimaryContainerDark = Color(0xFFD3F9E8)

    val SecondaryDark = Color(0xFFB1CABC)
    val OnSecondaryDark = Color(0xFF1D352B)
    val SecondaryContainerDark = Color(0xFF334B41)
    val OnSecondaryContainerDark = Color(0xFFCFE9DC)

    val Error = Color(0xFFB3261E)
    val OnError = Color(0xFFFFFFFF)

    val PendingPill = Color(0xFFFFF3E0)
    val PendingPillText = Color(0xFFB56A00)
    val DonePill = Color(0xFFD3F9E8)
    val DonePillText = Color(0xFF0B8F6A)

    val PrimaryGradient: Brush
        get() = Brush.linearGradient(listOf(Primary, PrimaryDeep))
}
