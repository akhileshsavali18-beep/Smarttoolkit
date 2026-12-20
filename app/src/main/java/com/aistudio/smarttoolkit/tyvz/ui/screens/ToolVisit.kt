package com.aistudio.smarttoolkit.tyvz.ui.screens

import androidx.compose.runtime.*

// Owned by one navigation to a tool. Old save callbacks cannot trigger ads on Home.
internal class ToolVisit(private val takeBreak: () -> Unit) {
    private var ended = false
    private var consumed = false
    var hasResult = false

    fun saved() {
        if (ended || consumed) return
        consumed = true
        takeBreak()
    }

    fun leave() {
        if (ended) return
        ended = true
        if (!consumed && hasResult) takeBreak()
    }
}

internal val LocalVisit = staticCompositionLocalOf { ToolVisit {} }

// Ignore prefilled examples and timers. Only committed changes to user inputs count.
@Composable
internal fun TrackResult(valid: Boolean, vararg inputs: Any?) {
    val visit = LocalVisit.current
    val initial = remember(visit) { inputs.toList() }
    SideEffect { visit.hasResult = valid && initial != inputs.toList() }
}
