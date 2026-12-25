package com.support.play.module.buildora

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import android.view.ViewGroup
import androidx.annotation.Keep
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.LifecycleOwner
import com.support.play.module.persistentcache.SessionLibLocalCache
import com.support.play.module.persistentcache.SessionLibSharedPrefConstant.REQUEST_DOUBLE_REVENUE
import com.support.play.module.persistentcache.SessionLibSharedPrefConstant.REQUEST_KEY
import com.support.play.module.foundation.base.AdRequestType
import com.support.play.module.foundation.base.RewardAdsListener
import com.support.play.module.foundation.model.SessionLibUserInfo
import com.support.play.module.presentation.character.model.SessionLibCharacter
import com.support.play.module.presentation.doublerevenue.model.DoubleRewardTaskType
import com.support.play.module.presentation.doublerevenue.model.SessionLibDoubleRewardActionType
import com.support.play.module.presentation.earning.enums.SessionType
import com.support.play.module.presentation.earning.service.SessionLibFloatingViewState
import com.support.play.module.presentation.earning.state.SessionLibFloatingState
import com.support.play.module.presentation.earning.state.SessionLibUiState
import com.support.play.module.presentation.nightsession.model.SessionLibNightSessionConfig
import com.monetizationlib.data.Monetization
import com.monetizationlib.data.Observer
import com.monetizationlib.data.SystemUtils
import com.monetizationlib.data.ads.AdProvider
import com.monetizationlib.data.ads.RewardedVideosListener
import com.monetizationlib.data.base.model.entities.RewardLimitationDataConfig
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import java.lang.ref.WeakReference

@Keep
object SessionLibManager {
    internal var baseAppUserInfo: SessionLibUserInfo? = null
    internal var baseAppPackageName: String = ""
    internal var baseAppVersionName: String = ""
    internal var baseAppVersionCode: String = ""
    internal var baseAppLanguageCode: String = "English"
    internal var baseAppLanguageName: String = ""
    internal var baseAppName: String = ""
    internal var baseAppPrefix: String = ""
    internal var baseAppAppRestartDuration: Long = 60L
    internal var baseAppNextSyncTime: Long = 30L
    internal var baseAppIsXPMode: Boolean = false
    internal var baseAppHasChestReward: Boolean = false
    internal var baseAppSessionType: SessionType = SessionType.NORMAL
    internal var baseAppIsLogEnabled: Boolean = false
    internal var baseAppIsMonetizationLogEnabled: Boolean = false
    internal var baseAppIsSingleActivityArchitecture: Boolean = true
    internal var baseAppShouldShowAdsBeforeSession: Boolean = true
    internal var baseAppShouldShowAdLabel: Boolean = false
    internal var baseAppShouldShowCharacterSelectionFromChildApp: Boolean = false
    internal var baseAppShouldInitDefaultMonetization: Boolean = true
    internal var baseAppShouldStartSessionOnAppTransferFeatureFailure: Boolean = true
    internal var baseAppShouldDisableAppTransferFeature: Boolean = false
    internal var baseAppDialogDimAmount: Float = 0.0f
    internal var baseAppShouldCheckTimeValidationInNightSession: Boolean = false

    internal var baseAppShouldCheckOverlayPermissionNonEarningMode: Boolean = false
    internal var baseAppShouldMandatoryOverlayPermissionNonEarningMode: Boolean = false
    internal var baseAppTamagotchiModeHappinessTime: Int = 0
    internal var baseAppTamagotchiModeUnHappinessTime: Int = 0
    internal var dontShowConsent: Boolean? = false
    internal var shouldShowConsentForTest: Boolean? = false

    internal var shouldShowNativeAds: Boolean = true
    internal var shouldShowTestNativeAds: Boolean = false
    internal var baseAppCharacters: MutableList<SessionLibCharacter>? = null
    internal var adsListener: RewardAdsListener? = null
    internal var hasDownLoadFeatureEnabled = false
    internal var nativeAdsRefreshTime: Long = 60_000

    internal lateinit var localCacheHelper: WeakReference<SessionLibLocalCache>
    internal val sessionLibUiStateObserver = MutableSharedFlow<SessionLibUiState>(
        replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    internal val floatingViewStateObserver = MutableSharedFlow<SessionLibFloatingViewState?>(
        replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    private var sessionLibBaseInstance: WeakReference<SessionLibBase>? = null

    fun getSessionLibUiState(): SharedFlow<SessionLibUiState> {
        return sessionLibUiStateObserver
    }

    fun isAppInForeground(): Boolean {
        return getSessionLibBaseInstance()?.appInForeground ?: false
    }

    fun getForegroundActivity(): Activity? {
        return getSessionLibBaseInstance()?.foregroundActivity?.get()
    }

    fun hasSessionActive(): Boolean {
        return getLocalCacheHelper()?.hasActiveSession ?: false
    }

    fun onApplicationCreated(application: Application) {
        getSessionLibBaseInstance()?.setDataHelper(application)
        Monetization.onApplicationCreated(application)
    }

    private fun buildLib(
        init: SessionLibBuilder.() -> Unit, onFailure: (String) -> Unit, onSuccess: () -> Unit
    ) = SessionLibBuilder(init).build(onFailure, onSuccess)

    @Keep
    class SessionLibBuilder private constructor() {
        private var applicationId: String = ""
        private var versionName: String = "1.0"
        private var versionCode: String = "1.0"
        private var languageCode: String = "en"
        private var languageName: String = "English"
        private var isLogEnable: Boolean = false
        private var isMonetizationLogEnable: Boolean = false
        private var isAppInXPMode: Boolean = false
        private var hasChestReward: Boolean = false
        private var sessionType: SessionType = SessionType.NORMAL
        private var nextSyncTime: Long = 30L
        private var appRestartDuration: Long = 60L
        private var appName: String = ""
        private var appPrefix: String = ""
        private var lifecycleOwner: LifecycleOwner? = null
        private var application: WeakReference<Application>? = null
        private var context: WeakReference<Context>? = null
        private var shouldShowAdsBeforeSession: Boolean = true
        private var isAppSingleActivityArchitecture: Boolean = true
        private var shouldInitDefaultMonetization: Boolean = true
        private var dialogDimAmount: Float = 0.0f
        private var tamagotchiModeHappinessTime: Int = 0
        private var tamagotchiModeUnHappinessTime: Int = 0

        private var shouldCheckOverlayPermissionNonEarningMode: Boolean = false

        private var shouldMandatoryOverlayPermissionNonEarningMode: Boolean = false

        private var shouldCheckTimeValidationInNightSession: Boolean = false
        private var monetizationObserver: Observer? = null

        constructor(init: SessionLibBuilder.() -> Unit) : this() {
            init()
        }

        fun setLifeCycleOwn(block: SessionLibBuilder.() -> LifecycleOwner) =
            apply { lifecycleOwner = block() }

        fun setApplicationReference(block: SessionLibBuilder.() -> WeakReference<Application>?) =
            apply {
                application = block()
            }

        fun setContextReference(block: SessionLibBuilder.() -> WeakReference<Context>?) = apply {
            context = block()
        }

        fun getApplication(): WeakReference<Application>? {
            return application
        }

        fun getContext(): WeakReference<Context>? {
            return context
        }

        fun languageCode(block: SessionLibBuilder.() -> String) = apply { languageCode = block() }

        fun isLogEnable(block: SessionLibBuilder.() -> Boolean) = apply { isLogEnable = block() }

        fun isMonetizationLogEnable(block: SessionLibBuilder.() -> Boolean) =
            apply { isMonetizationLogEnable = block() }

        fun isAppInXPMode(block: SessionLibBuilder.() -> Boolean) =
            apply { isAppInXPMode = block() }

        fun hasChestReward(block: SessionLibBuilder.() -> Boolean) =
            apply { hasChestReward = block() }

        fun sessionType(block: SessionLibBuilder.() -> SessionType) =
            apply { sessionType = block() }

        fun showConsentForTest(block: SessionLibBuilder.() -> Boolean) =
            apply { shouldShowConsentForTest = block() }

        fun shouldShowNativeAds(block: SessionLibBuilder.() -> Boolean) =
            apply { shouldShowNativeAds = block() }

        fun shouldShowTestNativeAds(block: SessionLibBuilder.() -> Boolean) =
            apply { shouldShowTestNativeAds = block() }

        fun dontShowConsent(block: SessionLibBuilder.() -> Boolean) =
            apply { dontShowConsent = block() }

        fun shouldShowAdsBeforeSession(block: SessionLibBuilder.() -> Boolean) =
            apply { shouldShowAdsBeforeSession = block() }

        fun shouldInitDefaultMonetization(block: SessionLibBuilder.() -> Boolean) =
            apply { shouldInitDefaultMonetization = block() }

        fun dialogDimAmount(block: SessionLibBuilder.() -> Float) =
            apply { dialogDimAmount = block() }

        fun shouldCheckTimeValidationInNightSession(block: SessionLibBuilder.() -> Boolean) =
            apply { shouldCheckTimeValidationInNightSession = block() }

        fun isAppSingleActivityArchitecture(block: SessionLibBuilder.() -> Boolean) =
            apply { isAppSingleActivityArchitecture = block() }

        fun languageName(block: SessionLibBuilder.() -> String) = apply { languageName = block() }

        fun appName(block: SessionLibBuilder.() -> String) = apply { appName = block() }
        fun appPrefix(block: SessionLibBuilder.() -> String) = apply { appPrefix = block() }
        fun applicationId(block: SessionLibBuilder.() -> String) = apply { applicationId = block() }

        fun versionName(block: SessionLibBuilder.() -> String) = apply { versionName = block() }

        fun nextSyncTime(block: SessionLibBuilder.() -> Long) = apply { nextSyncTime = block() }

        fun setTamagotchiModeHappinessTime(block: SessionLibBuilder.() -> Int) =
            apply { tamagotchiModeHappinessTime = block() }

        fun setTamagotchiModeUnHappinessTime(block: SessionLibBuilder.() -> Int) =
            apply { tamagotchiModeUnHappinessTime = block() }

        fun shouldCheckOverlayPermissionNonEarningMode(block: SessionLibBuilder.() -> Boolean) =
            apply { shouldCheckOverlayPermissionNonEarningMode = block() }

        fun shouldMandatoryOverlayPermissionNonEarningMode(block: SessionLibBuilder.() -> Boolean) =
            apply { shouldMandatoryOverlayPermissionNonEarningMode = block() }

        fun appRestartDuration(block: SessionLibBuilder.() -> Long) =
            apply { appRestartDuration = block() }

        fun versionCode(block: SessionLibBuilder.() -> String) = apply { versionCode = block() }

        /**
         * Builds the SessionLibManager instance.
         *
         * This function finalizes the configuration of the SessionLibManager and initializes
         * the core `SessionLibBase` component. It assigns all the configured properties
         * (like application ID, version name, language, etc.) to the `SessionLibManager`'s
         * internal variables.
         *
         * Crucially, it checks if the `application`, `context`, and `lifecycleOwner` are provided.
         * If they are, it creates a new `SessionLibBase` instance, wrapped in a `WeakReference`,
         * and calls the `onSuccess` callback.
         *
         * If any of the required `application`, `context`, or `lifecycleOwner` are missing,
         * it invokes the `onFailure` callback with an appropriate error message.
         *
         * @param onFailure A lambda function that will be invoked if the build process fails.
         *                  It receives a String message describing the failure.
         * @param onSuccess A lambda function that will be invoked if the build process is successful.
         * @return The current `SessionLibBuilder` instance, allowing for fluent chaining if needed,
         *         though typically this is the final step in the builder pattern.
         */
        fun build(onFailure: (String) -> Unit, onSuccess: () -> Unit): SessionLibBuilder {
            baseAppPackageName = applicationId
            baseAppName = appName
            baseAppPrefix = appPrefix
            baseAppVersionName = versionName
            baseAppVersionCode = versionCode
            baseAppLanguageCode = languageCode
            baseAppLanguageName = languageName
            baseAppIsLogEnabled = isLogEnable
            baseAppIsMonetizationLogEnabled = isMonetizationLogEnable
            baseAppIsXPMode = isAppInXPMode
            baseAppHasChestReward = hasChestReward
            baseAppSessionType = sessionType
            baseAppNextSyncTime = nextSyncTime
            baseAppTamagotchiModeHappinessTime = tamagotchiModeHappinessTime
            baseAppTamagotchiModeUnHappinessTime = tamagotchiModeUnHappinessTime
            baseAppIsSingleActivityArchitecture = isAppSingleActivityArchitecture
            baseAppAppRestartDuration = appRestartDuration
            baseAppShouldShowAdsBeforeSession = shouldShowAdsBeforeSession
            baseAppShouldInitDefaultMonetization = shouldInitDefaultMonetization
            baseAppDialogDimAmount = dialogDimAmount
            baseAppShouldCheckTimeValidationInNightSession = shouldCheckTimeValidationInNightSession

            baseAppShouldCheckOverlayPermissionNonEarningMode =
                shouldCheckOverlayPermissionNonEarningMode
            baseAppShouldMandatoryOverlayPermissionNonEarningMode =
                shouldMandatoryOverlayPermissionNonEarningMode
            /**
             * Setup monetization header config
             **/
            Monetization.setMonetizationApiHeaderConfig(
                lang = baseAppLanguageCode,
                packageName = baseAppPackageName,
                versionName = versionName,
                isProductionModeEnabled = true
            )
            if (application?.get() != null && context?.get() != null && lifecycleOwner != null) {
                sessionLibBaseInstance = null
                resetAllStates()
                sessionLibBaseInstance = WeakReference(
                    SessionLibBase(
                        application?.get()!!,
                        context?.get()!!,
                        lifecycleOwner!!,
                        onSuccess,
                        onFailure
                    )
                )

            } else {
                onFailure.invoke("Context and lifecycle unrecognised")
            }
            return this
        }
    }


    internal fun isLanguageChanged(): Boolean {
        return getSessionLibBaseInstance()?.isLanguageChanged ?: false
    }

    internal fun setLanguageChanged(changed: Boolean) {
        getSessionLibBaseInstance()?.isLanguageChanged = changed
    }

    internal fun getNightSessionConfig(): SessionLibNightSessionConfig? {
        return getSessionLibBaseInstance()?.getSessionLibConfig()?.nightSessionConfig
    }

    internal fun isAppInXPMode(): Boolean {
        return (baseAppUserInfo?.isOnProduction == false) && (baseAppIsXPMode || isLevelUpXpMode() || isTamagochiXpMode())
    }

    internal fun isLevelUpMode(): Boolean {
        return isLevelUpCoinMode() || isLevelUpAutoMode() || isLevelUpXpMode()
    }

    internal fun isTamagochiMode(): Boolean {
        return isTamagochiCoinMode() || isTamagochiXpMode()
    }

    internal fun hasActiveMinimizeViewInTamagotchiFlow(): Boolean {
        return getLocalCacheHelper()?.hasActiveSession == true
                && baseAppUserInfo?.isOnProduction == false
                && isTamagochiMode()
    }

    internal fun isNormalMode(): Boolean {
        return baseAppSessionType == SessionType.NORMAL
    }

    internal fun isNormalWithNightMode(): Boolean {
        return baseAppSessionType == SessionType.NORMAL_WITH_NIGHT
    }

    internal fun isLevelUpCoinMode(): Boolean {
        return baseAppSessionType == SessionType.LEVEL_UP_COIN
    }

    internal fun isLevelUpXpMode(): Boolean {
        return baseAppSessionType == SessionType.LEVEL_UP_XP
    }

    internal fun isLevelUpAutoMode(): Boolean {
        return baseAppSessionType == SessionType.LEVEL_UP_AUTO
    }

    internal fun isTamagochiCoinMode(): Boolean {
        return baseAppSessionType == SessionType.TAMAGOCHI_COIN
    }

    internal fun isTamagochiXpMode(): Boolean {
        return baseAppSessionType == SessionType.TAMAGOCHI_XP
    }

    internal fun resetAllStates() {
        clearLibUiStateState()
        clearFloatingViewState()
    }

    internal fun clearLibUiStateState() {
        sessionLibUiStateObserver.tryEmit(SessionLibUiState.EmptyState)
    }

    internal fun clearFloatingViewState() {
        floatingViewStateObserver.tryEmit(
            SessionLibFloatingViewState(
                floatingState = SessionLibFloatingState.EMPTY
            )
        )
    }

    internal fun getLocalCacheHelper(): SessionLibLocalCache? {
        return if (::localCacheHelper.isInitialized) localCacheHelper.get() else null
    }

    /**
     * Caller to initializeLib for base config
     */
    fun initializeSessionLib(
        lifecycleOwner: LifecycleOwner,
        application: Application,
        applicationId: String,
        versionName: String,
        versionCode: String,
        languageCode: String,
        languageName: String,
        appName: String,
        appPrefix: String,
        nextSyncTime: Long = 30L,
        appRestartDuration: Long = 60L,
        needToEnableLogs: Boolean,
        needToEnableMonetizationLogs: Boolean = false,
        dialogDimAmount: Float = 0.0f,
        isAppInXPMode: Boolean = false,
        hasChestReward: Boolean = false,
        sessionType: SessionType = SessionType.NORMAL,
        shouldShowAdsBeforeSession: Boolean = true,
        shouldInitDefaultMonetization: Boolean = true,
        tamagotchiModeHappinessTime: Int = 60,
        tamagotchiModeUnHappinessTime: Int = 30,
        isAppSingleActivityArchitecture: Boolean = true,
        shouldCheckTimeValidationInNightSession: Boolean = false,
        shouldCheckOverlayPermissionNonEarningMode: Boolean = false,
        shouldMandatoryOverlayPermissionNonEarningMode: Boolean = false,
        dontShowConsent: Boolean = false,
        shouldShowNativeAds: Boolean = true,
        shouldShowTestNativeAds: Boolean = false,
        shouldShowConsentForTest: Boolean = false,
        onFailureCallback: (String) -> Unit,
        onSuccessCallback: () -> Unit
    ) = buildLib(
        {
            clearLibUiStateState()
            setLifeCycleOwn { lifecycleOwner }
            applicationId { applicationId }
            versionName { versionName }
            versionCode { versionCode }
            languageCode { languageCode }
            isLogEnable { needToEnableLogs }
            isMonetizationLogEnable { needToEnableMonetizationLogs }
            isAppInXPMode { isAppInXPMode }
            hasChestReward { hasChestReward }
            sessionType { sessionType }
            showConsentForTest { shouldShowConsentForTest }
            shouldShowNativeAds { shouldShowNativeAds }
            shouldShowTestNativeAds { shouldShowTestNativeAds }
            dontShowConsent { dontShowConsent }
            nextSyncTime { nextSyncTime }
            setTamagotchiModeHappinessTime { tamagotchiModeHappinessTime }
            setTamagotchiModeUnHappinessTime { tamagotchiModeUnHappinessTime }
            shouldCheckOverlayPermissionNonEarningMode { shouldCheckOverlayPermissionNonEarningMode }
            shouldMandatoryOverlayPermissionNonEarningMode { shouldMandatoryOverlayPermissionNonEarningMode }
            languageName { languageName }
            appName { appName }
            appPrefix { appPrefix }
            appRestartDuration { appRestartDuration }
            shouldShowAdsBeforeSession { shouldShowAdsBeforeSession }
            shouldInitDefaultMonetization { shouldInitDefaultMonetization }
            dialogDimAmount { dialogDimAmount }
            shouldCheckTimeValidationInNightSession { shouldCheckTimeValidationInNightSession }
            isAppSingleActivityArchitecture { isAppSingleActivityArchitecture }
            setApplicationReference { WeakReference<Application>(application) }
            setContextReference { WeakReference<Context>(application.applicationContext) }
        }, onFailureCallback, onSuccessCallback
    )

    /**
     * Method to update libs local on base apps local changes.
     */
    fun updateSessionLibLocal(
        languageCode: String,
        languageName: String,
        loadingView: ViewGroup?,
        hasForceResetLoadingView: Boolean = false
    ) {
        baseAppLanguageCode = languageCode
        baseAppLanguageName = languageName
        getSessionLibBaseInstance()?.updateAppConfig(loadingView, hasForceResetLoadingView)
    }

    fun getSessionHomeFragment(
        lifecycleOwner: LifecycleOwner,
        userInfo: SessionLibUserInfo,
        characters: MutableList<SessionLibCharacter>? = null,
        shouldShowAdsBeforeSession: Boolean = baseAppShouldShowAdsBeforeSession,
        shouldShowAdLabel: Boolean = false,
        shouldDisableAppTransferFeature: Boolean = false,
        shouldShowCharacterSelectionFromChildApp: Boolean = false,
        shouldStartSessionOnAppTransferFeatureFailure: Boolean = true,
        baseAppLoadingView: ViewGroup?
    ) {
        baseAppUserInfo = userInfo
        baseAppCharacters = characters
        baseAppShouldShowAdLabel = shouldShowAdLabel
        baseAppShouldShowAdsBeforeSession = shouldShowAdsBeforeSession
        baseAppShouldDisableAppTransferFeature = shouldDisableAppTransferFeature
        baseAppShouldShowCharacterSelectionFromChildApp = shouldShowCharacterSelectionFromChildApp
        baseAppShouldStartSessionOnAppTransferFeatureFailure =
            shouldStartSessionOnAppTransferFeatureFailure
        getSessionLibBaseInstance()?.requestToLoadHomeFragment(lifecycleOwner, baseAppLoadingView)
    }

    internal fun getXpCurrencyValue(): String {
        return baseAppUserInfo?.xpCurrencyValue ?: "XP"
    }

    internal fun getUsdCurrencyValue(): String {
        return baseAppUserInfo?.usdCurrencyValue ?: "USD"
    }

    internal fun getSessionLibBaseInstance(): SessionLibBase? {
        return sessionLibBaseInstance?.get()
    }

    fun openDebuggerOption() {
        getSessionLibBaseInstance()?.openDebuggerOption()
    }

    fun openFacebookLoginFeature() {
        getSessionLibBaseInstance()?.openFacebookLoginFeature()
    }

    fun checkAndStartActiveSession(shouldFetchConfig: Boolean = false) {
        getSessionLibBaseInstance()?.checkAndStartActiveSession(shouldFetchConfig)
    }

    fun openYouTubeRewardFeature() {
        getSessionLibBaseInstance()?.openYouTubeRewardFeature()
    }

    fun openDownloadFeature() {
        getSessionLibBaseInstance()?.openDownloadFeatureFlow()
    }

    fun initMonetization() {
        getSessionLibBaseInstance()?.initMonetization()
    }

    fun resetTamagotchiTimer() {
        getSessionLibBaseInstance()?.resetTamagotchiTimer()
    }

    fun startSessionFromChildApp(characterId: String?) {
        getSessionLibBaseInstance()?.startSessionFromChildApp(characterId)
    }

    fun updateFaceTecStatus(isSuccess: Boolean) {
        getSessionLibBaseInstance()?.updateFaceTecStatus(isSuccess)
    }

    /**
     * on RewardClaimed  callback true then user completed flow otherwise user cancelled flow
     * */
    fun triggerDoubleRevenueFeature(
        fragmentManager: FragmentManager,
        actionType: SessionLibDoubleRewardActionType,
        onActionTriggerCallback: ((Boolean, featureType: DoubleRewardTaskType) -> Unit)?,
        onActionTriggerFailure: ((message: String) -> Unit)?
    ) {
        when (actionType) {
            SessionLibDoubleRewardActionType.TRIGGER_SINGLE_TASK_FLOW -> {
                getSessionLibBaseInstance()?.triggerDoubleRevenueFeatureInfo(
                    fragmentManager = fragmentManager,
                    onActionTriggerFailure = onActionTriggerFailure,
                    onActionTriggerSuccess = {
                        onActionTriggerCallback?.invoke(
                            it, DoubleRewardTaskType.SINGLE_APP_DOWNLOAD
                        )
                    })
            }

            SessionLibDoubleRewardActionType.TRIGGER_MULTI_TASK_FLOW -> {
                getSessionLibBaseInstance()?.triggerDoubleRevenueFeatures(
                    fragmentManager = fragmentManager,
                    onActionTriggerFailure = onActionTriggerFailure,
                    onActionTriggerSuccess = { feature ->
                        if (feature?.doubleRevenueFeatureType != null && feature.doubleRevenueFeatureType != DoubleRewardTaskType.SINGLE_APP_DOWNLOAD) {
                            getLocalCacheHelper()?.endSession()
                            onActionTriggerCallback?.invoke(
                                true, feature.doubleRevenueFeatureType!!
                            )
                        } else {
                            onActionTriggerCallback?.invoke(false, DoubleRewardTaskType.NONE)
                        }
                    })
            }
        }
    }

    fun clearPreferences() {
        getLocalCacheHelper()?.endSession()
    }

    internal fun checkDoubleRevenueFeatureAvailability(
        shouldCheckAppInstalled: Boolean = true, onAvailable: (Boolean) -> Unit
    ) {
        getSessionLibBaseInstance()?.checkDoubleRevenueFeatureAvailability(shouldCheckAppInstalled) {
            onAvailable.invoke(it)
        }
    }

    fun onNewIntent(intent: Intent?) {
        intent?.let {
            val data = intent.getStringExtra(REQUEST_KEY)
            data?.let {
                if (it.isEmpty().not() && it.equals(REQUEST_DOUBLE_REVENUE, ignoreCase = true)) {
                    intent.putExtra(REQUEST_KEY, "")
                    floatingViewStateObserver.tryEmit(
                        SessionLibFloatingViewState(
                            floatingState = SessionLibFloatingState.CHECK_DOUBLE_REVENUE_FEATURE
                        )
                    )
                }
            }

        }
    }

    fun triggerCycleAds(userId: String, showCycleAds: Boolean, shouldStartCycleAds: Boolean) {
        baseAppUserInfo?.apply {
            this.userId = userId
            this.showCycleAds = showCycleAds
        }
        if (shouldStartCycleAds) {
            sessionLibUiStateObserver.tryEmit(SessionLibUiState.StartCycleAds)
        } else {
            sessionLibUiStateObserver.tryEmit(SessionLibUiState.StopCycleAds)
        }
    }

    fun requestToEndSession() {
        floatingViewStateObserver.tryEmit(
            SessionLibFloatingViewState(
                floatingState = SessionLibFloatingState.REQUEST_TO_END_SESSION
            )
        )
    }

    internal fun shouldShowFloatingMinimizeMode() =
        getSessionLibBaseInstance()?.getSessionLibConfig()?.shouldShowOverlayMinimizeMode ?: false

    fun isDeviceEmulator(): Boolean {
        return SystemUtils.isDeviceEmulator()
    }

    fun checkAndTriggersWebViewFeature(
        loadingView: ViewGroup? = null,
        onUpdateCoins: () -> Unit,
        onWebViewClosed: () -> Unit,
        onLoadingProgress: (Boolean?) -> Unit
    ) {
        if (getSessionLibBaseInstance()?.wasMonetizationInitialized == false) return

        Monetization.checkAndTriggerWebViewFeature(
            loadingView = loadingView,
            onUpdateCoins = {
                onUpdateCoins.invoke()
            }, onWebViewClosed = {
                onWebViewClosed.invoke()
            }, onLoadingProgress = { isLoading ->
                onLoadingProgress.invoke(isLoading)
            })
    }

    fun getMonetizationObject(): Monetization? {
        return getSessionLibBaseInstance()?.getMonetizationObject()
    }

    fun setMonetizationObserver() {
        if (Monetization.getObservers().contains(MonetizationObserver).not()) {
            Monetization.addMonetizationObserver(MonetizationObserver)
            Monetization.addRewardedAdsObserver(MonetizationRewardedVideosListener)
        }
    }

    fun destroyMonetizationObserver() {
        Monetization.removeMonetizationObserver(MonetizationObserver)
        Monetization.removeRewardedAdsObserver(MonetizationRewardedVideosListener)
    }

    fun triggerGeneralAds(
        adType: AdRequestType,
        shouldTryToMuteAdsSound: Boolean = false,
        adsListener: RewardAdsListener
    ) {
        this.adsListener = adsListener
        if (Monetization.hasLoadedVideoAd()) {
            Monetization.showBestAd(shouldTryToMuteAdsSound = shouldTryToMuteAdsSound)
        } else {
            adsListener.adsNotLoaded()
        }
    }

    object MonetizationObserver : Observer {
        override fun onAdLimitReached(rewardLimitationDataConfig: RewardLimitationDataConfig) {
            adsListener?.onAdLimitReached()
        }

        override fun onAdFailedToShow(shouldForceRestart: Boolean, strMessage: String) {
            adsListener?.onAdFailedToShow()
        }

        override fun onAdShown() {
            adsListener?.onAdShown()
        }

        override fun onInterstitialAdHidden() {
            adsListener?.onInterstitialAdHidden()
        }
    }

    object MonetizationRewardedVideosListener : RewardedVideosListener {
        override fun onAdLoaded() {
            adsListener?.onAdLoaded()
        }

        override fun onAdFailed(adProvider: AdProvider) {
            adsListener?.onAdFailed()
        }

        override fun onRewarded() {
            adsListener?.onRewarded()
        }

        override fun onAdLoad() {
            adsListener?.onAdLoad()
        }
    }

    internal fun currencyDollar(): String =
        if (isAppInXPMode()) getXpCurrencyValue() else "$"

    internal fun currencyUsd(): String =
        if (isAppInXPMode()) getXpCurrencyValue() else getUsdCurrencyValue()
}