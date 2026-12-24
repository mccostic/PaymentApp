package com.mypayment.gh.core.designsystem

import androidx.compose.animation.core.animate
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.roundToInt

private const val TRIGGER_FRACTION = 0.35f

/**
 * A row that can be swiped towards the start to run [onAction]. The row springs back when
 * released, so there is nothing to reset if the action is then cancelled or fails.
 *
 * [content] must draw an opaque background.
 */
@Composable
fun MLSwipeActionBox(
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val currentOnAction by rememberUpdatedState(onAction)
    var offsetX by remember { mutableFloatStateOf(0f) }
    var width by remember { mutableFloatStateOf(0f) }
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    Box(
        modifier = modifier
            .onSizeChanged { width = it.width.toFloat() }
            // Screen readers cannot swipe, so offer the same thing as an action.
            .semantics {
                if (enabled) {
                    customActions = listOf(
                        CustomAccessibilityAction(actionLabel) {
                            currentOnAction()
                            true
                        }
                    )
                }
            }
    ) {
        if (offsetX != 0f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(MLinkColors.Red600)
                    .padding(horizontal = MLinkSpacing.Large),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(text = actionLabel, style = MLinkTypography.Button, color = MLinkColors.White)
            }
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .draggable(
                    orientation = Orientation.Horizontal,
                    enabled = enabled,
                    reverseDirection = isRtl,
                    state = rememberDraggableState { delta -> offsetX = (offsetX + delta).coerceIn(-width, 0f) },
                    onDragStopped = {
                        if (-offsetX > width * TRIGGER_FRACTION) currentOnAction()
                        animate(initialValue = offsetX, targetValue = 0f) { value, _ -> offsetX = value }
                    }
                )
        ) {
            content()
        }
    }
}
