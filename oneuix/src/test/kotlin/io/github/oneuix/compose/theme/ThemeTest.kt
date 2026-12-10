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
        listOf(oneuixLightColorScheme(), oneuixDarkColorScheme()).forEach { colors ->
            listOf(
                colors.onBackground to colors.background,
                colors.onSurface to colors.surface,
                colors.onSurfaceVariant to colors.surface,
                colors.onSurfaceVariant to colors.background,
                colors.onPrimary to colors.primary,
                colors.onPrimaryContainer to colors.primaryContainer,
            ).forEach { (foreground, background) ->
                assertTrue("Text contrast must meet WCAG AA", contrast(foreground, background) >= 4.5f)
            }
        }
    }

    /**
     * 分组标题用的是 One UI 8 实测色 sesl_list_subheader_text_color（#848487 / #99999E）。
     * 对本库页面底色 #F2F2F2 约 3.3:1（浅色），对深色 #000000 约 7.4:1。
     * 这里锁定该比值，让"未达 AA"成为显式记录而不是悄悄回归：需要 AA 时改用 onSurfaceVariant。
     */
    @Test fun sectionHeaderKeepsMeasuredTone() {
        val light = oneuixLightExtraColors()
        val dark = oneuixDarkExtraColors()
        val lightRatio = contrast(light.sectionHeader, oneuixLightColorScheme().background)
        val darkRatio = contrast(dark.sectionHeader, oneuixDarkColorScheme().background)
        assertTrue("light section header ratio drifted: $lightRatio", lightRatio in 3.1f..3.5f)
        assertTrue("dark section header ratio drifted: $darkRatio", darkRatio >= 4.5f)
    }

    /** 动作按钮：灰调底 + 深/浅文字（sesl_btn_background_color_* / sec_widget_default_round_button_text_color）。 */
    @Test fun tonalButtonPairsMeetAa() {
        listOf(oneuixLightExtraColors(), oneuixDarkExtraColors()).forEach { extras ->
            val ratio = contrast(extras.tonalButtonContent, extras.tonalButtonBackground)
            assertTrue("tonal button contrast must meet WCAG AA: $ratio", ratio >= 4.5f)
        }
    }

    /** 实测色值锁定：改动必须同步 docs/design-tokens.md。 */
    @Test fun measuredColorsAreStable() {
        val light = oneuixLightColorScheme()
        assertTrue(light.onBackground == Color(0xFF010102))
        assertTrue(light.onSurfaceVariant == Color(0xFF636368))
        assertTrue(light.outlineVariant == Color(0xFFE4E4E7))
        val dark = oneuixDarkColorScheme()
        assertTrue(dark.surface == Color(0xFF17171A))
        assertTrue(dark.outlineVariant == Color(0xFF3A3A3D))
    }
}