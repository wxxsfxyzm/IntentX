// SPDX-License-Identifier: GPL-3.0
// Copyright (C) 2026 IntentX contributors
// OS4 search pill adapted from InstallerX-Revived, Copyright (C) 2025-2026 InstallerX Revived contributors.

// Based on AlexLiuDev233's IntentX PR #42 and BakaSU's CompactSearchBar.
// https://github.com/Baka-SU/BakaSU/blob/963810b7a14406599ced98b8d64107921b01a951/manager/app/src/main/java/org/bakasu/bakasu/ui/component/SearchBar.kt#L337

package io.github.wxxsfxyzm.intentx.ui.page.main.catalog

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.wxxsfxyzm.intentx.R
import io.github.wxxsfxyzm.intentx.ui.icons.AppIcons
import io.github.wxxsfxyzm.intentx.ui.page.main.LocalGlassHeaderState
import io.github.wxxsfxyzm.intentx.ui.page.main.PageInlineIconButton
import io.github.wxxsfxyzm.intentx.ui.theme.InstallerTheme
import io.github.wxxsfxyzm.intentx.ui.util.clearFocusOnImeDismiss
import top.yukonga.miuix.kmp.basic.SearchClearButton
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.glass.GlassSearchOverlayDefaults
import top.yukonga.miuix.kmp.glass.glass
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.drawGlassShadow
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
private fun ClearSearchButton(state: TextFieldState) {
    PageInlineIconButton(onClick = { state.clearText() }) {
        Icon(AppIcons.Close, contentDescription = stringResource(R.string.clear_search))
    }
}

@Composable
internal fun CompactSearchBar(
    state: TextFieldState,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    if (InstallerTheme.useMiuix) {
        Os4SearchBar(state, placeholder, modifier)
        return
    }
    val colors = MaterialTheme.colorScheme
    val style = MaterialTheme.typography.bodyMedium
    BasicTextField(
        state = state,
        modifier = modifier
            .background(colors.surfaceContainerHighest, CircleShape)
            .clearFocusOnImeDismiss(),
        textStyle = style.copy(color = colors.onSurface),
        cursorBrush = SolidColor(colors.primary),
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = { focusManager.clearFocus() },
        decorator = { input ->
            Row(
                modifier = Modifier.heightIn(min = 48.dp).padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(AppIcons.Search, contentDescription = null, tint = colors.onSurfaceVariant)
                Box(
                    modifier = Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (state.text.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = style,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    input()
                }
                if (state.text.isNotEmpty()) {
                    ClearSearchButton(state)
                }
            }
        },
    )
}

/**
 * OS4 inline search pill, adapted from InstallerX Revived's apply page. It mirrors the
 * [top.yukonga.miuix.kmp.glass.GlassSearchOverlay] pill: solid at rest, glass once list content
 * scrolls under the header, and filters the page list in place.
 */
@Composable
private fun Os4SearchBar(state: TextFieldState, placeholder: String, modifier: Modifier = Modifier) {
    val colors = MiuixTheme.colorScheme
    val mutedColor = if (MiuixTheme.isDynamicColor) colors.onSurfaceVariantSummary else colors.disabledOnSurface
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val header = LocalGlassHeaderState.current
    val backdrop = header?.backdrop
    val shape = remember { GlassShape(GlassSearchOverlayDefaults.BarHeight / 2) }
    val style = GlassDefaults.style(InstallerTheme.isDark)
    val material = GlassSearchOverlayDefaults.material()
    val stroke = GlassSearchOverlayDefaults.stroke()
    val shadow = GlassSearchOverlayDefaults.shadow()
    val overlapped by remember(header) { derivedStateOf { header?.contentScrolled?.invoke() == true } }
    // Same ramp as the overlay's scroll material; without a backdrop the pill stays solid.
    val materialProgress by animateFloatAsState(
        targetValue = if (backdrop != null && overlapped) 1f else 0f,
        animationSpec = tween(450, easing = LinearEasing),
        label = "catalogSearchPillMaterial",
    )
    BasicTextField(
        state = state,
        modifier = modifier
            .fillMaxWidth()
            .height(GlassSearchOverlayDefaults.BarHeight)
            .focusRequester(focusRequester)
            .clearFocusOnImeDismiss(),
        lineLimits = TextFieldLineLimits.SingleLine,
        textStyle = MiuixTheme.textStyles.body1.copy(color = colors.onSurface),
        cursorBrush = SolidColor(colors.primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = { focusManager.clearFocus() },
        decorator = { field ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind { drawGlassShadow(shape, shadow, materialProgress) }
                    .background(colors.surfaceContainerHigh, CircleShape),
            ) {
                if (backdrop != null && materialProgress > 0.001f) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .graphicsLayer { alpha = materialProgress }
                            .glass(
                                backdrop = backdrop,
                                shape = shape,
                                style = style,
                                material = material,
                                stroke = stroke,
                                shading = false,
                            ),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.Search,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = mutedColor,
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (state.text.isEmpty()) {
                            MiuixText(text = placeholder, color = mutedColor, style = MiuixTheme.textStyles.body1, maxLines = 1)
                        }
                        field()
                    }
                    if (state.text.isNotEmpty()) {
                        SearchClearButton(
                            onClick = {
                                state.clearText()
                                focusRequester.requestFocus()
                            },
                            modifier = Modifier.size(24.dp),
                            contentDescription = stringResource(R.string.clear_search),
                        )
                    }
                }
            }
        },
    )
}
