package app.fitimeter.design

import androidx.compose.foundation.LocalIndication
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color

private val FitimeterColorScheme = darkColorScheme(
    primary = FitimeterOrange,
    onPrimary = FitimeterBlack,
    primaryContainer = FitimeterOrangeMuted,
    onPrimaryContainer = FitimeterOrangeSoft,
    secondary = FitimeterSand,
    onSecondary = FitimeterBlack,
    secondaryContainer = FitimeterCardElevated,
    onSecondaryContainer = FitimeterWhite,
    tertiary = FitimeterSand,
    onTertiary = FitimeterBlack,
    tertiaryContainer = FitimeterSandMuted,
    onTertiaryContainer = FitimeterSand,
    background = FitimeterBlack,
    onBackground = FitimeterWhite,
    surface = FitimeterNearBlack,
    onSurface = FitimeterWhite,
    surfaceVariant = FitimeterCard,
    onSurfaceVariant = FitimeterMuted,
    surfaceContainerLowest = FitimeterBlack,
    surfaceContainerLow = FitimeterNearBlack,
    surfaceContainer = FitimeterCard,
    surfaceContainerHigh = FitimeterCardElevated,
    surfaceContainerHighest = Color(0xFF2E2A26),
    outline = FitimeterOutline,
    outlineVariant = FitimeterOutline,
    error = Color(0xFFFF6B6B),
    onError = FitimeterBlack,
    errorContainer = FitimeterErrorContainer,
    onErrorContainer = Color(0xFFFFD0D0),
)

@Composable
fun FitimeterTheme(
    content: @Composable () -> Unit,
) {
    val rippleIndication = ripple()
    val indication = remember(rippleIndication) {
        FitimeterIndication(rippleIndication)
    }
    MaterialTheme(
        colorScheme = FitimeterColorScheme,
        typography = FitimeterTypography,
        shapes = FitimeterShapes,
    ) {
        CompositionLocalProvider(LocalIndication provides indication, content = content)
    }
}
