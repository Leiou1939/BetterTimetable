package com.liangyuchen.timetable.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.LocalIndication
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.liangyuchen.timetable.ui.SquareClickIndication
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

private val Teal = Color(0xFF176D71)
private val DeepTeal = Color(0xFF124E52)
private val TealContainer = Color(0xFFD5EEEB)
private val Surface = Color(0xFFF5F7F8)
private val Outline = Color(0xFFBFCBCD)

private val LightColors = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = TealContainer,
    onPrimaryContainer = DeepTeal,
    secondary = Color(0xFF526D8A),
    onSecondary = Color.White,
    background = Surface,
    onBackground = Color(0xFF1D2B33),
    surface = Color.White,
    onSurface = Color(0xFF1D2B33),
    surfaceVariant = Color(0xFFE9EFF0),
    onSurfaceVariant = Color(0xFF52636A),
    outline = Outline,
    outlineVariant = Color(0xFFDDE5E7),
    surfaceTint = Teal,
    surfaceContainerLow = Color(0xFFF8FAFA),
    surfaceContainerHigh = Color(0xFFE7EFF0),
    error = Color(0xFFB3261E),
)

private val AppTypography = Typography(
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 13.sp, lineHeight = 19.sp),
    bodySmall = TextStyle(fontSize = 11.sp, lineHeight = 15.sp),
    labelSmall = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Medium),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(9.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun TimetableTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = {
            val tint = MaterialTheme.colorScheme.onSurface
            val indication = remember(tint) { SquareClickIndication(tint) }
            CompositionLocalProvider(LocalIndication provides indication, content = content)
        },
    )
}
