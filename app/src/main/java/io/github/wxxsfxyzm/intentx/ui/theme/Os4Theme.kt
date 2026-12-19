// SPDX-License-Identifier: GPL-3.0
// Copyright (C) 2026 IntentX contributors
// Theme controller adapted from InstallerX-Revived, Copyright (C) 2025-2026 InstallerX Revived contributors.

package io.github.wxxsfxyzm.intentx.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import io.github.wxxsfxyzm.intentx.domain.settings.model.preferences.theme.PaletteStyle
import io.github.wxxsfxyzm.intentx.domain.settings.model.preferences.theme.ThemeColorSpec
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeColorSpec as MiuixColorSpec
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle

@Composable
internal fun Os4Theme(
    keyColor: Color,
    pureBlack: Boolean,
    base: ColorScheme,
    content: @Composable (ColorScheme) -> Unit,
) {
    val dark = InstallerTheme.isDark
    val monet = InstallerTheme.useMiuixMonet
    val style = InstallerTheme.paletteStyle
    val spec = InstallerTheme.colorSpec
    val controller = remember(dark, monet, keyColor, style, spec) {
        val mode = when {
            monet && dark -> ColorSchemeMode.MonetDark
            monet -> ColorSchemeMode.MonetLight
            dark -> ColorSchemeMode.Dark
            else -> ColorSchemeMode.Light
        }
        ThemeController(
            colorSchemeMode = mode,
            keyColor = keyColor,
            paletteStyle = when (style) {
                PaletteStyle.TonalSpot -> ThemePaletteStyle.TonalSpot
                PaletteStyle.Neutral -> ThemePaletteStyle.Neutral
                PaletteStyle.Vibrant -> ThemePaletteStyle.Vibrant
                PaletteStyle.Expressive -> ThemePaletteStyle.Expressive
                PaletteStyle.Rainbow -> ThemePaletteStyle.Rainbow
                PaletteStyle.FruitSalad -> ThemePaletteStyle.FruitSalad
                PaletteStyle.Monochrome -> ThemePaletteStyle.Monochrome
                PaletteStyle.Fidelity -> ThemePaletteStyle.Fidelity
                PaletteStyle.Content -> ThemePaletteStyle.Content
            },
            colorSpec = if (spec == ThemeColorSpec.SPEC_2025 && style.supportsSpec2025) MiuixColorSpec.Spec2025 else MiuixColorSpec.Spec2021,
            isDark = dark,
        )
    }
    MiuixTheme(controller = controller) {
        val palette = MiuixTheme.colorScheme
        val colors = if (pureBlack) palette.copy(surface = Color.Black) else palette
        MiuixTheme(colors = colors) {
            // Shared editor and list components use the same page, card and accent colors as the glass controls.
            content(
                base.copy(
                    primary = colors.primary,
                    onPrimary = colors.onPrimary,
                    primaryContainer = colors.primaryContainer,
                    onPrimaryContainer = colors.onPrimaryContainer,
                    secondaryContainer = colors.secondaryContainer,
                    onSecondaryContainer = colors.onSecondaryContainer,
                    background = colors.surface,
                    onBackground = colors.onSurface,
                    surface = colors.surface,
                    onSurface = colors.onSurface,
                    surfaceContainer = colors.surface,
                    surfaceBright = colors.surfaceContainer,
                    surfaceContainerLow = colors.surfaceContainer,
                    surfaceContainerHigh = colors.surfaceContainerHigh,
                    surfaceContainerHighest = colors.surfaceContainerHighest,
                    onSurfaceVariant = colors.onSurfaceSecondary,
                    outlineVariant = colors.dividerLine,
                    error = colors.error,
                    onError = colors.onError,
                ),
            )
        }
    }
}
