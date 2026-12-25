package com.support.play.module.toolkit

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry

internal class SessionLibCustomLifecycleDispatcher(provider: LifecycleOwner) {

    private val registry: LifecycleRegistry = LifecycleRegistry(provider)
    private val handler: Handler = Handler(Looper.getMainLooper())
    private var lastDispatchRunnable: DispatchRunnable? = null

    private fun postDispatchRunnable(event: Lifecycle.Event) {
        lastDispatchRunnable?.run()
        lastDispatchRunnable = DispatchRunnable(registry, event)
        handler.postAtFrontOfQueue(lastDispatchRunnable!!)
    }

    /**
     * Must be a first call in [Service.onCreate] method, even before super.onCreate call.
     */
    open fun onPreSuperOnCreate() {
        postDispatchRunnable(Lifecycle.Event.ON_CREATE)
    }

    /**
     * Must be a first call in [Service.onBind] method, even before super.onBind
     * call.
     */
    open fun onPreSuperOnBind() {
        postDispatchRunnable(Lifecycle.Event.ON_START)
    }

    /**
     * Must be a first call in [Service.onResume] or
     * [Service.onStartCommand] methods, even before
     * a corresponding super call.
     */
    open fun onPreSuperOnResume() {
        postDispatchRunnable(Lifecycle.Event.ON_RESUME)
    }

    open fun onPreSuperOnPause() {
        postDispatchRunnable(Lifecycle.Event.ON_PAUSE)
    }

    open fun onPreSuperOnStop() {
        postDispatchRunnable(Lifecycle.Event.ON_STOP)
    }

    /**
     * Must be a first call in [Service.onDestroy] method, even before super.OnDestroy
     * call.
     */
    open fun onPreSuperOnDestroy() {
        postDispatchRunnable(Lifecycle.Event.ON_STOP)
        postDispatchRunnable(Lifecycle.Event.ON_DESTROY)
    }

    /**
     * [Lifecycle] for the given [LifecycleOwner]
     */
    open val lifecycle: Lifecycle
        get() = registry

    internal class DispatchRunnable(
        private val registry: LifecycleRegistry,
        val event: Lifecycle.Event
    ) : Runnable {
        private var wasExecuted = false

        override fun run() {
            if (!wasExecuted) {
                registry.handleLifecycleEvent(event)
                wasExecuted = true
            }
        }
    }
}