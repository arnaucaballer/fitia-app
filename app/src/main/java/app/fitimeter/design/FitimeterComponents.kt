package app.fitimeter.design

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.animation.animateColorAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Modifier.fitimeterClickable(
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    press: Boolean = true,
): Modifier {
    val base = if (press) this.fitimeterPress() else this
    return base.combinedClickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = ripple(),
        onClick = onClick,
        onLongClick = onLongClick,
        onLongClickLabel = onLongClickLabel,
    )
}

@Composable
fun FitimeterCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    content: @Composable () -> Unit,
) {
    val tappable = onClick != null || onLongClick != null
    val base = modifier
        .fillMaxWidth()
        .then(if (tappable) Modifier.fitimeterPress() else Modifier)
        .clip(FitimeterCardShape)
        .background(MaterialTheme.colorScheme.surfaceVariant)
    val clickable = if (tappable) {
        base.fitimeterClickable(
            onClick = onClick ?: {},
            onLongClick = onLongClick,
            onLongClickLabel = onLongClickLabel,
            press = false,
        )
    } else {
        base
    }
    Column(
        modifier = clickable.padding(FitimeterSpace.card),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        content()
    }
}

@Composable
fun FitimeterPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fitimeterPress().fillMaxWidth(),
        shape = FitimeterPill,
        contentPadding = PaddingValues(horizontal = FitimeterSpace.card, vertical = FitimeterSpace.stack),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.outline,
        ),
    ) {
        Text(
            text = text,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
fun FitimeterDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier.fitimeterPress().fillMaxWidth(),
        shape = FitimeterPill,
        contentPadding = PaddingValues(horizontal = FitimeterSpace.card, vertical = FitimeterSpace.stack),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError,
        ),
    ) {
        Text(
            text = text,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
fun FitimeterSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fitimeterPress(),
        shape = FitimeterPill,
        contentPadding = PaddingValues(horizontal = FitimeterSpace.card, vertical = FitimeterSpace.stack),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
    ) {
        Text(
            text = text,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
fun FitimeterSectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onTitleLongClick: (() -> Unit)? = null,
    onTitleLongClickLabel: String? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            modifier = if (onTitleLongClick != null) {
                Modifier.fitimeterClickable(
                    onClick = {},
                    onLongClick = onTitleLongClick,
                    onLongClickLabel = onTitleLongClickLabel,
                )
            } else {
                Modifier
            },
        )
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.fitimeterClickable(onClick = onAction),
            )
        }
    }
}

@Composable
fun FitimeterPillChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        animationSpec = FitimeterMotion.effects(),
        label = "chipBackground",
    )
    val fg = animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSecondaryContainer
        },
        animationSpec = FitimeterMotion.effects(),
        label = "chipContent",
    )
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .fitimeterPress()
            .clip(FitimeterPill)
            .background(bg.value)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick,
            )
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = fg.value,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
fun FitimeterProgressRow(
    label: String,
    current: Double,
    target: Double?,
    accent: Color = MaterialTheme.colorScheme.primary,
) {
    val progress = if (target == null || target <= 0.0) 0f else (current / target).toFloat().coerceIn(0f, 1f)
    Column(modifier = Modifier.padding(vertical = FitimeterSpace.related)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            Text(
                text = if (target == null) current.toInt().toString() else "${current.toInt()} / ${target.toInt()}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = FitimeterSpace.related)
                .height(10.dp)
                .clip(FitimeterPill)
                .background(MaterialTheme.colorScheme.outline),
        ) {
            if (progress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0.001f, 1f))
                        .fillMaxHeight()
                        .clip(FitimeterPill)
                        .background(accent),
                )
            }
        }
    }
}

@Composable
fun RowScope.FitimeterStat(
    label: String,
    value: String,
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(FitimeterCardShape)
            .background(MaterialTheme.colorScheme.surface)
            .padding(FitimeterSpace.card),
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
        Text(value, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = FitimeterSpace.related))
    }
}
