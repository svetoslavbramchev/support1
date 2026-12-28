package com.support.play.module.buildora

import android.app.Activity
import android.app.Application
import android.app.Application.ActivityLifecycleCallbacks
import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.ObservableField
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.lifecycleScope
import androidx.work.PeriodicWorkRequest
import com.airbnb.lottie.LottieAnimationView
import com.support.play.module.R
import com.support.play.module.buildora.EnoraKitEngine.clearLibUiStateState
import com.support.play.module.buildora.EnoraKitEngine.floatingViewStateObserver
import com.support.play.module.buildora.EnoraKitEngine.getEnoraKitBaseInstance
import com.support.play.module.buildora.EnoraKitEngine.hasSessionActive
import com.support.play.module.buildora.EnoraKitEngine.enoraKitUiStateObserver
import com.support.play.module.persistentcache.EnoraKitLocalStore
import com.support.play.module.foundation.essentials.payload.EnoraKitBasicInfo
import com.support.play.module.foundation.plugins.getResourceFromAttribute
import com.support.play.module.foundation.plugins.hasOverLayPermissionGranted
import com.support.play.module.foundation.plugins.hasValidResourceId
import com.support.play.module.foundation.plugins.hide
import com.support.play.module.foundation.plugins.isImageAssetsFolderSet
import com.support.play.module.foundation.plugins.isScreenOffWithLockButton
import com.support.play.module.foundation.plugins.isValidActivityState
import com.support.play.module.foundation.plugins.show
import com.support.play.module.foundation.plugins.showAlertDialog
import com.support.play.module.foundation.plugins.showToast
import com.support.play.module.foundation.entities.EnoraKitAppMigrationEvent
import com.support.play.module.presentation.vault.EnoraKitBottomPanelVaultInfo
import com.support.play.module.presentation.vault.model.EnoraKitVaultConfig
import com.support.play.module.presentation.valueboost.EnoraKitBottomPanelValueBoostFeatureInfo
import com.support.play.module.presentation.valueboost.EnoraKitBottomPanelValueBoostFeatures
import com.support.play.module.presentation.valueboost.model.DoubleRewardTask
import com.support.play.module.presentation.revenue.service.EnoraKitPrimeLayerCoordinator.Companion.isFloatingViewRunning
import com.support.play.module.presentation.revenue.service.EnoraKitLayerState
import com.support.play.module.presentation.revenue.state.LoadingState
import com.support.play.module.presentation.revenue.state.EnoraKitLayerUiState
import com.support.play.module.presentation.revenue.state.EnoraKitUiState
import com.support.play.module.presentation.rewardcenter.EnoraKitBottomPanelRewardCenter
import com.support.play.module.presentation.rewardcenter.model.EnoraKitRewardCenterConfig
import com.support.play.module.presentation.portal.EnoraKitPortalFragment
import com.support.play.module.presentation.nightrealm.EnoraKitBottomPanelNightRealmInfo
import com.support.play.module.toolkit.EnoraKitLifecycleCoordinator
import com.support.play.module.toolkit.EnoraKitPackageInspector
import com.support.play.module.toolkit.EnoraKitViewBridge
import com.support.play.module.toolkit.EnoraKitViewBridge.printLog
import com.monetizationlib.data.Monetization
import com.monetizationlib.data.ads.LibFaceTecStates
import com.monetizationlib.data.ads.TimeUtil
import com.monetizationlib.data.base.model.networkLayer.networking.NetworkManager
import com.monetizationlib.data.base.view.utility.StepProcessingError
import com.monetizationlib.data.closeutils.ScreenDetectionManager
import com.monetizationlib.data.manager.AppTransferFeatureManager
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference

internal class EnoraKitForge(
    private val application: Application?,
    private val applicationContext: Context,
    private val owner: LifecycleOwner,
    private val onInitCompleteCallback: () -> Unit,
    private val onInitFailureCallback: (String) -> Unit
) : LifecycleOwner, ViewModelStoreOwner {
    var windowHeight: Int = 0
    var statusBarHeight: Int = 0
    var navigationBarHeight: Int = 0
    var appInForeground: Boolean = false
    var isOrbitAdsClicked: Boolean = false
    var foregroundActivity: ObservableField<Activity>? = ObservableField()
    var currentForegroundView: WeakReference<View>? = null
    var appRestarterWorkerInstance: PeriodicWorkRequest? = null
    var wasMonetizationInitialized: Boolean = false

    private var hasLibInitialized: Boolean = false
    private val mAppViewModelProvider: ViewModelStore by lazy { ViewModelStore() }
    private val mLifecycleDispatcher = EnoraKitLifecycleCoordinator(owner)
    internal var contextReference: WeakReference<Context> =
        WeakReference<Context>(applicationContext)

    @OptIn(DelicateCoroutinesApi::class)
    private val lifecycleEventObserver by lazy {
        LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_CREATE -> {
                    printLog("ActivityState", "ON_CREATE")
                    mLifecycleDispatcher.onPreSuperOnCreate()
                }

                Lifecycle.Event.ON_RESUME -> {
                    printLog("ActivityState", "ON_RESUME")
                    mLifecycleDispatcher.onPreSuperOnResume()
                    appInForeground = true
                    isOrbitAdsClicked = false
                }

                Lifecycle.Event.ON_PAUSE -> {
                    printLog("ActivityState", "ON_PAUSE")
                    mLifecycleDispatcher.onPreSuperOnPause()
                    if (appInForeground) {
                        appInForeground = false
                        if (isFloatingViewRunning.not() || isOrbitAdsClicked) return@LifecycleEventObserver

                        GlobalScope.launch {
                            if (!applicationContext.isScreenOffWithLockButton()) {
                                floatingViewStateObserver.emit(
                                    EnoraKitLayerState(
                                        floatingState = EnoraKitLayerUiState.ACTION_NAVIGATION_BAR
                                    )
                                )
                            }
                        }
                    }
                }

                Lifecycle.Event.ON_STOP -> {
                    printLog("ActivityState", "ON_STOP")
                    mLifecycleDispatcher.onPreSuperOnStop()
                }

                Lifecycle.Event.ON_DESTROY -> {
                    printLog("ActivityState", "ON_DESTROY")
                    mLifecycleDispatcher.onPreSuperOnDestroy()
                }

                else -> {
                    printLog("ActivityState", "ELSE")
                }
            }
        }
    }

    internal fun onInitCompleteCallback() {
        if (hasLibInitialized.not()) {
            hasLibInitialized = true
            onInitCompleteCallback.invoke()
        }
    }

    internal fun onInitFailureCallback(error: String) {
        hasLibInitialized = false
        onInitFailureCallback.invoke(error)
    }

    internal fun getEnoraKitConfig(): EnoraKitBasicInfo? {
        return enoraKitConfig
    }

    internal fun setEnoraKitConfig(config: EnoraKitBasicInfo?) {
        enoraKitConfig = config
    }

    var baseAppLoadingView: ViewGroup? = null
    private var enoraKitConfig: EnoraKitBasicInfo? = null

    private var mBottomSheetDoubleRevenueFeatures: WeakReference<EnoraKitBottomPanelValueBoostFeatures>? =
        null
    private var mBottomSheetDoubleRevenueFeatureInfo: WeakReference<EnoraKitBottomPanelValueBoostFeatureInfo>? =
        null

    private var mBottomSheetNightSessionInfo: WeakReference<EnoraKitBottomPanelNightRealmInfo>? =
        null

    private var mBottomSheetChestDetails: WeakReference<EnoraKitBottomPanelVaultInfo>? =
        null

    private var mBottomSheetGiveAway: WeakReference<EnoraKitBottomPanelRewardCenter>? =
        null

    internal fun setSystemBarHeight(activity: Activity) {
        if (windowHeight == 0) {
            windowHeight = EnoraKitViewBridge.getEnoraKitDeviceHeight(activity)
        }
        if (statusBarHeight == 0) {
            statusBarHeight = EnoraKitViewBridge.getEnoraKitStatusBarHeight(activity)
        }
        if (navigationBarHeight == 0) {
            navigationBarHeight = EnoraKitViewBridge.getEnoraKitNavigationBarHeight(activity)
        }
    }

    fun showProgressBar() {
        MainScope().launch {
            contextReference.get()?.let { context ->
                baseAppLoadingView?.show()
                baseAppLoadingView?.findViewById<LottieAnimationView>(context.hasValidResourceId("lottieLoadingView"))
                    ?.let {
                        if (it.isImageAssetsFolderSet() && it.isAnimating.not()) {
                            it.playAnimation()
                        }
                    }
            }
        }
    }

    fun hideProgressBar() {
        MainScope().launch {
            contextReference.get()?.let { context ->
                baseAppLoadingView?.hide()
                baseAppLoadingView?.findViewById<LottieAnimationView>(context.hasValidResourceId("lottieLoadingView"))
                    ?.let {
                        if (it.isImageAssetsFolderSet() && it.isAnimating) {
                            it.frame = 0
                            it.cancelAnimation()
                        }
                    }
            }
        }
    }

    init {
        owner.lifecycle.addObserver(lifecycleEventObserver)
        setDataHelper(contextReference.get())
        application?.let {
            addApplicationLifeCycleObserver(it)
        }
    }

    private fun addApplicationLifeCycleObserver(applicationContext: Application) {
        applicationContext.registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                getEnoraKitBaseInstance()?.setSystemBarHeight(activity)
                printLog("ActivityState", "Created")
            }

            override fun onActivityPostCreated(activity: Activity, savedInstanceState: Bundle?) {
                getEnoraKitBaseInstance()?.setSystemBarHeight(activity)
                printLog("ActivityState", "PostCreated")
            }

            override fun onActivityStarted(activity: Activity) {
                printLog("ActivityState", "Started")
                foregroundActivity?.set(activity)
                currentForegroundView = WeakReference(activity.window.decorView)
            }

            override fun onActivityResumed(activity: Activity) {
                printLog("ActivityState", "Resume ${activity::class.java.name}")
                foregroundActivity?.set(activity)
                currentForegroundView = WeakReference(activity.window.decorView)
                if (Monetization.checkIfCurrentForegroundActivityIsApp()) {
                    printLog("ScreenDetection", "onActivityResumed:1")
                    if (TimeUtil.getTimeElapsed(Monetization.hasRecentlyActionedCornerTimeStamp) < 3000) {
                        printLog("ScreenDetection", "onActivityResumed:2")
                        ScreenDetectionManager.callAPIForAdClose(activity)
                    }
                }
            }

            override fun onActivityPaused(activity: Activity) {
                printLog("ActivityState", "Paused")
            }

            override fun onActivityStopped(activity: Activity) {
                printLog("ActivityState", "Stop : ${activity::class.java}")

                // App entered background
                printLog("ScreenDetection", "onStop - app entered background")

//                if (Monetization.hasRecentlyActionedCorner) {
//                    Monetization.setAdActioned(context = applicationContext,Monetization.lastAdShown)
//                    Monetization.hasRecentlyActionedCorner = false
//                    ScreenDetectionManager.stopDetection()
//                    printLog("ScreenDetection", "onStop - false click by corner")
//
//                    foregroundActivity?.get()?.localClassName?.let {
//                        AttributesNetworkFacade.onNonClose(
//                            FailClose(Monetization.userId, it),
//                            success = { },
//                            failure = { }
//                        )
//                    }
//                }
            }

            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {
                printLog("ActivityState", "SaveInstanceState")
            }

            override fun onActivityDestroyed(activity: Activity) {
                printLog("ActivityState", "Destroyed")
            }

            override fun onActivityPostResumed(activity: Activity) {
                super.onActivityPostResumed(activity)
                if (activity.hasOverLayPermissionGranted().not() && hasSessionActive() &&
                    (EnoraKitEngine.baseAppUserInfo?.isOnProduction == true || EnoraKitEngine.baseAppShouldCheckOverlayPermissionNonEarningMode)
                ) {
                    EnoraKitEngine.clearPreferences()
                    enoraKitUiStateObserver.tryEmit(EnoraKitUiState.StopSessionForcefully)
                }
            }
        })
    }

    fun setDataHelper(context: Context?) {
        if (context != null) {
            EnoraKitEngine.localCacheHelper =
                WeakReference(EnoraKitLocalStore(context).initDataHelper())
        }
    }

    override val viewModelStore: ViewModelStore
        get() = mAppViewModelProvider
    override val lifecycle: Lifecycle
        get() = mLifecycleDispatcher.lifecycle

    internal var isLanguageChanged = false
    fun updateAppConfig(loadingView: ViewGroup?, hasForceResetLoadingView: Boolean) {
        if ((Monetization.lang != EnoraKitEngine.baseAppLanguageCode)) {
            Monetization.lang = EnoraKitEngine.baseAppLanguageCode
            Monetization.activity?.let { activity ->
                NetworkManager.initialize(
                    context = activity,
                    lang = Monetization.lang,
                    versionName = Monetization.versionName,
                    packageName = Monetization.packageName,
                    isProductionEnabled = Monetization.isProductionModeEnabled
                )
            }
        }
        isLanguageChanged = true
        enoraKitConfig = null
        if (loadingView != null || hasForceResetLoadingView) {
            baseAppLoadingView = loadingView
        }
    }

    fun requestToLoadHomeFragment(lifecycleOwner: LifecycleOwner, baseAppLoadingView: ViewGroup?) {
        this.baseAppLoadingView = baseAppLoadingView
        lifecycleOwner.lifecycleScope.launch {
            clearLibUiStateState()
            delay(5)
            enoraKitUiStateObserver.emit(
                EnoraKitUiState.OnHomePageLoaded(
                    LoadingState.COMPLETED,
                    EnoraKitPortalFragment.newInstance(owner)
                )
            )
            //getDoubleRewardForSessionConfig()
        }
    }

    fun startSessionFromChildApp(characterId: String?) {
        lifecycleScope.launch {
            enoraKitUiStateObserver.emit(EnoraKitUiState.OnStartSessionFromChildApp(characterId))
        }
    }

    fun initMonetization() {
        lifecycleScope.launch {
            enoraKitUiStateObserver.emit(EnoraKitUiState.InitRevenueLib)
        }
    }

    fun resetTamagotchiTimer() {
        lifecycleScope.launch {
            enoraKitUiStateObserver.emit(EnoraKitUiState.ResetTamagotchiTimer)
        }
    }

    fun checkAndStartActiveSession(shouldFetchConfig: Boolean) {
        lifecycleScope.launch {
            enoraKitUiStateObserver.emit(
                EnoraKitUiState.CheckAndStartActiveSession(
                    shouldFetchConfig
                )
            )
        }
    }

    fun updateFaceTecStatus(isSuccess: Boolean) {
        lifecycleScope.launch {
            if (isSuccess) {
                Monetization.updateFaceTecStatus(LibFaceTecStates.SUCCESS)
            } else {
                Monetization.updateFaceTecStatus(LibFaceTecStates.FAILED)
            }
        }
    }

    private fun getString(resourceId: Int): String {
        return contextReference.get()?.getString(resourceId) ?: ""
    }

    fun openFacebookLoginFeature() {
        foregroundActivity?.get()?.let { activity ->
            getEnoraKitBaseInstance()?.baseAppLoadingView?.let { loadingView ->
                loadingView.show()
                Monetization.openFacebookLoginRewardBottomSheet(
                    activity = activity as AppCompatActivity,
                    shouldShowSuccessDialog = true,
                    onFlowCompleted = {
                        loadingView.hide()
                        onUserInfoUpdate()
                    },
                    isTriggerBeforeSession = true,
                    onFlowSkip = {
                        loadingView.hide()
                    })
            }
        }
    }

    fun openYouTubeRewardFeature() {
        foregroundActivity?.get()?.let { activity ->
            getEnoraKitBaseInstance()?.baseAppLoadingView?.let { loadingView ->
                loadingView.show()
                Monetization.openYoutubeRewardsFlow(
                    activity = activity as AppCompatActivity,
                    onFlowCompleted = {
                        loadingView.hide()
                        onUserInfoUpdate()
                    },
                    onFlowSkip = {
                        loadingView.hide()
                    })
            }
        }
    }

    fun openDebuggerOption() {
        Monetization.openAdLoaderDebugger()
    }

    fun openDownloadFeatureFlow() {
        if (Monetization.activity?.isValidActivityState() == false) return

        getEnoraKitBaseInstance()?.baseAppLoadingView?.let { loadingView ->
            loadingView.show()
            Monetization.openDownloadFeature(
                loadingView = loadingView,
                wasTriggeredBeforeSession = false,
                onStepProcessingError = object : (StepProcessingError) -> Unit {
                    override fun invoke(errorState: StepProcessingError) {
                        when (errorState) {
                            StepProcessingError.APP_NOT_INSTALLED -> {
                                Monetization.showDownloadFeatureAppRemovedMessage()
                                MainScope().launch {
                                    delay(500)
                                    onUserInfoUpdate()
                                }
                            }

                            StepProcessingError.AD_NOT_AVAILABLE, StepProcessingError.AD_PRIORITY_NOT_MATCHED -> {
                                contextReference.get()
                                    ?.showToast(getString(R.string.session_lib_currently_ads_are_not_available))
                            }

                            StepProcessingError.API_ERROR -> {
                                contextReference.get()?.showToast(errorState.message)
                            }

                            StepProcessingError.AD_LIMIT_REACHED -> {
                                contextReference.get()
                                    ?.showToast(getString(R.string.session_lib_daily_limit_reached_message))
                            }

                            else -> {

                            }
                        }
                    }
                },
                onUserCancel = {
                    onUserInfoUpdate()
                },
                onRewardClaimed = {
                    Monetization.activity?.let { context ->
                        MainScope().launch {
                            context.showAlertDialog(
                                title = context.getString(R.string.session_lib_congrats),
                                message = context.getString(R.string.session_lib_your_have_completed_all_the_required_steps_of_this_feature),
                                imageRes = context.getResourceFromAttribute(R.attr.enoraKitIconReward),
                                positiveRes = R.string.session_lib_ok,
                                onCancel = {},
                                onDismiss = {},
                            )
                        }
                    }
                    onUserInfoUpdate()
                })
        }
    }

    fun onUserInfoUpdate() {
        lifecycleScope.launch {
            delay(5)
            enoraKitUiStateObserver.emit(EnoraKitUiState.OnUpdateUserEarningInfo)
        }
    }

    /**
     * Method to trigger single task for double reward.
     * @fragmentManager instance to load bottom sheet on.
     * @onFailedToLoad callback to return state of download reward config availability.
     * @triggerIntent callback for base app to observer and trigger intent
     */

    internal fun triggerDoubleRevenueFeatureInfo(
        fragmentManager: FragmentManager,
        onActionTriggerSuccess: (Boolean) -> Unit,
        onActionTriggerFailure: ((message: String) -> Unit)?
    ) {
        if (hasDoubleRevenueFeatureAvailable()) {
            if (mBottomSheetDoubleRevenueFeatureInfo?.get()?.isVisible == true) {
                return
            }
            getEnoraKitConfig()?.doubleRevenueConfig?.getDownloadFeature()?.let {
                mBottomSheetDoubleRevenueFeatureInfo =
                    WeakReference(
                        EnoraKitBottomPanelValueBoostFeatureInfo.newInstance(
                            feature = it,
                            onCallback = { isSuccess ->
                                contextReference.get()
                                    ?.let { context -> EnoraKitPackageInspector.init(context) }
                                onActionTriggerSuccess.invoke(isSuccess)
                            })
                    )
                mBottomSheetDoubleRevenueFeatureInfo?.get()?.show(fragmentManager)
            } ?: onActionTriggerFailure?.invoke(getString(R.string.session_lib_config_unavailable))
        } else {
            onActionTriggerFailure?.invoke(getString(R.string.session_lib_config_unavailable))
        }
    }


    /**
     * Method to trigger task list for double reward.
     * @fragmentManager instance to load bottom sheet on.
     * @onFailedToLoad callback to return state of download reward config availability.
     * @triggerIntent callback for base app to observer and trigger intent
     */

    internal fun triggerDoubleRevenueFeatures(
        fragmentManager: FragmentManager,
        onActionTriggerSuccess: (DoubleRewardTask?) -> Unit,
        onActionTriggerFailure: ((message: String) -> Unit)?
    ) {
        if (hasDoubleRevenueFeatureAvailable(shouldCheckAppInstalled = false)) {
            if (mBottomSheetDoubleRevenueFeatures?.get()?.isVisible == true) {
                return
            }
            mBottomSheetDoubleRevenueFeatures = WeakReference(
                EnoraKitBottomPanelValueBoostFeatures.newInstance(
                    featureList = getEnoraKitConfig()?.doubleRevenueConfig?.taskList,
                    onCallback = { feature ->
                        contextReference.get()
                            ?.let { context -> EnoraKitPackageInspector.init(context) }
                        onActionTriggerSuccess.invoke(feature)
                    })
            )
            mBottomSheetDoubleRevenueFeatures?.get()?.show(fragmentManager)
        } else {
            onActionTriggerFailure?.invoke(getString(R.string.session_lib_config_unavailable))
        }
    }

    private var appTransferFeatureManager: AppTransferFeatureManager? = null
    fun showAppTransferFeatureDialog(
        activity: Activity?,
        onLoadingProgress: (Boolean) -> Unit,
        onStartSession: (Boolean) -> Unit
    ) {
        if (EnoraKitEngine.baseAppShouldDisableAppTransferFeature || getEnoraKitBaseInstance()?.wasMonetizationInitialized == false) {
            onStartSession.invoke(true)
        } else {
            activity?.let { act ->
                if (appTransferFeatureManager == null) {
                    appTransferFeatureManager =
                        AppTransferFeatureManager(act as AppCompatActivity, null)
                            .build()
                }
                appTransferFeatureManager?.checkAndTriggerAppTransferFeature(
                    onSuccessCallback = { shouldStartSession ->
                        shouldStartSession?.let {
                            onStartSession.invoke(it)
                        }
                    },
                    onFailureCallback = { errorMessage ->
                        if (EnoraKitEngine.baseAppShouldStartSessionOnAppTransferFeatureFailure) {
                            onStartSession.invoke(true)
                        } else {
                            act.showAlertDialog(
                                titleRes = R.string.session_lib_error,
                                message = errorMessage,
                                positiveRes = R.string.session_lib_ok,
                                cancelable = false,
                                positiveClick = {
                                    onStartSession.invoke(false)
                                }
                            )
                        }
                    },
                    onLoadingProgress = { isLoading ->
                        isLoading?.let { onLoadingProgress.invoke(isLoading) }
                    },
                    onForceCloseCallback = {
                        MainScope().launch {
                            enoraKitUiStateObserver.emit(EnoraKitUiState.OnCloseAppForcefully)
                        }
                    },
                    onFirebaseEventCallback = { event ->
                        event?.let {
                            MainScope().launch {
                                enoraKitUiStateObserver.emit(
                                    EnoraKitUiState.OnAppTransferFirebaseEvent(
                                        appTransferFirebaseEvent = EnoraKitAppMigrationEvent(
                                            eventKey = it.eventType.eventKey,
                                            eventValue = it.eventType.eventValue,
                                        )
                                    )
                                )
                            }
                        }
                    })
            } ?: {
                onStartSession.invoke(true)
            }
        }
    }

    internal fun checkDoubleRevenueFeatureAvailability(
        shouldCheckAppInstalled: Boolean = true,
        onAvailable: (Boolean) -> Unit
    ) {
        return onAvailable.invoke(hasDoubleRevenueFeatureAvailable(shouldCheckAppInstalled))
    }


    internal fun hasDoubleRevenueFeatureAvailable(shouldCheckAppInstalled: Boolean = true): Boolean {
        val downloadFeature = getEnoraKitConfig()?.doubleRevenueConfig?.getDownloadFeature()
        val result = when {
            getEnoraKitConfig()?.doubleRevenueConfig == null -> (false)
            getEnoraKitConfig()?.doubleRevenueConfig?.isUserHaveDoubleRevenueFeature == false -> (false)
            getEnoraKitConfig()?.doubleRevenueConfig?.taskList.isNullOrEmpty() -> (false)
            shouldCheckAppInstalled -> {
                when {
                    downloadFeature == null -> (false)
                    isDoubleRevenueAppAlreadyInstalled(downloadFeature) -> (false)
                    else -> (true)
                }
            }

            else -> (true)
        }
        return result
    }

    private fun isDoubleRevenueAppAlreadyInstalled(downloadFeature: DoubleRewardTask?): Boolean {
        return contextReference.get()?.let {
            downloadFeature?.isAppAlreadyInstalled(it) ?: false
        } ?: false
    }

    internal fun triggerNightSessionFeatures(
        fragmentManager: FragmentManager?,
        onCallback: (Boolean?, Boolean) -> Unit,
    ) {
        enoraKitConfig?.nightSessionConfig?.also { nightSessionConfig ->
            if (nightSessionConfig.shouldShowNightSessionFeature) {
                if (mBottomSheetNightSessionInfo?.get()?.isVisible == true) {
                    return
                }
                mBottomSheetNightSessionInfo = WeakReference(
                    EnoraKitBottomPanelNightRealmInfo.newInstance(
                        nightSessionInfo = nightSessionConfig,
                        onCallback = { feature -> onCallback.invoke(feature, true) })
                )
                fragmentManager?.let { mBottomSheetNightSessionInfo?.get()?.show(it) }
            } else {
                onCallback.invoke(false, false)
            }
        } ?: run {
            onCallback.invoke(false, false)
        }
    }

    internal fun openChestDetailsDialog(
        fragmentManager: FragmentManager?,
        chestConfig: EnoraKitVaultConfig?,
        onStartSession: (Boolean) -> Unit,
        onClose: () -> Unit
    ) {
        chestConfig?.also { config ->
            if (config.shouldShowFeature) {
                if (mBottomSheetChestDetails?.get()?.isVisible == true) {
                    return
                }
                mBottomSheetChestDetails = WeakReference(
                    EnoraKitBottomPanelVaultInfo.newInstance(
                        chestConfig = chestConfig,
                        onStartSession = { onStartSession.invoke(it) },
                        onClose = { onClose.invoke() }
                    )
                )
                fragmentManager?.let { mBottomSheetChestDetails?.get()?.show(it) }
            }
        }
    }

    internal fun openGiveAwayPageDialog(
        fragmentManager: FragmentManager?,
        config: EnoraKitRewardCenterConfig?,
        onClose: () -> Unit
    ) {
        config?.also { config ->
            if (config.giveAwayAdditionalData?.shouldShowFeature == true) {
                if (mBottomSheetGiveAway?.get()?.isVisible == true) {
                    return
                }
                mBottomSheetGiveAway = WeakReference(
                    EnoraKitBottomPanelRewardCenter.newInstance(
                        config = config,
                        onClose = { onClose.invoke() }
                    )
                )
                fragmentManager?.let { mBottomSheetGiveAway?.get()?.show(it) }
            }
        }
    }


    fun getMonetizationObject(): Monetization {
        return Monetization
    }
}

