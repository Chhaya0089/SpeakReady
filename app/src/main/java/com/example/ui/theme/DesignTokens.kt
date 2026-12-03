package com.example.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Centralized SpeakReady Design Tokens (Brand Identity + Spacing + Shapes + Borders + Motion).
 * All screens and reusable components should reference these tokens rather than magic constants.
 */
object SpeakReadyBrandPalette {
    val MidnightIndigo = Color(0xFF191B3A)
    val MidnightIndigoElevated = Color(0xFF27245E)
    val ElectricViolet = Color(0xFF7568F5)
    val FreshMint = Color(0xFF55D6B0)
    val White = Color(0xFFFFFFFF)
    val SoftBackground = Color(0xFFF6F6FB)

    val HeroGradient = Brush.linearGradient(
        colors = listOf(MidnightIndigo, MidnightIndigoElevated, Color(0xFF392E8B))
    )
    val AccentGradient = Brush.linearGradient(
        colors = listOf(ElectricViolet, FreshMint)
    )
}

object SpeakReadySpacing {
    val xxs = 4.dp
    val xs = 6.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val screenEdge = 16.dp
    val sectionGap = 16.dp
    val cardPadding = 16.dp
    val maxContentWidth = 840.dp
}

object SpeakReadyRadii {
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val pill = 50.dp

    val buttonShape = RoundedCornerShape(14.dp)
    val cardShape = RoundedCornerShape(18.dp)
    val heroShape = RoundedCornerShape(24.dp)
    val chipShape = RoundedCornerShape(12.dp)
}

object SpeakReadyElevation {
    val flat = 0.dp
    val subtle = 1.dp
    val card = 2.dp
    val pressed = 4.dp
    val modal = 6.dp
}

object SpeakReadyBorders {
    val hairline = 1.dp
    val focused = 1.5.dp
    val selected = 2.dp
}

object SpeakReadyIconSizes {
    val xs = 14.dp
    val sm = 18.dp
    val md = 22.dp
    val lg = 28.dp
    val xl = 40.dp
    val avatarSmall = 46.dp
    val avatarMedium = 58.dp
    val avatarLarge = 96.dp
}

object SpeakReadyMotion {
    const val durationFastMs = 150
    const val durationStandardMs = 260
    const val durationSlowMs = 420
    const val durationCelebrationMs = 650

    val standardEasing: Easing = FastOutSlowInEasing
    val expressiveEasing: Easing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)

    fun <T> standardSpec(reducedMotion: Boolean): TweenSpec<T> = tween(
        durationMillis = if (reducedMotion) 0 else durationStandardMs,
        easing = standardEasing
    )

    fun <T> fastSpec(reducedMotion: Boolean): TweenSpec<T> = tween(
        durationMillis = if (reducedMotion) 0 else durationFastMs,
        easing = standardEasing
    )

    fun <T> progressSpec(reducedMotion: Boolean): TweenSpec<T> = tween(
        durationMillis = if (reducedMotion) 0 else durationCelebrationMs,
        easing = expressiveEasing
    )
}
