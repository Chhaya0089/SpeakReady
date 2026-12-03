package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.models.TextSizePreference
import com.example.models.ThemeMode

private val SpeakReadyLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = OnNavyPrimary,
    primaryContainer = NavyContainer,
    onPrimaryContainer = OnNavyContainer,
    secondary = TealSecondary,
    onSecondary = OnTealSecondary,
    secondaryContainer = TealContainer,
    onSecondaryContainer = OnTealContainer,
    tertiary = AmberTertiary,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = OnAmberContainer,
    background = SoftWhiteBackground,
    onBackground = DarkCharcoalText,
    surface = CleanSurface,
    onSurface = DarkCharcoalText,
    surfaceVariant = LightGreyCard,
    onSurfaceVariant = MutedSlateText,
    outline = SubtleOutline,
    outlineVariant = SubtleOutline,
    error = ErrorRed,
    errorContainer = ErrorRedContainer
)

private val SpeakReadyDarkColorScheme = darkColorScheme(
    primary = DarkPrimaryLuminous,
    onPrimary = DarkOnPrimary,
    primaryContainer = NavyPrimary,
    onPrimaryContainer = DarkTextPrimary,
    secondary = DarkTealSecondary,
    onSecondary = DarkOnTeal,
    secondaryContainer = ColorTokens.DarkTealContainer,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = AmberTertiary,
    tertiaryContainer = OnAmberContainer,
    onTertiaryContainer = AmberContainer,
    background = DarkNavyBackground,
    onBackground = DarkTextPrimary,
    surface = DarkElevatedSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkCardVariant,
    onSurfaceVariant = DarkTextMuted,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
    error = ErrorRed,
    errorContainer = ErrorRedContainer
)

private object ColorTokens {
    val DarkTealContainer = androidx.compose.ui.graphics.Color(0xFF0F3D39)
}

val SpeakReadyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SpeakReadyTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    textSize: TextSizePreference = TextSizePreference.STANDARD,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    MaterialTheme(
        colorScheme = if (darkTheme) SpeakReadyDarkColorScheme else SpeakReadyLightColorScheme,
        typography = buildSpeakReadyTypography(textSize.scale),
        shapes = SpeakReadyShapes,
        content = content
    )
}
