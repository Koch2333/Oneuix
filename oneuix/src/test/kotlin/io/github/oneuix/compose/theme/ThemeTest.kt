package io.github.oneuix.compose.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeTest {
    private fun contrast(a: Color, b: Color): Float {
        val x = a.luminance()
        val y = b.luminance()
        return (maxOf(x, y) + 0.05f) / (minOf(x, y) + 0.05f)
    }

    @Test fun readableSemanticPairs() {
        listOf(lightColors(), darkColors()).forEach { colors ->
            listOf(
                colors.onBackground to colors.background,
                colors.onSurface to colors.surface,
                colors.onSurfaceVariant to colors.surface,
                colors.onPrimary to colors.primary,
            ).forEach { (foreground, background) ->
                assertTrue("Text contrast must meet WCAG AA", contrast(foreground, background) >= 4.5f)
            }
        }
    }
}
