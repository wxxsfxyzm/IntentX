// SPDX-License-Identifier: GPL-3.0
// Copyright (C) 2026 IntentX contributors

package io.github.wxxsfxyzm.intentx.ui.page.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CheckableDropdownMenuItem
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import io.github.wxxsfxyzm.intentx.ui.icons.AppIcons
import io.github.wxxsfxyzm.intentx.ui.page.main.widget.menu.GroupedDropdownMenuPopup
import io.github.wxxsfxyzm.intentx.ui.theme.InstallerTheme
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Checkbox as MiuixCheckbox
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator as MiuixLinearProgressIndicator
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.glassPopupAnchor
import top.yukonga.miuix.kmp.glass.glassPopupAnchorContent
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.material.GlassDefaults

/** Top-bar action. OS4 draws a glass button; there is no glass disabled state, so it fades and ignores taps. */
@Composable
internal fun PageIconButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable () -> Unit) {
    if (InstallerTheme.useMiuix) {
        GlassIconButton(onClick = { if (enabled) onClick() }, modifier = modifier) {
            Box(Modifier.alpha(if (enabled) 1f else 0.38f)) { content() }
        }
    } else {
        IconButton(onClick = onClick, modifier = modifier, enabled = enabled, content = content)
    }
}

/** Icon action inside page content, such as a card action row. */
@Composable
internal fun PageInlineIconButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable () -> Unit) {
    if (InstallerTheme.useMiuix) {
        MiuixIconButton(onClick = onClick, modifier = modifier, enabled = enabled, content = content)
    } else {
        IconButton(onClick = onClick, modifier = modifier, enabled = enabled, content = content)
    }
}

internal enum class PageButtonStyle { Filled, Outlined, Text }

@Composable
internal fun PageButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: PageButtonStyle = PageButtonStyle.Filled,
) {
    if (InstallerTheme.useMiuix) {
        when (style) {
            PageButtonStyle.Filled -> MiuixTextButton(
                text = text,
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                colors = ButtonDefaults.textButtonColorsPrimary(),
            )

            PageButtonStyle.Outlined, PageButtonStyle.Text -> MiuixTextButton(
                text = text,
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
            )
        }
        return
    }
    when (style) {
        PageButtonStyle.Filled -> Button(onClick = onClick, modifier = modifier, enabled = enabled) { Text(text) }
        PageButtonStyle.Outlined -> OutlinedButton(onClick = onClick, modifier = modifier, enabled = enabled) { Text(text) }
        PageButtonStyle.Text -> TextButton(onClick = onClick, modifier = modifier, enabled = enabled) { Text(text) }
    }
}

/**
 * A secondary action placed inside a list card. Material keeps a compact text button;
 * OS4 uses a full-width secondary button inset from the card edge.
 */
@Composable
internal fun PageCardButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, fillWidth: Boolean = false) {
    if (InstallerTheme.useMiuix) {
        MiuixTextButton(
            text = text,
            onClick = onClick,
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            enabled = enabled,
        )
    } else {
        TextButton(
            onClick = onClick,
            modifier = if (fillWidth) modifier.fillMaxWidth() else modifier.padding(horizontal = 12.dp),
            enabled = enabled,
        ) { Text(text) }
    }
}

@Composable
internal fun PageCheckbox(checked: Boolean, onCheckedChange: ((Boolean) -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) {
    if (InstallerTheme.useMiuix) {
        MiuixCheckbox(
            state = ToggleableState(checked),
            onClick = onCheckedChange?.let { { it(!checked) } },
            modifier = modifier,
            enabled = enabled,
        )
    } else {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange, modifier = modifier, enabled = enabled)
    }
}

/** Indeterminate progress bar. */
@Composable
internal fun PageLinearProgress(modifier: Modifier = Modifier) {
    if (InstallerTheme.useMiuix) {
        MiuixLinearProgressIndicator(modifier = modifier)
    } else {
        LinearProgressIndicator(modifier)
    }
}

/** Collects OS4 glass menus so they render in the page's root box, outside the top bar. */
@Stable
internal class PageOverlayHost(val backdrop: LayerBackdrop?) {
    val overlays = mutableStateMapOf<Any, @Composable BoxScope.() -> Unit>()
}

internal val LocalPageOverlayHost = staticCompositionLocalOf<PageOverlayHost?> { null }

/**
 * A top-bar options menu built from grouped [DropdownEntry] lists. Items with `selected` show a check.
 * [entries] receives a dismiss callback for items that should close the menu.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PageOptionsMenu(
    icon: ImageVector,
    contentDescription: String,
    entries: (dismiss: () -> Unit) -> List<DropdownEntry>,
) {
    var show by remember { mutableStateOf(false) }
    val dismiss = remember { { show = false } }
    val currentEntries by rememberUpdatedState(entries(dismiss))
    val host = LocalPageOverlayHost.current
    if (InstallerTheme.useMiuix && host != null) {
        val anchor = rememberGlassPopupAnchor()
        val isDark = InstallerTheme.isDark
        GlassIconButton(
            onClick = { show = !show },
            modifier = Modifier.glassPopupAnchor(anchor, GlassTopAppBarDefaults.ButtonSize / 2, floating = true),
        ) {
            Icon(icon, contentDescription, Modifier.glassPopupAnchorContent(anchor))
        }
        val key = remember { Any() }
        DisposableEffect(host, key, isDark) {
            host.overlays[key] = {
                GlassIconDropdownMenu(
                    show = show,
                    onDismissRequest = { show = false },
                    anchor = anchor,
                    anchorContent = { Icon(icon, null, Modifier.size(24.dp)) },
                    entries = currentEntries,
                    backdrop = host.backdrop,
                    visuals = GlassPopupDefaults.visuals(style = GlassDefaults.style(isDark)),
                    collapseOnSelection = false,
                )
            }
            onDispose { host.overlays.remove(key) }
        }
        return
    }
    Box {
        IconButton(onClick = { show = true }) { Icon(icon, contentDescription) }
        val groups = currentEntries.filter { it.items.isNotEmpty() }
        GroupedDropdownMenuPopup(
            expanded = show,
            onDismissRequest = dismiss,
            groupSizes = groups.map { it.items.size },
            keepOpenOnItemClick = true,
            popupProperties = PopupProperties(focusable = false),
            itemContent = { group, index, shapes, _ ->
                val item = groups[group].items[index]
                CheckableDropdownMenuItem(
                    shapes = shapes,
                    checked = item.selected,
                    enabled = item.enabled && groups[group].enabled,
                    onCheckedChange = { item.onClick?.invoke() },
                    text = { Text(item.text) },
                    trailingContent = if (item.selected) ({ Icon(AppIcons.Check, null) }) else null,
                )
            },
        )
    }
}

/** The page's primary action. OS4 shows the icon in a glass button and keeps the label for accessibility. */
@Composable
internal fun PageFloatingActionButton(icon: ImageVector, text: String, onClick: () -> Unit, modifier: Modifier = Modifier, extended: Boolean = false) {
    if (InstallerTheme.useMiuix) {
        GlassFloatingActionButton(
            onClick = onClick,
            modifier = modifier,
            backdrop = LocalPageOverlayHost.current?.backdrop,
            style = GlassDefaults.style(InstallerTheme.isDark),
        ) { Icon(icon, text) }
    } else if (extended) {
        ExtendedFloatingActionButton(onClick = onClick, modifier = modifier, icon = { Icon(icon, null) }, text = { Text(text) })
    } else {
        FloatingActionButton(onClick = onClick, modifier = modifier) { Icon(icon, text) }
    }
}
