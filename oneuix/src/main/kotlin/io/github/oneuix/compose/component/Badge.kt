package io.github.oneuix.compose.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.oneuix.compose.theme.OneuixTheme

/**
 * One UI 徽标（sesl_tab_badge_* / sesl_bottom_navigation_*_badge_* / sesl_badge_background_color #E65B17）：
 * - [text] 为 null：6dp 圆点
 * - 否则：高 17dp、最小宽 17dp 的胶囊，文字 11sp 白色（One UI 惯用"N"表示新内容）
 */
@Composable
public fun OneuixBadge(
    modifier: Modifier = Modifier,
    text: String? = null,
) {
    val color = OneuixTheme.extras.badge
    if (text == null) {
        Box(modifier.size(6.dp).background(color, CircleShape))
    } else {
        Box(
            modifier
                .heightIn(min = 17.dp)
                .widthIn(min = 17.dp)
                .background(color, RoundedCornerShape(50))
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text,
                style = TextStyle(fontFamily = LocalTextStyle.current.fontFamily, fontSize = 11.sp, lineHeight = 13.sp, fontWeight = FontWeight.SemiBold),
                color = androidx.compose.ui.graphics.Color(0xFFFAFAFF),
            )
        }
    }
}

/** 数字徽标：超过 99 显示 "99+"。 */
@Composable
public fun OneuixBadge(count: Int, modifier: Modifier = Modifier) {
    OneuixBadge(modifier = modifier, text = if (count > 99) "99+" else count.toString())
}
