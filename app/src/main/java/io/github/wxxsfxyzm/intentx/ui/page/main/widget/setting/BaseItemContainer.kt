// SPDX-License-Identifier: GPL-3.0
// Copyright (C) 2026 IntentX contributors
package io.github.wxxsfxyzm.intentx.ui.page.main.widget.setting

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.wxxsfxyzm.intentx.ui.theme.InstallerTheme
import io.github.wxxsfxyzm.intentx.ui.theme.os4GroupColor

@Composable
fun BaseItemContainer(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    // Read the dynamic shape from the SegmentedColumn environment
    val baseShape = LocalSegmentedItemShape.current
    val backgroundColor = if (InstallerTheme.useMiuix) os4GroupColor() else MaterialTheme.colorScheme.surfaceBright

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = backgroundColor,
        shape = baseShape,
    ) {
        // Container to keep children aligned and respect the shape
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}
