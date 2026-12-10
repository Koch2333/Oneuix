package io.github.oneuix.sample

import androidx.compose.ui.res.stringResource
import io.github.oneuix.compose.component.OneuixBackdrop
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import io.github.oneuix.compose.theme.OneuixTheme
import io.github.oneuix.preference.*

@Composable
fun ColorPage() {
    val c = OneuixTheme.colors
    val e = OneuixTheme.extras
    TabPage(title = stringResource(R.string.tab_colors), subtitle = stringResource(R.string.colors_subtitle)) {
        section("ColorScheme") {
            ColorRow("primary", c.primary)
            ColorRow("background", c.background)
            ColorRow("surface", c.surface)
            ColorRow("onSurface", c.onSurface)
            ColorRow("onSurfaceVariant", c.onSurfaceVariant)
            ColorRow("outline", c.outline)
            ColorRow("outlineVariant", c.outlineVariant)
        }
        section(R.string.extras_controls) {
            ColorRow("switchTrackOff", e.switchTrackOff)
            ColorRow("radioRing", e.radioRing)
            ColorRow("progressColor", e.progressColor)
            ColorRow("sliderInactiveTrack", e.sliderInactiveTrack)
            ColorRow(stringResource(R.string.ripple_label), e.ripple)
            ColorRow("badge", e.badge)
            ColorRow("destructive", e.destructive)
        }
        section(R.string.extras_surfaces) {
            ColorRow("popupBackground", e.popupBackground)
            ColorRow("tooltipBackground", e.tooltipBackground)
            ColorRow("bottomNavBackground", e.bottomNavBackground)
            ColorRow("tabIndicator", e.tabIndicator)
            ColorRow("searchField", e.searchField)
            ColorRow("sectionHeader", e.sectionHeader)
        }
        section(R.string.extras_banners) {
            ColorRow("bannerBackgroundLow", e.bannerBackgroundLow)
            ColorRow("bannerBackgroundMedium", e.bannerBackgroundMedium)
            ColorRow("bannerBackgroundHigh", e.bannerBackgroundHigh)
        }
    }
}

@Composable
private fun ColorRow(name: String, color: Color) {
    Preference(
        title = name,
        summary = "#%08X".format(color.toArgb()),
        trailing = {
            Box(
                Modifier
                    .size(32.dp)
                    .background(color, RoundedCornerShape(10.dp))
                    .border(0.5.dp, OneuixTheme.colors.outlineVariant, RoundedCornerShape(10.dp)),
            )
        },
    )
}

@Composable
fun TextStylePage() {
    val t = OneuixTheme.typography
    TabPage(title = stringResource(R.string.tab_text), subtitle = stringResource(R.string.text_subtitle)) {
        section("Typography") {
            StyleRow("displaySmall · 34sp", t.displaySmall)
            StyleRow("headlineMedium · 28sp", t.headlineMedium)
            StyleRow("titleLarge · 21sp", t.titleLarge)
            StyleRow("titleMedium · 17sp", t.titleMedium)
            StyleRow("bodyLarge · 17sp", t.bodyLarge)
            StyleRow("bodyMedium · 13sp", t.bodyMedium)
            StyleRow("labelLarge · 15sp", t.labelLarge)
        }
        section(R.string.usage) {
            Preference(stringResource(R.string.usage_list_title), summary = "sesl_list_primary_text_size 17sp")
            PreferenceDivider()
            Preference(stringResource(R.string.usage_list_summary), summary = "13sp")
            PreferenceDivider()
            Preference(stringResource(R.string.dialog), summary = stringResource(R.string.usage_dialog_summary))
            PreferenceDivider()
            Preference(stringResource(R.string.usage_expanded_title), summary = stringResource(R.string.usage_expanded_title_summary))
        }
    }
}

@Composable
private fun StyleRow(label: String, style: TextStyle) {
    Column(Modifier.fillMaxWidth().padding(horizontal = OneuixTheme.dimensions.rowPaddingStart, vertical = 12.dp)) {
        Text(stringResource(R.string.type_specimen), style = style, color = OneuixTheme.colors.onSurface, maxLines = 1)
        Text(label, style = OneuixTheme.typography.bodyMedium, color = OneuixTheme.colors.onSurfaceVariant)
    }
}

@Composable
fun SettingsPage(
    mode: ThemeMode,
    onModeChange: (ThemeMode) -> Unit,
    floatingNav: Boolean,
    onFloatingNavChange: (Boolean) -> Unit,
    frostedNav: Boolean,
    onFrostedNavChange: (Boolean) -> Unit,
    onAbout: () -> Unit,
) {
    // 跟随系统时，单选项显示系统当前实际使用的浅色 / 深色
    val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
    val dark = when (mode) {
        ThemeMode.System -> systemDark
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    TabPage(title = stringResource(R.string.settings)) {
        section(R.string.appearance) {
            ThemeSelectPreference(
                options = listOf(
                    ThemeOption(stringResource(R.string.theme_light), !dark, { onModeChange(ThemeMode.Light) }) { ThemePreviewMock(dark = false) },
                    ThemeOption(stringResource(R.string.theme_dark), dark, { onModeChange(ThemeMode.Dark) }) { ThemePreviewMock(dark = true) },
                ),
            )
            PreferenceDivider()
            SwitchPreference(
                stringResource(R.string.theme_system),
                mode == ThemeMode.System,
                { onModeChange(if (it) ThemeMode.System else ThemeMode.Light) },
                summary = stringResource(R.string.follow_system_summary),
            )
            PreferenceDivider()
            SwitchPreference(
                stringResource(R.string.floating_nav),
                floatingNav,
                onFloatingNavChange,
                summary = stringResource(R.string.floating_nav_summary),
            )
            PreferenceDivider()
            SwitchPreference(
                stringResource(R.string.frosted_nav),
                frostedNav && OneuixBackdrop.isSupported,
                onFrostedNavChange,
                summary = stringResource(if (OneuixBackdrop.isSupported) R.string.frosted_nav_summary else R.string.frosted_nav_unsupported),
                enabled = floatingNav && OneuixBackdrop.isSupported,
            )
        }
        section(R.string.about) {
            Preference(stringResource(R.string.about_app), summary = stringResource(R.string.about_app_summary), onClick = onAbout)
            PreferenceDivider()
            Preference(stringResource(R.string.references), summary = stringResource(R.string.references_summary))
        }
        item(key = "footer") {
            FooterPreference(text = stringResource(R.string.settings_footer))
        }
    }
}
