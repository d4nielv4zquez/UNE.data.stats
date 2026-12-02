package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = VoltAmber,
    onPrimary = OnVoltAmber,
    primaryContainer = VoltAmberContainer,
    onPrimaryContainer = VoltAmber,
    secondary = TelemetryCyan,
    onSecondary = OnTelemetryCyan,
    secondaryContainer = TelemetryCyanContainer,
    onSecondaryContainer = TelemetryCyan,
    tertiary = StatusOnlineEmerald,
    onTertiary = Color(0xFF002116),
    tertiaryContainer = StatusOnlineEmeraldDarkBg,
    onTertiaryContainer = StatusOnlineEmerald,
    error = StatusDeficitRed,
    onError = Color.White,
    errorContainer = StatusDeficitRedDarkBg,
    onErrorContainer = Color(0xFFFCA5A5),
    background = ObsidianBg,
    onBackground = TextPrimaryDark,
    surface = SlateSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = SlateContainer,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateContainer,
    surfaceContainerHigh = SlateContainerHigh,
    outline = SlateOutline,
    outlineVariant = SlateOutlineVariant
)

private val LightColorScheme = lightColorScheme(
    primary = VoltAmberDeep,
    onPrimary = Color.White,
    primaryContainer = VoltAmberLightContainer,
    onPrimaryContainer = Color(0xFF422006),
    secondary = TelemetryCyanDeep,
    onSecondary = Color.White,
    secondaryContainer = TelemetryCyanLightContainer,
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = Color(0xFF059669),
    onTertiary = Color.White,
    tertiaryContainer = StatusOnlineEmeraldLightBg,
    onTertiaryContainer = Color(0xFF064E3B),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = StatusDeficitRedLightBg,
    onErrorContainer = Color(0xFF7F1D1D),
    background = AlabasterBg,
    onBackground = TextPrimaryLight,
    surface = PureWhiteSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = MistContainer,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = PureWhiteSurface,
    surfaceContainerLow = AlabasterBg,
    surfaceContainer = MistContainer,
    surfaceContainerHigh = MistContainerHigh,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant
)

val PulsoSenShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PulsoSenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = PulsoSenShapes,
        content = content
    )
}
