// SPDX-License-Identifier: GPL-3.0
// Copyright (C) 2026 IntentX contributors
package io.github.wxxsfxyzm.intentx.ui.page.main.widget.setting

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.wxxsfxyzm.intentx.ui.theme.os4GroupColor
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** OS4 layout for [BaseWidget], following Miuix BasicComponent spacing and text styles. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun Os4BaseWidget(
    modifier: Modifier = Modifier,
    shape: Shape,
    icon: ImageVector?,
    iconColor: Color?,
    title: String?,
    description: String?,
    descriptionColor: Color,
    enabled: Boolean,
    onClick: ((Offset) -> Unit)?,
    onLongClick: ((Offset) -> Unit)?,
    leadingContent: (@Composable () -> Unit)?,
    foreContent: @Composable BoxScope.() -> Unit,
    descriptionColumnContent: (@Composable ColumnScope.() -> Unit)?,
    trailing: (@Composable () -> Unit)?,
    interactionSource: MutableInteractionSource,
) {
    val alpha = if (enabled) 1f else 0.38f
    var point by remember { mutableStateOf(Offset.Zero) }
    val interactive = enabled && (onClick != null || onLongClick != null)
    val press = if (interactive) {
        Modifier
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) point = awaitFirstDown(requireUnconsumed = false).position
                }
            }
            .combinedClickable(
                interactionSource = interactionSource,
                onClick = { onClick?.invoke(point) },
                onLongClick = onLongClick?.let { { it(point) } },
            )
    } else if (!enabled) {
        Modifier.semantics { disabled() }
    } else {
        Modifier
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(os4GroupColor())
            .then(press)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingContent != null || icon != null) {
            Row(Modifier.padding(end = 16.dp).alpha(alpha), verticalAlignment = Alignment.CenterVertically) {
                leadingContent?.invoke()
                icon?.let {
                    Icon(it, null, Modifier.size(24.dp), tint = iconColor ?: MiuixTheme.colorScheme.onBackground)
                }
            }
        }
        Column(Modifier.weight(1f).alpha(alpha)) {
            Box {
                title?.let {
                    Text(it, style = MiuixTheme.textStyles.headline1, color = MiuixTheme.colorScheme.onSurface)
                }
                foreContent()
            }
            description?.let {
                Text(it, style = MiuixTheme.textStyles.body2, color = descriptionColor)
            }
            descriptionColumnContent?.let { extra ->
                CompositionLocalProvider(LocalContentColor provides descriptionColor) {
                    Column(content = extra)
                }
            }
        }
        trailing?.let {
            Box(Modifier.padding(start = 12.dp), contentAlignment = Alignment.CenterEnd) {
                CompositionLocalProvider(LocalContentColor provides MiuixTheme.colorScheme.onSurfaceVariantActions) { it() }
            }
        }
    }
}
