package com.support.play.module.presentation.earning.controller

import com.support.play.module.presentation.earning.state.SessionLibGameUiState
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

internal class SessionLibGameFlowController {
    // Private MutableSharedFlow, only this class can emit values to it.
    private val _mySharedFlow = MutableSharedFlow<SessionLibGameUiState>(
        replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    // Public read-only SharedFlow, which allows collection but not emission.
    val mySharedFlow: SharedFlow<SessionLibGameUiState> = _mySharedFlow

    // Only this class can emit values to the flow
    suspend fun emitValue(value: SessionLibGameUiState) {
        _mySharedFlow.emit(value)
    }
}
