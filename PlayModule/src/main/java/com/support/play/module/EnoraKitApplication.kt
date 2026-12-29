package com.support.play.module

import android.app.Application
import androidx.annotation.Keep
import com.revenuekit.coredata.TeoNedEngine
import com.support.play.module.buildora.EnoraKitEngine

@Keep
open class EnoraKitApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        TeoNedEngine.onApplicationCreated(this)
        EnoraKitEngine.getEnoraKitBaseInstance()?.setDataHelper(this)
    }
}