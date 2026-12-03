package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.models.AccentTheme
import com.example.models.TextSizePreference
import com.example.models.ThemeMode

private fun lightSchemeForAccent(accent: AccentTheme): ColorScheme {
    return when (accent) {
        AccentTheme.INDIGO_VIOLET -> lightColorScheme(
            primary = DeepIndigoPrimary,
            onPrimary = Color.White,
            primaryContainer = ElectricVioletContainer,
            onPrimaryContainer = OnElectricVioletContainer,
            secondary = FreshMintDark,
            onSecondary = Color.White,
            secondaryContainer = FreshMintContainer,
            onSecondaryContainer = OnFreshMintContainer,
            tertiary = AmberTertiary,
            tertiaryContainer = AmberContainer,
            onTertiaryContainer = OnAmberContainer,
            background = CleanOffWhite,
            onBackground = SlateCharcoal,
            surface = CrispCardSurface,
            onSurface = SlateCharcoal,
            surfaceVariant = SoftSurfaceVariant,
            onSurfaceVariant = MutedSlate,
            outline = LightBorderOutline,
            outlineVariant = LightBorderOutline,
            error = ErrorRed,
            errorContainer = ErrorRedContainer
        )
        AccentTheme.MINT_TEAL -> lightColorScheme(
            primary = FreshMintDark,
            onPrimary = Color.White,
            primaryContainer = FreshMintContainer,
            onPrimaryContainer = OnFreshMintContainer,
            secondary = ElectricViolet,
            onSecondary = Color.White,
            secondaryContainer = ElectricVioletContainer,
            onSecondaryContainer = OnElectricVioletContainer,
            tertiary = AmberTertiary,
            tertiaryContainer = AmberContainer,
            onTertiaryContainer = OnAmberContainer,
            background = CleanOffWhite,
            onBackground = SlateCharcoal,
            surface = CrispCardSurface,
            onSurface = SlateCharcoal,
            surfaceVariant = SoftSurfaceVariant,
            onSurfaceVariant = MutedSlate,
            outline = LightBorderOutline,
            outlineVariant = LightBorderOutline,
            error = ErrorRed,
            errorContainer = ErrorRedContainer
        )
        AccentTheme.CORAL_SUNSET -> lightColorScheme(
            primary = DeepIndigoPrimary,
            onPrimary = Color.White,
            primaryContainer = SoftCoralContainer,
            onPrimaryContainer = OnSoftCoralContainer,
            secondary = CoralAccent,
            onSecondary = Color.White,
            secondaryContainer = SoftCoralContainer,
            onSecondaryContainer = OnSoftCoralContainer,
            tertiary = FreshMintDark,
            tertiaryContainer = FreshMintContainer,
            onTertiaryContainer = OnFreshMintContainer,
            background = CleanOffWhite,
            onBackground = SlateCharcoal,
            surface = CrispCardSurface,
            onSurface = SlateCharcoal,
            surfaceVariant = SoftSurfaceVariant,
            onSurfaceVariant = MutedSlate,
            outline = LightBorderOutline,
            outlineVariant = LightBorderOutline,
            error = ErrorRed,
            errorContainer = ErrorRedContainer
        )
        AccentTheme.ROYAL_BLUE -> lightColorScheme(
            primary = MidnightNavy,
            onPrimary = Color.White,
            primaryContainer = ClassicNavyContainer,
            onPrimaryContainer = MidnightNavy,
            secondary = ClassicNavyPrimary,
            onSecondary = Color.White,
            secondaryContainer = FreshMintContainer,
            onSecondaryContainer = OnFreshMintContainer,
            tertiary = AmberTertiary,
            tertiaryContainer = AmberContainer,
            onTertiaryContainer = OnAmberContainer,
            background = CleanOffWhite,
            onBackground = SlateCharcoal,
            surface = CrispCardSurface,
            onSurface = SlateCharcoal,
            surfaceVariant = SoftSurfaceVariant,
            onSurfaceVariant = MutedSlate,
            outline = LightBorderOutline,
            outlineVariant = LightBorderOutline,
            error = ErrorRed,
            errorContainer = ErrorRedContainer
        )
    }
}

private fun darkSchemeForAccent(accent: AccentTheme): ColorScheme {
    return when (accent) {
        AccentTheme.INDIGO_VIOLET -> darkColorScheme(
            primary = DarkVioletPrimary,
            onPrimary = DarkOnViolet,
            primaryContainer = DarkVioletContainer,
            onPrimaryContainer = DarkTextPrimary,
            secondary = DarkMintSecondary,
            onSecondary = DarkOnMint,
            secondaryContainer = DarkMintContainer,
            onSecondaryContainer = DarkTextPrimary,
            tertiary = AmberTertiary,
            tertiaryContainer = OnAmberContainer,
            onTertiaryContainer = AmberContainer,
            background = RichMidnightBg,
            onBackground = DarkTextPrimary,
            surface = DarkSurfaceElevated,
            onSurface = DarkTextPrimary,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkTextMuted,
            outline = DarkBorderOutline,
            outlineVariant = DarkBorderOutline,
            error = ErrorRed,
            errorContainer = ErrorRedContainer
        )
        AccentTheme.MINT_TEAL -> darkColorScheme(
            primary = DarkMintSecondary,
            onPrimary = DarkOnMint,
            primaryContainer = DarkMintContainer,
            onPrimaryContainer = DarkTextPrimary,
            secondary = DarkVioletPrimary,
            onSecondary = DarkOnViolet,
            secondaryContainer = DarkVioletContainer,
            onSecondaryContainer = DarkTextPrimary,
            tertiary = AmberTertiary,
            tertiaryContainer = OnAmberContainer,
            onTertiaryContainer = AmberContainer,
            background = RichMidnightBg,
            onBackground = DarkTextPrimary,
            surface = DarkSurfaceElevated,
            onSurface = DarkTextPrimary,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkTextMuted,
            outline = DarkBorderOutline,
            outlineVariant = DarkBorderOutline,
            error = ErrorRed,
            errorContainer = ErrorRedContainer
        )
        AccentTheme.CORAL_SUNSET -> darkColorScheme(
            primary = SoftCoral,
            onPrimary = OnSoftCoralContainer,
            primaryContainer = Color(0xFF5E1629),
            onPrimaryContainer = DarkTextPrimary,
            secondary = DarkMintSecondary,
            onSecondary = DarkOnMint,
            secondaryContainer = DarkMintContainer,
            onSecondaryContainer = DarkTextPrimary,
            tertiary = DarkVioletPrimary,
            tertiaryContainer = DarkVioletContainer,
            onTertiaryContainer = DarkTextPrimary,
            background = RichMidnightBg,
            onBackground = DarkTextPrimary,
            surface = DarkSurfaceElevated,
            onSurface = DarkTextPrimary,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkTextMuted,
            outline = DarkBorderOutline,
            outlineVariant = DarkBorderOutline,
            error = ErrorRed,
            errorContainer = ErrorRedContainer
        )
        AccentTheme.ROYAL_BLUE -> darkColorScheme(
            primary = ClassicNavyDarkPrimary,
            onPrimary = Color(0xFF082042),
            primaryContainer = Color(0xFF173569),
            onPrimaryContainer = DarkTextPrimary,
            secondary = DarkMintSecondary,
            onSecondary = DarkOnMint,
            secondaryContainer = DarkMintContainer,
            onSecondaryContainer = DarkTextPrimary,
            tertiary = AmberTertiary,
            tertiaryContainer = OnAmberContainer,
            onTertiaryContainer = AmberContainer,
            background = RichMidnightBg,
            onBackground = DarkTextPrimary,
            surface = DarkSurfaceElevated,
            onSurface = DarkTextPrimary,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkTextMuted,
            outline = DarkBorderOutline,
            outlineVariant = DarkBorderOutline,
            error = ErrorRed,
            errorContainer = ErrorRedContainer
        )
    }
}

val SpeakReadyShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SpeakReadyTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    accentTheme: AccentTheme = AccentTheme.INDIGO_VIOLET,
    textSize: TextSizePreference = TextSizePreference.STANDARD,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    MaterialTheme(
        colorScheme = if (darkTheme) darkSchemeForAccent(accentTheme) else lightSchemeForAccent(accentTheme),
        typography = buildSpeakReadyTypography(textSize.scale),
        shapes = SpeakReadyShapes,
        content = content
    )
}
