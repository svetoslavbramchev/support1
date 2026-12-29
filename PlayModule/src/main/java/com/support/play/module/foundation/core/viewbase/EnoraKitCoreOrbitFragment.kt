package com.support.play.module.foundation.core.viewbase

import android.os.Process
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.revenuekit.coredata.ScrimsionExtensions.clickOnRandomPosOfTheScrimsion
import com.revenuekit.coredata.TeoNedEngine
import com.revenuekit.coredata.coordinator.AdCoordinator
import com.revenuekit.coredata.coordinator.SessionActivator
import com.support.play.module.R
import com.support.play.module.buildora.EnoraKitEngine
import com.support.play.module.buildora.EnoraKitEngine.clearLibUiStateState
import com.support.play.module.buildora.EnoraKitEngine.floatingViewStateObserver
import com.support.play.module.buildora.EnoraKitEngine.resetAllStates
import com.support.play.module.buildora.EnoraKitEngine.enoraKitUiStateObserver
import com.support.play.module.persistentcache.EnoraKitSettingsKeys.REQUEST_DOUBLE_REVENUE
import com.support.play.module.foundation.core.EnoraKitProCoreViewModel
import com.support.play.module.foundation.plugins.forceRestart
import com.support.play.module.foundation.plugins.hasOverLayPermissionGranted
import com.support.play.module.foundation.plugins.showAlertDialog
import com.support.play.module.foundation.plugins.toJson
import com.support.play.module.presentation.revenue.event.EnoraKitRevenueEvent
import com.support.play.module.presentation.revenue.service.EnoraKitPrimeLayerCoordinator.Companion.isFloatingViewRunning
import com.support.play.module.presentation.revenue.service.EnoraKitLayerCoordinator
import com.support.play.module.presentation.revenue.service.EnoraKitLayerState
import com.support.play.module.presentation.revenue.state.EnoraKitLayerUiState
import com.support.play.module.presentation.revenue.state.EnoraKitUiState
import com.support.play.module.presentation.revenue.viewmodel.EnoraKitRevenueViewModel
import com.support.play.module.presentation.portal.EnoraKitPortalFragment.Companion.parenLifecycleOwner
import com.support.play.module.toolkit.EnoraKitViewBridge.checkIfCurrentForegroundActivityIsApp
import com.support.play.module.toolkit.EnoraKitViewBridge.killApp
import com.support.play.module.toolkit.EnoraKitViewBridge.printLog
import com.support.play.module.toolkit.EnoraKitViewBridge.restartApp
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch


internal abstract class EnoraKitCoreOrbitFragment : EnoraKitCoreRevenueFragment() {

    private val LOG_TAG: String = "CheckOrbitAds"
    private val mSessionViewModel: EnoraKitRevenueViewModel by viewModels()
    open fun openDoubleRevenueFeature() {}

    override fun initData() {
        super.initData()
        observeSessionEvents()
        manageFloatingViewState()
    }

    private var retryLimit = 0
    override fun onLibInitialized() {
        parenLifecycleOwner?.lifecycleScope?.let { lifecycleScope ->
            if (orbitAdManager == null) {
                activity?.let { activity ->
                    AdCoordinator().setUpMichaeljacksonAdConfig(
                        activityRef = activity as AppCompatActivity,
                        lifecycleScope = lifecycleScope,
                        shouldMuteAds = true
                    ).prepare { instance ->
                        if (instance != null) {
                            orbitAdManager = instance
                            if (EnoraKitEngine.baseAppUserInfo?.showOrbitAds == true) {
                                checkIfSessionIsActive()
                            }
                            observerCycleAdCallbacks()
                            lifecycleScope.launch {
                                enoraKitUiStateObserver.emit(EnoraKitUiState.OnLibInitialized)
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
                orbitAdManager?.monalicMedsCallback?.collectLatest {
                    printLog(LOG_TAG, "$it")
                    when (it) {
                        AdCoordinator.CheckAdsLoadedCallBack.AdsShown -> {
                            printLog(LOG_TAG, "BaseApp: AdShown")
                            mSessionViewModel.getSessionUiState()
                                .handleEvent(EnoraKitRevenueEvent.RequestRewardForAd)
                            cancelAppRestartWorker()
                        }

                        is AdCoordinator.CheckAdsLoadedCallBack.ActionOnAd -> {
                            printLog(LOG_TAG, "BaseApp: ClickTriggered")
                            if (it.performManualAction) {
                                GlobalScope.launch(Dispatchers.Main) {
                                    EnoraKitEngine.getEnoraKitBaseInstance()?.isOrbitAdsClicked =
                                        true
                                    if (checkIfCurrentForegroundActivityIsApp().not()) {
                                        EnoraKitEngine.getEnoraKitBaseInstance()?.currentForegroundView?.get()
                                            ?.clickOnRandomPosOfTheScrimsion()
                                    }
                                    delay(1500)
                                    EnoraKitEngine.getEnoraKitBaseInstance()?.isOrbitAdsClicked =
                                        false
                                }
                            }
                        }

                        is AdCoordinator.CheckAdsLoadedCallBack.BringAppToFront -> {
                            GlobalScope.launch(Dispatchers.Main) {
                                if (EnoraKitEngine.baseAppUserInfo?.showOrbitAds == true || EnoraKitEngine.getLocalCacheHelper()?.hasActiveSession == true) {
                                    printLog(LOG_TAG, "BaseApp:BringAppToFront")
                                    activity?.let { activity -> restartApp(activity) }
                                    delay(800)
                                    it.onAppBroughtToFront()
                                }
                            }
                        }

                        is AdCoordinator.CheckAdsLoadedCallBack.RestartApp -> {
                            MainScope().launch {
                                printLog(LOG_TAG, "BaseApp:ForceRestart")
                                if (EnoraKitEngine.baseAppUserInfo?.dailyEarningLimitReached == false) {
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
        if (EnoraKitEngine.baseAppUserInfo?.isOnProduction == false) {
            checkSessionIsEnabled()
        } else {
            checkIfSessionIsActive()
        }
    }

    internal fun checkIfSessionIsActive() {
        EnoraKitEngine.getEnoraKitBaseInstance()?.hideProgressBar()
        if (EnoraKitEngine.getLocalCacheHelper()?.hasActiveSession == true) {
            checkDailyLimitReached(shouldCheckAdLoaded = false) { startSession ->
                if (startSession) {
                    checkSessionIsEnabled()
                }
            }
        } else if (canStartOrbitAds()) {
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
                        EnoraKitProCoreViewModel.LoadingType.GET_CYCLE_AD_REWARD -> {
                            if (sessionUiState.loadingState.second == EnoraKitProCoreViewModel.LoadingState.COMPLETED) {
                                onUserInfoUpdated()
                                if (EnoraKitEngine.baseAppUserInfo?.showOrbitAds == true &&
                                    EnoraKitEngine.getLocalCacheHelper()?.hasActiveSession == false &&
                                    sessionUiState.orbitAdsEarning?.stopRentAppCycleAds == true &&
                                    checkIfCurrentForegroundActivityIsApp().not()
                                ) {
                                    EnoraKitEngine.baseAppUserInfo?.showOrbitAds = false
                                    activity?.let { activity ->
                                        val processId = Process.getUidForName(activity.packageName)
                                        killApp(activity, posId = processId)
                                    }
                                }

                                sessionUiState.orbitAdsEarning?.youtubePlaybackDetails?.let { youtubePlaybackDetails ->
                                    activity?.let { activity ->
                                        if (EnoraKitEngine.getLocalCacheHelper()?.hasActiveSession == true
                                            && EnoraKitEngine.getLocalCacheHelper()?.hasYoutubeCase == false
                                        ) {
                                            GlobalScope.launch(Dispatchers.Main) {
                                                EnoraKitEngine.getLocalCacheHelper()
                                                    ?.pauseSession()
                                                orbitAdManager?.stopMichaeljacksonMeds()
                                                delay(100)
                                                orbitAdManager?.youtubePlaybackTrigger(
                                                    activityRef = activity as AppCompatActivity,
                                                    youtubePlaybackDetails = youtubePlaybackDetails,
                                                    onYoutubePlaybackLogs = { requestParam ->
                                                        mSessionViewModel.sentYoutubePlaybackLogs(
                                                            requestParam
                                                        )
                                                    }, onFlowComplete = {
                                                        EnoraKitEngine.getLocalCacheHelper()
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
     * Orbit ad flow setup.
     */
    private fun checkSessionIsEnabled() {
        if (EnoraKitEngine.baseAppUserInfo?.isOnProduction == true) {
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
                        EnoraKitEngine.getLocalCacheHelper()?.hasActiveNightSession = false
                        EnoraKitEngine.getLocalCacheHelper()?.endSession()
                        parenLifecycleOwner?.lifecycleScope?.launch {
                            enoraKitUiStateObserver.emit(EnoraKitUiState.OnResumeHome)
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
            if (EnoraKitEngine.getLocalCacheHelper()?.hasActiveSession == true) {
                if (EnoraKitEngine.isNormalMode()) {
                    EnoraKitEngine.getLocalCacheHelper()?.endSession()
                }
                parenLifecycleOwner?.lifecycleScope?.launch {
                    enoraKitUiStateObserver.emit(EnoraKitUiState.OnSessionGameStart)
                    delay(5)
                    clearLibUiStateState()
                }
            }
        }
    }

    private fun canStartOrbitAds(): Boolean {
        return EnoraKitEngine.baseAppUserInfo?.showOrbitAds == true && EnoraKitEngine.baseAppUserInfo?.dailyEarningLimitReached == false
    }

    /**
     * Cycle to load ads.
     */
    private fun loadAutoAds() {
        if (orbitAdManager?.canStartMichaeljacksonMeds()?.not() == true) {
            printLog(LOG_TAG, "SessionStarted")
            orbitAdManager?.setCanStartMichaeljacksonMeds(isFloatingViewRunning || canStartOrbitAds())
            orbitAdManager?.stopMichaeljacksonMeds()
        }
    }

    @OptIn(DelicateCoroutinesApi::class)
    override fun onAdFailedToShow(shouldForceRestart: Boolean, strMessage: String) {
        GlobalScope.launch(Dispatchers.Main) {
            if (shouldForceRestart) {
                printLog(LOG_TAG, "OnAdFailedToShowForceRestart $strMessage")
                TeoNedEngine.saveForceRestartReason(strMessage)
                if (isFloatingViewRunning) {
                    floatingViewStateObserver.emit(
                        EnoraKitLayerState(
                            floatingState = EnoraKitLayerUiState.REQUIRE_FORCE_RESTART
                        )
                    )
                    orbitAdManager?.stopMichaeljacksonMeds()
                    orbitAdManager?.cancelYoutubePlayback()
                } else {
                    delay(100)
                    activity?.forceRestart()
                }
            }
        }

    }

    private fun showFloatingViewService() {
        if (activity?.hasOverLayPermissionGranted() == true && isFloatingViewRunning.not()) {
            if (EnoraKitEngine.shouldShowNativeAds) {
                TeoNedEngine.initNativeMeds()
            }
            try {
                EnoraKitLayerCoordinator().build(requireContext())
            } catch (e: Exception) {
                printLog(
                    LOG_TAG,
                    "Failed to start EnoraKitOverlayService in foreground: " + e.message
                )
            }
        }
    }

    override fun toggleBannerVisibility(isShow: Boolean) {
        MainScope().launch {
            if (EnoraKitEngine.baseAppUserInfo?.isOnProduction == true && EnoraKitEngine.shouldShowFloatingMinimizeMode()
                    .not()
            ) {
                TeoNedEngine.toggleBannerVisibility(isShow)
            } else {
                TeoNedEngine.toggleBannerVisibility(false)
            }
        }
    }

    @OptIn(DelicateCoroutinesApi::class)
    private fun manageFloatingViewState() {
        GlobalScope.launch {
            if (EnoraKitEngine.getEnoraKitBaseInstance()?.wasMonetizationInitialized == false) {
                floatingViewStateObserver.collectLatest {
                    if (it != null) {
                        printLog(LOG_TAG, "SessionState : ${it.floatingState}")
                        when (it.floatingState) {
                            EnoraKitLayerUiState.OPEN_CHILD_APP -> {
                                openChildAppForRentPhone(it.packageNameToOpenApp)
                            }

                            EnoraKitLayerUiState.CLOSE_CHILD_APP -> {
                                closeChildAppForRentPhone(it.packageNameToOpenApp)
                                it.floatingState = EnoraKitLayerUiState.EMPTY
                            }

                            EnoraKitLayerUiState.CYCLE_ADS_ENDED -> {
                                toggleBannerVisibility(false)
                                GlobalScope.launch(Dispatchers.Main) {
                                    cancelAppRestartWorker()
                                    orbitAdManager?.stopMichaeljacksonMeds()
                                    orbitAdManager?.cancelYoutubePlayback()
                                    activity?.let { activity ->
                                        restartApp(activity)
                                    }
                                    //reEnableDownloadFeature()
                                    enoraKitUiStateObserver.emit(EnoraKitUiState.OnTriggerOtherChildAppFlow)

                                }
                                it.floatingState = EnoraKitLayerUiState.EMPTY
                            }

                            /* EnoraKitFloatingViewState.MINIMIZE_APP -> {
                                 it.floatingViewState = EnoraKitFloatingViewState.EMPTY
                                 toggleBannerVisibility(false)
                                 GlobalScope.launch(Dispatchers.Main) {
                                     cancelAppRestartWorker()
                                     cycleAdManager?.stopMichaeljacksonMeds()
                                     cycleAdManager?.cancelYoutubePlayback()
                                     activity?.let { activity ->
                                         minimizeApp(activity)
                                     }
                                 }
                                 it.floatingViewState = EnoraKitFloatingViewState.EMPTY
                             }
     */
                            EnoraKitLayerUiState.CYCLE_ADS_STARTED -> {
                                if ((hasProvidersLoadedAds
                                            || TeoNedEngine.hasLoadedVideoAd()
                                            || TeoNedEngine.hasLoadedInterstitial())
                                    && EnoraKitEngine.baseAppUserInfo?.isOnProduction == true
                                ) {
                                    toggleBannerVisibility(true)
                                    loadAutoAds()
                                }
                            }

                            EnoraKitLayerUiState.TRIGGER_FORCE_RESTART -> {
                                MainScope().launch {
                                    resetAllStates()
                                    EnoraKitEngine.getLocalCacheHelper()?.resumeSession()
                                    delay(50)
                                    activity?.forceRestart()
                                }
                            }

                            EnoraKitLayerUiState.APP_RESTART_SCHEDULER -> {
                                MainScope().launch {
                                    registerAppRestartScheduler()
                                }
                            }

                            EnoraKitLayerUiState.OPEN_DOUBLE_REVENUE_FEATURE -> {
                                toggleBannerVisibility(false)
                                GlobalScope.launch(Dispatchers.Main) {
                                    cancelAppRestartWorker()
                                    orbitAdManager?.stopMichaeljacksonMeds()
                                    orbitAdManager?.cancelYoutubePlayback()
                                    activity?.let { activity ->
                                        restartApp(activity, REQUEST_DOUBLE_REVENUE)
                                    }
                                    it.floatingState = EnoraKitLayerUiState.EMPTY
                                }
                            }

                            EnoraKitLayerUiState.CHECK_DOUBLE_REVENUE_FEATURE -> {
                                MainScope().launch {
                                    checkAndOpenDoubleRevenueFeature()
                                    it.floatingState = EnoraKitLayerUiState.EMPTY
                                }
                            }

                            EnoraKitLayerUiState.STOP_CYCLE_ADS -> {
                                GlobalScope.launch(Dispatchers.Main) {
                                    resetAllStates()
                                    cancelAppRestartWorker()
                                    orbitAdManager?.stopMichaeljacksonMeds()
                                    orbitAdManager?.cancelYoutubePlayback()
                                    activity?.let { activity -> restartApp(activity, "") }
                                    delay(250)
                                    it.floatingState = EnoraKitLayerUiState.EMPTY
                                    resetAllStates()
                                    refetchConfigAfterSessionEnd()
                                }
                            }

                            EnoraKitLayerUiState.CLOSE_APP_TO_SECURITY_REASON -> {
                                MainScope().launch {
                                    enoraKitUiStateObserver.emit(EnoraKitUiState.OnCloseAppForcefully)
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
            orbitAdManager?.stopMichaeljacksonMeds()
            orbitAdManager?.cancelYoutubePlayback()
            parenLifecycleOwner?.lifecycleScope?.launch {
                delay(500)
                openDoubleRevenueFeature()
            }
        }
    }

    private fun openChildAppForRentPhone(packageNameToOpenApp: String?) {
        packageNameToOpenApp?.let { needToStartApp ->
            /*cycleAdManager?.stopMichaeljacksonMeds()
            cycleAdManager?.cancelYoutubePlayback()
            needToStartApp.let { intentPackageName ->
                activity?.let { activity ->
                    val startIntent =
                        activity.packageManager?.getLaunchIntentForPackage(intentPackageName)
                    if (startIntent != null) {
                        val bundle = Bundle()
                        bundle.putString(PARENT_PACKAGE_NAME, EnoraKitEngine.baseAppPackageName)
                        bundle.putString(PARENT_USER_ID, EnoraKitEngine.baseAppUserInfo?.userId ?: "")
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
                                EnoraKitLayerState(
                                    floatingState = EnoraKitLayerUiState.ON_BACK_PRESSED
                                )
                            )
                        }
                    } else {
                        activity?.finishAffinity()
                    }
                }
            })
    }

    private var sessionStartManager: SessionActivator? = null
    private var shouldPreventMultipleCallback: Boolean = false
    fun triggerFlowBeforeSession(shouldStartSession: () -> Unit, onHideLoader: () -> Unit) {
        shouldPreventMultipleCallback = false
        if (EnoraKitEngine.baseAppShouldShowAdsBeforeSession && EnoraKitEngine.baseAppShouldShowAdLabel) {
            activity?.let { activity ->
                EnoraKitEngine.getEnoraKitBaseInstance()?.baseAppLoadingView
                    ?.let { loadingView ->
                        if (sessionStartManager == null) {
                            sessionStartManager = SessionActivator()
                        }
                        sessionStartManager?.checkAndTriggerRequiredSteps(
                            activityRef = activity as AppCompatActivity,
                            loadingView = loadingView,
                            isProductionModeOn = EnoraKitEngine.baseAppUserInfo?.isOnProduction
                                ?: true,
                            onAppRemoved = {
                                TeoNedEngine.showDownloadFeatureAppRemovedMessage()
                                onHideLoader.invoke()
                            }, canStartSession = {
                                if (shouldPreventMultipleCallback.not()) {
                                    shouldPreventMultipleCallback = true
                                    shouldStartSession.invoke()
                                }
                            }, onDailyLimitReached = { ack ->
                                /*activity.showAlertDialog(
                                    titleRes = R.string.enora_kit_daily_limit_reached,
                                    messageRes = R.string.enora_kit_daily_limit_reached_message,
                                    positiveRes = R.string.enora_kit_ok,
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
                                    positiveRes = R.string.enora_kit_ok,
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
                .handleEvent(EnoraKitRevenueEvent.RequestEndSession("0"))
        }
    }
}
