// SPDX-License-Identifier: GPL-3.0
// Copyright (C) 2026 IntentX contributors

package io.github.wxxsfxyzm.intentx.executor.connection

import io.github.wxxsfxyzm.app_process.AppProcess
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import org.junit.Assert.assertEquals
import org.junit.Test

class AppProcessCleanupTest {
    @Test
    fun closingBeforeBinderConnectsReleasesLauncherPipesBeforeDestroy() {
        val events = mutableListOf<String>()
        val session = object : AppProcess.Root() {
            override fun newProcess(params: AppProcess.ProcessParams): Process = Launcher(events)
        }
        session.start("test.apk", "TestEntry", emptyList())
        session.close()
        session.close()

        assertEquals(listOf("stdin", "stdout", "stderr", "destroy"), events)
    }

    private class Launcher(private val events: MutableList<String>) : Process() {
        override fun getOutputStream() = object : ByteArrayOutputStream() {
            override fun close() {
                events += "stdin"
            }
        }

        private fun pipe(name: String) = object : ByteArrayInputStream(byteArrayOf()) {
            override fun close() {
                events += name
            }
        }

        override fun getInputStream() = pipe("stdout")
        override fun getErrorStream() = pipe("stderr")
        override fun waitFor(): Int = error("Unexpected wait")
        override fun exitValue(): Int = throw IllegalThreadStateException()
        override fun destroy() {
            events += "destroy"
        }
    }
}
