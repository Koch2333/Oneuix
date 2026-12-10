package io.github.oneuix.compose.component

import androidx.compose.ui.res.stringResource
import io.github.oneuix.compose.R
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.oneuix.compose.theme.OneuixTheme

/**
 * One UI 输入框（sesl_edit_text_background_* + sesl_textfield_*_alpha.9.png）：
 * 只有一条下划线——未聚焦 1dp（#8C8C91 / #999999），聚焦 2dp（text1 色）；
 * 文字 17sp（sesl_edit_text_size），提示色 sesl_edit_text_hint_color_*，
 * 内缩 左右 4dp、上 10dp、下 7dp（sesl_edit_text_inset_*_material）。
 */
@Composable
public fun OneuixTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    hint: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    val extras = OneuixTheme.extras
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val lineColor by animateColorAsState(
        if (focused) extras.textFieldUnderlineFocused else extras.textFieldUnderline, tween(150), label = "line",
    )
    val lineWidth by animateDpAsState(if (focused) 2.dp else 1.dp, tween(150), label = "lineWidth")
    val textColor = OneuixTheme.colors.onSurface
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        singleLine = singleLine,
        interactionSource = source,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        cursorBrush = SolidColor(OneuixTheme.colors.primary),
        textStyle = TextStyle(fontFamily = LocalTextStyle.current.fontFamily, fontSize = 17.sp, color = if (enabled) textColor else textColor.copy(alpha = 0.4f)),
        modifier = modifier,
        decorationBox = { inner ->
            Box(
                Modifier
                    .padding(horizontal = 4.dp)
                    .drawUnderline(lineColor, lineWidth)
                    .padding(top = 10.dp, bottom = 9.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (value.isEmpty() && hint != null) {
                    Text(hint, fontSize = 17.sp, color = extras.textFieldHint, maxLines = 1)
                }
                inner()
            }
        },
    )
}

private fun Modifier.drawUnderline(color: androidx.compose.ui.graphics.Color, width: androidx.compose.ui.unit.Dp) =
    drawBehind {
        val stroke = width.toPx()
        drawLine(color, Offset(0f, size.height - stroke / 2f), Offset(size.width, size.height - stroke / 2f), strokeWidth = stroke)
    }

/**
 * One UI 搜索框（sesl_textfield_search_* / sesl_search_plate_*）：
 * 高 44dp、圆角 22dp、底色 #0D000000 / #2BFAFAFF、左侧 24dp 放大镜。
 */
@Composable
public fun OneuixSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    hint: String = stringResource(R.string.oneuix_search),
    onSearch: ((String) -> Unit)? = null,
    textSize: androidx.compose.ui.unit.TextUnit = 17.sp,
) {
    val extras = OneuixTheme.extras
    val iconColor = extras.textFieldHint
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        cursorBrush = SolidColor(OneuixTheme.colors.primary),
        textStyle = TextStyle(fontFamily = LocalTextStyle.current.fontFamily, fontSize = textSize, color = OneuixTheme.colors.onSurface),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch?.invoke(value) }),
        modifier = modifier,
        decorationBox = { inner ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(extras.searchField, RoundedCornerShape(22.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Canvas(Modifier.size(24.dp)) {
                    val s = size.minDimension
                    val stroke = 1.8.dp.toPx()
                    drawCircle(iconColor, radius = s * 0.27f, center = Offset(s * 0.44f, s * 0.44f), style = Stroke(stroke))
                    drawLine(iconColor, Offset(s * 0.64f, s * 0.64f), Offset(s * 0.84f, s * 0.84f), strokeWidth = stroke, cap = StrokeCap.Round)
                }
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) Text(hint, fontSize = textSize, color = extras.textFieldHint, maxLines = 1)
                    inner()
                }
                // 有内容时显示清除键（SeslSearchView 的 close button：24dp「×」，点按清空）
                if (value.isNotEmpty()) {
                    val clearLabel = stringResource(R.string.oneuix_clear)
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .oneuixClickable(role = Role.Button, recoil = OneuixRecoil.Button) { onValueChange("") }
                            .semantics { contentDescription = clearLabel },
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(Modifier.size(24.dp)) {
                            val s = size.minDimension
                            val stroke = 1.8.dp.toPx()
                            drawLine(iconColor, Offset(s * 0.28f, s * 0.28f), Offset(s * 0.72f, s * 0.72f), strokeWidth = stroke, cap = StrokeCap.Round)
                            drawLine(iconColor, Offset(s * 0.72f, s * 0.28f), Offset(s * 0.28f, s * 0.72f), strokeWidth = stroke, cap = StrokeCap.Round)
                        }
                    }
                }
            }
        },
    )
}
