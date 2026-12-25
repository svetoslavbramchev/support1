package com.support.playlib

import android.app.Application
import androidx.lifecycle.LifecycleObserver
import com.support.play.module.buildora.SessionLibManager

class Controller : Application(), LifecycleObserver {

    override fun onCreate() {
        super.onCreate()
        instance = this
        SessionLibManager.onApplicationCreated(this)
    }

    companion object {
        lateinit var instance: Controller
    }
}

