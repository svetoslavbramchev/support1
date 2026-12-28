package com.support.play.module

import android.app.Application
import androidx.annotation.Keep
import com.support.play.module.buildora.EnoraKitEngine
import com.monetizationlib.data.Monetization

@Keep
open class EnoraKitApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Monetization.onApplicationCreated(this)
        EnoraKitEngine.getEnoraKitBaseInstance()?.setDataHelper(this)
    }
}