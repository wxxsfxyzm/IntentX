// SPDX-License-Identifier: GPL-3.0
// Copyright (C) 2026 IntentX contributors

package io.github.wxxsfxyzm.intentx.ui.page.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.wxxsfxyzm.intentx.ui.theme.InstallerTheme
import io.github.wxxsfxyzm.intentx.ui.theme.LocalOnGlassSurface
import io.github.wxxsfxyzm.intentx.ui.theme.LocalPageBackdrop
import top.yukonga.miuix.kmp.basic.RadioButton as MiuixRadioButton
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.nav.gesture.WindowNavigationEventBridge
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** A labelled dialog action. Callers describe the action; each theme draws its own button. */
internal class PageDialogAction(
    val text: String,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
    val destructive: Boolean = false,
)

/**
 * Keep this composed and toggle [show] so the OS4 dialog can play its exit animation.
 * Content may stay composed briefly after [show] becomes false.
 */
@Composable
internal fun PageDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    confirm: PageDialogAction? = null,
    dismiss: PageDialogAction? = null,
    content: @Composable () -> Unit,
) {
    val body = remember { movableContentOf<@Composable () -> Unit> { it() } }
    if (InstallerTheme.useMiuix) {
        val density = LocalDensity.current
        val maxBodyHeight = with(density) { (LocalWindowInfo.current.containerSize.height * 0.6f).toDp() }
        GlassDialog(
            onDismissRequest = onDismissRequest,
            show = show,
            title = title,
            backdrop = LocalPageBackdrop.current,
        ) {
            CompositionLocalProvider(LocalOnGlassSurface provides true) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Scrollable bodies need a finite bound; leave room for the title and buttons.
                    Box(Modifier.weight(1f, fill = false).heightIn(max = maxBodyHeight)) { body(content) }
                    if (confirm != null || dismiss != null) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            dismiss?.let { GlassActionButton(it, primary = false) }
                            confirm?.let { GlassActionButton(it, primary = true) }
                        }
                    }
                }
            }
        }
    } else if (show) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            title = { Text(title) },
            text = { body(content) },
            confirmButton = {
                (confirm ?: dismiss)?.let { action ->
                    TextButton(onClick = action.onClick, enabled = action.enabled) {
                        Text(action.text)
                    }
                }
            },
            dismissButton = if (confirm != null && dismiss != null) {
                { TextButton(onClick = dismiss.onClick, enabled = dismiss.enabled) { Text(dismiss.text) } }
            } else {
                null
            },
        )
    }
}

@Composable
private fun RowScope.GlassActionButton(action: PageDialogAction, primary: Boolean) {
    GlassDialogButton(
        onClick = action.onClick,
        modifier = Modifier.weight(1f),
        enabled = action.enabled,
        role = when {
            action.destructive -> GlassDialogButtonRole.Destructive
            primary -> GlassDialogButtonRole.Primary
            else -> GlassDialogButtonRole.Normal
        },
    ) {
        MiuixText(action.text, style = MiuixTheme.textStyles.button)
    }
}

/** Body text for dialogs. */
@Composable
internal fun PageBodyText(text: String, modifier: Modifier = Modifier) {
    if (InstallerTheme.useMiuix) {
        MiuixText(text, modifier, style = MiuixTheme.textStyles.body1, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
    } else {
        Text(text, modifier)
    }
}

/** A tappable text row for pick lists in dialogs. */
@Composable
internal fun PageListRow(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    if (InstallerTheme.useMiuix) {
        MiuixText(
            text,
            modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 12.dp),
            style = MiuixTheme.textStyles.body1,
        )
    } else {
        TextButton(onClick = onClick, modifier = modifier.fillMaxWidth()) {
            Text(text, Modifier.padding(vertical = 4.dp))
        }
    }
}

/** A single-choice row for selection dialogs. */
@Composable
internal fun PageChoiceRow(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(vertical = if (InstallerTheme.useMiuix) 12.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (InstallerTheme.useMiuix) {
            MiuixText(text, Modifier.weight(1f), style = MiuixTheme.textStyles.body1)
            Spacer(Modifier.width(12.dp))
            MiuixRadioButton(selected = selected, onClick = null)
        } else {
            RadioButton(selected = selected, onClick = null)
            Spacer(Modifier.width(8.dp))
            Text(text)
        }
    }
}

/**
 * Keep this composed and toggle [show] so the OS4 sheet can play its exit animation.
 * Material sheets are removed from composition while hidden.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PageBottomSheet(
    show: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    startExpanded: Boolean = false,
    content: @Composable () -> Unit,
) {
    // Keep the body's state when the theme family switches while the sheet is open.
    val body = remember { movableContentOf<@Composable () -> Unit> { it() } }
    if (InstallerTheme.useMiuix) {
        GlassBottomSheet(
            onDismissRequest = onDismissRequest,
            show = show,
            title = title,
            backdrop = LocalPageBackdrop.current,
        ) { padding ->
            CompositionLocalProvider(LocalOnGlassSurface provides true) {
                Box(Modifier.padding(padding)) { body(content) }
            }
        }
    } else if (show) {
        val state = if (startExpanded) {
            rememberBottomSheetState(
                initialValue = SheetValue.Hidden,
                enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
            )
        } else {
            rememberBottomSheetState(initialValue = SheetValue.Hidden)
        }
        ModalBottomSheet(onDismissRequest = onDismissRequest, sheetState = state) {
            WindowNavigationEventBridge()
            title?.let {
                Text(
                    it,
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
            }
            body(content)
        }
    }
}

/** Keeps the last non-null value so an exiting dialog can still draw its content. */
@Composable
internal fun <T : Any> rememberRetained(value: T?): T? {
    var retained by remember { mutableStateOf(value) }
    if (value != null) retained = value
    return retained
}
