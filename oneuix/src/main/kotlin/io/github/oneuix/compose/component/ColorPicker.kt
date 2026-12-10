package io.github.oneuix.compose.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import io.github.oneuix.compose.R
import kotlin.math.roundToInt

/**
 * One UI 颜色选择器（SeslColorPicker，oneui_3 布局）。
 *
 * 结构与尺寸取自 sesl_color_picker_oneui_3_layout.xml / dimens：
 * - 顶部子标签「色板 / 光谱」（sesl_color_picker_oneui_3_tab_layout）
 * - 色板 265×277dp（swatch_view_width/height），光谱 289×264dp（spectrum_view_width/height）
 * - 亮度、不透明度滑条高 24dp（oneui_3_seekbar_height），上 24dp / 下 18dp
 * - 当前 / 新颜色预览 28×36dp、圆角 10dp（current_view_*），十六进制文字 12dp
 * - 最近使用 40dp 圆点、间距 4dp（used_color_item_size / gap），空位 #E6E6E6 · #3B3B3B
 * - 光标描边白色（cursor_stroke_color），滑块拇指白底 + #33000000 描边
 *
 * 色板的具体色值在 SESL 代码里硬编码，此处按「首列灰阶 + 10 个色相 × 10 档明度」生成 [D]。
 */
@Composable
public fun OneuixColorPicker(
    color: Color,
    onColorChange: (Color) -> Unit,
    modifier: Modifier = Modifier,
    initialColor: Color = color,
    recentColors: List<Color> = emptyList(),
    showOpacity: Boolean = true,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    // 保留 HSV，避免亮度为 0 时丢失色相/饱和度
    var hsv by remember { mutableStateOf(color.toHsv()) }
    var alpha by remember { mutableFloatStateOf(color.alpha) }
    LaunchedEffect(color) {
        if (hsvToColor(hsv, alpha).toArgb() != color.toArgb()) {
            hsv = color.toHsv(); alpha = color.alpha
        }
    }
    fun emit(newHsv: FloatArray = hsv, newAlpha: Float = alpha) {
        hsv = newHsv; alpha = newAlpha
        onColorChange(hsvToColor(newHsv, newAlpha))
    }
    val current = hsvToColor(hsv, alpha)

    Column(modifier.widthIn(max = 320.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        OneuixTabRow(listOf(stringResource(R.string.oneuix_color_swatch), stringResource(R.string.oneuix_color_spectrum)), tab, { tab = it })
        Spacer(Modifier.height(16.dp))
        Box(Modifier.height(277.dp), contentAlignment = Alignment.Center) {
            if (tab == 0) {
                SwatchView(current) { emit(it.toHsv()) }
            } else {
                SpectrumView(hsv) { h, s -> emit(floatArrayOf(h, s, hsv[2].coerceAtLeast(0.05f))) }
            }
        }
        Spacer(Modifier.height(24.dp))
        PickerSeekBar(
            label = stringResource(R.string.oneuix_color_brightness),
            value = hsv[2],
            brush = { Brush.horizontalGradient(listOf(Color.Black, hsvToColor(floatArrayOf(hsv[0], hsv[1], 1f), 1f))) },
            onValueChange = { emit(floatArrayOf(hsv[0], hsv[1], it)) },
        )
        if (showOpacity) {
            Spacer(Modifier.height(18.dp))
            PickerSeekBar(
                label = stringResource(R.string.oneuix_color_opacity),
                value = alpha,
                checker = true,
                brush = { Brush.horizontalGradient(listOf(current.copy(alpha = 0f), current.copy(alpha = 1f))) },
                onValueChange = { emit(newAlpha = it) },
            )
        }
        Spacer(Modifier.height(18.dp))
        SelectedColors(initialColor, current, showOpacity)
        if (recentColors.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            RecentColors(recentColors) { emit(it.toHsv(), it.alpha) }
        }
    }
}

/** 弹出式颜色选择对话框：取消 / 完成。 */
@Composable
public fun OneuixColorPickerDialog(
    initialColor: Color,
    onDismissRequest: () -> Unit,
    onColorSelected: (Color) -> Unit,
    title: String? = null,
    recentColors: List<Color> = emptyList(),
    showOpacity: Boolean = true,
) {
    var picked by remember { mutableStateOf(initialColor) }
    OneuixDialog(
        onDismissRequest = onDismissRequest,
        title = title,
        buttons = listOf(
            OneuixDialogButton(stringResource(R.string.oneuix_cancel)) { onDismissRequest() },
            OneuixDialogButton(stringResource(R.string.oneuix_done)) { onColorSelected(picked); onDismissRequest() },
        ),
    ) {
        OneuixColorPicker(
            color = picked,
            onColorChange = { picked = it },
            initialColor = initialColor,
            recentColors = recentColors,
            showOpacity = showOpacity,
            // sesl_color_picker_oneui_3_dialog_padding：左右 20dp、上 12dp（无标题时 24dp）、下 16dp
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = if (title == null) 24.dp else 12.dp, bottom = 16.dp),
        )
    }
}

// ---------- 色板 ----------

private const val SwatchColumns = 11
private const val SwatchRows = 10
private val SwatchHues = floatArrayOf(0f, 25f, 45f, 60f, 90f, 140f, 180f, 205f, 230f, 270f, 310f).drop(1)

internal fun swatchColor(col: Int, row: Int): Color {
    val t = row / (SwatchRows - 1f)
    if (col == 0) return hsvToColor(floatArrayOf(0f, 0f, 1f - t), 1f)
    val hue = SwatchHues[col - 1]
    // 上半部分由浅到纯色（饱和度递增），下半部分由纯色到深色（明度递减）
    val (s, v) = if (t <= 0.5f) (0.15f + 0.85f * t / 0.5f) to 1f else 1f to (1f - 0.75f * (t - 0.5f) / 0.5f)
    return hsvToColor(floatArrayOf(hue, s, v), 1f)
}

@Composable
private fun SwatchView(current: Color, onPick: (Color) -> Unit) {
    val strokeColor = if (isSystemInDarkTheme()) Color.Black else Color(0xFFD1D0D0) // stroke_color_swatchview
    var selected by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    LaunchedEffect(current) {
        val hit = selected?.let { swatchColor(it.first, it.second).toArgb() == current.copy(alpha = 1f).toArgb() } ?: false
        if (!hit) selected = findSwatch(current)
    }
    fun pick(size: Size, p: Offset) {
        val c = (p.x / size.width * SwatchColumns).toInt().coerceIn(0, SwatchColumns - 1)
        val r = (p.y / size.height * SwatchRows).toInt().coerceIn(0, SwatchRows - 1)
        if (selected != c to r) { selected = c to r; onPick(swatchColor(c, r)) }
    }
    val swatchLabel = stringResource(R.string.oneuix_color_swatch)
    Canvas(
        Modifier
            .size(265.dp, 277.dp)
            .clip(RoundedCornerShape(4.dp))
            .border(1.dp, strokeColor, RoundedCornerShape(4.dp))
            .semantics { contentDescription = swatchLabel }
            .pointerInput(Unit) { detectTapGestures { pick(Size(size.width.toFloat(), size.height.toFloat()), it) } }
            .pointerInput(Unit) {
                detectDragGestures(onDragStart = { pick(Size(size.width.toFloat(), size.height.toFloat()), it) }) { change, _ ->
                    pick(Size(size.width.toFloat(), size.height.toFloat()), change.position)
                }
            },
    ) {
        val cw = size.width / SwatchColumns
        val ch = size.height / SwatchRows
        for (c in 0 until SwatchColumns) for (r in 0 until SwatchRows) {
            drawRect(swatchColor(c, r), Offset(c * cw, r * ch), Size(cw + 0.5f, ch + 0.5f))
        }
        selected?.let { (c, r) ->
            val sw = 2.dp.toPx()
            val cellColor = swatchColor(c, r)
            // swatch_cursor_color / _for_white：白色格子上用深色光标
            val cursor = if (cellColor.luminanceApprox() > 0.85f) Color(0x48000000) else Color.White
            drawRoundRect(
                cursor,
                Offset(c * cw + sw / 2, r * ch + sw / 2),
                Size(cw - sw, ch - sw),
                CornerRadius(2.dp.toPx()),
                style = Stroke(sw),
            )
        }
    }
}

private fun findSwatch(color: Color): Pair<Int, Int>? {
    val argb = color.copy(alpha = 1f).toArgb()
    for (c in 0 until SwatchColumns) for (r in 0 until SwatchRows) if (swatchColor(c, r).toArgb() == argb) return c to r
    return null
}

// ---------- 光谱 ----------

@Composable
private fun SpectrumView(hsv: FloatArray, onPick: (hue: Float, sat: Float) -> Unit) {
    val strokeColor = if (isSystemInDarkTheme()) Color.Black else Color(0xFFD6D6D6) // stroke_color_spectrumview
    val hues = remember { List(7) { hsvToColor(floatArrayOf(it * 60f % 360f, 1f, 1f), 1f) } }
    fun pick(w: Float, h: Float, p: Offset) =
        onPick((p.x / w).coerceIn(0f, 1f) * 359.9f, 1f - (p.y / h).coerceIn(0f, 1f))
    val spectrumLabel = stringResource(R.string.oneuix_color_spectrum)
    Canvas(
        Modifier
            .size(289.dp, 264.dp)
            .clip(RoundedCornerShape(4.dp))
            .border(1.dp, strokeColor, RoundedCornerShape(4.dp))
            .semantics { contentDescription = spectrumLabel }
            .pointerInput(Unit) { detectTapGestures { pick(size.width.toFloat(), size.height.toFloat(), it) } }
            .pointerInput(Unit) {
                detectDragGestures(onDragStart = { pick(size.width.toFloat(), size.height.toFloat(), it) }) { change, _ ->
                    pick(size.width.toFloat(), size.height.toFloat(), change.position)
                }
            },
    ) {
        drawRect(Brush.horizontalGradient(hues))
        drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.White)))
        val center = Offset(hsv[0] / 360f * size.width, (1f - hsv[1]) * size.height)
        drawCursor(center, hsvToColor(floatArrayOf(hsv[0], hsv[1], 1f), 1f), 12.dp.toPx())
    }
}

/** gradient_wheel_cursor_radius 12dp，白色描边 + 浅阴影 */
private fun DrawScope.drawCursor(center: Offset, fill: Color, radius: Float) {
    drawCircle(Color(0x33000000), radius + 1.dp.toPx(), center)
    drawCircle(Color.White, radius, center)
    drawCircle(fill, radius - 2.dp.toPx(), center)
}

// ---------- 滑条 ----------

@Composable
private fun PickerSeekBar(
    label: String,
    value: Float,
    brush: () -> Brush,
    onValueChange: (Float) -> Unit,
    checker: Boolean = false,
) {
    val dark = isSystemInDarkTheme()
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(24.dp)
            .semantics { contentDescription = label }
            .pointerInput(Unit) {
                val r = size.height / 2f
                fun at(x: Float) = ((x - r) / (size.width - 2 * r)).coerceIn(0f, 1f)
                detectTapGestures { onValueChange(at(it.x)) }
            }
            .pointerInput(Unit) {
                val r = size.height / 2f
                fun at(x: Float) = ((x - r) / (size.width - 2 * r)).coerceIn(0f, 1f)
                detectDragGestures(onDragStart = { onValueChange(at(it.x)) }) { change, _ -> onValueChange(at(change.position.x)) }
            },
    ) {
        val r = size.height / 2f
        val corner = CornerRadius(r)
        if (checker) {
            val cell = 6.dp.toPx()
            clipRoundRect(corner) {
                var x = 0f; var i = 0
                while (x < size.width) {
                    var y = 0f; var j = 0
                    while (y < size.height) {
                        drawRect(if ((i + j) % 2 == 0) Color(0xFFFFFFFF) else Color(0xFFCCCCCC), Offset(x, y), Size(cell, cell))
                        y += cell; j++
                    }
                    x += cell; i++
                }
            }
        }
        drawRoundRect(brush(), cornerRadius = corner)
        drawRoundRect(
            if (dark) Color.Black else Color(0xFFD4D4D4), // stroke_color_light / dark
            cornerRadius = corner,
            style = Stroke(1f),
        )
        val cx = r + value * (size.width - 2 * r)
        val thumb = r - 1.dp.toPx()
        drawCircle(Color.White, thumb, Offset(cx, r))
        drawCircle(Color(0x33000000), thumb, Offset(cx, r), style = Stroke(1.dp.toPx())) // seekbar_cursor_stroke_color
    }
}

private inline fun DrawScope.clipRoundRect(corner: CornerRadius, block: DrawScope.() -> Unit) {
    val path = androidx.compose.ui.graphics.Path().apply {
        addRoundRect(androidx.compose.ui.geometry.RoundRect(0f, 0f, size.width, size.height, corner))
    }
    drawContext.canvas.save()
    drawContext.canvas.clipPath(path)
    block()
    drawContext.canvas.restore()
}

// ---------- 当前 / 新颜色 ----------

@Composable
private fun SelectedColors(old: Color, new: Color, withAlpha: Boolean) {
    val dark = isSystemInDarkTheme()
    val textColor = if (dark) Color(0xFFB0B0B0) else Color(0xFF5D5D5D) // selected_color_item_text_color_*
    val stroke = if (dark) Color.Black else Color(0xFFD4D4D4)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, stroke, RoundedCornerShape(10.dp)),
        ) {
            Box(Modifier.size(28.dp, 36.dp).background(old))
            Box(Modifier.size(28.dp, 36.dp).background(new))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(stringResource(R.string.oneuix_color_current_new), fontSize = 12.sp, color = textColor)
            Text(new.toHex(withAlpha), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
        }
        Spacer(Modifier.weight(1f))
        val argb = new.toArgb()
        Text(
            "R ${(argb shr 16) and 0xFF}  G ${(argb shr 8) and 0xFF}  B ${argb and 0xFF}",
            fontSize = 12.sp,
            color = textColor,
        )
    }
}

// ---------- 最近使用 ----------

@Composable
private fun RecentColors(colors: List<Color>, onPick: (Color) -> Unit) {
    val dark = isSystemInDarkTheme()
    Column(Modifier.fillMaxWidth()) {
        Text(
            stringResource(R.string.oneuix_color_recent),
            fontSize = 12.sp,
            color = if (dark) Color(0x42FAFAFF) else Color(0xFF979797), // used_color_text_color_*
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (i in 0 until 6) {
                val c = colors.getOrNull(i)
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(c ?: if (dark) Color(0xFF3B3B3B) else Color(0xFFE6E6E6))
                        .then(if (c != null) Modifier.oneuixClickable(recoil = OneuixRecoil.Button) { onPick(c) } else Modifier),
                )
            }
        }
    }
}

// ---------- 颜色工具 ----------

internal fun Color.toHsv(): FloatArray {
    val out = FloatArray(3)
    android.graphics.Color.colorToHSV(copy(alpha = 1f).toArgb(), out)
    return out
}

internal fun hsvToColor(hsv: FloatArray, alpha: Float): Color =
    Color(android.graphics.Color.HSVToColor((alpha * 255).roundToInt().coerceIn(0, 255), hsv))

private fun Color.luminanceApprox(): Float = 0.299f * red + 0.587f * green + 0.114f * blue

internal fun Color.toHex(withAlpha: Boolean): String {
    val argb = toArgb()
    return if (withAlpha) "#%08X".format(argb) else "#%06X".format(argb and 0xFFFFFF)
}
