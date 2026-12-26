package com.etubi.stitch.uiComponents

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import kotlin.time.Duration.Companion.milliseconds

@Immutable
data class DropButtonStyle(
    val faceColor: Color,
    val shadowColor: Color,
    val fontColor: Color,
    val cornerRadius: Dp = 0.dp,
    val activeDim: Float = 0.75f,
)


object DropButtonStyles {
    val Base: DropButtonStyle
        @Composable @ReadOnlyComposable
        get() = DropButtonStyle(
            faceColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowColor = MaterialTheme.colorScheme.surfaceContainer,
            fontColor = MaterialTheme.colorScheme.onSurface,
        )

    val BaseHigh: DropButtonStyle
        @Composable @ReadOnlyComposable
        get() = DropButtonStyle(
            faceColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            shadowColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            fontColor = MaterialTheme.colorScheme.onSurface,
        )

    val BaseLow: DropButtonStyle
        @Composable @ReadOnlyComposable
        get() = DropButtonStyle(
            faceColor = MaterialTheme.colorScheme.surfaceContainer,
            shadowColor = MaterialTheme.colorScheme.surfaceContainerLow,
            fontColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )

    val Primary: DropButtonStyle
        @Composable @ReadOnlyComposable
        get() = DropButtonStyle(
            faceColor = MaterialTheme.colorScheme.primary,
            shadowColor = MaterialTheme.colorScheme.primary.dimmed(0.75f),
            fontColor = MaterialTheme.colorScheme.onPrimary,
        )

    val PrimaryLow: DropButtonStyle
        @Composable @ReadOnlyComposable
        get() = DropButtonStyle(
            faceColor = MaterialTheme.colorScheme.primaryContainer,
            shadowColor = MaterialTheme.colorScheme.primaryContainer.dimmed(0.75f),
            fontColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
}

@Composable
fun DropButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    textStyle: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleSmall,
    style: DropButtonStyle = DropButtonStyles.Base,
    enabled: Boolean = true,
    selected: Boolean = false,
    depth: Dp = 6.dp,         // shadow height at rest
    pressedDepth: Dp = 2.dp,  // shadow height when pressed
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
    content: @Composable RowScope.() -> Unit = {},
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    var pressed by remember { mutableStateOf(false) }

    // Hold the pressed look briefly, so that very quick taps are still visible.
    LaunchedEffect(interactionSource) {
        interactionSource.interactions
            .filterIsInstance<PressInteraction>()
            .collectLatest { interaction ->
                if (interaction is PressInteraction.Press) {
                    pressed = true
                } else {
                    delay(80.milliseconds)
                    pressed = false
                }
            }
    }

    val currentDepth by animateDpAsState(
        targetValue = if (selected || (enabled && pressed)) pressedDepth else depth,
        animationSpec = tween(durationMillis = 60),
        label = "buttonDepth",
    )

    val active = enabled && (pressed || hovered || focused)
    val dim = if (active) style.activeDim else 1f
    val faceColor = style.faceColor.dimmed(dim)
    val shadowColor = style.shadowColor.dimmed(dim)
    val shape = RoundedCornerShape(style.cornerRadius)

    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.5f)
            .clickable(
                interactionSource = interactionSource,
                indication = null, // the movement replaces the ripple
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .drawBehind {
                val depthPx = depth.toPx()
                val faceSize = size.copy(height = size.height - depthPx)
                val outline = shape.createOutline(faceSize, layoutDirection, this)
                // The shadow stays put; only the face moves.
                translate(top = depthPx) { drawOutline(outline, shadowColor) }
                translate(top = depthPx - currentDepth.toPx()) { drawOutline(outline, faceColor) }
            }
            .padding(bottom = depth) // reserve room, so the layout never shifts
            .offset { IntOffset(x = 0, y = (depth - currentDepth).roundToPx()) }
            .padding(contentPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        //content = content,
    ) {
        if (text != null) {
            Text(text, color = style.fontColor, style = textStyle)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

private fun Color.dimmed(factor: Float) =
    copy(red = red * factor, green = green * factor, blue = blue * factor)

@Preview
@Composable
private fun DropButtonPreview() {
    Row(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        DropButton(
            onClick = { },
            text = "Download",
            style = DropButtonStyles.Primary
        )
        DropButton(onClick = {}) {
            Text("Text", color = Color.White, fontSize = 25.sp)
        }
        DropButton(
            text = "text 2!",
            onClick = {},
            style = DropButtonStyles.Primary.copy(cornerRadius = 6.dp),
        )
    }
}