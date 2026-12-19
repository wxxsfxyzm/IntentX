// SPDX-License-Identifier: GPL-3.0
// Copyright (C) 2026 IntentX contributors
package io.github.wxxsfxyzm.intentx.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import io.github.wxxsfxyzm.intentx.R
import io.github.wxxsfxyzm.intentx.ui.icons.AppIcons

/** A main tab's create action; OS4 always shows it beside the glass navigation bar instead of as a page FAB. */
@Immutable
internal class MainNavigationAction(val icon: ImageVector, val label: String, val onClick: () -> Unit)

/**
 * Main-tab state shared by the pages and the navigation bar. The create actions are fixed per tab, so the
 * bar can show them on its first frame instead of waiting for pages to compose and register.
 */
@Stable
internal class MainNavigationActions(creationSheetVisible: Boolean = false) {
    /** The saved tab's creation sheet, opened from either its FAB or the navigation bar. */
    var creationSheetVisible by mutableStateOf(creationSheetVisible)

    companion object {
        val Saver = Saver<MainNavigationActions, Boolean>(save = { it.creationSheetVisible }, restore = { MainNavigationActions(it) })
    }
}

@Composable
internal fun rememberMainNavigationActions(): MainNavigationActions = rememberSaveable(saver = MainNavigationActions.Saver) { MainNavigationActions() }

/** The create action for [page], or null for tabs without one. */
@Composable
internal fun mainNavigationAction(page: Int, actions: MainNavigationActions): MainNavigationAction? {
    val navigator = LocalNavigator.current
    return when (page) {
        0 -> MainNavigationAction(AppIcons.Add, stringResource(R.string.new_intent)) { navigator.push(Route.Editor()) }
        1 -> MainNavigationAction(AppIcons.Add, stringResource(R.string.add_quick_action)) { actions.creationSheetVisible = true }
        else -> null
    }
}

internal val LocalMainNavigationActions = staticCompositionLocalOf<MainNavigationActions?> { null }
