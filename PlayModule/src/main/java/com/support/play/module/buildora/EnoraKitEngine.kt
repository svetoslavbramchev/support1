package com.support.play.module.buildora

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import android.view.ViewGroup
import androidx.annotation.Keep
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.LifecycleOwner
import com.revenuekit.coredata.Observer
import com.revenuekit.coredata.TeoNedEngine
import com.revenuekit.coredata.foundation.datamodel.definitions.RewardPolicyDataConfig
import com.revenuekit.coredata.sponsor.AdProvider
import com.revenuekit.coredata.sponsor.RewardedVideosListener
import com.support.play.module.persistentcache.EnoraKitLocalStore
import com.support.play.module.persistentcache.EnoraKitSettingsKeys.REQUEST_DOUBLE_REVENUE
import com.support.play.module.persistentcache.EnoraKitSettingsKeys.REQUEST_KEY
import com.support.play.module.foundation.core.EnoraKitActionAdType
import com.support.play.module.foundation.core.EnoraKitActionAdListener
import com.support.play.module.foundation.entities.EnoraKitAccountDetails
import com.support.play.module.presentation.persona.model.EnoraKitPersona
import com.support.play.module.presentation.valueboost.model.DoubleRewardTaskType
import com.support.play.module.presentation.valueboost.model.EnoraKitValueBoostAction
import com.support.play.module.presentation.revenue.enums.RealmType
import com.support.play.module.presentation.revenue.service.EnoraKitLayerState
import com.support.play.module.presentation.revenue.state.EnoraKitLayerUiState
import com.support.play.module.presentation.revenue.state.EnoraKitUiState
import com.support.play.module.presentation.nightrealm.model.EnoraKitNightRealmConfig
import com.support.play.module.toolkit.EnoraKitViewBridge
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import java.lang.ref.WeakReference

@Keep
object EnoraKitEngine {
    internal var baseAppUserInfo: EnoraKitAccountDetails? = null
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
    internal var baseAppSessionType: RealmType = RealmType.NORMAL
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
    internal var baseAppCharacters: MutableList<EnoraKitPersona>? = null
    internal var adsListener: EnoraKitActionAdListener? = null
    internal var hasDownLoadFeatureEnabled = false
    internal var nativeAdsRefreshTime: Long = 60_000

    internal lateinit var localCacheHelper: WeakReference<EnoraKitLocalStore>
    internal val enoraKitUiStateObserver = MutableSharedFlow<EnoraKitUiState>(
        replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    internal val floatingViewStateObserver = MutableSharedFlow<EnoraKitLayerState?>(
        replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    private var enoraKitBaseInstance: WeakReference<EnoraKitForge>? = null

    fun getEnoraKitUiState(): SharedFlow<EnoraKitUiState> {
        return enoraKitUiStateObserver
    }

    fun isAppInForeground(): Boolean {
        return getEnoraKitBaseInstance()?.appInForeground ?: false
    }

    fun getForegroundActivity(): Activity? {
        return getEnoraKitBaseInstance()?.foregroundActivity?.get()
    }

    fun hasSessionActive(): Boolean {
        return getLocalCacheHelper()?.hasActiveSession ?: false
    }

    fun onApplicationCreated(application: Application) {
        getEnoraKitBaseInstance()?.setDataHelper(application)
        TeoNedEngine.onApplicationCreated(application)
    }

    private fun buildLib(
        init: EnoraKitBuilder.() -> Unit, onFailure: (String) -> Unit, onSuccess: () -> Unit
    ) = EnoraKitBuilder(init).build(onFailure, onSuccess)

    @Keep
    class EnoraKitBuilder private constructor() {
        private var applicationId: String = ""
        private var versionName: String = "1.0"
        private var versionCode: String = "1.0"
        private var languageCode: String = "en"
        private var languageName: String = "English"
        private var isLogEnable: Boolean = false
        private var isMonetizationLogEnable: Boolean = false
        private var isAppInXPMode: Boolean = false
        private var hasChestReward: Boolean = false
        private var sessionType: RealmType = RealmType.NORMAL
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

        constructor(init: EnoraKitBuilder.() -> Unit) : this() {
            init()
        }

        fun setLifeCycleOwn(block: EnoraKitBuilder.() -> LifecycleOwner) =
            apply { lifecycleOwner = block() }

        fun setApplicationReference(block: EnoraKitBuilder.() -> WeakReference<Application>?) =
            apply {
                application = block()
            }

        fun setContextReference(block: EnoraKitBuilder.() -> WeakReference<Context>?) = apply {
            context = block()
        }

        fun getApplication(): WeakReference<Application>? {
            return application
        }

        fun getContext(): WeakReference<Context>? {
            return context
        }

        fun languageCode(block: EnoraKitBuilder.() -> String) = apply { languageCode = block() }

        fun isLogEnable(block: EnoraKitBuilder.() -> Boolean) = apply { isLogEnable = block() }

        fun isMonetizationLogEnable(block: EnoraKitBuilder.() -> Boolean) =
            apply { isMonetizationLogEnable = block() }

        fun isAppInXPMode(block: EnoraKitBuilder.() -> Boolean) =
            apply { isAppInXPMode = block() }

        fun hasChestReward(block: EnoraKitBuilder.() -> Boolean) =
            apply { hasChestReward = block() }

        fun sessionType(block: EnoraKitBuilder.() -> RealmType) =
            apply { sessionType = block() }

        fun showConsentForTest(block: EnoraKitBuilder.() -> Boolean) =
            apply { shouldShowConsentForTest = block() }

        fun shouldShowNativeAds(block: EnoraKitBuilder.() -> Boolean) =
            apply { shouldShowNativeAds = block() }

        fun shouldShowTestNativeAds(block: EnoraKitBuilder.() -> Boolean) =
            apply { shouldShowTestNativeAds = block() }

        fun dontShowConsent(block: EnoraKitBuilder.() -> Boolean) =
            apply { dontShowConsent = block() }

        fun shouldShowAdsBeforeSession(block: EnoraKitBuilder.() -> Boolean) =
            apply { shouldShowAdsBeforeSession = block() }

        fun shouldInitDefaultMonetization(block: EnoraKitBuilder.() -> Boolean) =
            apply { shouldInitDefaultMonetization = block() }

        fun dialogDimAmount(block: EnoraKitBuilder.() -> Float) =
            apply { dialogDimAmount = block() }

        fun shouldCheckTimeValidationInNightSession(block: EnoraKitBuilder.() -> Boolean) =
            apply { shouldCheckTimeValidationInNightSession = block() }

        fun isAppSingleActivityArchitecture(block: EnoraKitBuilder.() -> Boolean) =
            apply { isAppSingleActivityArchitecture = block() }

        fun languageName(block: EnoraKitBuilder.() -> String) = apply { languageName = block() }

        fun appName(block: EnoraKitBuilder.() -> String) = apply { appName = block() }
        fun appPrefix(block: EnoraKitBuilder.() -> String) = apply { appPrefix = block() }
        fun applicationId(block: EnoraKitBuilder.() -> String) = apply { applicationId = block() }

        fun versionName(block: EnoraKitBuilder.() -> String) = apply { versionName = block() }

        fun nextSyncTime(block: EnoraKitBuilder.() -> Long) = apply { nextSyncTime = block() }

        fun setTamagotchiModeHappinessTime(block: EnoraKitBuilder.() -> Int) =
            apply { tamagotchiModeHappinessTime = block() }

        fun setTamagotchiModeUnHappinessTime(block: EnoraKitBuilder.() -> Int) =
            apply { tamagotchiModeUnHappinessTime = block() }

        fun shouldCheckOverlayPermissionNonEarningMode(block: EnoraKitBuilder.() -> Boolean) =
            apply { shouldCheckOverlayPermissionNonEarningMode = block() }

        fun shouldMandatoryOverlayPermissionNonEarningMode(block: EnoraKitBuilder.() -> Boolean) =
            apply { shouldMandatoryOverlayPermissionNonEarningMode = block() }

        fun appRestartDuration(block: EnoraKitBuilder.() -> Long) =
            apply { appRestartDuration = block() }

        fun versionCode(block: EnoraKitBuilder.() -> String) = apply { versionCode = block() }

        /**
         * Builds the EnoraKitManager instance.
         *
         * This function finalizes the configuration of the EnoraKitManager and initializes
         * the core `EnoraKitBase` component. It assigns all the configured properties
         * (like application ID, version name, language, etc.) to the `EnoraKitManager`'s
         * internal variables.
         *
         * Crucially, it checks if the `application`, `context`, and `lifecycleOwner` are provided.
         * If they are, it creates a new `EnoraKitBase` instance, wrapped in a `WeakReference`,
         * and calls the `onSuccess` callback.
         *
         * If any of the required `application`, `context`, or `lifecycleOwner` are missing,
         * it invokes the `onFailure` callback with an appropriate error message.
         *
         * @param onFailure A lambda function that will be invoked if the build process fails.
         *                  It receives a String message describing the failure.
         * @param onSuccess A lambda function that will be invoked if the build process is successful.
         * @return The current `EnoraKitBuilder` instance, allowing for fluent chaining if needed,
         *         though typically this is the final step in the builder pattern.
         */
        fun build(onFailure: (String) -> Unit, onSuccess: () -> Unit): EnoraKitBuilder {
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
            TeoNedEngine.setBotinzePillApiHeaderConfig(
                lang = baseAppLanguageCode,
                packageName = baseAppPackageName,
                versionName = versionName,
                isProductionModeEnabled = true
            )
            if (application?.get() != null && context?.get() != null && lifecycleOwner != null) {
                enoraKitBaseInstance = null
                resetAllStates()
                enoraKitBaseInstance = WeakReference(
                    EnoraKitForge(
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
        return getEnoraKitBaseInstance()?.isLanguageChanged ?: false
    }

    internal fun setLanguageChanged(changed: Boolean) {
        getEnoraKitBaseInstance()?.isLanguageChanged = changed
    }

    internal fun getNightSessionConfig(): EnoraKitNightRealmConfig? {
        return getEnoraKitBaseInstance()?.getEnoraKitConfig()?.nightSessionConfig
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
        return baseAppSessionType == RealmType.NORMAL
    }

    internal fun isNormalWithNightMode(): Boolean {
        return baseAppSessionType == RealmType.NORMAL_WITH_NIGHT
    }

    internal fun isLevelUpCoinMode(): Boolean {
        return baseAppSessionType == RealmType.LEVEL_UP_COIN
    }

    internal fun isLevelUpXpMode(): Boolean {
        return baseAppSessionType == RealmType.LEVEL_UP_XP
    }

    internal fun isLevelUpAutoMode(): Boolean {
        return baseAppSessionType == RealmType.LEVEL_UP_AUTO
    }

    internal fun isTamagochiCoinMode(): Boolean {
        return baseAppSessionType == RealmType.TAMAGOCHI_COIN
    }

    internal fun isTamagochiXpMode(): Boolean {
        return baseAppSessionType == RealmType.TAMAGOCHI_XP
    }

    internal fun resetAllStates() {
        clearLibUiStateState()
        clearFloatingViewState()
    }

    internal fun clearLibUiStateState() {
        enoraKitUiStateObserver.tryEmit(EnoraKitUiState.EmptyState)
    }

    internal fun clearFloatingViewState() {
        floatingViewStateObserver.tryEmit(
            EnoraKitLayerState(
                floatingState = EnoraKitLayerUiState.EMPTY
            )
        )
    }

    internal fun getLocalCacheHelper(): EnoraKitLocalStore? {
        return if (::localCacheHelper.isInitialized) localCacheHelper.get() else null
    }

    /**
     * Caller to initializeLib for base config
     */
    fun initializeEnoraKit(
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
        sessionType: RealmType = RealmType.NORMAL,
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
    fun updateEnoraKitLocal(
        languageCode: String,
        languageName: String,
        loadingView: ViewGroup?,
        hasForceResetLoadingView: Boolean = false
    ) {
        baseAppLanguageCode = languageCode
        baseAppLanguageName = languageName
        getEnoraKitBaseInstance()?.updateAppConfig(loadingView, hasForceResetLoadingView)
    }

    fun getSessionHomeFragment(
        lifecycleOwner: LifecycleOwner,
        userInfo: EnoraKitAccountDetails,
        characters: MutableList<EnoraKitPersona>? = null,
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
        getEnoraKitBaseInstance()?.requestToLoadHomeFragment(lifecycleOwner, baseAppLoadingView)
    }

    internal fun getXpCurrencyValue(): String {
        return baseAppUserInfo?.xpCurrencyValue ?: "XP"
    }

    internal fun getUsdCurrencyValue(): String {
        return baseAppUserInfo?.usdCurrencyValue ?: "USD"
    }

    internal fun getEnoraKitBaseInstance(): EnoraKitForge? {
        return enoraKitBaseInstance?.get()
    }

    fun openDebuggerOption() {
        getEnoraKitBaseInstance()?.openDebuggerOption()
    }

    fun openFacebookLoginFeature() {
        getEnoraKitBaseInstance()?.openFacebookLoginFeature()
    }

    fun checkAndStartActiveSession(shouldFetchConfig: Boolean = false) {
        getEnoraKitBaseInstance()?.checkAndStartActiveSession(shouldFetchConfig)
    }

    fun openYouTubeRewardFeature() {
        getEnoraKitBaseInstance()?.openYouTubeRewardFeature()
    }

    fun openDownloadFeature() {
        getEnoraKitBaseInstance()?.openDownloadFeatureFlow()
    }

    fun initBotinzePill() {
        getEnoraKitBaseInstance()?.initBotinzePill()
    }

    fun resetTamagotchiTimer() {
        getEnoraKitBaseInstance()?.resetTamagotchiTimer()
    }

    fun startSessionFromChildApp(characterId: String?) {
        getEnoraKitBaseInstance()?.startSessionFromChildApp(characterId)
    }

    fun updateFaceTecStatus(isSuccess: Boolean) {
        getEnoraKitBaseInstance()?.updateFaceTecStatus(isSuccess)
    }

    /**
     * on RewardClaimed  callback true then user completed flow otherwise user cancelled flow
     * */
    fun triggerDoubleRevenueFeature(
        fragmentManager: FragmentManager,
        actionType: EnoraKitValueBoostAction,
        onActionTriggerCallback: ((Boolean, featureType: DoubleRewardTaskType) -> Unit)?,
        onActionTriggerFailure: ((message: String) -> Unit)?
    ) {
        when (actionType) {
            EnoraKitValueBoostAction.TRIGGER_SINGLE_TASK_FLOW -> {
                getEnoraKitBaseInstance()?.triggerDoubleRevenueFeatureInfo(
                    fragmentManager = fragmentManager,
                    onActionTriggerFailure = onActionTriggerFailure,
                    onActionTriggerSuccess = {
                        onActionTriggerCallback?.invoke(
                            it, DoubleRewardTaskType.SINGLE_APP_DOWNLOAD
                        )
                    })
            }

            EnoraKitValueBoostAction.TRIGGER_MULTI_TASK_FLOW -> {
                getEnoraKitBaseInstance()?.triggerDoubleRevenueFeatures(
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
        getEnoraKitBaseInstance()?.checkDoubleRevenueFeatureAvailability(shouldCheckAppInstalled) {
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
                        EnoraKitLayerState(
                            floatingState = EnoraKitLayerUiState.CHECK_DOUBLE_REVENUE_FEATURE
                        )
                    )
                }
            }

        }
    }

    fun triggerOrbitAds(userId: String, showOrbitAds: Boolean, shouldStartOrbitAds: Boolean) {
        baseAppUserInfo?.apply {
            this.userId = userId
            this.showOrbitAds = showOrbitAds
        }
        if (shouldStartOrbitAds) {
            enoraKitUiStateObserver.tryEmit(EnoraKitUiState.StartOrbitAds)
        } else {
            enoraKitUiStateObserver.tryEmit(EnoraKitUiState.StopOrbitAds)
        }
    }

    fun requestToEndSession() {
        floatingViewStateObserver.tryEmit(
            EnoraKitLayerState(
                floatingState = EnoraKitLayerUiState.REQUEST_TO_END_SESSION
            )
        )
    }

    internal fun shouldShowFloatingMinimizeMode() =
        getEnoraKitBaseInstance()?.getEnoraKitConfig()?.shouldShowOverlayMinimizeMode ?: false

    fun isDeviceEmulator(): Boolean {
        return EnoraKitViewBridge.isDeviceEmulator()
    }

    fun checkAndTriggersWebViewFeature(
        loadingView: ViewGroup? = null,
        onUpdateCoins: () -> Unit,
        onWebViewClosed: () -> Unit,
        onLoadingProgress: (Boolean?) -> Unit
    ) {
        if (getEnoraKitBaseInstance()?.wasMonetizationInitialized == false) return

        TeoNedEngine.checkAndTriggerWebViewFeature(
            loadingView = loadingView,
            onUpdateCoins = {
                onUpdateCoins.invoke()
            }, onWebViewClosed = {
                onWebViewClosed.invoke()
            }, onLoadingProgress = { isLoading ->
                onLoadingProgress.invoke(isLoading)
            })
    }

    fun getMonetizationObject(): TeoNedEngine? {
        return getEnoraKitBaseInstance()?.getMonetizationObject()
    }

    fun setBotinzePillObserver() {
        if (TeoNedEngine.getObservers().contains(BotinzePillObserver).not()) {
            TeoNedEngine.addBotinzePillObserver(BotinzePillObserver)
            TeoNedEngine.addRewardedMedsObserver(BotinzePillRewardedVideosListener)
        }
    }

    fun destroyBotinzePillObserver() {
        TeoNedEngine.removeBotinzePillObserver(BotinzePillObserver)
        TeoNedEngine.removeRewardedMedsObserver(BotinzePillRewardedVideosListener)
    }

    fun triggerGeneralAds(
        adType: EnoraKitActionAdType,
        shouldTryToMuteAdsSound: Boolean = false,
        adsListener: EnoraKitActionAdListener
    ) {
        this.adsListener = adsListener
        if (TeoNedEngine.hasLoadedVideoAd()) {
            TeoNedEngine.showBestAd(shouldTryToMuteAdsSound = shouldTryToMuteAdsSound)
        } else {
            adsListener.adsNotLoaded()
        }
    }

    object BotinzePillObserver : Observer {
        override fun onAdLimitReached(rewardLimitationDataConfig: RewardPolicyDataConfig) {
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

    object BotinzePillRewardedVideosListener : RewardedVideosListener {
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