package com.liangyuchen.timetable.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Indication
import androidx.compose.foundation.IndicationInstance
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material.ripple.LocalRippleTheme
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material.ripple.RippleTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/** 课表块、日期及设置分类等普通可点击组件也使用矩形淡入反馈。
 * 圆角由各组件已有的 clip 决定，点击反馈始终和实际色块使用同一轮廓。
 */
internal class SquareClickIndication(private val tint: Color) : Indication {
    @Composable
    override fun rememberUpdatedInstance(interactionSource: InteractionSource): IndicationInstance {
        val pressed by interactionSource.collectIsPressedAsState()
        val focused by interactionSource.collectIsFocusedAsState()
        val hovered by interactionSource.collectIsHoveredAsState()
        val alpha = animateFloatAsState(
            when {
                pressed -> 0.14f
                focused -> 0.12f
                hovered -> 0.08f
                else -> 0f
            },
            tween(if (pressed) 55 else 140),
            label = "rectangularClick",
        )
        return remember(interactionSource, tint) {
            object : IndicationInstance {
                override fun ContentDrawScope.drawIndication() {
                    drawContent()
                    if (alpha.value > 0f) drawRect(tint.copy(alpha = alpha.value))
                }
            }
        }
    }
}

// 保留键盘焦点/鼠标悬停的反馈，仅取消圆形按压波纹。
private object SquarePressRippleTheme : RippleTheme {
    @Composable override fun defaultColor(): Color = LocalContentColor.current

    @Composable override fun rippleAlpha(): RippleAlpha = RippleAlpha(
        draggedAlpha = 0.12f,
        focusedAlpha = 0.12f,
        hoveredAlpha = 0.08f,
        pressedAlpha = 0f,
    )
}

/** 直接在按钮轮廓内淡入色块，同时保留按压缩放与松手回弹。 */
@Composable
private fun Modifier.pressMotion(
    source: MutableInteractionSource,
    scale: Float,
    shape: Shape,
    tint: Color,
): Modifier {
    val pressed by source.collectIsPressedAsState()
    val factor = animateFloatAsState(
        if (pressed) scale else 1f,
        tween(if (pressed) 55 else 125),
        label = "buttonScale",
    )
    val shade = animateFloatAsState(
        if (pressed) 0.14f else 0f,
        tween(if (pressed) 55 else 140),
        label = "buttonHighlight",
    )
    return graphicsLayer {
        scaleX = factor.value
        scaleY = factor.value
    }.clip(shape).drawWithContent {
        drawContent()
        if (shade.value > 0f) drawRect(tint.copy(alpha = shade.value))
    }
}

@Composable
internal fun PressButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = MaterialTheme.shapes.medium,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    CompositionLocalProvider(LocalRippleTheme provides SquarePressRippleTheme) {
        Button(
            onClick = onClick,
            modifier = modifier.pressMotion(source, 0.965f, shape, colors.contentColor),
            enabled = enabled,
            shape = shape,
            colors = colors,
            contentPadding = contentPadding,
            interactionSource = source,
            content = content,
        )
    }
}

@Composable
internal fun PressOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = MaterialTheme.shapes.medium,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    CompositionLocalProvider(LocalRippleTheme provides SquarePressRippleTheme) {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.pressMotion(source, 0.965f, shape, MaterialTheme.colorScheme.primary),
            enabled = enabled,
            shape = shape,
            contentPadding = contentPadding,
            interactionSource = source,
            content = content,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PressIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    content: @Composable () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val shape = MaterialTheme.shapes.medium
    val contentColor = LocalContentColor.current
    CompositionLocalProvider(LocalRippleTheme provides SquarePressRippleTheme) {
        Box(
            modifier = modifier
                .minimumInteractiveComponentSize()
                .size(40.dp)
                .pressMotion(source, 0.90f, shape, MaterialTheme.colorScheme.primary)
                .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                .clickable(
                    interactionSource = source,
                    indication = rememberRipple(bounded = true),
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides
                if (enabled) contentColor else contentColor.copy(alpha = 0.38f),
                content = content,
            )
        }
    }
}

@Composable
internal fun PressTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = MaterialTheme.shapes.medium,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    content: @Composable RowScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    CompositionLocalProvider(LocalRippleTheme provides SquarePressRippleTheme) {
        TextButton(
            onClick = onClick,
            modifier = modifier.pressMotion(source, 0.965f, shape, MaterialTheme.colorScheme.primary),
            enabled = enabled,
            shape = shape,
            contentPadding = contentPadding,
            interactionSource = source,
            content = content,
        )
    }
}
