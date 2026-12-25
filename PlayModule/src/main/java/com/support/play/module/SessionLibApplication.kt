package com.support.play.module

import android.app.Application
import androidx.annotation.Keep
import com.support.play.module.buildora.SessionLibManager
import com.monetizationlib.data.Monetization

@Keep
open class SessionLibApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Monetization.onApplicationCreated(this)
        SessionLibManager.getSessionLibBaseInstance()?.setDataHelper(this)
    }
}