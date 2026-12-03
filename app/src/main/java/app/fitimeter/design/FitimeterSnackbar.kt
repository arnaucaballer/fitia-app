package app.fitimeter.design

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val VisibleMillis = 4_000L

@Composable
fun FitimeterSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val data = hostState.currentSnackbarData
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        if (data != null) {
            key(data) {
                FitimeterSnackbar(data)
            }
        }
    }
}

@Composable
private fun FitimeterSnackbar(data: androidx.compose.material3.SnackbarData) {
    val density = LocalDensity.current
    val accessibility = LocalAccessibilityManager.current
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }
    var exiting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val timeout = accessibility?.calculateRecommendedTimeoutMillis(
        originalTimeoutMillis = VisibleMillis,
        containsIcons = false,
        containsText = true,
        containsControls = data.visuals.actionLabel != null,
    ) ?: VisibleMillis

    LaunchedEffect(data) {
        val drop = with(density) { 20.dp.toPx() }
        offsetY.snapTo(drop)
        coroutineScope {
            launch { offsetY.animateTo(0f, FitimeterMotion.press) }
            launch { alpha.animateTo(1f, FitimeterMotion.effects()) }
        }
        delay(timeout)
        if (exiting) return@LaunchedEffect
        exiting = true
        coroutineScope {
            launch { offsetY.animateTo(drop, FitimeterMotion.effects()) }
            launch { alpha.animateTo(0f, FitimeterMotion.effects()) }
        }
        data.dismiss()
    }

    Surface(
        modifier = Modifier
            .padding(horizontal = FitimeterSpace.screen, vertical = FitimeterSpace.stack)
            .fillMaxWidth()
            .graphicsLayer {
                translationX = offsetX.value
                translationY = offsetY.value
                this.alpha = alpha.value.coerceIn(0f, 1f)
            }
            .semantics { liveRegion = LiveRegionMode.Polite }
            .pointerInput(data) {
                if (exiting) return@pointerInput
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, dragAmount ->
                        if (exiting) return@detectHorizontalDragGestures
                        change.consume()
                        scope.launch { offsetX.snapTo(offsetX.value + dragAmount) }
                    },
                    onDragEnd = {
                        if (exiting) return@detectHorizontalDragGestures
                        val width = size.width.toFloat().coerceAtLeast(1f)
                        val target = when {
                            offsetX.value > width * 0.28f -> width
                            offsetX.value < -width * 0.28f -> -width
                            else -> null
                        }
                        scope.launch {
                            if (target == null) {
                                offsetX.animateTo(0f, FitimeterMotion.press)
                            } else {
                                exiting = true
                                coroutineScope {
                                    launch { offsetX.animateTo(target, FitimeterMotion.effects()) }
                                    launch { alpha.animateTo(0f, FitimeterMotion.effects()) }
                                }
                                data.dismiss()
                            }
                        }
                    },
                )
            },
        shape = FitimeterCardShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FitimeterSpace.related),
        ) {
            Box(
                modifier = Modifier
                    .padding(start = FitimeterSpace.stack)
                    .width(4.dp)
                    .height(28.dp)
                    .clip(FitimeterPill)
                    .background(MaterialTheme.colorScheme.primary),
            )
            Text(
                text = data.visuals.message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        top = 14.dp,
                        bottom = 14.dp,
                        end = if (data.visuals.actionLabel == null) FitimeterSpace.card else 0.dp,
                    ),
            )
            data.visuals.actionLabel?.let { label ->
                TextButton(
                    onClick = { data.performAction() },
                    modifier = Modifier
                        .padding(end = FitimeterSpace.related)
                        .heightIn(min = 48.dp)
                        .fitimeterPress(),
                ) {
                    Text(
                        text = label,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
