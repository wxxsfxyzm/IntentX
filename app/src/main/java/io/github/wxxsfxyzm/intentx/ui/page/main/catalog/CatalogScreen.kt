// SPDX-License-Identifier: GPL-3.0
// Copyright (C) 2026 IntentX contributors

package io.github.wxxsfxyzm.intentx.ui.page.main.catalog

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.CheckableDropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.github.wxxsfxyzm.intentx.R
import io.github.wxxsfxyzm.intentx.data.catalog.AppIconLoader
import io.github.wxxsfxyzm.intentx.domain.catalog.ActivitySortOrder
import io.github.wxxsfxyzm.intentx.domain.catalog.ActivityStatusFilter
import io.github.wxxsfxyzm.intentx.domain.catalog.CatalogSortOrder
import io.github.wxxsfxyzm.intentx.domain.intent.IntentOperation
import io.github.wxxsfxyzm.intentx.ui.icons.AppIcons
import io.github.wxxsfxyzm.intentx.ui.navigation.LocalNavigator
import io.github.wxxsfxyzm.intentx.ui.navigation.Route
import io.github.wxxsfxyzm.intentx.ui.page.main.Os4OperationTabs
import io.github.wxxsfxyzm.intentx.ui.page.main.PageOptionsMenu
import io.github.wxxsfxyzm.intentx.ui.theme.InstallerTheme
import io.github.wxxsfxyzm.intentx.ui.util.CollectUiEvents
import io.github.wxxsfxyzm.intentx.ui.util.ImeDismissalFocusScope
import kotlinx.coroutines.awaitCancellation
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import timber.log.Timber
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.glass.GlassSearchOverlayDefaults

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
    val query = remember(viewModel) { TextFieldState(state.query) }
    LaunchedEffect(viewModel, query) {
        snapshotFlow { query.text.toString() }.collect { text ->
            if (text != viewModel.uiState.value.query) {
                viewModel.dispatch(CatalogViewAction.SetQuery(text))
            }
        }
    }
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = isCurrentPage && query.text.isNotEmpty(),
        onBackCompleted = { query.clearText() },
    )
    ImeDismissalFocusScope(enabled = isCurrentPage) {
        CompactSearchBar(
            state = query,
            placeholder = stringResource(
                when {
                    packageName != null && state.componentTab == IntentOperation.Broadcast -> R.string.search_receivers
                    packageName != null -> R.string.search_activities
                    state.searchActivities -> R.string.search_apps_and_activities
                    else -> R.string.search_apps
                },
            ),
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (InstallerTheme.useMiuix) {
                        // Align with the glass header's buttons, as in the Miuix search overlay.
                        Modifier
                            .padding(horizontal = GlassSearchOverlayDefaults.HorizontalPadding)
                            .padding(top = 6.dp, bottom = 8.dp)
                    } else {
                        Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    },
                ),
        )
    }
}

@Composable
fun ComponentTabs(packageName: String) {
    val viewModel: CatalogViewModel = koinViewModel(key = packageName)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    if (InstallerTheme.useMiuix) {
        Os4OperationTabs(state.componentTab) { viewModel.dispatch(CatalogViewAction.SetComponentTab(it)) }
        return
    }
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
    val sortLabels = CatalogSortOrder.entries.map { order ->
        stringResource(
            when (order) {
                CatalogSortOrder.Label -> R.string.sort_by_label
                CatalogSortOrder.PackageName -> R.string.sort_by_package_name
                CatalogSortOrder.FirstInstallTime -> R.string.sort_by_install_time
            },
        )
    }
    val reverseLabel = stringResource(
        if (state.sortOrder == CatalogSortOrder.FirstInstallTime) R.string.sort_oldest_first else R.string.sort_z_to_a,
    )
    val systemLabel = stringResource(R.string.system_apps)
    val hidePackageLabel = stringResource(R.string.catalog_hide_package_name)
    val hideOverlaysLabel = stringResource(R.string.catalog_hide_overlays)
    val searchActivitiesLabel = stringResource(R.string.catalog_search_activities)
    PageOptionsMenu(AppIcons.More, stringResource(R.string.catalog_options)) { dismiss ->
        listOf(
            DropdownEntry(
                CatalogSortOrder.entries.mapIndexed { index, order ->
                    DropdownItem(text = sortLabels[index], selected = state.sortOrder == order, onClick = {
                        viewModel.dispatch(CatalogViewAction.SetSortOrder(order))
                        dismiss()
                    })
                },
            ),
            DropdownEntry(
                listOf(
                    DropdownItem(reverseLabel, selected = state.reverseOrder, onClick = {
                        viewModel.dispatch(CatalogViewAction.SetReverseOrder(!state.reverseOrder))
                    }),
                    DropdownItem(systemLabel, selected = state.showSystem, onClick = {
                        viewModel.dispatch(CatalogViewAction.SetShowSystem(!state.showSystem))
                    }),
                    DropdownItem(hidePackageLabel, selected = !state.showPackageName, onClick = {
                        viewModel.dispatch(CatalogViewAction.SetShowPackageName(!state.showPackageName))
                    }),
                    DropdownItem(hideOverlaysLabel, selected = state.hideOverlays, onClick = {
                        viewModel.dispatch(CatalogViewAction.SetHideOverlays(!state.hideOverlays))
                    }),
                ),
            ),
            DropdownEntry(
                listOf(
                    DropdownItem(searchActivitiesLabel, selected = state.searchActivities, onClick = {
                        viewModel.dispatch(CatalogViewAction.SetSearchActivities(!state.searchActivities))
                    }),
                ),
            ),
        )
    }
}

@Composable
fun ActivityActionMenu(packageName: String) {
    val viewModel: CatalogViewModel = koinViewModel(key = packageName)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val sortLabels = listOf(stringResource(R.string.activity_sort_by_label), stringResource(R.string.activity_sort_by_name))
    val exportedLabels = listOf(
        stringResource(R.string.activity_filter_all_exported),
        stringResource(R.string.activity_filter_exported),
        stringResource(R.string.activity_filter_not_exported),
    )
    val enabledLabels = listOf(
        stringResource(R.string.activity_filter_all_enabled),
        stringResource(R.string.activity_filter_enabled),
        stringResource(R.string.activity_filter_disabled),
    )
    PageOptionsMenu(AppIcons.More, stringResource(R.string.catalog_options)) { dismiss ->
        listOf(
            DropdownEntry(
                ActivitySortOrder.entries.mapIndexed { index, order ->
                    DropdownItem(sortLabels[index], selected = state.activitySortOrder == order, onClick = {
                        viewModel.dispatch(CatalogViewAction.SetActivitySortOrder(order))
                        dismiss()
                    })
                },
            ),
            DropdownEntry(
                ActivityStatusFilter.entries.mapIndexed { index, filter ->
                    DropdownItem(exportedLabels[index], selected = state.activityExportedFilter == filter, onClick = {
                        viewModel.dispatch(CatalogViewAction.SetActivityExportedFilter(filter))
                    })
                },
            ),
            DropdownEntry(
                ActivityStatusFilter.entries.mapIndexed { index, filter ->
                    DropdownItem(enabledLabels[index], selected = state.activityEnabledFilter == filter, onClick = {
                        viewModel.dispatch(CatalogViewAction.SetActivityEnabledFilter(filter))
                    })
                },
            ),
        )
    }
}
