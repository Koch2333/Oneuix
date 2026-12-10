package io.github.oneuix.sample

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
    TabPage(title = "颜色", subtitle = "当前主题的色值") {
        section("ColorScheme") {
            ColorRow("primary", c.primary)
            ColorRow("background", c.background)
            ColorRow("surface", c.surface)
            ColorRow("onSurface", c.onSurface)
            ColorRow("onSurfaceVariant", c.onSurfaceVariant)
            ColorRow("outline", c.outline)
            ColorRow("outlineVariant", c.outlineVariant)
        }
        section("Extras · 控件") {
            ColorRow("switchTrackOff", e.switchTrackOff)
            ColorRow("radioRing", e.radioRing)
            ColorRow("progressColor", e.progressColor)
            ColorRow("sliderInactiveTrack", e.sliderInactiveTrack)
            ColorRow("ripple（按压高亮）", e.ripple)
            ColorRow("badge", e.badge)
            ColorRow("destructive", e.destructive)
        }
        section("Extras · 表面") {
            ColorRow("popupBackground", e.popupBackground)
            ColorRow("tooltipBackground", e.tooltipBackground)
            ColorRow("bottomNavBackground", e.bottomNavBackground)
            ColorRow("tabIndicator", e.tabIndicator)
            ColorRow("searchField", e.searchField)
            ColorRow("sectionHeader", e.sectionHeader)
        }
        section("Extras · 横幅") {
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
    TabPage(title = "文字", subtitle = "字号取自 SESL 资源") {
        section("Typography") {
            StyleRow("displaySmall · 34sp", t.displaySmall)
            StyleRow("headlineMedium · 28sp", t.headlineMedium)
            StyleRow("titleLarge · 21sp", t.titleLarge)
            StyleRow("titleMedium · 17sp", t.titleMedium)
            StyleRow("bodyLarge · 17sp", t.bodyLarge)
            StyleRow("bodyMedium · 13sp", t.bodyMedium)
            StyleRow("labelLarge · 15sp", t.labelLarge)
        }
        section("用途") {
            Preference("列表主文", summary = "sesl_list_primary_text_size 17sp")
            PreferenceDivider()
            Preference("列表说明 / 分组标题", summary = "13sp")
            PreferenceDivider()
            Preference("对话框", summary = "标题 17sp · 正文 14sp · 按钮 18sp")
            PreferenceDivider()
            Preference("展开大标题", summary = "34sp，有副标题时 30sp")
        }
    }
}

@Composable
private fun StyleRow(label: String, style: TextStyle) {
    Column(Modifier.fillMaxWidth().padding(horizontal = OneuixTheme.dimensions.rowPaddingStart, vertical = 12.dp)) {
        Text("一加二 Oneuix", style = style, color = OneuixTheme.colors.onSurface, maxLines = 1)
        Text(label, style = OneuixTheme.typography.bodyMedium, color = OneuixTheme.colors.onSurfaceVariant)
    }
}

@Composable
fun SettingsPage(mode: ThemeMode, onModeChange: (ThemeMode) -> Unit, onAbout: () -> Unit) {
    TabPage(title = "设置") {
        section("外观") {
            ThemeSelectPreference(
                options = listOf(
                    ThemeOption("浅色", mode == ThemeMode.Light, { onModeChange(ThemeMode.Light) }) { ThemePreviewMock(dark = false) },
                    ThemeOption("深色", mode == ThemeMode.Dark, { onModeChange(ThemeMode.Dark) }) { ThemePreviewMock(dark = true) },
                ),
            )
            PreferenceDivider()
            SwitchPreference(
                "跟随系统",
                mode == ThemeMode.System,
                { onModeChange(if (it) ThemeMode.System else ThemeMode.Light) },
                summary = "根据系统深色模式自动切换",
            )
        }
        section("关于") {
            Preference("关于 Oneuix 示例", summary = "版本、更新与开源许可", onClick = onAbout)
            PreferenceDivider()
            Preference("参考", summary = "Samsung One UI 设计文档 · compose-miuix-ui/miuix")
        }
        item(key = "footer") {
            FooterPreference(text = "尺寸、颜色与动效取自 One UI 8 系统应用的解包资源；独立社区项目，与 Samsung 无隶属关系。")
        }
    }
}
