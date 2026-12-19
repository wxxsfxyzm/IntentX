// SPDX-License-Identifier: GPL-3.0
// Copyright (C) 2026 IntentX contributors
package io.github.wxxsfxyzm.intentx.ui.page.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.wxxsfxyzm.intentx.R
import io.github.wxxsfxyzm.intentx.domain.intent.IntentOperation
import io.github.wxxsfxyzm.intentx.domain.intent.ProfileKind
import io.github.wxxsfxyzm.intentx.ui.ShortcutSettingsSheet
import io.github.wxxsfxyzm.intentx.ui.icons.AppIcons
import io.github.wxxsfxyzm.intentx.ui.navigation.LocalMainNavigationActions
import io.github.wxxsfxyzm.intentx.ui.navigation.LocalNavigator
import io.github.wxxsfxyzm.intentx.ui.navigation.Route
import io.github.wxxsfxyzm.intentx.ui.navigation.mainNavigationAction
import io.github.wxxsfxyzm.intentx.ui.navigation.rememberMainNavigationActions
import io.github.wxxsfxyzm.intentx.ui.page.main.catalog.ActivityActionMenu
import io.github.wxxsfxyzm.intentx.ui.page.main.catalog.CatalogActionMenu
import io.github.wxxsfxyzm.intentx.ui.page.main.catalog.CatalogScreen
import io.github.wxxsfxyzm.intentx.ui.page.main.catalog.CatalogSearchField
import io.github.wxxsfxyzm.intentx.ui.page.main.catalog.ComponentTabs
import io.github.wxxsfxyzm.intentx.ui.page.main.creation.ImportPage
import io.github.wxxsfxyzm.intentx.ui.page.main.creation.TemplatesPage
import io.github.wxxsfxyzm.intentx.ui.page.main.editor.EditorPage
import io.github.wxxsfxyzm.intentx.ui.page.main.editor.EditorViewAction
import io.github.wxxsfxyzm.intentx.ui.page.main.editor.EditorViewModel
import io.github.wxxsfxyzm.intentx.ui.page.main.saved.IntentCreationContent
import io.github.wxxsfxyzm.intentx.ui.page.main.saved.SavedIntentExportAction
import io.github.wxxsfxyzm.intentx.ui.page.main.saved.SavedIntentScreen
import io.github.wxxsfxyzm.intentx.ui.page.main.settings.preferred.PreferredPage
import io.github.wxxsfxyzm.intentx.ui.page.main.widget.setting.TextFieldWidget
import io.github.wxxsfxyzm.intentx.ui.theme.InstallerTheme
import io.github.wxxsfxyzm.intentx.ui.util.ImeDismissalFocusScope
import io.github.wxxsfxyzm.intentx.ui.util.clearFocusOnImeDismiss
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntentXMainTab(page: Int, title: String, useBlur: Boolean, outerPadding: PaddingValues, active: Boolean) {
    val navigator = LocalNavigator.current
    val mainActions = LocalMainNavigationActions.current ?: rememberMainNavigationActions()
    var showCreationSheet by mainActions::creationSheetVisible
    val createAction = mainNavigationAction(page, mainActions)
    IntentXPageScaffold(
        title = title,
        useBlur = useBlur,
        outerPadding = outerPadding,
        topBarContent = if (page == 0) ({ CatalogSearchField(active = active) }) else null,
        onCreate = createAction?.onClick?.takeUnless { InstallerTheme.useMiuix },
        createContentDescription = if (page == 1) R.string.add_quick_action else R.string.new_intent,
        actions = when (page) {
            0 -> ({ CatalogActionMenu() })
            1 -> ({ SavedIntentExportAction() })
            else -> null
        },
    ) { modifier, contentPadding ->
        when (page) {
            0 -> CatalogScreen(modifier = modifier, contentPadding = contentPadding, showSearch = false)
            1 -> SavedIntentScreen(modifier = modifier, contentPadding = contentPadding)
            2 -> PreferredPage(modifier = modifier, contentPadding = contentPadding)
        }
    }
    if (page == 1) {
        PageBottomSheet(
            show = showCreationSheet && active,
            onDismissRequest = { showCreationSheet = false },
            startExpanded = true,
        ) {
            IntentCreationContent(
                onCreateIntent = {
                    showCreationSheet = false
                    navigator.push(Route.Editor(returnToSaved = true))
                },
                onCreateLink = {
                    showCreationSheet = false
                    navigator.push(Route.Editor(kind = ProfileKind.Link, returnToSaved = true))
                },
                onCreateFile = {
                    showCreationSheet = false
                    navigator.push(Route.Editor(kind = ProfileKind.File, returnToSaved = true))
                },
                onCreateTemplate = {
                    showCreationSheet = false
                    navigator.push(Route.Templates)
                },
                onImport = {
                    showCreationSheet = false
                    navigator.push(Route.Import())
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntentXDestination(route: Route, useBlur: Boolean) {
    val navigator = LocalNavigator.current
    val editorViewModel = if (route is Route.Editor) koinViewModel<EditorViewModel>() else null
    var showShortcutSheet by rememberSaveable(route) { mutableStateOf(false) }
    var showSaveDialog by rememberSaveable(route) { mutableStateOf(false) }
    val editorActions: (@Composable () -> Unit)? = editorViewModel?.let { model ->
        {
            val state by model.uiState.collectAsStateWithLifecycle()
            PageIconButton(onClick = { showShortcutSheet = true }) {
                Icon(AppIcons.AddToHomeScreen, stringResource(R.string.pin))
            }
            PageIconButton(
                enabled = ((route as? Route.Editor)?.profileId == null || state.profileId != null) &&
                    (state.profileId == null || state.profileName.isNotBlank()),
                onClick = {
                    if (state.profileId == null) {
                        showSaveDialog = true
                    } else {
                        model.dispatch(EditorViewAction.Save(state.profileName, state.profileDescription))
                    }
                },
            ) {
                Icon(AppIcons.Save, stringResource(R.string.save))
            }
        }
    }
    val editorFab: (@Composable () -> Unit)? = editorViewModel?.let { model ->
        {
            val state by model.uiState.collectAsStateWithLifecycle()
            val profileId = (route as? Route.Editor)?.profileId
            if (profileId == null || state.profileId == profileId) {
                PageFloatingActionButton(
                    icon = AppIcons.Launcher,
                    text = stringResource(
                        if (state.kind != ProfileKind.CustomIntent) {
                            R.string.quick_open
                        } else if (state.operation == IntentOperation.Activity) {
                            R.string.launch
                        } else {
                            R.string.send_broadcast
                        },
                    ),
                    onClick = { model.dispatch(EditorViewAction.Launch) },
                    extended = true,
                )
            }
        }
    }
    val pageContent: @Composable (Modifier, PaddingValues) -> Unit = { modifier, contentPadding ->
        if (route is Route.Editor) {
            ImeDismissalFocusScope(enabled = navigator.current() == route && !showShortcutSheet && !showSaveDialog) {
                EditorPage(
                    modifier = modifier,
                    contentPadding = contentPadding,
                    route = route,
                    viewModel = checkNotNull(editorViewModel),
                )
            }
        } else if (route is Route.Activities) {
            CatalogScreen(modifier, route.packageName, contentPadding, showSearch = false)
        } else if (route is Route.Templates) {
            TemplatesPage(modifier, contentPadding)
        } else if (route is Route.Import) {
            ImeDismissalFocusScope(enabled = navigator.current() == route) {
                ImportPage(route, modifier, contentPadding)
            }
        }
    }
    if (route is Route.Editor) {
        IntentXPageScaffold(
            modifier = Modifier.imePadding(),
            onBack = { navigator.pop() },
            title = route.activityLabel?.ifBlank { null } ?: stringResource(
                when (route.kind) {
                    ProfileKind.CustomIntent -> R.string.new_intent
                    ProfileKind.Link -> R.string.creation_open_link
                    ProfileKind.File -> R.string.creation_open_file
                },
            ),
            actions = editorActions,
            floatingActionButton = editorFab,
            useBlur = useBlur,
            content = pageContent,
        )
    } else if (route is Route.Import) {
        IntentXPageScaffold(
            modifier = Modifier.imePadding(),
            onBack = { navigator.pop() },
            title = stringResource(R.string.creation_import_profile),
            useBlur = useBlur,
            content = pageContent,
        )
    } else {
        IntentXPageScaffold(
            title = when (route) {
                is Route.Activities -> route.appLabel.ifBlank { route.packageName }
                is Route.Templates -> stringResource(R.string.creation_from_template)
                else -> stringResource(R.string.new_intent)
            },
            useBlur = useBlur,
            onBack = { navigator.pop() },
            topBarContent = if (route is Route.Activities) {
                (
                    {
                        CatalogSearchField(route.packageName)
                        ComponentTabs(route.packageName)
                    }
                    )
            } else {
                null
            },
            actions = if (route is Route.Activities) ({ ActivityActionMenu(route.packageName) }) else null,
        ) { modifier, contentPadding -> pageContent(modifier, contentPadding) }
    }
    if (editorViewModel != null) {
        val state by editorViewModel.uiState.collectAsStateWithLifecycle()
        PageBottomSheet(
            show = showShortcutSheet,
            onDismissRequest = { showShortcutSheet = false },
            title = stringResource(R.string.pin),
        ) {
            ImeDismissalFocusScope(enabled = navigator.current() == route) {
                ShortcutSettingsSheet(state, editorViewModel::dispatch)
            }
        }
    }
    if (editorViewModel != null) {
        val suggestion = editorViewModel.suggestedProfileName()
        var name by rememberSaveable(route, suggestion, showSaveDialog) { mutableStateOf(suggestion) }
        var description by rememberSaveable(route, showSaveDialog) { mutableStateOf(editorViewModel.uiState.value.profileDescription) }
        PageDialog(
            show = showSaveDialog,
            onDismissRequest = { showSaveDialog = false },
            title = stringResource(R.string.profile_save_title),
            confirm = PageDialogAction(
                text = stringResource(R.string.save),
                enabled = name.isNotBlank(),
                onClick = {
                    editorViewModel.dispatch(EditorViewAction.Save(name, description))
                    showSaveDialog = false
                },
            ),
            dismiss = PageDialogAction(stringResource(R.string.cancel), { showSaveDialog = false }),
        ) {
            ImeDismissalFocusScope(enabled = navigator.current() == route) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TextFieldWidget(
                        value = name,
                        onValueChange = { name = it },
                        title = stringResource(R.string.profile_name),
                        lineLimits = TextFieldLineLimits.SingleLine,
                        isError = name.isBlank(),
                        textFieldModifier = Modifier.clearFocusOnImeDismiss(),
                    )
                    TextFieldWidget(
                        value = description,
                        onValueChange = { description = it },
                        title = stringResource(R.string.profile_description_optional),
                        lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 2, maxHeightInLines = 4),
                        textFieldModifier = Modifier.clearFocusOnImeDismiss(),
                    )
                }
            }
        }
    }
}
