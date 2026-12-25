package com.support.playlib.manager


import android.util.Log
import androidx.fragment.app.Fragment
import androidx.lifecycle.ProcessLifecycleOwner
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.presentation.earning.enums.SessionType
import com.support.playlib.BuildConfig
import com.support.playlib.Controller
import com.support.playlib.R
import com.support.playlib.persistentcache.LocaleHelper
import com.support.playlib.netcore.model.Language

object SessionLibInitializer {

    private var wasInitialized: Boolean = false
    private var sessionLibHomeFragment: Fragment? = null
    fun init(
        dontShowConsent: Boolean = false,
        onSetupCompleted: (() -> Unit)? = null,
        onSetupFailure: (() -> Unit)? = null
    ) {
        val langCode = LocaleHelper.getLanguage().locale
        val langName = LocaleHelper.getLanguage().name
        SessionLibManager.initializeSessionLib(
            lifecycleOwner = ProcessLifecycleOwner.get(),
            application = Controller.instance,
            applicationId = BuildConfig.APPLICATION_ID,
            versionName = BuildConfig.VERSION_NAME,
            versionCode = BuildConfig.VERSION_CODE.toString(),
            appName = Controller.instance.getString(R.string.session_lib_app_name),
            appPrefix = BuildConfig.APP_PREFIX,
            languageCode = langCode,
            languageName = langName,
            needToEnableLogs = true,
            needToEnableMonetizationLogs = true,
            shouldShowNativeAds = true,
            shouldShowTestNativeAds = true,
            isAppInXPMode = true,
            sessionType = SessionType.NORMAL_WITH_NIGHT,
            hasChestReward = true,
            shouldShowAdsBeforeSession = true,
            isAppSingleActivityArchitecture = true,
            shouldInitDefaultMonetization = true,
            shouldCheckOverlayPermissionNonEarningMode = false,
            shouldMandatoryOverlayPermissionNonEarningMode = false,
            tamagotchiModeHappinessTime = 60,
            tamagotchiModeUnHappinessTime = 30,
            shouldShowConsentForTest = false,
            dontShowConsent = dontShowConsent,
            shouldCheckTimeValidationInNightSession = false,
            appRestartDuration = 15L,
            onSuccessCallback = {
                wasInitialized = true
                onSetupCompleted?.invoke()
            },
            onFailureCallback = {
                wasInitialized = false
                onSetupFailure?.invoke()
            }
        )
    }

    fun setFragment(fragment: Fragment) {
        sessionLibHomeFragment = fragment
    }

    fun getFragment(): Fragment? {
        return sessionLibHomeFragment
    }

    fun onConfigurationChange(newConfig: Language) {
        wasInitialized = false
        Log.e("AppConfig", "Changed")
        val langCode = newConfig.locale
        val langName = newConfig.name
        SessionLibManager.updateSessionLibLocal(
            languageCode = langCode,
            languageName = langName,
            null
        )
    }

    fun wasLibInitialized(): Boolean {
        return wasInitialized
    }
}