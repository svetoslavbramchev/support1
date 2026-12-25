package com.support.play.module.foundation.extension

import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

internal object SessionLibThrottle {
    fun <T> throttleLatest(
        intervalMs: Long = 300L,
        coroutineScope: CoroutineScope,
        destinationFunction: (T) -> Unit,
    ): (T) -> Unit {
        var throttleJob: Job? = null
        var latestParam: T
        return { param: T ->
            latestParam = param
            if (throttleJob?.isCompleted != false) {
                throttleJob = coroutineScope.launch {
                    delay(intervalMs)
                    latestParam.let(destinationFunction)
                }
            }
        }
    }

    fun <T> throttleFirst(
        skipMs: Long = 300L,
        coroutineScope: CoroutineScope,
        destinationFunction: (T) -> Unit,
    ): (T) -> Unit {
        var throttleJob: Job? = null
        return { param: T ->
            if (throttleJob?.isCompleted != false) {
                throttleJob = coroutineScope.launch {
                    destinationFunction(param)
                    delay(skipMs)
                }
            }
        }
    }

    fun debounce(
        delayMs: Long = 500L,
        coroutineContext: CoroutineContext,
        action: () -> Unit,
    ): Job {
        val debounceJob: Job?
        debounceJob = CoroutineScope(coroutineContext).launch {
            action()
            delay(delayMs)
        }
        return debounceJob
    }

    fun debounceMultiClick(
        delayMs: Long = 500L,
        coroutineContext: CoroutineContext,
        action: () -> Unit,
    ) {
        var lastClickTime = 0L
        val currentTime = SystemClock.elapsedRealtime()
        if (currentTime - lastClickTime >= delayMs) {
            lastClickTime = currentTime
            action()
        }
    }

    fun <T> debounce(
        delayMillis: Long = 300L,
        scope: CoroutineScope,
        action: (T) -> Unit
    ): (T) -> Unit {
        var debounceJob: Job? = null
        return { param: T ->
            if (debounceJob == null) {
                debounceJob = scope.launch {
                    action(param)
                    delay(delayMillis)
                    debounceJob = null
                }
            }
        }
    }

    private var lastExecutionTime: Long = 0

    fun runThrottle(interval: Long = 600L, action: () -> Unit) {
        val currentTime = SystemClock.elapsedRealtime()
        if (currentTime - lastExecutionTime > interval) {
            lastExecutionTime = currentTime
            action()
        }
    }
}