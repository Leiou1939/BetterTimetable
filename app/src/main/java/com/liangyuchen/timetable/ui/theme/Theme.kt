package com.liangyuchen.timetable.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 纸与墨：一张打印出来的课表。
 *
 * 底色是暖白纸，正文是墨色，唯一的强调色是深蓝，只用在「当前 / 选中 / 主操作」上。
 * 课表的十种课程色只以 3dp 细条出现，不铺满卡片 —— 颜色用来认课，不用来装饰。
 */
private val Ink = Color(0xFF17171A)
private val Ink2 = Color(0xFF5C5B56)
private val Paper = Color(0xFFF6F5F1)
private val Paper2 = Color(0xFFEFEEE8)
private val Line = Color(0xFFE3E1D9)
private val Accent = Color(0xFF2452C6)
private val AccentSoft = Color(0xFFE8EDFA)

private val LightColors = lightColorScheme(
    primary = Accent,
    onPrimary = Color.White,
    primaryContainer = AccentSoft,
    onPrimaryContainer = Color(0xFF16337D),
    secondary = Ink2,
    onSecondary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Paper2,
    onSurfaceVariant = Ink2,
    outline = Line,
    error = Color(0xFFB3261E),
)

/** 字号只取六档，字重只到 600：层级靠大小和颜色，不靠加粗。 */
private val AppTypography = Typography(
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, lineHeight = 27.sp),
    titleMedium = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 21.sp),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 13.sp, lineHeight = 19.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 17.sp),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium),
)

/** 圆角只有四档，嵌套按「外层 − 内边距」算。 */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp),
)

@Composable
fun TimetableTheme(style: ThemeStyle = ThemeStyle.CLASSIC, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}

/** 兼容旧调用点：主题只剩一套。 */
enum class ThemeStyle(val label: String) {
    CLASSIC("默认"),
}
