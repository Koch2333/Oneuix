package io.github.oneuix.compose.theme

import android.content.Context
import android.database.ContentObserver
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

/**
 * 三星系统字体，做法与三星自己的 SESL Compose（com.samsung.sesl.compose.ui.text.rememberSeslFontFamily）一致：
 *
 * - 三星设备在 /system/etc/fonts_additional.xml 里注册了名为 `sec` 的字体族
 *   （One UI 6 起为 One UI Sans 可变字体，更早为 SamsungOne），100–900 九档字重；
 *   SESL 用 `Font(DeviceFontFamilyName("sec"), weight)` 拼出整个字体族。第三方应用默认拿到的系统字体并不是它。
 * - 用户在"字体样式"里换了 FlipFont 时，Settings.Global `font_style_index` 非 0，
 *   所选字体以 `unknown<index>` 的名字注册；此时优先用它，缺的字重再落回 `sec`。
 *
 * [OneuixTheme] 默认用 [rememberOneuixFontFamily]：三星设备上自动使用并跟随字体样式切换，其它设备为 null（系统默认字体）。
 * 字体只是在运行时向系统按名字取用，库里不包含任何字体文件。
 */
public object OneuixFonts {
    /** 当前设备是否注册了三星的 `sec` 字体族。 */
    public val isSamsungFontAvailable: Boolean by lazy {
        // 未注册的名字会回落到 Typeface.DEFAULT 本身
        runCatching { Typeface.create("sec", Typeface.NORMAL) != Typeface.DEFAULT }.getOrDefault(false)
    }

    /** 三星 `sec` 字体族（九档字重 + 斜体）；设备上没有时为 null。不跟随 FlipFont，需要跟随请用 [rememberOneuixFontFamily]。 */
    public val samsung: FontFamily? by lazy { if (isSamsungFontAvailable) samsungFamily(0) else null }

    private val Weights = listOf(
        FontWeight.W100, FontWeight.W200, FontWeight.W300, FontWeight.W400, FontWeight.W500,
        FontWeight.W600, FontWeight.W700, FontWeight.W800, FontWeight.W900,
    )

    private fun fonts(name: String) = DeviceFontFamilyName(name).let { family ->
        Weights.map { Font(family, weight = it) } + Weights.map { Font(family, weight = it, style = FontStyle.Italic) }
    }

    /** [flipFontIndex] > 0 时先用 FlipFont（`unknown<index>`），设备上取不到的再落回 `sec`。 */
    internal fun samsungFamily(flipFontIndex: Int): FontFamily =
        FontFamily(if (flipFontIndex > 0) fonts("unknown$flipFontIndex") + fonts("sec") else fonts("sec"))
}

private const val FontStyleIndex = "font_style_index"

private fun readFlipFontIndex(context: Context): Int =
    runCatching { Settings.Global.getInt(context.contentResolver, FontStyleIndex, 0) }.getOrDefault(0)

/**
 * 三星设备上返回系统字体族，并在用户切换"字体样式"（FlipFont）后自动更新；非三星设备返回 null。
 */
@Composable
public fun rememberOneuixFontFamily(): FontFamily? {
    if (!OneuixFonts.isSamsungFontAvailable) return null
    val context = LocalContext.current
    var index by remember(context) { mutableIntStateOf(readFlipFontIndex(context)) }
    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                index = readFlipFontIndex(context)
            }
        }
        val registered = runCatching {
            context.contentResolver.registerContentObserver(Settings.Global.getUriFor(FontStyleIndex), false, observer)
        }.isSuccess
        onDispose { if (registered) context.contentResolver.unregisterContentObserver(observer) }
    }
    return remember(index) { OneuixFonts.samsungFamily(index) }
}

/** 给没有显式指定字体的样式填上 [family]；[family] 为 null 时原样返回。 */
internal fun Typography.withDefaultFontFamily(family: FontFamily?): Typography {
    if (family == null) return this
    fun TextStyle.f() = if (fontFamily == null) copy(fontFamily = family) else this
    return copy(
        displayLarge = displayLarge.f(), displayMedium = displayMedium.f(), displaySmall = displaySmall.f(),
        headlineLarge = headlineLarge.f(), headlineMedium = headlineMedium.f(), headlineSmall = headlineSmall.f(),
        titleLarge = titleLarge.f(), titleMedium = titleMedium.f(), titleSmall = titleSmall.f(),
        bodyLarge = bodyLarge.f(), bodyMedium = bodyMedium.f(), bodySmall = bodySmall.f(),
        labelLarge = labelLarge.f(), labelMedium = labelMedium.f(), labelSmall = labelSmall.f(),
    )
}
