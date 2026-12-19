// SPDX-License-Identifier: GPL-3.0
// Copyright (C) 2026 IntentX contributors
// Glass header adapted from InstallerX-Revived, Copyright (C) 2026 InstallerX Revived contributors.

package io.github.wxxsfxyzm.intentx.ui.page.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.wxxsfxyzm.intentx.R
import io.github.wxxsfxyzm.intentx.ui.icons.AppIcons
import io.github.wxxsfxyzm.intentx.ui.page.main.widget.setting.ExpressiveBackButton
import io.github.wxxsfxyzm.intentx.ui.theme.InstallerTheme
import io.github.wxxsfxyzm.intentx.ui.theme.LocalWindowLayoutInfo
import io.github.wxxsfxyzm.intentx.ui.theme.getMaterial3AppBarColor
import io.github.wxxsfxyzm.intentx.ui.theme.installerMaterial3BlurEffect
import io.github.wxxsfxyzm.intentx.ui.theme.rememberMaterial3BlurBackdrop
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.ScrollBehavior
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun IntentXPageScaffold(
    title: String,
    useBlur: Boolean,
    modifier: Modifier = Modifier,
    outerPadding: PaddingValues? = null,
    onBack: (() -> Unit)? = null,
    onCreate: (() -> Unit)? = null,
    createContentDescription: Int = R.string.new_intent,
    topBarContent: (@Composable () -> Unit)? = null,
    actions: (@Composable () -> Unit)? = null,
    floatingActionButton: (@Composable () -> Unit)? = null,
    content: @Composable (Modifier, PaddingValues) -> Unit,
) {
    val backdrop = rememberMaterial3BlurBackdrop(useBlur)
    val glassScroll = if (InstallerTheme.useMiuix) MiuixScrollBehavior() else null
    val materialScroll = if (glassScroll == null) TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState()) else null
    val connection = glassScroll?.nestedScrollConnection ?: checkNotNull(materialScroll).nestedScrollConnection
    val overlayHost = remember(backdrop) { PageOverlayHost(backdrop) }
    // Glass menus must share the page's root box with their anchors; they draw above the top bar.
    Box(modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalPageOverlayHost provides overlayHost) {
            PageScaffoldBody(
                title = title,
                backdrop = backdrop,
                glassScroll = glassScroll,
                materialScroll = materialScroll,
                connection = connection,
                outerPadding = outerPadding,
                onBack = onBack,
                onCreate = onCreate,
                createContentDescription = createContentDescription,
                topBarContent = topBarContent,
                actions = actions,
                floatingActionButton = floatingActionButton,
                content = content,
            )
        }
        overlayHost.overlays.values.forEach { overlay -> overlay() }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PageScaffoldBody(
    title: String,
    backdrop: LayerBackdrop?,
    glassScroll: ScrollBehavior?,
    materialScroll: TopAppBarScrollBehavior?,
    connection: NestedScrollConnection,
    outerPadding: PaddingValues?,
    onBack: (() -> Unit)?,
    onCreate: (() -> Unit)?,
    createContentDescription: Int,
    topBarContent: (@Composable () -> Unit)?,
    actions: (@Composable () -> Unit)?,
    floatingActionButton: (@Composable () -> Unit)?,
    content: @Composable (Modifier, PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize().nestedScroll(connection),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        topBar = {
            if (glassScroll != null) {
                // Buttons gain their floating material once content moves under the bar.
                val contentScrolled by remember(glassScroll) {
                    derivedStateOf { glassScroll.state.contentOffset < -1f }
                }
                GlassTopAppBar(
                    title = title,
                    isContentScrolled = contentScrolled,
                    expandable = !LocalWindowLayoutInfo.current.showNavigationRail,
                    progressiveBlur = backdrop != null,
                    backdrop = backdrop,
                    style = GlassDefaults.style(InstallerTheme.isDark),
                    scrollBehavior = glassScroll,
                    navigationIcon = {
                        if (onBack != null) {
                            GlassIconButton(onClick = onBack) {
                                Icon(
                                    imageVector = AppIcons.ArrowBack,
                                    contentDescription = stringResource(R.string.back),
                                    modifier = Modifier.size(24.dp),
                                    tint = MiuixTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    },
                    actions = {
                        if (actions != null) {
                            // Miuix example spaces glass top-bar actions 8dp apart.
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                actions()
                            }
                        }
                    },
                    bottomContent = {
                        val header = remember(backdrop, glassScroll) {
                            GlassHeaderState(backdrop) { glassScroll.state.contentOffset < -1f }
                        }
                        // The glass bar stacks bottom content in a Box; keep search and tabs in a column.
                        CompositionLocalProvider(LocalGlassHeaderState provides header) {
                            Column { topBarContent?.invoke() }
                        }
                    },
                )
            } else {
                Column(
                    modifier = Modifier
                        .installerMaterial3BlurEffect(backdrop)
                        .background(backdrop.getMaterial3AppBarColor()),
                ) {
                    LargeFlexibleTopAppBar(
                        windowInsets = if (onBack != null) {
                            TopAppBarDefaults.windowInsets.add(WindowInsets(left = 12.dp))
                        } else {
                            TopAppBarDefaults.windowInsets
                        },
                        title = { Text(title, modifier = if (onBack != null) Modifier else Modifier.padding(start = 12.dp)) },
                        navigationIcon = {
                            if (onBack != null) {
                                Row {
                                    ExpressiveBackButton(onClick = onBack)
                                    Spacer(Modifier.size(16.dp))
                                }
                            }
                        },
                        actions = { actions?.invoke() },
                        scrollBehavior = materialScroll,
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = backdrop.getMaterial3AppBarColor(),
                            titleContentColor = MaterialTheme.colorScheme.onBackground,
                            scrolledContainerColor = backdrop.getMaterial3AppBarColor(),
                        ),
                    )
                    topBarContent?.invoke()
                }
            }
        },
        floatingActionButton = {
            if (floatingActionButton != null) {
                floatingActionButton()
            } else if (onCreate != null) {
                PageFloatingActionButton(
                    icon = AppIcons.Add,
                    text = stringResource(createContentDescription),
                    onClick = onCreate,
                    modifier = Modifier.padding(outerPadding ?: PaddingValues()),
                )
            }
        },
    ) { padding ->
        val insets = if (outerPadding != null) padding + outerPadding else padding
        val page = Modifier.fillMaxSize().then(backdrop?.let { Modifier.layerBackdrop(it) } ?: Modifier)
        content(if (outerPadding != null) page.consumeWindowInsets(insets) else page, insets)
    }
}

/** Lets top-bar content such as the search pill sample the page and react to content scrolling under it. */
internal class GlassHeaderState(val backdrop: LayerBackdrop?, val contentScrolled: () -> Boolean)

internal val LocalGlassHeaderState = staticCompositionLocalOf<GlassHeaderState?> { null }
