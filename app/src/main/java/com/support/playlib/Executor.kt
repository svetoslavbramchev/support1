package com.support.playlib

import android.app.Application
import androidx.lifecycle.LifecycleObserver
import com.support.play.module.buildora.EnoraKitEngine

class Executor : Application(), LifecycleObserver {

    override fun onCreate() {
        super.onCreate()
        instance = this
        EnoraKitEngine.onApplicationCreated(this)
    }

    companion object {
        lateinit var instance: Executor
    }
}

