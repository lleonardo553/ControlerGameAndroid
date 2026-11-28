package br.com.lleonardo553.controlergameandroid.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ControlerDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = Color(0xFF062033),
    primaryContainer = Color(0xFF0F3D5E),
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = NeonIndigo,
    onSecondary = Color(0xFF111338),
    secondaryContainer = Color(0xFF262A5E),
    onSecondaryContainer = Color(0xFFE0E7FF),
    tertiary = NeonEmerald,
    onTertiary = Color(0xFF052E16),
    background = BgPrimary,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = NeonRed,
    onError = Color(0xFF450A0A),
)

@Composable
fun ControlerGameAndroidTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ControlerDarkColorScheme,
        typography = Typography(),
        content = content,
    )
}
