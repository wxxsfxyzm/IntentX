// SPDX-License-Identifier: GPL-3.0
// Copyright (C) 2026 IntentX contributors

package io.github.wxxsfxyzm.intentx.ui.page.main.settings.preferred.theme

import android.os.Build
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.wxxsfxyzm.intentx.R
import io.github.wxxsfxyzm.intentx.domain.settings.model.preferences.PredictiveBackAnimation
import io.github.wxxsfxyzm.intentx.domain.settings.model.preferences.PredictiveBackExitDirection
import io.github.wxxsfxyzm.intentx.domain.settings.model.preferences.theme.PaletteStyle
import io.github.wxxsfxyzm.intentx.domain.settings.model.preferences.theme.ThemeMode
import io.github.wxxsfxyzm.intentx.ui.icons.AppIcons
import io.github.wxxsfxyzm.intentx.ui.navigation.LocalNavigator
import io.github.wxxsfxyzm.intentx.ui.page.main.IntentXPageScaffold
import io.github.wxxsfxyzm.intentx.ui.page.main.PageChoiceRow
import io.github.wxxsfxyzm.intentx.ui.page.main.PageDialog
import io.github.wxxsfxyzm.intentx.ui.page.main.PageDialogAction
import io.github.wxxsfxyzm.intentx.ui.page.main.widget.card.ColorSwatchPreview
import io.github.wxxsfxyzm.intentx.ui.page.main.widget.setting.BaseItemContainer
import io.github.wxxsfxyzm.intentx.ui.page.main.widget.setting.BaseWidget
import io.github.wxxsfxyzm.intentx.ui.page.main.widget.setting.RadioButtonWidget
import io.github.wxxsfxyzm.intentx.ui.page.main.widget.setting.SegmentedColumn
import io.github.wxxsfxyzm.intentx.ui.page.main.widget.setting.SwitchWidget
import io.github.wxxsfxyzm.intentx.ui.util.CollectUiEvents
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ThemeSettingsPage(viewModel: ThemeSettingsViewModel = koinViewModel()) {
    val navigator = LocalNavigator.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    CollectUiEvents(viewModel.eventFlow) { event ->
        when (event) {
            ThemeSettingsEvent.SaveFailed -> Toast.makeText(context, R.string.settings_save_failed, Toast.LENGTH_LONG).show()
        }
    }
    ThemeSettingsContent(uiState, viewModel::dispatch) { navigator.pop() }
}

@Composable
private fun ThemeSettingsContent(uiState: ThemeSettingsState, onAction: (ThemeSettingsAction) -> Unit, onBack: () -> Unit) {
    val showPalette = !uiState.useMiuix || uiState.useMiuixMonet

    var showHideLauncherIconDialog by remember { mutableStateOf(false) }
    var showPaletteDialog by remember { mutableStateOf(false) }
    var showThemeModeDialog by remember { mutableStateOf(false) }
    var showPredictiveBackAnimationDialog by remember { mutableStateOf(false) }
    var showPredictiveBackExitDirectionDialog by remember { mutableStateOf(false) }

    PredictiveBackAnimationDialog(
        show = showPredictiveBackAnimationDialog,
        currentAnimation = uiState.predictiveBackAnimation,
        onDismiss = { showPredictiveBackAnimationDialog = false },
        onSelect = { animation ->
            onAction(ThemeSettingsAction.SetPredictiveBackAnimation(animation))
            showPredictiveBackAnimationDialog = false
        },
    )

    PredictiveBackExitDirectionDialog(
        show = showPredictiveBackExitDirectionDialog,
        currentDirection = uiState.predictiveBackExitDirection,
        onDismiss = { showPredictiveBackExitDirectionDialog = false },
        onSelect = { direction ->
            onAction(ThemeSettingsAction.SetPredictiveBackExitDirection(direction))
            showPredictiveBackExitDirectionDialog = false
        },
    )

    PaletteStyleDialog(
        show = showPaletteDialog,
        currentStyle = uiState.paletteStyle,
        onDismiss = { showPaletteDialog = false },
        onSelect = { style ->
            onAction(ThemeSettingsAction.SetPaletteStyle(style))
            showPaletteDialog = false
        },
    )

    ThemeModeDialog(
        show = showThemeModeDialog,
        currentMode = uiState.themeMode,
        onDismiss = { showThemeModeDialog = false },
        onSelect = { mode ->
            onAction(ThemeSettingsAction.SetThemeMode(mode))
            showThemeModeDialog = false
        },
    )

    IntentXPageScaffold(
        title = stringResource(R.string.theme_settings),
        useBlur = uiState.useBlur,
        onBack = onBack,
    ) { pageModifier, paddingValues ->
        LazyColumn(
            modifier = pageModifier,
            contentPadding = paddingValues,
        ) {
            // --- Group 1: UI Style Selection ---
            item {
                SegmentedColumn(
                    title = stringResource(R.string.theme_settings_ui_style),
                ) {
                    item {
                        RadioButtonWidget(
                            title = stringResource(R.string.theme_settings_google_ui),
                            iconPlaceholder = false,
                            selected = !uiState.useMiuix,
                            onClick = { onAction(ThemeSettingsAction.SetUseMiuix(false)) },
                        )
                    }
                    item {
                        RadioButtonWidget(
                            title = stringResource(R.string.theme_settings_miuix),
                            iconPlaceholder = false,
                            selected = uiState.useMiuix,
                            onClick = { onAction(ThemeSettingsAction.SetUseMiuix(true)) },
                        )
                    }
                    item(animatedVisibility = uiState.useMiuix) {
                        SwitchWidget(
                            iconPlaceholder = false,
                            title = stringResource(R.string.theme_settings_miuix_monet),
                            description = stringResource(R.string.theme_settings_miuix_monet_desc),
                            checked = uiState.useMiuixMonet,
                            onCheckedChange = { onAction(ThemeSettingsAction.SetUseMiuixMonet(it)) },
                        )
                    }
                    item(animatedVisibility = !uiState.useMiuix) {
                        SwitchWidget(
                            iconPlaceholder = false,
                            title = stringResource(R.string.theme_settings_use_apple_floating_bar),
                            description = stringResource(R.string.theme_settings_use_apple_floating_bar_desc),
                            checked = uiState.useAppleFloatingBar,
                            onCheckedChange = {
                                onAction(ThemeSettingsAction.SetUseAppleFloatingBar(it))
                            },
                        )
                    }
                }
            }

            item {
                SegmentedColumn(
                    title = stringResource(if (uiState.useMiuix) R.string.theme_settings_miuix else R.string.theme_settings_google_ui),
                ) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        item {
                            SwitchWidget(
                                icon = AppIcons.Blur,
                                title = stringResource(R.string.theme_settings_use_blur),
                                description = stringResource(R.string.theme_settings_use_blur_desc),
                                checked = uiState.useBlur,
                                onCheckedChange = { onAction(ThemeSettingsAction.SetUseBlur(it)) },
                            )
                        }
                    }
                    item {
                        BaseWidget(
                            icon = AppIcons.DarkMode,
                            title = stringResource(R.string.theme_settings_theme_mode),
                            description = when (uiState.themeMode) {
                                ThemeMode.LIGHT -> stringResource(R.string.theme_settings_theme_mode_light)
                                ThemeMode.DARK -> stringResource(R.string.theme_settings_theme_mode_dark)
                                ThemeMode.SYSTEM -> stringResource(R.string.theme_settings_theme_mode_system)
                            },
                            onClick = { showThemeModeDialog = true },
                        )
                    }
                    item(animatedVisibility = uiState.themeMode != ThemeMode.LIGHT) {
                        SwitchWidget(
                            icon = AppIcons.PureBlack,
                            title = stringResource(R.string.theme_settings_pure_black),
                            description = stringResource(R.string.theme_settings_pure_black_desc),
                            checked = uiState.usePureBlack,
                            onCheckedChange = { onAction(ThemeSettingsAction.SetUsePureBlack(it)) },
                        )
                    }
                    item(animatedVisibility = showPalette) {
                        BaseWidget(
                            icon = AppIcons.Palette,
                            title = stringResource(R.string.theme_settings_palette_style),
                            description = uiState.paletteStyle.displayName,
                            onClick = { showPaletteDialog = true },
                        )
                    }
                    item(animatedVisibility = showPalette) { ColorSpecSelector(uiState, onAction) }
                    item(animatedVisibility = showPalette) {
                        SwitchWidget(
                            icon = AppIcons.DynamicColor,
                            title = stringResource(R.string.theme_settings_dynamic_color),
                            description = stringResource(R.string.theme_settings_dynamic_color_desc),
                            checked = uiState.useDynamicColor,
                            onCheckedChange = { onAction(ThemeSettingsAction.SetUseDynamicColor(it)) },
                        )
                    }
                }
            }

            // --- Group 3: Theme Color (Manual Selection) ---
            item {
                AnimatedVisibility(
                    visible = showPalette && !uiState.useDynamicColor,
                    enter = fadeIn(animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)) +
                        expandVertically(animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)),
                    exit = fadeOut(animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing)) +
                        shrinkVertically(animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)),
                ) {
                    SegmentedColumn(
                        title = stringResource(R.string.theme_settings_theme_color),
                    ) {
                        item {
                            BaseItemContainer {
                                BoxWithConstraints(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 16.dp),
                                ) {
                                    val itemMinWidth = 88.dp
                                    val columns = (this.maxWidth / itemMinWidth).toInt().coerceAtLeast(1)
                                    val chunkedColors = uiState.availableColors.chunked(columns)

                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        chunkedColors.forEach { rowItems ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.Center,
                                            ) {
                                                rowItems.forEach { rawColor ->
                                                    Box(
                                                        modifier = Modifier.weight(1f),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        ColorSwatchPreview(
                                                            rawColor = rawColor,
                                                            currentStyle = uiState.paletteStyle,
                                                            colorSpec = uiState.colorSpec,
                                                            textStyle = MaterialTheme.typography.labelMedium.copy(
                                                                fontSize = 13.sp,
                                                            ),
                                                            textColor = MaterialTheme.colorScheme.onSurface,
                                                            isSelected =
                                                                uiState.seedColor == rawColor.color && !uiState.useDynamicColor,
                                                        ) {
                                                            onAction(ThemeSettingsAction.SetSeedColor(rawColor.color))
                                                        }
                                                    }
                                                }

                                                val remaining = columns - rowItems.size
                                                if (remaining > 0) {
                                                    repeat(remaining) {
                                                        Spacer(Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- Group 4: Predictive Back ---
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                item {
                    SegmentedColumn(
                        title = stringResource(R.string.theme_settings_predictive_back),
                    ) {
                        item { PredictiveBackAnimationWidget(uiState) { showPredictiveBackAnimationDialog = true } }
                        item(
                            animatedVisibility =
                                uiState.predictiveBackAnimation == PredictiveBackAnimation.Scale,
                        ) {
                            PredictiveBackAnimationDirectionWidget(uiState) { showPredictiveBackExitDirectionDialog = true }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> ChoiceDialog(
    show: Boolean,
    title: String,
    options: List<T>,
    current: T,
    label: @Composable (T) -> String,
    onDismiss: () -> Unit,
    onSelect: (T) -> Unit,
) {
    PageDialog(
        show = show,
        onDismissRequest = onDismiss,
        title = title,
        dismiss = PageDialogAction(stringResource(R.string.close), onDismiss),
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            options.forEach { option ->
                PageChoiceRow(text = label(option), selected = option == current, onClick = { onSelect(option) })
            }
        }
    }
}

@Composable
fun PaletteStyleDialog(show: Boolean, currentStyle: PaletteStyle, onDismiss: () -> Unit, onSelect: (PaletteStyle) -> Unit) {
    ChoiceDialog(
        show = show,
        title = stringResource(R.string.theme_settings_palette_style_desc),
        options = PaletteStyle.entries,
        current = currentStyle,
        label = { it.displayName },
        onDismiss = onDismiss,
        onSelect = onSelect,
    )
}

@Composable
fun PredictiveBackAnimationDialog(
    show: Boolean,
    currentAnimation: PredictiveBackAnimation,
    onDismiss: () -> Unit,
    onSelect: (PredictiveBackAnimation) -> Unit,
) {
    ChoiceDialog(
        show = show,
        title = stringResource(R.string.theme_settings_predictive_back_animation_desc),
        options = PredictiveBackAnimation.entries,
        current = currentAnimation,
        label = { animation ->
            when (animation) {
                PredictiveBackAnimation.None -> stringResource(R.string.theme_settings_predictive_back_animation_none)
                PredictiveBackAnimation.AOSP -> stringResource(R.string.theme_settings_predictive_back_animation_aosp)
                PredictiveBackAnimation.MIUIX -> stringResource(R.string.theme_settings_predictive_back_animation_miuix)
                PredictiveBackAnimation.Scale -> stringResource(R.string.theme_settings_predictive_back_animation_scale)
                PredictiveBackAnimation.Classic -> stringResource(R.string.theme_settings_predictive_back_animation_ksu_classic)
            }
        },
        onDismiss = onDismiss,
        onSelect = onSelect,
    )
}

@Composable
fun PredictiveBackExitDirectionDialog(
    show: Boolean,
    currentDirection: PredictiveBackExitDirection,
    onDismiss: () -> Unit,
    onSelect: (PredictiveBackExitDirection) -> Unit,
) {
    ChoiceDialog(
        show = show,
        title = stringResource(R.string.theme_settings_predictive_back_exit_direction_desc),
        options = PredictiveBackExitDirection.entries,
        current = currentDirection,
        label = { direction ->
            when (direction) {
                PredictiveBackExitDirection.FOLLOW_GESTURE -> stringResource(R.string.theme_settings_predictive_back_exit_direction_follow_gesture)
                PredictiveBackExitDirection.ALWAYS_RIGHT -> stringResource(R.string.theme_settings_predictive_back_exit_direction_always_right)
                PredictiveBackExitDirection.ALWAYS_LEFT -> stringResource(R.string.theme_settings_predictive_back_exit_direction_always_left)
            }
        },
        onDismiss = onDismiss,
        onSelect = onSelect,
    )
}

@Composable
fun ThemeModeDialog(show: Boolean, currentMode: ThemeMode, onDismiss: () -> Unit, onSelect: (ThemeMode) -> Unit) {
    ChoiceDialog(
        show = show,
        title = stringResource(R.string.theme_settings_theme_mode_desc),
        options = ThemeMode.entries,
        current = currentMode,
        label = { mode ->
            when (mode) {
                ThemeMode.LIGHT -> stringResource(R.string.theme_settings_theme_mode_light)
                ThemeMode.DARK -> stringResource(R.string.theme_settings_theme_mode_dark)
                ThemeMode.SYSTEM -> stringResource(R.string.theme_settings_theme_mode_system)
            }
        },
        onDismiss = onDismiss,
        onSelect = onSelect,
    )
}
