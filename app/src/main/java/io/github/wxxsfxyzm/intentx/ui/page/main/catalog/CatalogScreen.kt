// SPDX-License-Identifier: GPL-3.0
// Copyright (C) 2026 IntentX contributors

package io.github.wxxsfxyzm.intentx.ui.page.main.catalog

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CheckableDropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import io.github.wxxsfxyzm.intentx.R
import io.github.wxxsfxyzm.intentx.data.catalog.AppIconLoader
import io.github.wxxsfxyzm.intentx.domain.catalog.ActivitySortOrder
import io.github.wxxsfxyzm.intentx.domain.catalog.ActivityStatusFilter
import io.github.wxxsfxyzm.intentx.domain.catalog.CatalogSortOrder
import io.github.wxxsfxyzm.intentx.domain.intent.IntentOperation
import io.github.wxxsfxyzm.intentx.ui.navigation.LocalNavigator
import io.github.wxxsfxyzm.intentx.ui.navigation.Route
import io.github.wxxsfxyzm.intentx.ui.page.main.widget.menu.GroupedDropdownMenuPopup
import io.github.wxxsfxyzm.intentx.ui.util.CollectUiEvents
import io.github.wxxsfxyzm.intentx.ui.util.ImeDismissalFocusScope
import io.github.wxxsfxyzm.intentx.ui.util.clearFocusOnImeDismiss
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import timber.log.Timber

@Composable
fun CatalogScreen(
    modifier: Modifier = Modifier,
    packageName: String? = null,
    contentPadding: PaddingValues = PaddingValues(),
    showSearch: Boolean = true,
) {
    val viewModel: CatalogViewModel = koinViewModel(key = packageName ?: "apps")
    val icons: AppIconLoader = koinInject()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val owner = LocalLifecycleOwner.current
    val context = LocalContext.current
    var permissionMissing by remember(context) { mutableStateOf(packageName == null && InstalledAppsPermission.isMissing(context)) }
    var permissionRequested by rememberSaveable { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        Timber.d("Installed-apps permission result: granted=%s", granted)
        permissionMissing = !granted && InstalledAppsPermission.isMissing(context)
        if (granted) viewModel.dispatch(CatalogViewAction.Reload)
    }
    val requestPermission = {
        Timber.d("Requesting OEM installed-apps permission")
        permissionRequested = true
        permissionLauncher.launch(InstalledAppsPermission.NAME)
    }
    val configuration = LocalConfiguration.current
    LaunchedEffect(viewModel, owner, packageName, configuration.locales.toLanguageTags()) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            if (packageName == null) {
                permissionMissing = InstalledAppsPermission.isMissing(context)
                Timber.d("Installed-apps permission missing=%s", permissionMissing)
                if (permissionMissing && !permissionRequested) requestPermission()
            }
            viewModel.dispatch(CatalogViewAction.StartObserving(packageName))
            try {
                awaitCancellation()
            } finally {
                viewModel.dispatch(CatalogViewAction.StopObserving)
            }
        }
    }
    val navigator = LocalNavigator.current
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    CollectUiEvents(viewModel.eventFlow) { event ->
        when (event) {
            is CatalogViewEvent.ShowMessage -> Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()

            is CatalogViewEvent.NavigateToActivities -> {
                focusManager.clearFocus(force = true)
                keyboard?.hide()
                navigator.push(Route.Activities(event.packageName, event.appLabel))
            }

            is CatalogViewEvent.NavigateToEditor -> {
                focusManager.clearFocus(force = true)
                keyboard?.hide()
                navigator.push(Route.Editor(event.packageName, event.className, event.activityLabel, operation = event.operation))
            }
        }
    }
    CatalogContent(
        state,
        viewModel::dispatch,
        modifier,
        contentPadding,
        requestInstalledAppsPermission = if (permissionMissing) requestPermission else null,
    ) { item ->
        key(item.packageName, item.lastUpdateTime, configuration.densityDpi, configuration.uiMode) {
            val bitmap by produceState<Bitmap?>(null, icons, item.packageName, item.lastUpdateTime) {
                value = icons.load(item.packageName, item.lastUpdateTime)
            }
            val icon = bitmap
            if (icon == null) {
                Box(Modifier.size(40.dp))
            } else {
                Image(icon.asImageBitmap(), null, Modifier.size(40.dp))
            }
        }
    }
}

@Composable
fun CatalogSearchField(packageName: String? = null, active: Boolean = true) {
    val viewModel: CatalogViewModel = koinViewModel(key = packageName ?: "apps")
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val route = LocalNavigator.current.current()
    val isCurrentPage = if (packageName == null) {
        route == Route.Main && active
    } else {
        route is Route.Activities && route.packageName == packageName
    }
    val textFieldState = rememberTextFieldState(state.query)
    LaunchedEffect(state.query) {
        if (textFieldState.text.toString() != state.query) {
            textFieldState.setTextAndPlaceCursorAtEnd(state.query)
        }
    }
    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }.collect { query ->
            if (query != viewModel.uiState.value.query) {
                viewModel.dispatch(CatalogViewAction.SetQuery(query))
            }
        }
    }
    val placeholderText = stringResource(
        when {
            packageName != null && state.componentTab == IntentOperation.Broadcast -> R.string.search_receivers
            packageName != null -> R.string.search_activities
            state.searchActivities -> R.string.search_apps_and_activities
            else -> R.string.search_apps
        },
    )
    ImeDismissalFocusScope(enabled = isCurrentPage) {
        CompactSearchBar(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            onSearch = { viewModel.dispatch(CatalogViewAction.SetQuery(it)) },
            textFieldState = textFieldState,
            placeholder = {
                Text(
                    text = placeholderText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            leadingIcon = { Icon(Icons.Outlined.Search, null) },
            trailingIcon = if (textFieldState.text.isNotEmpty()) {
                {
                    IconButton(onClick = { textFieldState.clearText() }) {
                        Icon(Icons.Outlined.Close, null)
                    }
                }
            } else {
                null
            },
            clearOnBack = isCurrentPage,
        )
    }
}

@Composable
private fun CompactSearchBar(
    modifier: Modifier = Modifier,
    onSearch: (String) -> Unit,
    textFieldState: TextFieldState,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = SearchBarDefaults.inputFieldShape,
    requestFocus: Boolean = false,
    onFocusRequestHandled: () -> Unit = {},
    clearOnBack: Boolean = true,
) {
    val focusManager = LocalFocusManager.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    @Suppress("NAME_SHADOWING")
    val interactionSource = interactionSource ?: remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val colors = SearchBarDefaults.inputFieldColors(
        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    )
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(requestFocus) {
        if (requestFocus) {
            delay(100.milliseconds)
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                focusRequester.requestFocus()
            }
            onFocusRequestHandled()
        }
    }

    BackHandler(enabled = clearOnBack && textFieldState.text.isNotEmpty()) {
        textFieldState.clearText()
    }

    BasicTextField(
        state = textFieldState,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .heightIn(0.dp, 45.dp)
            .clearFocusOnImeDismiss()
            .focusRequester(focusRequester),
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            color = MaterialTheme.colorScheme.onSurface,
        ),
        interactionSource = interactionSource,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = {
            onSearch(textFieldState.text.toString())
            focusManager.clearFocus()
        },
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        lineLimits = TextFieldLineLimits.SingleLine,
        decorator = TextFieldDefaults.decorator(
            state = textFieldState,
            placeholder = placeholder,
            leadingIcon = leadingIcon?.let { leading ->
                { Box(Modifier.offset(x = 4.dp)) { leading() } }
            },
            trailingIcon = trailingIcon?.let { trailing ->
                { Box(Modifier.offset(x = (-4).dp)) { trailing() } }
            },
            colors = colors,
            contentPadding = PaddingValues(),
            container = {
                val containerColor by animateColorAsState(
                    targetValue = colors.containerColor(
                        enabled = true,
                        isError = false,
                        focused = focused,
                    ),
                    animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                )
                Box(Modifier.background(containerColor, shape))
            },
            enabled = true,
            lineLimits = TextFieldLineLimits.SingleLine,
            interactionSource = interactionSource,
            outputTransformation = null,
        ),
    )
}

@Composable
fun ComponentTabs(packageName: String) {
    val viewModel: CatalogViewModel = koinViewModel(key = packageName)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PrimaryTabRow(
        selectedTabIndex = if (state.componentTab == IntentOperation.Activity) 0 else 1,
        containerColor = Color.Transparent,
    ) {
        Tab(
            selected = state.componentTab == IntentOperation.Activity,
            onClick = { viewModel.dispatch(CatalogViewAction.SetComponentTab(IntentOperation.Activity)) },
            text = { Text(stringResource(R.string.operation_activity)) },
            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Tab(
            selected = state.componentTab == IntentOperation.Broadcast,
            onClick = { viewModel.dispatch(CatalogViewAction.SetComponentTab(IntentOperation.Broadcast)) },
            text = { Text(stringResource(R.string.operation_broadcast)) },
            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun CatalogActionMenu() {
    val viewModel: CatalogViewModel = koinViewModel(key = "apps")
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Outlined.MoreVert, stringResource(R.string.catalog_options))
        }
        GroupedDropdownMenuPopup(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            groupSizes = listOf(3, 4, 1),
            keepOpenOnItemClick = true,
            popupProperties = PopupProperties(focusable = false),
            itemContent = { group, index, shapes, _ ->
                val order = CatalogSortOrder.entries.getOrNull(index)
                val checked = when (group) {
                    0 -> {
                        state.sortOrder == order
                    }

                    1 -> {
                        when (index) {
                            0 -> state.reverseOrder
                            1 -> state.showSystem
                            2 -> !state.showPackageName
                            else -> state.hideOverlays
                        }
                    }

                    else -> {
                        state.searchActivities
                    }
                }
                val label = when (group) {
                    0 -> {
                        when (order) {
                            CatalogSortOrder.Label -> R.string.sort_by_label
                            CatalogSortOrder.PackageName -> R.string.sort_by_package_name
                            CatalogSortOrder.FirstInstallTime -> R.string.sort_by_install_time
                            null -> error("Invalid catalog sort option")
                        }
                    }

                    1 -> {
                        when (index) {
                            0 -> if (state.sortOrder == CatalogSortOrder.FirstInstallTime) {
                                R.string.sort_oldest_first
                            } else {
                                R.string.sort_z_to_a
                            }

                            1 -> R.string.system_apps

                            2 -> R.string.catalog_hide_package_name

                            else -> R.string.catalog_hide_overlays
                        }
                    }

                    else -> {
                        R.string.catalog_search_activities
                    }
                }
                CheckableDropdownMenuItem(
                    shapes = shapes,
                    checked = checked,
                    onCheckedChange = { enabled ->
                        when (group) {
                            0 -> {
                                viewModel.dispatch(CatalogViewAction.SetSortOrder(checkNotNull(order)))
                                expanded = false
                            }

                            1 -> {
                                when (index) {
                                    0 -> viewModel.dispatch(CatalogViewAction.SetReverseOrder(enabled))
                                    1 -> viewModel.dispatch(CatalogViewAction.SetShowSystem(enabled))
                                    2 -> viewModel.dispatch(CatalogViewAction.SetShowPackageName(!enabled))
                                    else -> viewModel.dispatch(CatalogViewAction.SetHideOverlays(enabled))
                                }
                            }

                            else -> {
                                viewModel.dispatch(CatalogViewAction.SetSearchActivities(enabled))
                            }
                        }
                    },
                    text = { Text(stringResource(label)) },
                    trailingContent = if (checked) ({ Icon(Icons.Filled.Check, null) }) else null,
                )
            },
        )
    }
}

@Composable
fun ActivityActionMenu(packageName: String) {
    val viewModel: CatalogViewModel = koinViewModel(key = packageName)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Outlined.MoreVert, stringResource(R.string.catalog_options))
        }
        GroupedDropdownMenuPopup(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            groupSizes = listOf(2, 3, 3),
            keepOpenOnItemClick = true,
            popupProperties = PopupProperties(focusable = false),
            itemContent = { group, index, shapes, _ ->
                val statusFilter = ActivityStatusFilter.entries.getOrNull(index)
                val checked = when (group) {
                    0 -> state.activitySortOrder == ActivitySortOrder.entries[index]
                    1 -> state.activityExportedFilter == statusFilter
                    else -> state.activityEnabledFilter == statusFilter
                }
                val label = when (group) {
                    0 -> if (index == 0) R.string.activity_sort_by_label else R.string.activity_sort_by_name

                    1 -> when (index) {
                        0 -> R.string.activity_filter_all_exported
                        1 -> R.string.activity_filter_exported
                        else -> R.string.activity_filter_not_exported
                    }

                    else -> when (index) {
                        0 -> R.string.activity_filter_all_enabled
                        1 -> R.string.activity_filter_enabled
                        else -> R.string.activity_filter_disabled
                    }
                }
                CheckableDropdownMenuItem(
                    shapes = shapes,
                    checked = checked,
                    onCheckedChange = {
                        when (group) {
                            0 -> {
                                viewModel.dispatch(CatalogViewAction.SetActivitySortOrder(ActivitySortOrder.entries[index]))
                                expanded = false
                            }

                            1 -> viewModel.dispatch(CatalogViewAction.SetActivityExportedFilter(checkNotNull(statusFilter)))

                            else -> viewModel.dispatch(CatalogViewAction.SetActivityEnabledFilter(checkNotNull(statusFilter)))
                        }
                    },
                    text = { Text(stringResource(label)) },
                    trailingContent = if (checked) ({ Icon(Icons.Filled.Check, null) }) else null,
                )
            },
        )
    }
}
