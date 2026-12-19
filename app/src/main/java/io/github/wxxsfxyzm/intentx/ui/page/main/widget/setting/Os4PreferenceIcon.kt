// SPDX-License-Identifier: GPL-3.0
// Copyright (C) 2026 IntentX contributors
package io.github.wxxsfxyzm.intentx.ui.page.main.widget.setting

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** Start action for Miuix preferences, whose slot adds no spacing before the title. */
internal fun os4PreferenceIcon(icon: ImageVector?): (@Composable () -> Unit)? = icon?.let {
    {
        Icon(
            imageVector = it,
            contentDescription = null,
            modifier = Modifier.padding(end = 16.dp).size(24.dp),
            tint = MiuixTheme.colorScheme.onBackground,
        )
    }
}
