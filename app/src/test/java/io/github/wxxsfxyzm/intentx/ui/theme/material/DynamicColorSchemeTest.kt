// SPDX-License-Identifier: GPL-3.0
// Copyright (C) 2026 IntentX contributors

package io.github.wxxsfxyzm.intentx.ui.theme.material

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class DynamicColorSchemeTest {
    @Test
    fun startupPaletteGeneratesLightAndDarkSurfaces() {
        val light = dynamicColorScheme(Color.Blue, isDark = false)
        val dark = dynamicColorScheme(Color.Blue, isDark = true)
        assertTrue(light.surface.luminance() > dark.surface.luminance())
    }
}
