package com.support.play.module.foundation.core.viewbase

import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.support.play.module.R
import com.support.play.module.buildora.EnoraKitEngine
import com.support.play.module.buildora.EnoraKitEngine.floatingViewStateObserver
import com.support.play.module.buildora.EnoraKitEngine.enoraKitUiStateObserver
import com.support.play.module.foundation.core.EnoraKitActionAdType
import com.support.play.module.foundation.core.EnoraKitActionAdListener
import com.support.play.module.foundation.plugins.isNetworkAvailable
import com.support.play.module.foundation.plugins.isNotNullOrEmpty
import com.support.play.module.foundation.plugins.showAlertDialog
import com.support.play.module.foundation.plugins.toast
import com.support.play.module.foundation.entities.EnoraKitValueTrackingEvent
import com.support.play.module.foundation.entities.EnoraKitIncentives
import com.support.play.module.presentation.revenue.model.EnoraKitDeferredData
import com.support.play.module.presentation.revenue.service.EnoraKitPrimeLayerCoordinator.Companion.isFloatingViewRunning
import com.support.play.module.presentation.revenue.service.EnoraKitLayerState
import com.support.play.module.presentation.revenue.state.EnoraKitLayerUiState
import com.support.play.module.presentation.revenue.state.EnoraKitUiState
import com.support.play.module.presentation.portal.EnoraKitPortalFragment.Companion.parenLifecycleOwner
import com.support.play.module.toolkit.EnoraKitViewBridge.executeDelay
import com.support.play.module.toolkit.EnoraKitViewBridge.killApp
import com.support.play.module.toolkit.EnoraKitViewBridge.printLog
import com.monetizationlib.data.Monetization
import com.monetizationlib.data.Observer
import com.monetizationlib.data.ads.AdProvider
import com.monetizationlib.data.ads.AdType
import com.monetizationlib.data.ads.RewardedVideosListener
import com.monetizationlib.data.attributes.model.MonetizationConfig
import com.monetizationlib.data.attributes.model.RewardForNextAdResponse
import com.monetizationlib.data.base.debugger.model.AdLoaderDebugger
import com.monetizationlib.data.base.model.entities.PendingRewardData
import com.monetizationlib.data.base.model.entities.RewardLimitationDataConfig
import com.monetizationlib.data.base.model.networkLayer.networking.SecurityThreadType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal abstract class EnoraKitCoreRevenueFragment : EnoraKitCoreFragment(), Observer,
    RewardedVideosListener {
    /*private val monetizationViewModel: MonetizationViewModel by viewModels()*/

    //Local vars
    private var adRetryRequest: Int = 0
    private val maxAdRetryRequest: Int = 15

    private var wasOfferStarted: Boolean = false
    private var isInForeground: Boolean = false
    private var adRequestType: EnoraKitActionAdType = EnoraKitActionAdType.TRIGGER_GENERAL
    private var videoAdEarnedCoins: EnoraKitIncentives? = null
    private var wasRewardAdCompleted: Boolean = false
    protected var hasProvidersLoadedAds: Boolean = false

    // Callbacks
    open fun onInterstitialAdsCompleted(adRequestType: EnoraKitActionAdType) {}
    open fun onRewardAdsCompleted(adRequestType: EnoraKitActionAdType) {}
    open fun onInterstitialAdsFail(adRequestType: EnoraKitActionAdType) {}
    open fun onRewardAdsFailed(adRequestType: EnoraKitActionAdType) {}
    open fun onLibInitialized() {}
    open fun checkAndStartSession() {}
    open fun refetchConfigAfterSessionEnd() {}
    override fun initData() {
        if (EnoraKitEngine.baseAppShouldInitDefaultMonetization) {
            initMonetization()
        }
        initObservers()
        observerStateFlowCallback()
    }

    fun registerInterstitialAdListener(adsListener: EnoraKitActionAdListener) {}

    private fun observerStateFlowCallback() {
        /*MainScope().launch {
            monetizationViewModel.getUiState().collect {
                when (it.loadingState.first) {
                    ApiEndpoints.GET_AD_REWARD -> {
                        when (it.loadingState.second) {
                            AdvanceBaseViewModel.LoadingState.COMPLETED -> {
                                hideProgressBar()
                                if (it.requestAdType == AdType.Interstitial) {
                                    onInterstitialAdClosedByUser(it.reward)
                                    monetizationEventObserver?.onInterstitialAdsHidden(adRequestType)
                                    showEarnedCoins(it.reward)
                                } else {
                                    if (isInForeground.not()) {
                                        videoAdEarnedCoins = it.reward
                                        wasRewardAdCompleted = true
                                    } else {
                                        onRewardAdsCompleted(it.reward)
                                        showEarnedCoins(it.reward)
                                    }
                                }
                            }

                            AdvanceBaseViewModel.LoadingState.PROCESSING -> {
                                showProgressBar()
                            }

                            AdvanceBaseViewModel.LoadingState.ERROR -> {
                                hideProgressBar()
                            }

                            else -> {

                            }
                        }
                    }

                    ApiEndpoints.CHECK_FOR_AD_TYPE -> {
                        when (it.loadingState.second) {
                            AdvanceBaseViewModel.LoadingState.COMPLETED -> {
                                hideProgressBar()
                                showAdBasedOnType(it.requestAdType)
                            }

                            AdvanceBaseViewModel.LoadingState.PROCESSING -> {
                                showProgressBar()
                            }

                            AdvanceBaseViewModel.LoadingState.ERROR -> {
                                hideProgressBar()
                            }

                            else -> {

                            }
                        }
                    }
                }
            }
        }*/
    }

    override fun onStart() {
        super.onStart()
        isInForeground = true
    }

    override fun onResume() {
        super.onResume()
        updateListenersAndFlagOnResume()
    }

    override fun onPause() {
        super.onPause()
        isInForeground = false
    }

    override fun onStop() {
        super.onStop()
        Monetization.onStop()
    }

    override fun onDestroy() {
        super.onDestroy()
        Monetization.removeMonetizationObserver(this)
        Monetization.removeRewardedAdsObserver(this)
    }

    //Monetization observers update
    private fun updateListenersAndFlagOnResume() {
        if (EnoraKitEngine.getEnoraKitBaseInstance()?.wasMonetizationInitialized == true) {
            parenLifecycleOwner?.lifecycleScope?.launch {
                activity?.let {
                    delay(100)
                    Monetization.onResume(it)
                }
            }
        }
        if (wasRewardAdCompleted) {
            if (adRequestType == EnoraKitActionAdType.TRIGGER_START_SESSION) {
                onRewardAdsCompleted(adRequestType)
                adRequestType = EnoraKitActionAdType.TRIGGER_GENERAL
                wasRewardAdCompleted = false
            } else {
                onRewardAdsCompleted(adRequestType)
                wasRewardAdCompleted = false
                videoAdEarnedCoins = null
            }
        }
    }

    //Monetization initialization
    fun initMonetization() {
        if (EnoraKitEngine.getEnoraKitBaseInstance()?.wasMonetizationInitialized == false) {
            EnoraKitEngine.getEnoraKitBaseInstance()?.showProgressBar()
            toggleBannerVisibility(false)
            activity?.let { activity ->
                printLog("Init", "MonetizationInit")
                val lang = EnoraKitEngine.baseAppLanguageCode
                val userId = EnoraKitEngine.baseAppUserInfo?.userId ?: ""
                val email = EnoraKitEngine.baseAppUserInfo?.email ?: ""
                Monetization.startInitialization(
                    lang = lang,
                    userId = userId,
                    email = email,
                    packageName = EnoraKitEngine.baseAppPackageName,
                    versionName = EnoraKitEngine.baseAppVersionName,
                    applicationContext = activity.application,
                    activity = activity,
                    isXpApp = false,
                    shouldShowConsentForTest = EnoraKitEngine.shouldShowConsentForTest,
                    dontShowConsent = EnoraKitEngine.dontShowConsent,
                    showConsent = { shouldShowConsent ->
                        if (shouldShowConsent) {
                            Monetization.showConsentFlow(activity) {
                                startAppFlow()
                            }
                        } else {
                            startAppFlow()
                        }
                    },
                    shouldPrintLogs = EnoraKitEngine.baseAppIsMonetizationLogEnabled,
                    shouldMuteAds = true,
                    bannerRootView = activity.findViewById<ViewGroup>(android.R.id.content)?.rootView,
                    baseAppNameSpace = activity.javaClass.`package`?.name ?: "",
                    enableProductionMode = true,
                    needPrefMigration = false,
                    nativeXmlOne = R.layout.session_lib_ads_monetization_template,
                    nativeXmlThree = if (EnoraKitEngine.shouldShowTestNativeAds) R.layout.session_lib_ads_monetization_template else null,
                    nativeXmlFour = if (EnoraKitEngine.shouldShowTestNativeAds) R.layout.session_lib_ads_monetization_template else null,
                    onProviderInitFlow = { providerInitState ->
                        if (providerInitState.hasAllProvidersInitialized()
                            || providerInitState.atLeastTwoProvidersAreReady()
                            || providerInitState.loadedCount > 0
                            || Monetization.hasLoadedVideoAd()
                            || Monetization.hasLoadedInterstitial()
                        ) {
                            hasProvidersLoadedAds = true

                            /* if (EnoraKitEngine.getLocalCacheHelper()?.haveActiveSession?.not() == true) {
                                 reEnableDownloadFeature()
                             }*/

                            reEnableDownloadFeature()

                            if (isFloatingViewRunning
                                && orbitAdManager?.canStartCycleAds() == false
                                && EnoraKitEngine.getLocalCacheHelper()?.hasActiveSession == true
                                && EnoraKitEngine.baseAppUserInfo?.isOnProduction == true
                                && EnoraKitEngine.getLocalCacheHelper()?.hasYoutubeCase == false
                            ) {
                                parenLifecycleOwner?.lifecycleScope?.launch {
                                    floatingViewStateObserver.emit(
                                        EnoraKitLayerState(
                                            floatingState = EnoraKitLayerUiState.CYCLE_ADS_STARTED
                                        )
                                    )
                                }
                            }
                        } else if (providerInitState.hasAllAdProvidersFailed()) {
                            hasProvidersLoadedAds = true
                            if (EnoraKitEngine.getLocalCacheHelper()?.hasActiveSession == true) {
                                EnoraKitEngine.getEnoraKitBaseInstance()?.hideProgressBar()
                                printLog(
                                    "CheckOrbitAds",
                                    "isAppReadyWithAds : ${Monetization.monetizationConfig?.isAppReadyWithAds}"
                                )
                                if (Monetization.monetizationConfig?.isAppReadyWithAds == false && isFloatingViewRunning) {
                                    onAdFailedToShow(
                                        shouldForceRestart = true,
                                        "hasAllAdProvidersFailed isAppReadyWithAds ${Monetization.monetizationConfig?.isAppReadyWithAds == false}"
                                    )
                                } else if (providerInitState.linkedProviders.count {
                                        it.adLoaderState == AdLoaderDebugger.AdLoaderState.Failed
                                    } == providerInitState.linkedProviders.size) {
                                    onAdFailedToShow(
                                        shouldForceRestart = true,
                                        "hasAllAdProvidersFailed"
                                    )
                                }
                            }
                        } else {
                            /** It is required to force restart the app because the session resumes (starts the overlay) after a force restart.
                             * During this time, if the network is disconnected, CycleAds does not start, and both the ads and the session get stuck,
                             * resulting in ads not being displayed.**/
                            if (activity.isNetworkAvailable().not()) {
                                if (isFloatingViewRunning
                                    && orbitAdManager?.canStartCycleAds() == false
                                    && EnoraKitEngine.getLocalCacheHelper()?.hasActiveSession == true
                                    && EnoraKitEngine.baseAppUserInfo?.isOnProduction == true
                                ) {
                                    onAdFailedToShow(
                                        shouldForceRestart = true,
                                        "HasSessionActive NoInternet"
                                    )
                                }
                            }
                        }
                    },
                    onSecurityException = { securityThreadType, shouldForceRestart ->
                        MainScope().launch {
                            if (securityThreadType == SecurityThreadType.ROOT_DETECTION
                                || securityThreadType == SecurityThreadType.SCRIPT_INJECTION_TOOL_DETECTION
                            ) {
                                activity.showAlertDialog(
                                    titleRes = R.string.session_lib_security_error,
                                    messageRes = R.string.session_lib_error_app_rooted_message,
                                    cancelable = false,
                                    positiveRes = R.string.session_lib_ok,
                                    positiveClick = {
                                        if (shouldForceRestart) {
                                            if (EnoraKitEngine.getLocalCacheHelper()?.hasActiveSession == true) {
                                                EnoraKitEngine.getLocalCacheHelper()
                                                    ?.endSession()
                                            }
                                            onAdFailedToShow(
                                                shouldForceRestart = true,
                                                "Security ForceRestart"
                                            )
                                        }
                                    })
                            } else if (securityThreadType == SecurityThreadType.DEV_MODE_DETECTION) {
                                activity.showAlertDialog(
                                    titleRes = R.string.session_lib_security_error,
                                    messageRes = R.string.session_lib_error_debug_mode_exception,
                                    cancelable = false,
                                    positiveRes = R.string.session_lib_ok,
                                    positiveClick = {

                                    })
                            }

                        }
                    }, onFirebaseEvent = {
                        lifecycleScope.launch {
                            enoraKitUiStateObserver.emit(
                                EnoraKitUiState.OnEnoraKitValueTrackingEvent(
                                    EnoraKitValueTrackingEvent(
                                        eventKey = it.key,
                                        eventValue = it.value
                                    )
                                )
                            )
                        }
                    })
            }
        } else {
            startAppFlow()
        }
    }

    private fun startAppFlow() {
        if (EnoraKitEngine.getEnoraKitBaseInstance()?.wasMonetizationInitialized == false) {
            EnoraKitEngine.getEnoraKitBaseInstance()?.wasMonetizationInitialized = true
            EnoraKitEngine.getEnoraKitBaseInstance()?.hideProgressBar()
            onLibInitialized()
            toggleBannerVisibility(false)
        }
    }

    private fun reEnableDownloadFeature() {
        MainScope().launch {
            if (EnoraKitEngine.baseAppUserInfo?.isOnProduction == true) {
                Monetization.checkIfDownloadFeatureIsAvailable {
                    EnoraKitEngine.getEnoraKitBaseInstance()?.onUserInfoUpdate()
                    Monetization.showDownloadFeatureAppRemovedMessage()
                }
            }
        }
    }

    abstract fun toggleBannerVisibility(isShow: Boolean)

    //Method to trigger interstitial ads
    private fun showInterstitialAds() {
        if (Monetization.hasLoadedInterstitial()) {
            adRetryRequest = 0
            Monetization.showInterstitial()
        } else {
            if (adRequestType == EnoraKitActionAdType.TRIGGER_REWARD_AD) {
                if (canRetryForAds()) {
                    executeDelay(800) { showInterstitialAds() }
                } else {
                    adRequestType = EnoraKitActionAdType.TRIGGER_GENERAL
                    onInterstitialAdsFail(adRequestType)
                }
            } else {
                if (adRequestType != EnoraKitActionAdType.TRIGGER_START_SESSION) {
                    toast(getString(R.string.session_lib_currently_ads_are_not_available))
                }
                onInterstitialAdsFail(adRequestType)
            }
        }
    }


    //Method to trigger reward ads.
    private fun showRewardAds() {
        if (Monetization.hasLoadedVideoAd()) {
            adRetryRequest = 0
            Monetization.showBestAd()
        } else {
            if (adRequestType == EnoraKitActionAdType.TRIGGER_REWARD_AD) {
                if (canRetryForAds()) {
                    executeDelay(800) { showRewardAds() }
                } else {
                    toast(getString(R.string.session_lib_currently_ads_are_not_available))
                    adRequestType = EnoraKitActionAdType.TRIGGER_GENERAL
                    onRewardAdsFailed(adRequestType)
                }
            } else {
                toast(getString(R.string.session_lib_currently_ads_are_not_available))
                onRewardAdsFailed(adRequestType)
            }
        }
    }

    /** Method to trigger ad based on type selected
     * @param type ad type enum for reward/interstitial
     * @param adRequestType type to identify giveaway/referral/offer
     */

    fun triggerGeneralAds(type: AdType, adRequestType: EnoraKitActionAdType) {
        this.adRequestType = adRequestType
        when (adRequestType) {
            EnoraKitActionAdType.TRIGGER_REWARD_AD -> {
                /*monetizationViewModel.getUiState()
                    .handleEvent(MonetizationEvents.RequestAdType(type))*/
            }

            EnoraKitActionAdType.TRIGGER_APP_INSTALL_REWARD -> {
                Monetization.showBestAdForCycleAdsDownloadingAppsFeature()
            }

            else -> {
                showAdBasedOnType(type)
            }
        }
    }


    private fun showAdBasedOnType(type: AdType) {
        if (type == AdType.Interstitial) {
            showInterstitialAds()
        } else {
            showRewardAds()
        }
    }

    /**
     * Method to check for failed ad
     *  request and retry
     */

    private fun canRetryForAds(): Boolean {
        return if (adRetryRequest < maxAdRetryRequest) {
            adRetryRequest += 1
            true
        } else {
            EnoraKitEngine.getEnoraKitBaseInstance()?.hideProgressBar()
            false
        }
    }

    /* *
         * Observer init flow for
         * reward ads, InterstitialAds and withdraw callback.
     */

    private fun initObservers() {
        if (Monetization.getObservers().contains(this).not()) {
            Monetization.addMonetizationObserver(this)
            Monetization.addRewardedAdsObserver(this)
        }
    }


    // Ad callbacks
    override fun onInterstitialAdHidden() {
        if (adRequestType == EnoraKitActionAdType.TRIGGER_REWARD_AD) {
            /*monetizationViewModel.getUiState()
                .handleEvent(MonetizationEvents.RequestAdReward(AdType.Interstitial))*/
        } else {

            onInterstitialAdsCompleted(adRequestType)
        }
        adRequestType = EnoraKitActionAdType.TRIGGER_GENERAL
    }

    fun updateAdsRequestType(adRequestType: EnoraKitActionAdType) {
        this.adRequestType = adRequestType
    }

    override fun onAdFailed(adProvider: AdProvider) {
    }

    override fun onAdLoad() {

    }

    override fun onAdLoaded() {

    }

    override fun onShouldForceFinishTheApp() {
        super.onShouldForceFinishTheApp()
        //activity?.forceRestart()
        onAdFailedToShow(shouldForceRestart = true, "onShouldForceFinishTheApp")
    }


    override fun onRewarded() {
        when (adRequestType) {
            EnoraKitActionAdType.TRIGGER_REWARD_AD -> {
                /*monetizationViewModel.getUiState()
                    .handleEvent(MonetizationEvents.RequestAdReward(AdType.Rewarded))*/
            }

            EnoraKitActionAdType.TRIGGER_START_SESSION -> {
                // Do nothing
            }

            else -> {
                if (isInForeground) {
                    onRewardAdsCompleted(adRequestType)
                    adRequestType = EnoraKitActionAdType.TRIGGER_GENERAL
                } else {
                    wasRewardAdCompleted = true
                }
            }
        }
    }


    /**
     * On reward ad close.
     */
    override fun onAdClosed() {
        super.onAdClosed()
        if (adRequestType == EnoraKitActionAdType.TRIGGER_START_SESSION) {
            onRewardAdsCompleted(adRequestType)
        }
        adRequestType = EnoraKitActionAdType.TRIGGER_GENERAL
    }

    override fun onAdLimitReached(rewardLimitationDataConfig: RewardLimitationDataConfig) {
        printLog("CheckOrbitAds", "Daily limit reached 1")

        if (isFloatingViewRunning) {
            if (EnoraKitEngine.baseAppUserInfo?.dailyEarningLimitReached == false) {
                orbitAdManager?.stopCycleAds()
                orbitAdManager?.cancelYoutubePlayback()
                parenLifecycleOwner?.lifecycleScope?.launch {
                    floatingViewStateObserver.emit(
                        EnoraKitLayerState(
                            floatingState = EnoraKitLayerUiState.LIMIT_REACHED
                        )
                    )
                }
            }
            EnoraKitEngine.baseAppUserInfo?.dailyEarningLimitReached = true
        } else if (EnoraKitEngine.baseAppUserInfo?.showOrbitAds == true) {
            EnoraKitEngine.baseAppUserInfo?.dailyEarningLimitReached = true
            activity?.let { killApp(it) }
        } else {
            if (EnoraKitEngine.baseAppUserInfo?.dailyEarningLimitReached == false) {
                EnoraKitEngine.baseAppUserInfo?.dailyEarningLimitReached = true
                if (adRequestType == EnoraKitActionAdType.TRIGGER_START_SESSION) {
                    onRewardAdsFailed(adRequestType)
                    //checkAndStartSession()
                } else {
                    checkDailyLimitReached(shouldCheckAdLoaded = false) {}
                }
            }
        }
    }

    override fun getMonetizationConfig(monetizationConfig: MonetizationConfig?) {
        super.getMonetizationConfig(monetizationConfig)
        EnoraKitEngine.nativeAdsRefreshTime = monetizationConfig?.fbAdConfig?.nativeAdsRefreshTime ?: 60_000
        if (monetizationConfig?.rewardLimitationDataConfig != null) {
            printLog("CheckOrbitAds", "Daily limit reached 2")
            EnoraKitEngine.baseAppUserInfo?.dailyEarningLimitReached = true
            if (EnoraKitEngine.baseAppUserInfo?.showOrbitAds == true) {
                activity?.let { killApp(it) }
            }
        }
    }

    private var mDailyLimitDialog: AlertDialog? = null
    fun checkDailyLimitReached(shouldCheckAdLoaded: Boolean, startSession: (Boolean) -> Unit) {
        parenLifecycleOwner?.lifecycleScope?.launch {
            withContext(Dispatchers.Main) {
                when {
                    EnoraKitEngine.baseAppUserInfo?.showOrbitAds == true -> {
                        startSession(true)
                    }

                    EnoraKitEngine.baseAppUserInfo?.dailyEarningLimitReached == true -> {
                        if (mDailyLimitDialog?.isShowing == true || isFloatingViewRunning) return@withContext
                        mDailyLimitDialog = activity?.showAlertDialog(
                            titleRes = R.string.session_lib_daily_limit_reached,
                            messageRes = R.string.session_lib_daily_limit_reached_message,
                            positiveRes = R.string.session_lib_ok,
                            cancelable = false,
                            showClose = true,
                            positiveClick = {
                                /** This method should be for the hide progressbar of the home page**/
                                if (adRequestType == EnoraKitActionAdType.NONE) {
                                    onRewardAdsFailed(adRequestType)
                                }
                                registerAppRestartScheduler()
                                startSession(true)
                            },
                            negativeClick = {
                                EnoraKitEngine.getLocalCacheHelper()?.endSession()
                                cancelAppRestartWorker()
                                /** This method should be for the hide progressbar of the home page**/
                                if (adRequestType == EnoraKitActionAdType.NONE) {
                                    onRewardAdsFailed(adRequestType)
                                }
                                startSession(false)
                            },
                            onCancel = {
                                EnoraKitEngine.getLocalCacheHelper()?.endSession()
                                cancelAppRestartWorker()
                                /** This method should be for the hide progressbar of the home page**/
                                if (adRequestType == EnoraKitActionAdType.NONE) {
                                    onRewardAdsFailed(adRequestType)
                                }
                                startSession(false)
                            })
                    }

                    ((Monetization.hasLoadedVideoAd().not() || Monetization.hasLoadedInterstitial()
                        .not()) && shouldCheckAdLoaded) -> {
                        startSession(false)
                    }

                    else -> {
                        startSession(true)
                    }
                }
            }
        }
    }

    override fun onUpdateUserFromNextAdReward(
        rewardForNextAdResponse: RewardForNextAdResponse,
        packageNameToOpen: String?,
    ) {
        super.onUpdateUserFromNextAdReward(rewardForNextAdResponse, packageNameToOpen)
        rewardForNextAdResponse.let { earning ->
            val credits = earning.credits?.toDouble() ?: 0.0
            val userBalance = if (earning.userBalance.isNotNullOrEmpty()
                && earning.userBalance.equals("null").not()
            ) {
                earning.userBalance?.toDouble() ?: 0.0
            } else {
                0.0
            }
            parenLifecycleOwner?.lifecycleScope?.launch {
                enoraKitUiStateObserver.emit(
                    EnoraKitUiState.OnEarnedAdditionalReward(
                        EnoraKitIncentives(
                            credits = credits,
                            userBalance = userBalance,
                            userBalanceDouble = userBalance
                        )
                    )
                )
            }
        }
        /*onUserInfoUpdated()*/
        activity?.let { activity ->
            packageNameToOpen?.let {
                val startIntent =
                    activity.packageManager.getLaunchIntentForPackage(packageNameToOpen)
                if (startIntent != null) {
                    startActivity(startIntent)
                }
            }
        }
    }

    fun onUserInfoUpdated() {

    }

    override fun onPendingRewardFaceTecVerification(pendingRewardData: PendingRewardData?) {
        if (EnoraKitEngine.getLocalCacheHelper()?.hasActiveSession == false && isFloatingViewRunning.not()) {
            pendingRewardData?.let {
                parenLifecycleOwner?.lifecycleScope?.launch {
                    val rewardData = EnoraKitDeferredData(
                        title = it.title,
                        subtitle = it.subtitle,
                        description = it.description,
                        reward = it.reward,
                        earnedCredits = it.earnedCredits
                    )
                    enoraKitUiStateObserver.emit(
                        EnoraKitUiState.OnPendingRewardFaceTecVerification(rewardData)
                    )
                }
            }
        }
    }


    override fun onLibReadyToLoadDebugger() {
        super.onLibReadyToLoadDebugger()
        parenLifecycleOwner?.lifecycleScope?.launch {
            enoraKitUiStateObserver.emit(EnoraKitUiState.OnEnabledDebugOption)
        }
        toggleBannerVisibility(false)
    }

    override fun onDownloadFeatureStateChange(isAvailable: Boolean) {
        super.onDownloadFeatureStateChange(isAvailable)
        EnoraKitEngine.hasDownLoadFeatureEnabled = isAvailable
        parenLifecycleOwner?.lifecycleScope?.launch {
            enoraKitUiStateObserver.emit(EnoraKitUiState.OnEnabledDownloadFeature(isAvailable))
        }
    }

    override fun onFacebookLoginRewardAvailable(shouldShow: Boolean) {
        super.onFacebookLoginRewardAvailable(shouldShow)
        parenLifecycleOwner?.lifecycleScope?.launch {
            enoraKitUiStateObserver.emit(
                EnoraKitUiState.OnEnabledFacebookLoginFeature(
                    shouldShow
                )
            )
        }
    }

    override fun onYoutubeRewardAvailability(
        isFeatureAvialble: Boolean, shouldShowFlowOnStart: Boolean
    ) {
        super.onYoutubeRewardAvailability(isFeatureAvialble, shouldShowFlowOnStart)
        parenLifecycleOwner?.lifecycleScope?.launch {
            if (isFeatureAvialble) {
                if (shouldShowFlowOnStart
                    && EnoraKitEngine.baseAppUserInfo?.isOnProduction == true
                    && EnoraKitEngine.getLocalCacheHelper()?.hasActiveSession == false
                ) {
                    EnoraKitEngine.openYouTubeRewardFeature()
                } else {
                    delay(10)
                    enoraKitUiStateObserver.emit(EnoraKitUiState.OnTriggerRatingFlow)
                }

            } else {
                enoraKitUiStateObserver.emit(EnoraKitUiState.OnTriggerRatingFlow)
            }
            delay(10)
            enoraKitUiStateObserver.emit(
                EnoraKitUiState.OnEnabledYoutubeRewardFeature(
                    isFeatureViable = isFeatureAvialble
                )
            )
        }
    }
}