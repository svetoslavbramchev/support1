package com.support.play.module.presentation.revenue.controller

import com.support.play.module.presentation.revenue.state.EnoraKitPlayUiState
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

internal class EnoraKitPlayFlowController {
    // Private MutableSharedFlow, only this class can emit values to it.
    private val _mySharedFlow = MutableSharedFlow<EnoraKitPlayUiState>(
        replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    // Public read-only SharedFlow, which allows collection but not emission.
    val mySharedFlow: SharedFlow<EnoraKitPlayUiState> = _mySharedFlow

    // Only this class can emit values to the flow
    suspend fun emitValue(value: EnoraKitPlayUiState) {
        _mySharedFlow.emit(value)
    }
}
