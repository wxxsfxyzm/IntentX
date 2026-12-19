// SPDX-License-Identifier: GPL-3.0
// Copyright (C) 2026 IntentX contributors
package io.github.wxxsfxyzm.intentx.ui.page.main.settings.preferred.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.wxxsfxyzm.intentx.R
import io.github.wxxsfxyzm.intentx.domain.settings.model.preferences.PredictiveBackAnimation
import io.github.wxxsfxyzm.intentx.domain.settings.model.preferences.PredictiveBackExitDirection
import io.github.wxxsfxyzm.intentx.domain.settings.model.preferences.theme.PaletteStyle
import io.github.wxxsfxyzm.intentx.domain.settings.model.preferences.theme.ThemeColorSpec
import io.github.wxxsfxyzm.intentx.ui.icons.AppIcons
import io.github.wxxsfxyzm.intentx.ui.page.main.widget.setting.BaseWidget
import io.github.wxxsfxyzm.intentx.ui.page.main.widget.setting.DropDownMenuWidget

@Composable
fun ColorSpecSelector(uiState: ThemeSettingsState, onAction: (ThemeSettingsAction) -> Unit) {
    // Check if the current PaletteStyle supports SPEC_2025
    val isSpec2025Supported = uiState.paletteStyle in listOf(
        PaletteStyle.TonalSpot,
        PaletteStyle.Neutral,
        PaletteStyle.Vibrant,
        PaletteStyle.Expressive,
    )

    // Filter available specs based on support
    val availableSpecs = if (isSpec2025Supported) {
        ThemeColorSpec.entries
    } else {
        listOf(ThemeColorSpec.SPEC_2021)
    }

    // Determine the actual spec being applied to match the fallback logic
    val activeSpec = if (!isSpec2025Supported) ThemeColorSpec.SPEC_2021 else uiState.colorSpec

    // Use a static localized string for the unsupported state
    val descriptionText = if (!isSpec2025Supported) {
        stringResource(id = R.string.theme_settings_color_spec_only_2021)
    } else {
        activeSpec.displayName
    }

    DropDownMenuWidget(
        icon = AppIcons.ColorSpec,
        title = stringResource(id = R.string.theme_settings_color_spec),
        description = descriptionText,
        enabled = isSpec2025Supported, // Disable interaction if not supported
        choice = availableSpecs.indexOf(activeSpec).coerceAtLeast(0),
        data = availableSpecs.map { it.displayName },
        onChoiceChange = { index ->
            val selectedSpec = availableSpecs[index]
            onAction(ThemeSettingsAction.SetColorSpec(selectedSpec))
        },
    )
}

@Composable
fun PredictiveBackAnimationWidget(uiState: ThemeSettingsState, onClick: () -> Unit) {
    BaseWidget(
        icon = AppIcons.PredictiveBack,
        title = stringResource(R.string.theme_settings_predictive_back_animation),
        description = when (uiState.predictiveBackAnimation) {
            PredictiveBackAnimation.None -> stringResource(R.string.theme_settings_predictive_back_animation_none)
            PredictiveBackAnimation.AOSP -> stringResource(R.string.theme_settings_predictive_back_animation_aosp)
            PredictiveBackAnimation.MIUIX -> stringResource(R.string.theme_settings_predictive_back_animation_miuix)
            PredictiveBackAnimation.Scale -> stringResource(R.string.theme_settings_predictive_back_animation_scale)
            PredictiveBackAnimation.Classic -> stringResource(R.string.theme_settings_predictive_back_animation_ksu_classic)
        },
        onClick = { onClick() },
    ) {}
}

@Composable
fun PredictiveBackAnimationDirectionWidget(uiState: ThemeSettingsState, onClick: () -> Unit) {
    BaseWidget(
        icon = AppIcons.PredictiveBackDirection,
        title = stringResource(R.string.theme_settings_predictive_back_exit_direction),
        description = when (uiState.predictiveBackExitDirection) {
            PredictiveBackExitDirection.FOLLOW_GESTURE -> stringResource(
                R.string.theme_settings_predictive_back_exit_direction_follow_gesture,
            )

            PredictiveBackExitDirection.ALWAYS_RIGHT -> stringResource(
                R.string.theme_settings_predictive_back_exit_direction_always_right,
            )

            PredictiveBackExitDirection.ALWAYS_LEFT -> stringResource(
                R.string.theme_settings_predictive_back_exit_direction_always_left,
            )
        },
        onClick = { onClick() },
    ) {}
}
