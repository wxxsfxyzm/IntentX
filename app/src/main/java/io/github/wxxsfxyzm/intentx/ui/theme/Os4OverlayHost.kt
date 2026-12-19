// SPDX-License-Identifier: GPL-3.0
// Copyright (C) 2026 IntentX contributors
// Adapted from InstallerX-Revived, Copyright (C) 2026 InstallerX Revived contributors.

package io.github.wxxsfxyzm.intentx.ui.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.glass.GlassCardDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

internal val LocalPageBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

/** True inside OS4 glass dialogs and sheets, where list groups and fields use their glass variants. */
internal val LocalOnGlassSurface = staticCompositionLocalOf { false }

/** OS4 list group fill: opaque on pages, translucent on glass dialogs and sheets. */
@Composable
internal fun os4GroupColor(): Color = if (LocalOnGlassSurface.current) GlassCardDefaults.colors().color else MiuixTheme.colorScheme.surfaceContainer

@Composable
internal fun Os4OverlayHost(useBlur: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val backdrop = rememberMaterial3BlurBackdrop(useBlur)
    CompositionLocalProvider(LocalPageBackdrop provides backdrop) {
        // Keep popups outside their own recording. Each destination handles its insets.
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentWindowInsets = WindowInsets(0),
        ) {
            Box(Modifier.fillMaxSize().then(backdrop?.let { Modifier.layerBackdrop(it) } ?: Modifier)) {
                content()
            }
        }
    }
}
