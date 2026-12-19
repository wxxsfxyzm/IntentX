// SPDX-License-Identifier: GPL-3.0
// Copyright (C) 2026 IntentX contributors

package io.github.wxxsfxyzm.intentx.ui.page.main

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.wxxsfxyzm.intentx.R
import io.github.wxxsfxyzm.intentx.domain.intent.IntentOperation
import io.github.wxxsfxyzm.intentx.ui.theme.InstallerTheme
import top.yukonga.miuix.kmp.glass.GlassTabRow
import top.yukonga.miuix.kmp.material.GlassDefaults

@Composable
internal fun Os4OperationTabs(operation: IntentOperation, onSelect: (IntentOperation) -> Unit) {
    GlassTabRow(
        tabs = listOf(stringResource(R.string.operation_activity), stringResource(R.string.operation_broadcast)),
        selectedIndex = if (operation == IntentOperation.Activity) 0 else 1,
        onSelect = { onSelect(if (it == 0) IntentOperation.Activity else IntentOperation.Broadcast) },
        backdrop = null,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        style = GlassDefaults.style(InstallerTheme.isDark),
    )
}
