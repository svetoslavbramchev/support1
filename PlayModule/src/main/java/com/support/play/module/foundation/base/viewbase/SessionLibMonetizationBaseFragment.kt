package com.support.play.module.foundation.base.viewbase

import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.support.play.module.R
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.buildora.SessionLibManager.floatingViewStateObserver
import com.support.play.module.buildora.SessionLibManager.sessionLibUiStateObserver
import com.support.play.module.foundation.base.AdRequestType
import com.support.play.module.foundation.base.RewardAdsListener
import com.support.play.module.foundation.extension.isNetworkAvailable
import com.support.play.module.foundation.extension.isNotNullOrEmpty
import com.support.play.module.foundation.extension.showAlertDialog
import com.support.play.module.foundation.extension.toast
import com.support.play.module.foundation.model.LibMonetizationFirebaseEvent
import com.support.play.module.foundation.model.SessionLibAdditionalEarning
import com.support.play.module.presentation.earning.model.SessionLibPendingRewardData
import com.support.play.module.presentation.earning.service.SessionLibAdvanceBaseFloatingViewManager.Companion.isFloatingViewRunning
import com.support.play.module.presentation.earning.service.SessionLibFloatingViewState
import com.support.play.module.presentation.earning.state.SessionLibFloatingState
import com.support.play.module.presentation.earning.state.SessionLibUiState
import com.support.play.module.presentation.home.SessionLibHomeFragment.Companion.parenLifecycleOwner
import com.support.play.module.toolkit.SessionLibViewUtil.executeDelay
import com.support.play.module.toolkit.SessionLibViewUtil.killApp
import com.support.play.module.toolkit.SessionLibViewUtil.printLog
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

internal abstract class SessionLibMonetizationBaseFragment : SessionLibBaseFragment(), Observer,
    RewardedVideosListener {
    /*private val monetizationViewModel: MonetizationViewModel by viewModels()*/

    //Local vars
    private var adRetryRequest: Int = 0
    private val maxAdRetryRequest: Int = 15

    private var wasOfferStarted: Boolean = false
    private var isInForeground: Boolean = false
    private var adRequestType: AdRequestType = AdRequestType.TRIGGER_GENERAL
    private var videoAdEarnedCoins: SessionLibAdditionalEarning? = null
    private var wasRewardAdCompleted: Boolean = false
    protected var hasProvidersLoadedAds: Boolean = false

    // Callbacks
    open fun onInterstitialAdsCompleted(adRequestType: AdRequestType) {}
    open fun onRewardAdsCompleted(adRequestType: AdRequestType) {}
    open fun onInterstitialAdsFail(adRequestType: AdRequestType) {}
    open fun onRewardAdsFailed(adRequestType: AdRequestType) {}
    open fun onLibInitialized() {}
    open fun checkAndStartSession() {}
    open fun refetchConfigAfterSessionEnd() {}
    override fun initData() {
        if (SessionLibManager.baseAppShouldInitDefaultMonetization) {
            initMonetization()
        }
        initObservers()
        observerStateFlowCallback()
    }

    fun registerInterstitialAdListener(adsListener: RewardAdsListener) {}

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
        if (SessionLibManager.getSessionLibBaseInstance()?.wasMonetizationInitialized == true) {
            parenLifecycleOwner?.lifecycleScope?.launch {
                activity?.let {
                    delay(100)
                    Monetization.onResume(it)
                }
            }
        }
        if (wasRewardAdCompleted) {
            if (adRequestType == AdRequestType.TRIGGER_START_SESSION) {
                onRewardAdsCompleted(adRequestType)
                adRequestType = AdRequestType.TRIGGER_GENERAL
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
        if (SessionLibManager.getSessionLibBaseInstance()?.wasMonetizationInitialized == false) {
            SessionLibManager.getSessionLibBaseInstance()?.showProgressBar()
            toggleBannerVisibility(false)
            activity?.let { activity ->
                printLog("Init", "MonetizationInit")
                val lang = SessionLibManager.baseAppLanguageCode
                val userId = SessionLibManager.baseAppUserInfo?.userId ?: ""
                val email = SessionLibManager.baseAppUserInfo?.email ?: ""
                Monetization.startInitialization(
                    lang = lang,
                    userId = userId,
                    email = email,
                    packageName = SessionLibManager.baseAppPackageName,
                    versionName = SessionLibManager.baseAppVersionName,
                    applicationContext = activity.application,
                    activity = activity,
                    isXpApp = false,
                    shouldShowConsentForTest = SessionLibManager.shouldShowConsentForTest,
                    dontShowConsent = SessionLibManager.dontShowConsent,
                    showConsent = { shouldShowConsent ->
                        if (shouldShowConsent) {
                            Monetization.showConsentFlow(activity) {
                                startAppFlow()
                            }
                        } else {
                            startAppFlow()
                        }
                    },
                    shouldPrintLogs = SessionLibManager.baseAppIsMonetizationLogEnabled,
                    shouldMuteAds = true,
                    bannerRootView = activity.findViewById<ViewGroup>(android.R.id.content)?.rootView,
                    baseAppNameSpace = activity.javaClass.`package`?.name ?: "",
                    enableProductionMode = true,
                    needPrefMigration = false,
                    nativeXmlOne = R.layout.session_lib_ads_monetization_template,
                    nativeXmlThree = if (SessionLibManager.shouldShowTestNativeAds) R.layout.session_lib_ads_monetization_template else null,
                    nativeXmlFour = if (SessionLibManager.shouldShowTestNativeAds) R.layout.session_lib_ads_monetization_template else null,
                    onProviderInitFlow = { providerInitState ->
                        if (providerInitState.hasAllProvidersInitialized()
                            || providerInitState.atLeastTwoProvidersAreReady()
                            || providerInitState.loadedCount > 0
                            || Monetization.hasLoadedVideoAd()
                            || Monetization.hasLoadedInterstitial()
                        ) {
                            hasProvidersLoadedAds = true

                            /* if (SessionLibManager.getLocalCacheHelper()?.haveActiveSession?.not() == true) {
                                 reEnableDownloadFeature()
                             }*/

                            reEnableDownloadFeature()

                            if (isFloatingViewRunning
                                && cycleAdManager?.canStartCycleAds() == false
                                && SessionLibManager.getLocalCacheHelper()?.hasActiveSession == true
                                && SessionLibManager.baseAppUserInfo?.isOnProduction == true
                                && SessionLibManager.getLocalCacheHelper()?.hasYoutubeCase == false
                            ) {
                                parenLifecycleOwner?.lifecycleScope?.launch {
                                    floatingViewStateObserver.emit(
                                        SessionLibFloatingViewState(
                                            floatingState = SessionLibFloatingState.CYCLE_ADS_STARTED
                                        )
                                    )
                                }
                            }
                        } else if (providerInitState.hasAllAdProvidersFailed()) {
                            hasProvidersLoadedAds = true
                            if (SessionLibManager.getLocalCacheHelper()?.hasActiveSession == true) {
                                SessionLibManager.getSessionLibBaseInstance()?.hideProgressBar()
                                printLog(
                                    "CheckCycleAds",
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
                                    && cycleAdManager?.canStartCycleAds() == false
                                    && SessionLibManager.getLocalCacheHelper()?.hasActiveSession == true
                                    && SessionLibManager.baseAppUserInfo?.isOnProduction == true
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
                                            if (SessionLibManager.getLocalCacheHelper()?.hasActiveSession == true) {
                                                SessionLibManager.getLocalCacheHelper()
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
                            sessionLibUiStateObserver.emit(
                                SessionLibUiState.OnMonetizationFirebaseEvent(
                                    LibMonetizationFirebaseEvent(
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
        if (SessionLibManager.getSessionLibBaseInstance()?.wasMonetizationInitialized == false) {
            SessionLibManager.getSessionLibBaseInstance()?.wasMonetizationInitialized = true
            SessionLibManager.getSessionLibBaseInstance()?.hideProgressBar()
            onLibInitialized()
            toggleBannerVisibility(false)
        }
    }

    private fun reEnableDownloadFeature() {
        MainScope().launch {
            if (SessionLibManager.baseAppUserInfo?.isOnProduction == true) {
                Monetization.checkIfDownloadFeatureIsAvailable {
                    SessionLibManager.getSessionLibBaseInstance()?.onUserInfoUpdate()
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
            if (adRequestType == AdRequestType.TRIGGER_REWARD_AD) {
                if (canRetryForAds()) {
                    executeDelay(800) { showInterstitialAds() }
                } else {
                    adRequestType = AdRequestType.TRIGGER_GENERAL
                    onInterstitialAdsFail(adRequestType)
                }
            } else {
                if (adRequestType != AdRequestType.TRIGGER_START_SESSION) {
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
            if (adRequestType == AdRequestType.TRIGGER_REWARD_AD) {
                if (canRetryForAds()) {
                    executeDelay(800) { showRewardAds() }
                } else {
                    toast(getString(R.string.session_lib_currently_ads_are_not_available))
                    adRequestType = AdRequestType.TRIGGER_GENERAL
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

    fun triggerGeneralAds(type: AdType, adRequestType: AdRequestType) {
        this.adRequestType = adRequestType
        when (adRequestType) {
            AdRequestType.TRIGGER_REWARD_AD -> {
                /*monetizationViewModel.getUiState()
                    .handleEvent(MonetizationEvents.RequestAdType(type))*/
            }

            AdRequestType.TRIGGER_APP_INSTALL_REWARD -> {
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
            SessionLibManager.getSessionLibBaseInstance()?.hideProgressBar()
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
        if (adRequestType == AdRequestType.TRIGGER_REWARD_AD) {
            /*monetizationViewModel.getUiState()
                .handleEvent(MonetizationEvents.RequestAdReward(AdType.Interstitial))*/
        } else {

            onInterstitialAdsCompleted(adRequestType)
        }
        adRequestType = AdRequestType.TRIGGER_GENERAL
    }

    fun updateAdsRequestType(adRequestType: AdRequestType) {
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
            AdRequestType.TRIGGER_REWARD_AD -> {
                /*monetizationViewModel.getUiState()
                    .handleEvent(MonetizationEvents.RequestAdReward(AdType.Rewarded))*/
            }

            AdRequestType.TRIGGER_START_SESSION -> {
                // Do nothing
            }

            else -> {
                if (isInForeground) {
                    onRewardAdsCompleted(adRequestType)
                    adRequestType = AdRequestType.TRIGGER_GENERAL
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
        if (adRequestType == AdRequestType.TRIGGER_START_SESSION) {
            onRewardAdsCompleted(adRequestType)
        }
        adRequestType = AdRequestType.TRIGGER_GENERAL
    }

    override fun onAdLimitReached(rewardLimitationDataConfig: RewardLimitationDataConfig) {
        printLog("CheckCycleAds", "Daily limit reached 1")

        if (isFloatingViewRunning) {
            if (SessionLibManager.baseAppUserInfo?.dailyEarningLimitReached == false) {
                cycleAdManager?.stopCycleAds()
                cycleAdManager?.cancelYoutubePlayback()
                parenLifecycleOwner?.lifecycleScope?.launch {
                    floatingViewStateObserver.emit(
                        SessionLibFloatingViewState(
                            floatingState = SessionLibFloatingState.LIMIT_REACHED
                        )
                    )
                }
            }
            SessionLibManager.baseAppUserInfo?.dailyEarningLimitReached = true
        } else if (SessionLibManager.baseAppUserInfo?.showCycleAds == true) {
            SessionLibManager.baseAppUserInfo?.dailyEarningLimitReached = true
            activity?.let { killApp(it) }
        } else {
            if (SessionLibManager.baseAppUserInfo?.dailyEarningLimitReached == false) {
                SessionLibManager.baseAppUserInfo?.dailyEarningLimitReached = true
                if (adRequestType == AdRequestType.TRIGGER_START_SESSION) {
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
        SessionLibManager.nativeAdsRefreshTime = monetizationConfig?.fbAdConfig?.nativeAdsRefreshTime ?: 60_000
        if (monetizationConfig?.rewardLimitationDataConfig != null) {
            printLog("CheckCycleAds", "Daily limit reached 2")
            SessionLibManager.baseAppUserInfo?.dailyEarningLimitReached = true
            if (SessionLibManager.baseAppUserInfo?.showCycleAds == true) {
                activity?.let { killApp(it) }
            }
        }
    }

    private var mDailyLimitDialog: AlertDialog? = null
    fun checkDailyLimitReached(shouldCheckAdLoaded: Boolean, startSession: (Boolean) -> Unit) {
        parenLifecycleOwner?.lifecycleScope?.launch {
            withContext(Dispatchers.Main) {
                when {
                    SessionLibManager.baseAppUserInfo?.showCycleAds == true -> {
                        startSession(true)
                    }

                    SessionLibManager.baseAppUserInfo?.dailyEarningLimitReached == true -> {
                        if (mDailyLimitDialog?.isShowing == true || isFloatingViewRunning) return@withContext
                        mDailyLimitDialog = activity?.showAlertDialog(
                            titleRes = R.string.session_lib_daily_limit_reached,
                            messageRes = R.string.session_lib_daily_limit_reached_message,
                            positiveRes = R.string.session_lib_ok,
                            cancelable = false,
                            showClose = true,
                            positiveClick = {
                                /** This method should be for the hide progressbar of the home page**/
                                if (adRequestType == AdRequestType.NONE) {
                                    onRewardAdsFailed(adRequestType)
                                }
                                registerAppRestartScheduler()
                                startSession(true)
                            },
                            negativeClick = {
                                SessionLibManager.getLocalCacheHelper()?.endSession()
                                cancelAppRestartWorker()
                                /** This method should be for the hide progressbar of the home page**/
                                if (adRequestType == AdRequestType.NONE) {
                                    onRewardAdsFailed(adRequestType)
                                }
                                startSession(false)
                            },
                            onCancel = {
                                SessionLibManager.getLocalCacheHelper()?.endSession()
                                cancelAppRestartWorker()
                                /** This method should be for the hide progressbar of the home page**/
                                if (adRequestType == AdRequestType.NONE) {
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
                sessionLibUiStateObserver.emit(
                    SessionLibUiState.OnEarnedAdditionalReward(
                        SessionLibAdditionalEarning(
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
        if (SessionLibManager.getLocalCacheHelper()?.hasActiveSession == false && isFloatingViewRunning.not()) {
            pendingRewardData?.let {
                parenLifecycleOwner?.lifecycleScope?.launch {
                    val rewardData = SessionLibPendingRewardData(
                        title = it.title,
                        subtitle = it.subtitle,
                        description = it.description,
                        reward = it.reward,
                        earnedCredits = it.earnedCredits
                    )
                    sessionLibUiStateObserver.emit(
                        SessionLibUiState.OnPendingRewardFaceTecVerification(rewardData)
                    )
                }
            }
        }
    }


    override fun onLibReadyToLoadDebugger() {
        super.onLibReadyToLoadDebugger()
        parenLifecycleOwner?.lifecycleScope?.launch {
            sessionLibUiStateObserver.emit(SessionLibUiState.OnEnabledDebugOption)
        }
        toggleBannerVisibility(false)
    }

    override fun onDownloadFeatureStateChange(isAvailable: Boolean) {
        super.onDownloadFeatureStateChange(isAvailable)
        SessionLibManager.hasDownLoadFeatureEnabled = isAvailable
        parenLifecycleOwner?.lifecycleScope?.launch {
            sessionLibUiStateObserver.emit(SessionLibUiState.OnEnabledDownloadFeature(isAvailable))
        }
    }

    override fun onFacebookLoginRewardAvailable(shouldShow: Boolean) {
        super.onFacebookLoginRewardAvailable(shouldShow)
        parenLifecycleOwner?.lifecycleScope?.launch {
            sessionLibUiStateObserver.emit(
                SessionLibUiState.OnEnabledFacebookLoginFeature(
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
                    && SessionLibManager.baseAppUserInfo?.isOnProduction == true
                    && SessionLibManager.getLocalCacheHelper()?.hasActiveSession == false
                ) {
                    SessionLibManager.openYouTubeRewardFeature()
                } else {
                    delay(10)
                    sessionLibUiStateObserver.emit(SessionLibUiState.OnTriggerRatingFlow)
                }

            } else {
                sessionLibUiStateObserver.emit(SessionLibUiState.OnTriggerRatingFlow)
            }
            delay(10)
            sessionLibUiStateObserver.emit(
                SessionLibUiState.OnEnabledYoutubeRewardFeature(
                    isFeatureViable = isFeatureAvialble
                )
            )
        }
    }
}