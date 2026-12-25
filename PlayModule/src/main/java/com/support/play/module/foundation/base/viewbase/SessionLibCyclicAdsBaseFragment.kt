package com.support.play.module.foundation.base.viewbase

import android.os.Process
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.support.play.module.R
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.buildora.SessionLibManager.clearLibUiStateState
import com.support.play.module.buildora.SessionLibManager.floatingViewStateObserver
import com.support.play.module.buildora.SessionLibManager.resetAllStates
import com.support.play.module.buildora.SessionLibManager.sessionLibUiStateObserver
import com.support.play.module.persistentcache.SessionLibSharedPrefConstant.REQUEST_DOUBLE_REVENUE
import com.support.play.module.foundation.base.SessionLibAdvanceBaseViewModel
import com.support.play.module.foundation.extension.forceRestart
import com.support.play.module.foundation.extension.hasOverLayPermissionGranted
import com.support.play.module.foundation.extension.showAlertDialog
import com.support.play.module.foundation.extension.toJson
import com.support.play.module.presentation.earning.event.SessionLibEarningEvent
import com.support.play.module.presentation.earning.service.SessionLibAdvanceBaseFloatingViewManager.Companion.isFloatingViewRunning
import com.support.play.module.presentation.earning.service.SessionLibFloatingViewManager
import com.support.play.module.presentation.earning.service.SessionLibFloatingViewState
import com.support.play.module.presentation.earning.state.SessionLibFloatingState
import com.support.play.module.presentation.earning.state.SessionLibUiState
import com.support.play.module.presentation.earning.viewmodel.SessionLibEarningViewModel
import com.support.play.module.presentation.home.SessionLibHomeFragment.Companion.parenLifecycleOwner
import com.support.play.module.toolkit.SessionLibViewUtil.checkIfCurrentForegroundActivityIsApp
import com.support.play.module.toolkit.SessionLibViewUtil.killApp
import com.support.play.module.toolkit.SessionLibViewUtil.printLog
import com.support.play.module.toolkit.SessionLibViewUtil.restartApp
import com.monetizationlib.data.Monetization
import com.monetizationlib.data.ViewExtensions.clickOnRandomPosOfTheScreen
import com.monetizationlib.data.manager.AdsManager
import com.monetizationlib.data.manager.SessionStartManager
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch


internal abstract class SessionLibCyclicAdsBaseFragment : SessionLibMonetizationBaseFragment() {

    private val LOG_TAG: String = "CheckCycleAds"
    private val mSessionViewModel: SessionLibEarningViewModel by viewModels()
    open fun openDoubleRevenueFeature() {}

    override fun initData() {
        super.initData()
        observeSessionEvents()
        manageFloatingViewState()
    }

    private var retryLimit = 0
    override fun onLibInitialized() {
        parenLifecycleOwner?.lifecycleScope?.let { lifecycleScope ->
            if (cycleAdManager == null) {
                activity?.let { activity ->
                    AdsManager().setUpCycleAdConfig(
                        activityRef = activity as AppCompatActivity,
                        lifecycleScope = lifecycleScope,
                        shouldMuteAds = true
                    ).prepare { instance ->
                        if (instance != null) {
                            cycleAdManager = instance
                            if (SessionLibManager.baseAppUserInfo?.showCycleAds == true) {
                                checkIfSessionIsActive()
                            }
                            observerCycleAdCallbacks()
                            lifecycleScope.launch {
                                sessionLibUiStateObserver.emit(SessionLibUiState.OnLibInitialized)
                            }
                        } else {
                            if (retryLimit < 3) {
                                retryLimit += 1
                                onLibInitialized()
                            }
                        }
                    }
                }
            }
        }
    }

    @OptIn(DelicateCoroutinesApi::class)
    private fun observerCycleAdCallbacks() {
        parenLifecycleOwner?.lifecycleScope?.launch {
            parenLifecycleOwner?.lifecycle?.repeatOnLifecycle(Lifecycle.State.CREATED) {
                cycleAdManager?.cyclicAdsCallback?.collectLatest {
                    printLog(LOG_TAG, "$it")
                    when (it) {
                        AdsManager.CheckAdsLoadedCallBack.AdsShown -> {
                            printLog(LOG_TAG, "BaseApp: AdShown")
                            mSessionViewModel.getSessionUiState()
                                .handleEvent(SessionLibEarningEvent.RequestRewardForAd)
                            cancelAppRestartWorker()
                        }

                        is AdsManager.CheckAdsLoadedCallBack.ActionOnAd -> {
                            printLog(LOG_TAG, "BaseApp: ClickTriggered")
                            if (it.performManualAction) {
                                GlobalScope.launch(Dispatchers.Main) {
                                    SessionLibManager.getSessionLibBaseInstance()?.isCyclicAdsClicked =
                                        true
                                    if (checkIfCurrentForegroundActivityIsApp().not()) {
                                        SessionLibManager.getSessionLibBaseInstance()?.currentForegroundView?.get()
                                            ?.clickOnRandomPosOfTheScreen()
                                    }
                                    delay(1500)
                                    SessionLibManager.getSessionLibBaseInstance()?.isCyclicAdsClicked =
                                        false
                                }
                            }
                        }

                        is AdsManager.CheckAdsLoadedCallBack.BringAppToFront -> {
                            GlobalScope.launch(Dispatchers.Main) {
                                if (SessionLibManager.baseAppUserInfo?.showCycleAds == true || SessionLibManager.getLocalCacheHelper()?.hasActiveSession == true) {
                                    printLog(LOG_TAG, "BaseApp:BringAppToFront")
                                    activity?.let { activity -> restartApp(activity) }
                                    delay(800)
                                    it.onAppBroughtToFront()
                                }
                            }
                        }

                        is AdsManager.CheckAdsLoadedCallBack.RestartApp -> {
                            MainScope().launch {
                                printLog(LOG_TAG, "BaseApp:ForceRestart")
                                if (SessionLibManager.baseAppUserInfo?.dailyEarningLimitReached == false) {
                                    onAdFailedToShow(shouldForceRestart = true, it.strMessage)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun checkAndStartSession() {
        if (SessionLibManager.baseAppUserInfo?.isOnProduction == false) {
            checkSessionIsEnabled()
        } else {
            checkIfSessionIsActive()
        }
    }

    internal fun checkIfSessionIsActive() {
        SessionLibManager.getSessionLibBaseInstance()?.hideProgressBar()
        if (SessionLibManager.getLocalCacheHelper()?.hasActiveSession == true) {
            checkDailyLimitReached(shouldCheckAdLoaded = false) { startSession ->
                if (startSession) {
                    checkSessionIsEnabled()
                }
            }
        } else if (canStartCycleAds()) {
            checkDailyLimitReached(shouldCheckAdLoaded = false) { startSession ->
                if (startSession) {
                    loadAutoAds()
                }
            }
        } else {
            cancelAppRestartWorker()
        }
    }

    private fun observeSessionEvents() {
        parenLifecycleOwner?.lifecycleScope?.launch {
            parenLifecycleOwner?.lifecycle?.repeatOnLifecycle(Lifecycle.State.CREATED) {
                mSessionViewModel.getSessionUiState().collectLatest { sessionUiState ->
                    printLog(LOG_TAG, "SessionEvent : ${sessionUiState.toJson()}")
                    when (sessionUiState.loadingState.first) {
                        SessionLibAdvanceBaseViewModel.LoadingType.GET_CYCLE_AD_REWARD -> {
                            if (sessionUiState.loadingState.second == SessionLibAdvanceBaseViewModel.LoadingState.COMPLETED) {
                                onUserInfoUpdated()
                                if (SessionLibManager.baseAppUserInfo?.showCycleAds == true &&
                                    SessionLibManager.getLocalCacheHelper()?.hasActiveSession == false &&
                                    sessionUiState.cycleAdsEarning?.stopRentAppCycleAds == true &&
                                    checkIfCurrentForegroundActivityIsApp().not()
                                ) {
                                    SessionLibManager.baseAppUserInfo?.showCycleAds = false
                                    activity?.let { activity ->
                                        val processId = Process.getUidForName(activity.packageName)
                                        killApp(activity, posId = processId)
                                    }
                                }

                                sessionUiState.cycleAdsEarning?.youtubePlaybackDetails?.let { youtubePlaybackDetails ->
                                    activity?.let { activity ->
                                        if (SessionLibManager.getLocalCacheHelper()?.hasActiveSession == true
                                            && SessionLibManager.getLocalCacheHelper()?.hasYoutubeCase == false
                                        ) {
                                            GlobalScope.launch(Dispatchers.Main) {
                                                SessionLibManager.getLocalCacheHelper()
                                                    ?.pauseSession()
                                                cycleAdManager?.stopCycleAds()
                                                delay(100)
                                                cycleAdManager?.youtubePlaybackTrigger(
                                                    activityRef = activity as AppCompatActivity,
                                                    youtubePlaybackDetails = youtubePlaybackDetails,
                                                    onYoutubePlaybackLogs = { requestParam ->
                                                        mSessionViewModel.sentYoutubePlaybackLogs(
                                                            requestParam
                                                        )
                                                    }, onFlowComplete = {
                                                        SessionLibManager.getLocalCacheHelper()
                                                            ?.resumeSession()
                                                    })
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        else -> {

                        }
                    }
                }
            }
        }
    }


    /**
     * Cyclic ad flow setup.
     */
    private fun checkSessionIsEnabled() {
        if (SessionLibManager.baseAppUserInfo?.isOnProduction == true) {
           /* if (activity?.hasPostNotificationPermissionGranted() == true) {
                if (activity?.hasOverLayPermissionGranted() == false) {
                    requestOverlayPermission { isGranted ->
                        if (isGranted) {
                            showFloatingViewService()
                        }
                    }
                } else {
                    showFloatingViewService()
                }
            } else {
                triggerNotificationPermission { isGranted ->
                    if (isGranted) {
                        checkSessionIsEnabled()
                    } else {
                        SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession = false
                        SessionLibManager.getLocalCacheHelper()?.endSession()
                        parenLifecycleOwner?.lifecycleScope?.launch {
                            sessionLibUiStateObserver.emit(SessionLibUiState.OnResumeHome)
                        }
                    }
                }
            }*/
            if (activity?.hasOverLayPermissionGranted() == false) {
                requestOverlayPermission { isGranted ->
                    if (isGranted) {
                        showFloatingViewService()
                    }
                }
            } else {
                showFloatingViewService()
            }
        } else {
            if (SessionLibManager.getLocalCacheHelper()?.hasActiveSession == true) {
                if (SessionLibManager.isNormalMode()) {
                    SessionLibManager.getLocalCacheHelper()?.endSession()
                }
                parenLifecycleOwner?.lifecycleScope?.launch {
                    sessionLibUiStateObserver.emit(SessionLibUiState.OnSessionGameStart)
                    delay(5)
                    clearLibUiStateState()
                }
            }
        }
    }

    private fun canStartCycleAds(): Boolean {
        return SessionLibManager.baseAppUserInfo?.showCycleAds == true && SessionLibManager.baseAppUserInfo?.dailyEarningLimitReached == false
    }

    /**
     * Cycle to load ads.
     */
    private fun loadAutoAds() {
        if (cycleAdManager?.canStartCycleAds()?.not() == true) {
            printLog(LOG_TAG, "SessionStarted")
            cycleAdManager?.setCanStartCycleAds(isFloatingViewRunning || canStartCycleAds())
            cycleAdManager?.startCycleAds()
        }
    }

    @OptIn(DelicateCoroutinesApi::class)
    override fun onAdFailedToShow(shouldForceRestart: Boolean, strMessage: String) {
        GlobalScope.launch(Dispatchers.Main) {
            if (shouldForceRestart) {
                printLog(LOG_TAG, "OnAdFailedToShowForceRestart $strMessage")
                Monetization.saveForceRestartReason(strMessage)
                if (isFloatingViewRunning) {
                    floatingViewStateObserver.emit(
                        SessionLibFloatingViewState(
                            floatingState = SessionLibFloatingState.REQUIRE_FORCE_RESTART
                        )
                    )
                    cycleAdManager?.stopCycleAds()
                    cycleAdManager?.cancelYoutubePlayback()
                } else {
                    delay(100)
                    activity?.forceRestart()
                }
            }
        }

    }

    private fun showFloatingViewService() {
        if (activity?.hasOverLayPermissionGranted() == true && isFloatingViewRunning.not()) {
            if (SessionLibManager.shouldShowNativeAds) {
                Monetization.initNativeAds()
            }
            try {
                SessionLibFloatingViewManager().build(requireContext())
            } catch (e: Exception) {
                printLog(
                    LOG_TAG,
                    "Failed to start SessionLibOverlayService in foreground: " + e.message
                )
            }
        }
    }

    override fun toggleBannerVisibility(isShow: Boolean) {
        MainScope().launch {
            if (SessionLibManager.baseAppUserInfo?.isOnProduction == true && SessionLibManager.shouldShowFloatingMinimizeMode()
                    .not()
            ) {
                Monetization.toggleBannerVisibility(isShow)
            } else {
                Monetization.toggleBannerVisibility(false)
            }
        }
    }

    @OptIn(DelicateCoroutinesApi::class)
    private fun manageFloatingViewState() {
        GlobalScope.launch {
            if (SessionLibManager.getSessionLibBaseInstance()?.wasMonetizationInitialized == false) {
                floatingViewStateObserver.collectLatest {
                    if (it != null) {
                        printLog(LOG_TAG, "SessionState : ${it.floatingState}")
                        when (it.floatingState) {
                            SessionLibFloatingState.OPEN_CHILD_APP -> {
                                openChildAppForRentPhone(it.packageNameToOpenApp)
                            }

                            SessionLibFloatingState.CLOSE_CHILD_APP -> {
                                closeChildAppForRentPhone(it.packageNameToOpenApp)
                                it.floatingState = SessionLibFloatingState.EMPTY
                            }

                            SessionLibFloatingState.CYCLE_ADS_ENDED -> {
                                toggleBannerVisibility(false)
                                GlobalScope.launch(Dispatchers.Main) {
                                    cancelAppRestartWorker()
                                    cycleAdManager?.stopCycleAds()
                                    cycleAdManager?.cancelYoutubePlayback()
                                    activity?.let { activity ->
                                        restartApp(activity)
                                    }
                                    //reEnableDownloadFeature()
                                    sessionLibUiStateObserver.emit(SessionLibUiState.OnTriggerOtherChildAppFlow)

                                }
                                it.floatingState = SessionLibFloatingState.EMPTY
                            }

                            /* SessionLibFloatingViewState.MINIMIZE_APP -> {
                                 it.floatingViewState = SessionLibFloatingViewState.EMPTY
                                 toggleBannerVisibility(false)
                                 GlobalScope.launch(Dispatchers.Main) {
                                     cancelAppRestartWorker()
                                     cycleAdManager?.stopCycleAds()
                                     cycleAdManager?.cancelYoutubePlayback()
                                     activity?.let { activity ->
                                         minimizeApp(activity)
                                     }
                                 }
                                 it.floatingViewState = SessionLibFloatingViewState.EMPTY
                             }
     */
                            SessionLibFloatingState.CYCLE_ADS_STARTED -> {
                                if ((hasProvidersLoadedAds
                                            || Monetization.hasLoadedVideoAd()
                                            || Monetization.hasLoadedInterstitial())
                                    && SessionLibManager.baseAppUserInfo?.isOnProduction == true
                                ) {
                                    toggleBannerVisibility(true)
                                    loadAutoAds()
                                }
                            }

                            SessionLibFloatingState.TRIGGER_FORCE_RESTART -> {
                                MainScope().launch {
                                    resetAllStates()
                                    SessionLibManager.getLocalCacheHelper()?.resumeSession()
                                    delay(50)
                                    activity?.forceRestart()
                                }
                            }

                            SessionLibFloatingState.APP_RESTART_SCHEDULER -> {
                                MainScope().launch {
                                    registerAppRestartScheduler()
                                }
                            }

                            SessionLibFloatingState.OPEN_DOUBLE_REVENUE_FEATURE -> {
                                toggleBannerVisibility(false)
                                GlobalScope.launch(Dispatchers.Main) {
                                    cancelAppRestartWorker()
                                    cycleAdManager?.stopCycleAds()
                                    cycleAdManager?.cancelYoutubePlayback()
                                    activity?.let { activity ->
                                        restartApp(activity, REQUEST_DOUBLE_REVENUE)
                                    }
                                    it.floatingState = SessionLibFloatingState.EMPTY
                                }
                            }

                            SessionLibFloatingState.CHECK_DOUBLE_REVENUE_FEATURE -> {
                                MainScope().launch {
                                    checkAndOpenDoubleRevenueFeature()
                                    it.floatingState = SessionLibFloatingState.EMPTY
                                }
                            }

                            SessionLibFloatingState.STOP_CYCLE_ADS -> {
                                GlobalScope.launch(Dispatchers.Main) {
                                    resetAllStates()
                                    cancelAppRestartWorker()
                                    cycleAdManager?.stopCycleAds()
                                    cycleAdManager?.cancelYoutubePlayback()
                                    activity?.let { activity -> restartApp(activity, "") }
                                    delay(250)
                                    it.floatingState = SessionLibFloatingState.EMPTY
                                    resetAllStates()
                                    refetchConfigAfterSessionEnd()
                                }
                            }

                            SessionLibFloatingState.CLOSE_APP_TO_SECURITY_REASON -> {
                                MainScope().launch {
                                    sessionLibUiStateObserver.emit(SessionLibUiState.OnCloseAppForcefully)
                                }
                            }

                            else -> {}
                        }
                    }
                }
            }
        }
    }

    private fun checkAndOpenDoubleRevenueFeature() {
        activity?.let {
            cycleAdManager?.stopCycleAds()
            cycleAdManager?.cancelYoutubePlayback()
            parenLifecycleOwner?.lifecycleScope?.launch {
                delay(500)
                openDoubleRevenueFeature()
            }
        }
    }

    private fun openChildAppForRentPhone(packageNameToOpenApp: String?) {
        packageNameToOpenApp?.let { needToStartApp ->
            /*cycleAdManager?.stopCycleAds()
            cycleAdManager?.cancelYoutubePlayback()
            needToStartApp.let { intentPackageName ->
                activity?.let { activity ->
                    val startIntent =
                        activity.packageManager?.getLaunchIntentForPackage(intentPackageName)
                    if (startIntent != null) {
                        val bundle = Bundle()
                        bundle.putString(PARENT_PACKAGE_NAME, SessionLibManager.baseAppPackageName)
                        bundle.putString(PARENT_USER_ID, SessionLibManager.baseAppUserInfo?.userId ?: "")
                        startIntent.putExtras(bundle)
                        startActivity(startIntent)
                    }
                }
            }*/
        }
    }

    private fun closeChildAppForRentPhone(packageNameToOpenApp: String?) {
        packageNameToOpenApp?.let { needToStartApp ->
            /*activity?.let { activity ->
                needToStartApp.let { intentPackageName ->
                    val startIntent =
                        activity.packageManager?.getLaunchIntentForPackage(intentPackageName)
                    if (startIntent != null) {
                        startIntent.putExtra("CLOSE_APP", true)
                        startIntent.action = Intent.ACTION_VIEW
                        startActivity(startIntent)
                    }
                }
            }*/
        }
    }

    fun handleOverlayServiceBackButton() {
        activity?.onBackPressedDispatcher?.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (isFloatingViewRunning) {
                        viewLifecycleOwner.lifecycleScope.launch {
                            floatingViewStateObserver.emit(
                                SessionLibFloatingViewState(
                                    floatingState = SessionLibFloatingState.ON_BACK_PRESSED
                                )
                            )
                        }
                    } else {
                        activity?.finishAffinity()
                    }
                }
            })
    }

    private var sessionStartManager: SessionStartManager? = null
    private var shouldPreventMultipleCallback: Boolean = false
    fun triggerFlowBeforeSession(shouldStartSession: () -> Unit, onHideLoader: () -> Unit) {
        shouldPreventMultipleCallback = false
        if (SessionLibManager.baseAppShouldShowAdsBeforeSession && SessionLibManager.baseAppShouldShowAdLabel) {
            activity?.let { activity ->
                SessionLibManager.getSessionLibBaseInstance()?.baseAppLoadingView
                    ?.let { loadingView ->
                        if (sessionStartManager == null) {
                            sessionStartManager = SessionStartManager()
                        }
                        sessionStartManager?.checkAndTriggerRequiredSteps(
                            activityRef = activity as AppCompatActivity,
                            loadingView = loadingView,
                            isProductionModeOn = SessionLibManager.baseAppUserInfo?.isOnProduction
                                ?: true,
                            onAppRemoved = {
                                Monetization.showDownloadFeatureAppRemovedMessage()
                                onHideLoader.invoke()
                            }, canStartSession = {
                                if (shouldPreventMultipleCallback.not()) {
                                    shouldPreventMultipleCallback = true
                                    shouldStartSession.invoke()
                                }
                            }, onDailyLimitReached = { ack ->
                                /*activity.showAlertDialog(
                                    titleRes = R.string.session_lib_daily_limit_reached,
                                    messageRes = R.string.session_lib_daily_limit_reached_message,
                                    positiveRes = R.string.session_lib_ok,
                                    cancelable = false,
                                    positiveClick = {
                                        ack.invoke()
                                    }
                                )*/
                                ack.invoke()
                            }, showConfirmationDialog = { dialogMessage, ack ->
                                activity.showAlertDialog(
                                    title = dialogMessage.dialogTitle,
                                    message = dialogMessage.dialogDesc,
                                    positiveRes = R.string.session_lib_ok,
                                    cancelable = false,
                                    positiveClick = {
                                        ack.invoke()
                                    }
                                )
                            })
                    }
            }

        } else {
            shouldStartSession.invoke()
        }
    }

    fun sendEndSessionRequest() {
        parenLifecycleOwner?.lifecycleScope?.launch {
            mSessionViewModel.getSessionUiState()
                .handleEvent(SessionLibEarningEvent.RequestEndSession("0"))
        }
    }
}
