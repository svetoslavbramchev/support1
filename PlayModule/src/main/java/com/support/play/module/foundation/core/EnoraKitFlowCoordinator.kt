@file:Suppress("FunctionName")

package com.support.play.module.foundation.core

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.UNLIMITED
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.SharingStarted.Companion.Lazily
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.flow.stateIn

internal interface EnoraKitFlowCoordinator<STATE, EVENT> : StateFlow<STATE> {
    fun handleEvent(event: EVENT)
}

internal fun <STATE, EVENT> ViewModel.StateReducerFlow(
    initialState: STATE,
    reduceState: (STATE, EVENT) -> STATE,
): EnoraKitFlowCoordinator<STATE, EVENT> = StateReducerFlow(initialState, reduceState, viewModelScope)

internal fun <STATE, EVENT> StateReducerFlow(
    initialState: STATE,
    reduceState: (STATE, EVENT) -> STATE,
    scope: CoroutineScope,
): EnoraKitFlowCoordinator<STATE, EVENT> = StateReducerFlowImpl(initialState, reduceState, scope)

private class StateReducerFlowImpl<STATE, EVENT>(
    initialState: STATE,
    reduceState: (STATE, EVENT) -> STATE,
    scope: CoroutineScope,
) : EnoraKitFlowCoordinator<STATE, EVENT> {

    private val events = Channel<EVENT>(UNLIMITED)

    private val stateFlow = events
        .receiveAsFlow()
        .runningFold(initialState, reduceState)
        .stateIn(scope, Lazily, initialState)

    override val replayCache get() = stateFlow.replayCache

    override val value get() = stateFlow.value

    override suspend fun collect(collector: FlowCollector<STATE>): Nothing {
        stateFlow.collect(collector)
    }

    override fun handleEvent(event: EVENT) {
        val delivered = events.trySend(event).isSuccess
        if (!delivered) {
            error("Missed event $event! You are doing something wrong during state transformation.")
        }
    }
}
