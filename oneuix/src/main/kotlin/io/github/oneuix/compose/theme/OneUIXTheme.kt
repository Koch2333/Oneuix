package io.github.oneuix.compose.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun lightColors(): ColorScheme = lightColorScheme(
    primary = Color(0xFF0065CB), onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF), onPrimaryContainer = Color(0xFF003366),
    background = Color(0xFFF2F2F2), onBackground = Color(0xFF151515),
    surface = Color.White, onSurface = Color(0xFF151515),
    surfaceVariant = Color(0xFFE8E8E8), onSurfaceVariant = Color(0xFF626262),
    outline = Color(0xFF757575), outlineVariant = Color(0xFFE3E3E3),
)

fun darkColors(): ColorScheme = darkColorScheme(
    primary = Color(0xFF81B9FF), onPrimary = Color(0xFF002F60),
    primaryContainer = Color(0xFF163D69), onPrimaryContainer = Color(0xFFDCEBFF),
    background = Color.Black, onBackground = Color(0xFFF5F5F5),
    surface = Color(0xFF171717), onSurface = Color(0xFFF5F5F5),
    surfaceVariant = Color(0xFF303030), onSurfaceVariant = Color(0xFFB8B8B8),
    outline = Color(0xFF969696), outlineVariant = Color(0xFF353535),
)

@Immutable
data class OneUIXDimensions(
    val pagePadding: androidx.compose.ui.unit.Dp = 24.dp,
    val groupSpacing: androidx.compose.ui.unit.Dp = 24.dp,
    val rowMinHeight: androidx.compose.ui.unit.Dp = 64.dp,
    val contentSpacing: androidx.compose.ui.unit.Dp = 12.dp,
)

private val LocalDimensions = staticCompositionLocalOf { OneUIXDimensions() }

object OneUIXTheme {
    val colors: ColorScheme @Composable @ReadOnlyComposable get() = MaterialTheme.colorScheme
    val typography: Typography @Composable @ReadOnlyComposable get() = MaterialTheme.typography
    val shapes: Shapes @Composable @ReadOnlyComposable get() = MaterialTheme.shapes
    val dimensions: OneUIXDimensions @Composable @ReadOnlyComposable get() = LocalDimensions.current
}

private val DefaultTypography = Typography(
    displaySmall = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 34.sp, lineHeight = 41.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 18.sp, lineHeight = 25.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
)

/** Own design tokens, with a Material 3 bridge for interoperability. No dynamic colors by default. */
@Composable
fun OneUIXTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colors: ColorScheme = if (darkTheme) darkColors() else lightColors(),
    typography: Typography = DefaultTypography,
    dimensions: OneUIXDimensions = OneUIXDimensions(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalDimensions provides dimensions) {
        MaterialTheme(
            colorScheme = colors,
            typography = typography,
            shapes = Shapes(
                extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp),
                medium = RoundedCornerShape(20.dp), large = RoundedCornerShape(26.dp),
                extraLarge = RoundedCornerShape(32.dp),
            ),
            content = content,
        )
    }
}
