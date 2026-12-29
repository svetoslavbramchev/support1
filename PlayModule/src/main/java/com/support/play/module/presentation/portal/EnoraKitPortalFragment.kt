package com.support.play.module.presentation.portal

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.airbnb.lottie.LottieAnimationView
import com.support.play.module.R
import com.support.play.module.buildora.EnoraKitEngine
import com.support.play.module.buildora.EnoraKitEngine.clearLibUiStateState
import com.support.play.module.buildora.EnoraKitEngine.hasActiveMinimizeViewInTamagotchiFlow
import com.support.play.module.buildora.EnoraKitEngine.enoraKitUiStateObserver
import com.support.play.module.foundation.core.EnoraKitProCoreViewModel.LoadingState
import com.support.play.module.foundation.core.EnoraKitProCoreViewModel.LoadingType
import com.support.play.module.foundation.core.viewbase.EnoraKitCoreOrbitFragment
import com.support.play.module.foundation.essentials.event.EnoraKitBasicInfoEvent
import com.support.play.module.foundation.essentials.viewmodel.EnoraKitBasicInfoViewModel
import com.support.play.module.foundation.plugins.checkNetworkConnectivity
import com.support.play.module.foundation.plugins.forceRestart
import com.support.play.module.foundation.plugins.getResourceFromAttribute
import com.support.play.module.foundation.plugins.hasValidResourceId
import com.support.play.module.foundation.plugins.hide
import com.support.play.module.foundation.plugins.invisible
import com.support.play.module.foundation.plugins.isFragmentAdded
import com.support.play.module.foundation.plugins.isImageAssetsFolderSet
import com.support.play.module.foundation.plugins.isNotNullOrEmpty
import com.support.play.module.foundation.plugins.isValidActivityState
import com.support.play.module.foundation.plugins.safeBind
import com.support.play.module.foundation.plugins.setSafeOnClickListener
import com.support.play.module.foundation.plugins.show
import com.support.play.module.foundation.plugins.toast
import com.support.play.module.foundation.widgets.EnoraKitCaptionButton
import com.support.play.module.presentation.vault.model.EnoraKitVaultConfig
import com.support.play.module.presentation.valueboost.model.DoubleRewardTaskType
import com.support.play.module.presentation.valueboost.model.EnoraKitValueBoostAction
import com.support.play.module.presentation.revenue.service.EnoraKitPrimeLayerCoordinator
import com.support.play.module.presentation.revenue.state.EnoraKitUiState
import com.support.play.module.presentation.rewardcenter.model.EnoraKitRewardCenterConfig
import com.support.play.module.presentation.discoverapps.EnoraKitDiscoverAppAdapter
import com.support.play.module.presentation.discoverapps.model.EnoraKitDiscoverAppConfig
import com.support.play.module.toolkit.EnoraKitTimerEngine
import com.support.play.module.toolkit.EnoraKitViewBridge.checkIfCurrentForegroundActivityIsApp
import com.support.play.module.toolkit.EnoraKitViewBridge.openExternalBrowser
import com.support.play.module.toolkit.EnoraKitViewBridge.openPlayStoreApp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

internal class EnoraKitPortalFragment : EnoraKitCoreOrbitFragment(), (View) -> Unit {
    private var mButtonStartSession: EnoraKitCaptionButton? = null
    private var mButtonNightSession: EnoraKitCaptionButton? = null
    private var mLottieHomeAnimation: LottieAnimationView? = null

    private var mContainerNewApps: ConstraintLayout? = null
    private var mTxtNewAppTitle: AppCompatTextView? = null
    private var mListNewApps: RecyclerView? = null


    private var mChestContainer: ConstraintLayout? = null
    private var mTxtCurrentChest: AppCompatTextView? = null
    private var mTxtCurrentChestName: AppCompatTextView? = null
    private var mTxtSpendTimeToUnlockChest: AppCompatTextView? = null
    private var mLblSpendTimeToUnlockChest: AppCompatTextView? = null
    private var mLblChestRewarded: AppCompatTextView? = null
    private var mTxtChestNotAvailable: AppCompatTextView? = null
    private var mTxtChestReward: AppCompatTextView? = null
    private var mIvChestIcon: AppCompatImageView? = null
    private var mChestReachedProgressBar: ProgressBar? = null
    private var mIvChestNextSteps: AppCompatImageView? = null


    private var mGiveawayContainer: ConstraintLayout? = null
    private var mTxtGiveawayTitle: AppCompatTextView? = null
    private var mLblChanceToWin: AppCompatTextView? = null
    private var mTxtGiveawayReward: AppCompatTextView? = null
    private var mTxtGiveawayTimer: AppCompatTextView? = null
    private var mBtnInvite: AppCompatTextView? = null
    private var mTxtReferralUsers: AppCompatTextView? = null
    private var mTxtReferralTickets: AppCompatTextView? = null
    private var mLblReferFriends: AppCompatTextView? = null

    private var mProgressBar: View? = null
    private val mEnoraKitConfigViewModel: EnoraKitBasicInfoViewModel by viewModels()

    /** Here we need to make this flag true when session is active and force restart case triggered**/
    private var shouldStartSessionOnFetchedData = EnoraKitEngine.hasSessionActive()
    private var hasNightSessionStarted = false

    override fun initViews(view: View?) {
        view?.safeBind {
            parenLifecycleOwner?.lifecycleScope?.launch {
                enoraKitUiStateObserver.emit(EnoraKitUiState.OnHomePageView(it))
                delay(5)
                clearLibUiStateState()
            }
        }
        idMappings(view)
        setLoadingView(view as ViewGroup)

        mButtonStartSession?.setSafeOnClickListener(this)
        mButtonNightSession?.setSafeOnClickListener(this)
        mChestContainer?.setSafeOnClickListener(this)
        mGiveawayContainer?.setSafeOnClickListener(this)
        getRequireConfig()
    }

    private fun getRequireConfig() {
        shouldStartSessionOnFetchedData = EnoraKitEngine.hasSessionActive()
        if (EnoraKitEngine.isLanguageChanged()) {
            EnoraKitEngine.setLanguageChanged(false)
            sendRequestForConfig()
            mEnoraKitConfigViewModel.clearNewAppConfig()
            mChestConfig = null
            mGiveAwayConfig = null
        } else {
            setNightSessionData()
        }
        requestChestConfig(fetchData = (mChestConfig == null))
        requestGiveAwayConfig(fetchData = (mGiveAwayConfig == null))
        manageSessionText()
        requestNewAppsConfig()
    }

    private fun idMappings(view: View?) {
        activity?.let {
            mProgressBar = view?.findViewById(it.hasValidResourceId("progressView"))
            mButtonStartSession = view?.findViewById(it.hasValidResourceId("buttonStartSession"))
            mButtonNightSession = view?.findViewById(it.hasValidResourceId("buttonNightSession"))
            mLottieHomeAnimation = view?.findViewById(it.hasValidResourceId("lottieHomeAnimation"))

            mContainerNewApps = view?.findViewById(it.hasValidResourceId("containerNewApps"))
            mTxtNewAppTitle = view?.findViewById(it.hasValidResourceId("txtNewAppTitle"))
            mListNewApps = view?.findViewById(it.hasValidResourceId("listNewApps"))

            mChestContainer = view?.findViewById(it.hasValidResourceId("chestContainer"))
            mTxtCurrentChest = view?.findViewById(it.hasValidResourceId("txtCurrentChest"))
            mTxtCurrentChestName = view?.findViewById(it.hasValidResourceId("txtCurrentChestName"))
            mTxtSpendTimeToUnlockChest =
                view?.findViewById(it.hasValidResourceId("txtSpendTimeToUnlockChest"))
            mLblSpendTimeToUnlockChest =
                view?.findViewById(it.hasValidResourceId("lblSpendTimeToUnlockChest"))
            mLblChestRewarded = view?.findViewById(it.hasValidResourceId("lblChestRewarded"))
            mTxtChestNotAvailable =
                view?.findViewById(it.hasValidResourceId("txtChestNotAvailable"))
            mTxtChestReward = view?.findViewById(it.hasValidResourceId("txtChestReward"))
            mIvChestIcon = view?.findViewById(it.hasValidResourceId("ivChestIcon"))
            mChestReachedProgressBar =
                view?.findViewById(it.hasValidResourceId("chestReachedProgressBar"))
            mIvChestNextSteps = view?.findViewById(it.hasValidResourceId("ivChestNextSteps"))

            mGiveawayContainer = view?.findViewById(it.hasValidResourceId("giveawayContainer"))
            mTxtGiveawayTitle = view?.findViewById(it.hasValidResourceId("txtGiveawayTitle"))
            mLblChanceToWin = view?.findViewById(it.hasValidResourceId("lblChanceToWin"))
            mTxtGiveawayReward = view?.findViewById(it.hasValidResourceId("txtGiveawayReward"))
            mTxtGiveawayTimer = view?.findViewById(it.hasValidResourceId("txtGiveawayTimer"))
            mBtnInvite = view?.findViewById(it.hasValidResourceId("btnInvite"))
            mTxtReferralUsers = view?.findViewById(it.hasValidResourceId("txtReferralUsers"))
            mTxtReferralTickets = view?.findViewById(it.hasValidResourceId("txtReferralTickets"))
            mLblReferFriends = view?.findViewById(it.hasValidResourceId("lblReferFriends"))
        }
    }

    override fun initData() {
        super.initData()
        overlayFlowStates()
        observerApiCallbacks()
        handleOverlayServiceBackButton()
        if (EnoraKitEngine.getEnoraKitBaseInstance()?.getEnoraKitConfig() == null) {
            sendRequestForConfig()
        }
    }

    private fun manageSessionText() {
        if (EnoraKitEngine.baseAppShouldShowAdLabel) {
            mButtonStartSession?.subtitleText = getString(R.string.enora_kit_ad_plays_on_start)
        } else {
            mButtonStartSession?.subtitleText = ""
        }
    }

    private fun setLoadingView(parentLayout: ViewGroup?) {
        if (EnoraKitEngine.getEnoraKitBaseInstance()?.baseAppLoadingView == null) {
            activity?.let { activity ->
                val inflater = LayoutInflater.from(activity)
                val dynamicView =
                    inflater.inflate(R.layout.enora_kit_loading_view, parentLayout, false)
                dynamicView.hide()
                parentLayout?.addView(dynamicView)
                EnoraKitEngine.getEnoraKitBaseInstance()?.baseAppLoadingView =
                    dynamicView as ViewGroup
            }
        }
    }

    private fun overlayFlowStates() {
        parenLifecycleOwner?.lifecycleScope?.launch {
            parenLifecycleOwner?.lifecycle?.repeatOnLifecycle(Lifecycle.State.STARTED) {
                EnoraKitEngine.getEnoraKitUiState().collectLatest {
                    when (it) {
                        is EnoraKitUiState.OnStartSessionFromChildApp -> {
                            if (it.characterId != null) {
                                EnoraKitEngine.getLocalCacheHelper()
                                    ?.startSession(character = it.characterId)
                                checkAndStartSession()
                            } else {
                                resumeLottieAnimation()
                            }
                        }

                        is EnoraKitUiState.StartOrbitAds -> {
                            checkIfSessionIsActive()
                        }

                        is EnoraKitUiState.OnResumeHome -> {
                            resumeLottieAnimation()
                        }

                        is EnoraKitUiState.StopOrbitAds -> {
                            if (checkIfCurrentForegroundActivityIsApp().not()) {
                                EnoraKitEngine.getEnoraKitBaseInstance()?.foregroundActivity?.get()
                                    ?.finish()
                            }
                            orbitAdManager?.stopMichaeljacksonMeds()
                            orbitAdManager?.cancelYoutubePlayback()
                        }

                        is EnoraKitUiState.InitRevenueLib -> {
                            initMonetization()
                        }

                        is EnoraKitUiState.StopSessionForcefully -> {
                            if (checkIfCurrentForegroundActivityIsApp().not()) {
                                EnoraKitEngine.getEnoraKitBaseInstance()?.foregroundActivity?.get()
                                    ?.finish()
                            }
                            orbitAdManager?.stopMichaeljacksonMeds()
                            orbitAdManager?.cancelYoutubePlayback()
                            sendEndSessionRequest()
                            delay(1000)
                            activity?.forceRestart()
                        }

                        is EnoraKitUiState.CheckAndStartActiveSession -> {
                            if (EnoraKitEngine.getLocalCacheHelper()?.hasActiveSession == true) {
                                shouldStartSessionOnFetchedData = true
                                if (it.shouldFetchConfig) {
                                    sendRequestForConfig()
                                } else {
                                    checkAndStartBaseOnActiveSession()
                                }
                                delay(5)
                                clearLibUiStateState()
                            }
                        }

                        else -> {

                        }
                    }
                }
            }
        }
    }

    private fun observerApiCallbacks() {
        parenLifecycleOwner?.lifecycleScope?.launch {
            parenLifecycleOwner?.lifecycle?.repeatOnLifecycle(Lifecycle.State.STARTED) {
                mEnoraKitConfigViewModel.getEnoraKitConfigState().collectLatest { uiState ->
                    when (uiState.loadingState.first) {
                        LoadingType.GET_SESSION_CONFIG -> {
                            when (uiState.loadingState.second) {
                                LoadingState.PROCESSING -> {
                                    showProgressBar(true)
                                }

                                LoadingState.COMPLETED -> {
                                    EnoraKitEngine.getEnoraKitBaseInstance()
                                        ?.onInitCompleteCallback()
                                    showProgressBar(false)
                                    EnoraKitEngine.getEnoraKitBaseInstance()
                                        ?.setEnoraKitConfig(uiState.sessionConfig)
                                    setNightSessionData()
                                    checkAndStartBaseOnActiveSession()

                                    delay(10)
                                    mEnoraKitConfigViewModel.clearState()
                                }

                                LoadingState.ERROR -> {
                                    showProgressBar(false)
                                    EnoraKitEngine.getEnoraKitBaseInstance()
                                        ?.onInitFailureCallback(
                                            uiState.errorMessage
                                                ?: "Something wrong with session lib config api."
                                        )
                                    checkAndStartBaseOnActiveSession()
                                    delay(10)
                                    mEnoraKitConfigViewModel.clearState()
                                }

                                LoadingState.SECURITY_ERROR -> {
                                    showProgressBar(false)
                                    showSecurityDialog(uiState.errorMessage)
                                    delay(10)
                                    mEnoraKitConfigViewModel.clearState()
                                }

                                else -> {
                                    showProgressBar(false)
                                }
                            }
                        }

                        LoadingType.GET_NEW_APPS_CONFIG -> {
                            when (uiState.loadingState.second) {
                                LoadingState.COMPLETED -> {
                                    setNewAppsAdapter(uiState.newAppsConfig)
                                    delay(10)
                                    mEnoraKitConfigViewModel.clearState()
                                }

                                else -> {
                                    delay(10)
                                    mEnoraKitConfigViewModel.clearState()
                                }
                            }
                        }

                        LoadingType.GET_CHEST_CONFIG -> {
                            when (uiState.loadingState.second) {
                                LoadingState.COMPLETED -> {
                                    setCurrentChestData(uiState.chestConfig)
                                    delay(10)
                                    mEnoraKitConfigViewModel.clearState()
                                }

                                else -> {
                                    delay(10)
                                    mEnoraKitConfigViewModel.clearState()
                                }
                            }
                        }

                        LoadingType.GET_GIVEAWAY_CONFIG -> {
                            when (uiState.loadingState.second) {
                                LoadingState.COMPLETED -> {
                                    setGiveAwayData(uiState.giveAwayConfig)
                                    delay(10)
                                    mEnoraKitConfigViewModel.clearState()
                                }

                                else -> {
                                    delay(10)
                                    mEnoraKitConfigViewModel.clearState()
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

    private var hasClickedOnNewApp: Boolean = false
    private fun setNewAppsAdapter(config: EnoraKitDiscoverAppConfig?) {
        if (config?.shouldShowFeature != true || config.newAppsList.isNullOrEmpty()) {
            mContainerNewApps?.hide()
            return
        }

        parenLifecycleOwner?.lifecycleScope?.launch {
            enoraKitUiStateObserver.emit(EnoraKitUiState.HasNewAppsListAvailable)
            delay(5)
            clearLibUiStateState()
        }
        mContainerNewApps?.show()
        mTxtNewAppTitle?.text = config.title
        config.newAppsList?.let { newAppsList ->
            mListNewApps?.setItemViewCacheSize(4)
            mListNewApps?.adapter = EnoraKitDiscoverAppAdapter(
                newAppsList, onItemClick = { item ->
                    when {
                        item.url.isNotNullOrEmpty() -> {
                            hasClickedOnNewApp = true
                            activity?.openExternalBrowser(item.url)
                        }

                        item.packageName.isNotNullOrEmpty() -> {
                            hasClickedOnNewApp = true
                            activity?.openPlayStoreApp(item.packageName)
                        }
                    }
                })
        }
    }

    private fun setNightSessionData() {
        if (EnoraKitEngine.getNightSessionConfig() != null) {
            val config = EnoraKitEngine.getNightSessionConfig()
            if (config?.shouldShowNightSessionFeature == true && (EnoraKitEngine.baseAppUserInfo?.isOnProduction == true ||
                        (EnoraKitEngine.isLevelUpMode() || EnoraKitEngine.isTamagochiMode() || EnoraKitEngine.isNormalWithNightMode()))
            ) {
                mButtonNightSession?.text = config.buttonText
                if (EnoraKitEngine.baseAppShouldShowAdLabel) {
                    mButtonNightSession?.subtitleText = config.buttonSubWithAdLabelText
                } else {
                    mButtonNightSession?.subtitleText = config.buttonSubText
                }
                mButtonNightSession?.show()
            } else {
                mButtonNightSession?.hide()
            }
        } else {
            mButtonNightSession?.hide()
        }
    }

    private fun checkAndStartBaseOnActiveSession() {
        if (shouldStartSessionOnFetchedData.not()) return

        if (EnoraKitEngine.getLocalCacheHelper()?.hasActiveSession == false) {
            startSession()
        } else {
            val config = EnoraKitEngine.getNightSessionConfig()
            if (EnoraKitEngine.getLocalCacheHelper()?.hasActiveNightSession == true && config?.canStartNightSession == false) {
                EnoraKitEngine.getLocalCacheHelper()?.hasActiveNightSession = false
                EnoraKitEngine.getLocalCacheHelper()?.hasActiveSession = false
                toast(
                    config.sessionNotAvailableMessage
                        ?: getString(R.string.enora_kit_night_session_is_currently_unavailable)
                )
            } else {
                checkIfSessionIsActive()
            }
        }
    }

    override fun getLayoutResId(): Int {
        return R.layout.enora_kit_fragment_home
    }

    companion object {
        var parenLifecycleOwner: LifecycleOwner? = null
        fun newInstance(
            lifecycleOwner: LifecycleOwner?
        ): EnoraKitPortalFragment {
            val fragment = EnoraKitPortalFragment()
            parenLifecycleOwner = lifecycleOwner
            return fragment
        }
    }

    override fun invoke(view: View) {
        if (EnoraKitPrimeLayerCoordinator.isFloatingViewRunning) return
        if (EnoraKitEngine.getEnoraKitBaseInstance()?.wasMonetizationInitialized == false) return

        when (view) {
            mButtonStartSession -> {
                if (hasActiveMinimizeViewInTamagotchiFlow()) {
                    if (EnoraKitEngine.getLocalCacheHelper()?.hasActiveNightSession == true) {
                        toast(getString(R.string.enora_kit_active_session_message))
                    } else {
                        parenLifecycleOwner?.lifecycleScope?.launch {
                            enoraKitUiStateObserver.emit(EnoraKitUiState.OnClickedOnHomeButton)
                        }
                    }
                } else {
                    parenLifecycleOwner?.lifecycleScope?.launch {
                        enoraKitUiStateObserver.emit(EnoraKitUiState.OnClickedOnHomeButton)
                    }
                    activity?.checkNetworkConnectivity { isNetworkAvailable ->
                        if (isNetworkAvailable) {
                            checkOverlayPermissionInNonEarningMode {
                                hasNightSessionStarted = false
                                if (EnoraKitEngine.baseAppUserInfo?.isOnProduction == false) {
                                    startSession()
                                } else {
                                    shouldStartSessionOnFetchedData = true
                                    sendRequestForConfig()
                                }
                            }
                        }
                    }
                }
            }

            mButtonNightSession -> {
                if (hasActiveMinimizeViewInTamagotchiFlow()) {
                    if (EnoraKitEngine.getLocalCacheHelper()?.hasActiveNightSession == true) {
                        parenLifecycleOwner?.lifecycleScope?.launch {
                            enoraKitUiStateObserver.emit(EnoraKitUiState.OnClickedOnHomeButton)
                        }
                    } else {
                        toast(getString(R.string.enora_kit_active_session_message))
                    }
                } else {
                    parenLifecycleOwner?.lifecycleScope?.launch {
                        enoraKitUiStateObserver.emit(EnoraKitUiState.OnClickedOnHomeButton)
                    }
                    activity?.checkNetworkConnectivity { isNetworkAvailable ->
                        if (isNetworkAvailable) {
                            checkOverlayPermissionInNonEarningMode {
                                hasNightSessionStarted = true
                                shouldStartSessionOnFetchedData = true
                                sendRequestForConfig()
                            }
                        }
                    }
                }
            }

            mChestContainer -> {
                mChestConfig?.let { config ->
                    if (config.shouldShowFeature && config.chestRewardData != null)
                        EnoraKitEngine.getEnoraKitBaseInstance()?.openChestDetailsDialog(
                            chestConfig = config,
                            fragmentManager = activity?.supportFragmentManager,
                            onStartSession = { isNightSession ->
                                if (isNightSession) {
                                    mButtonNightSession?.performClick()
                                } else {
                                    mButtonStartSession?.performClick()
                                }
                            }, onClose = {})
                }

            }

            mGiveawayContainer -> {
                if (mGiveAwayConfig?.giveAwayAdditionalData?.shouldShowFeature == true) {
                    EnoraKitEngine.getEnoraKitBaseInstance()?.openGiveAwayPageDialog(
                        config = mGiveAwayConfig,
                        fragmentManager = activity?.supportFragmentManager, onClose = {})
                }
            }
        }
    }

    private fun checkOverlayPermissionInNonEarningMode(onPermissionGranted: (Boolean) -> Unit) {
        if (EnoraKitEngine.baseAppShouldCheckOverlayPermissionNonEarningMode && EnoraKitEngine.baseAppUserInfo?.isOnProduction == false) {
            checkOverlayPermission(shouldCheckNotificationPermission = true) { isGranted ->
                if (isGranted) {
                    onPermissionGranted.invoke(true)
                } else {
                    if (EnoraKitEngine.baseAppShouldMandatoryOverlayPermissionNonEarningMode) {
                        showProgressBar(false)
                        resumeLottieAnimation()
                    } else {
                        onPermissionGranted.invoke(true)
                    }
                }
            }
        } else {
            onPermissionGranted.invoke(true)
        }
    }

    private fun requestNewAppsConfig() {
        mEnoraKitConfigViewModel.getEnoraKitConfigState()
            .handleEvent(EnoraKitBasicInfoEvent.RequestNewAppsConfig)
    }

    private fun sendRequestForConfig() {
        mEnoraKitConfigViewModel.getEnoraKitConfigState()
            .handleEvent(EnoraKitBasicInfoEvent.RequestEnoraKitConfig)
    }

    override fun onPause() {
        super.onPause()
        pauseLottieAnimation()
    }

    override fun onResume() {
        super.onResume()
        mLottieHomeAnimation?.post {
            if (EnoraKitEngine.getLocalCacheHelper()?.hasActiveSession == false) {
                resumeLottieAnimation()
            } else {
                pauseLottieAnimation()
            }
        }
        checkAndUpdateUserDetails()
    }

    private fun checkAndUpdateUserDetails() {
        if (hasClickedOnNewApp) {
            parenLifecycleOwner?.lifecycleScope?.launch {
                delay(100)
                hasClickedOnNewApp = false
                EnoraKitEngine.getEnoraKitBaseInstance()?.onUserInfoUpdate()
            }
        }
    }

    private fun pauseLottieAnimation() {
        if (mLottieHomeAnimation?.isImageAssetsFolderSet() == true && mLottieHomeAnimation?.isAnimating == true && isFragmentAdded()) {
            mLottieHomeAnimation?.pauseAnimation()
        }
    }

    private fun resumeLottieAnimation() {
        if (mLottieHomeAnimation?.isImageAssetsFolderSet() == true && isFragmentAdded()) {
            mLottieHomeAnimation?.resumeAnimation()
        }
    }

    private fun startSession() {
        shouldStartSessionOnFetchedData = false
        if (EnoraKitEngine.getEnoraKitBaseInstance()?.wasMonetizationInitialized == false) return

        parenLifecycleOwner?.lifecycleScope?.launch {
            delay(100)
            EnoraKitEngine.getEnoraKitBaseInstance()?.showAppTransferFeatureDialog(
                activity = activity,
                onStartSession = { shouldStartSession ->
                    if (shouldStartSession) {
                        pauseLottieAnimation()
                        if (EnoraKitEngine.baseAppUserInfo?.isOnProduction == false
                            && EnoraKitEngine.isLevelUpMode().not()
                            && EnoraKitEngine.isTamagochiMode().not()
                            && EnoraKitEngine.isNormalWithNightMode().not()
                        ) {
                            if (EnoraKitEngine.baseAppUserInfo?.dailyEarningLimitReached == false) {
                                sendAdRequestBeforeSession()
                            } else {
                                triggerSession()
                            }
                        } else {
                            requestOverlayPermission(shouldCheckNotificationPermission = true) { isGranted ->
                                if (isGranted) {
                                    if (hasNightSessionStarted) {
                                        EnoraKitEngine.getEnoraKitBaseInstance()
                                            ?.triggerNightSessionFeatures(fragmentManager = activity?.supportFragmentManager) { shouldSessionStart, hasFeatureAvailable ->
                                                if (shouldSessionStart == true) {
                                                    EnoraKitEngine.getLocalCacheHelper()?.hasActiveNightSession =
                                                        true
                                                    if (EnoraKitEngine.baseAppUserInfo?.dailyEarningLimitReached == false) {
                                                        sendAdRequestBeforeSession()
                                                    } else {
                                                        triggerSession()
                                                    }
                                                } else {
                                                    if (hasFeatureAvailable.not()) {
                                                        toast(getString(R.string.enora_kit_night_session_is_currently_unavailable))
                                                        setNightSessionData()
                                                    }
                                                    resumeLottieAnimation()
                                                }
                                            }
                                    } else {
                                        EnoraKitEngine.getLocalCacheHelper()?.hasActiveNightSession =
                                            false
                                        if (EnoraKitEngine.baseAppUserInfo?.dailyEarningLimitReached == false) {
                                            sendAdRequestBeforeSession()
                                        } else {
                                            triggerSession()
                                        }
                                    }
                                } else {
                                    showProgressBar(false)
                                    resumeLottieAnimation()
                                }
                            }
                        }
                    }
                },
                onLoadingProgress = { isLoading ->
                    showProgressBar(isLoading)
                })

        }
    }

    private fun sendAdRequestBeforeSession() {
        parenLifecycleOwner?.lifecycleScope?.launch {
            delay(100)
            triggerFlowBeforeSession(shouldStartSession = {
                EnoraKitEngine.getEnoraKitBaseInstance()?.onUserInfoUpdate()
                triggerSession()
            }, onHideLoader = {
                showProgressBar(false)
                EnoraKitEngine.getEnoraKitBaseInstance()?.onUserInfoUpdate()
            })
        }
    }

    private fun triggerSession(type: EnoraKitValueBoostAction = EnoraKitValueBoostAction.TRIGGER_SINGLE_TASK_FLOW) {
        parenLifecycleOwner?.lifecycleScope?.launch {
            delay(100)
            showProgressBar(false)
            shouldShowDoubleRevenueFeature(type) { shouldSessionStart ->
                if (shouldSessionStart) {
                    if (EnoraKitEngine.baseAppShouldShowCharacterSelectionFromChildApp) {
                        parenLifecycleOwner?.lifecycleScope?.launch {
                            enoraKitUiStateObserver.emit(EnoraKitUiState.OnTriggerCharacterSelection)
                        }
                    } else if (EnoraKitEngine.baseAppCharacters.isNullOrEmpty()
                            .not() && EnoraKitEngine.getLocalCacheHelper()?.hasActiveNightSession == false
                    ) {
                        activity?.let { activity ->
                            if (activity.isValidActivityState()) {
                                showCharacterSelection(activity.supportFragmentManager) { character ->
                                    if (character != null) {
                                        EnoraKitEngine.getLocalCacheHelper()
                                            ?.startSession(character = character.characterId)
                                        checkAndStartSession()
                                    } else {
                                        resumeLottieAnimation()
                                    }
                                }
                            } else {
                                EnoraKitEngine.getLocalCacheHelper()
                                    ?.startSession(character = null)
                                checkAndStartSession()
                            }
                        } ?: {
                            EnoraKitEngine.getLocalCacheHelper()?.startSession(character = null)
                            checkAndStartSession()
                        }
                    } else {
                        EnoraKitEngine.getLocalCacheHelper()?.startSession(character = null)
                        checkAndStartSession()
                    }
                } else {
                    resumeLottieAnimation()
                }
            }
        }
    }

    private fun showProgressBar(hasShow: Boolean) {
        if (hasShow) {
            mProgressBar?.show()
        } else {
            mProgressBar?.invisible()
        }
        setButtonDisabled(isEnabled = !hasShow)
    }

    private fun setButtonDisabled(isEnabled: Boolean) {
        mButtonStartSession?.isEnabled = isEnabled
        mButtonNightSession?.isEnabled = isEnabled
    }

    private fun shouldShowDoubleRevenueFeature(
        doubleRewardActionType: EnoraKitValueBoostAction = EnoraKitValueBoostAction.TRIGGER_SINGLE_TASK_FLOW,
        onCanContinueWithSession: ((Boolean) -> Unit)?
    ) {
        if (EnoraKitEngine.isLevelUpMode() || EnoraKitEngine.isTamagochiMode() || EnoraKitEngine.isNormalWithNightMode()) {
            onCanContinueWithSession?.invoke(true)
            return
        }
        if (EnoraKitEngine.getEnoraKitBaseInstance()?.wasMonetizationInitialized == true && EnoraKitEngine.baseAppUserInfo?.isOnProduction == true) {
            parenLifecycleOwner?.lifecycleScope?.launch {
                delay(100)
                val shouldCheckAppInstalled =
                    doubleRewardActionType == EnoraKitValueBoostAction.TRIGGER_SINGLE_TASK_FLOW
                EnoraKitEngine.checkDoubleRevenueFeatureAvailability(shouldCheckAppInstalled = shouldCheckAppInstalled) { isAvailable ->
                    if (isAvailable) {
                        activity?.let { activity ->
                            if (activity.isValidActivityState()) {
                                EnoraKitEngine.triggerDoubleRevenueFeature(
                                    fragmentManager = activity.supportFragmentManager,
                                    actionType = doubleRewardActionType,
                                    onActionTriggerCallback = { isSuccess, taskType ->
                                        when (taskType) {
                                            DoubleRewardTaskType.SINGLE_APP_DOWNLOAD -> {
                                                if (isSuccess) {
                                                    onCanContinueWithSession?.invoke(true)
                                                } else {
                                                    onCanContinueWithSession?.invoke(false)
                                                }
                                            }

                                            DoubleRewardTaskType.MULTI_APP_DOWNLOAD -> {
                                                parenLifecycleOwner?.lifecycleScope?.launch {
                                                    sendEndSessionRequest()
                                                    delay(100)
                                                    EnoraKitEngine.getEnoraKitBaseInstance()
                                                        ?.openDownloadFeatureFlow()
                                                }
                                            }

                                            DoubleRewardTaskType.REFERRAL_FLOW -> {
                                                parenLifecycleOwner?.lifecycleScope?.launch {
                                                    sendEndSessionRequest()
                                                    delay(100)
                                                    enoraKitUiStateObserver.emit(EnoraKitUiState.OnTriggerReferralFlow)
                                                }
                                            }

                                            DoubleRewardTaskType.NONE -> {
                                                checkAndStartSession()
                                            }
                                        }
                                    },
                                    onActionTriggerFailure = { errorMessage ->
                                        toast(errorMessage)
                                    })
                            } else {
                                onCanContinueWithSession?.invoke(true)
                            }
                        } ?: { onCanContinueWithSession?.invoke(true) }
                    } else {
                        onCanContinueWithSession?.invoke(true)
                    }
                }
            }
        } else {
            onCanContinueWithSession?.invoke(true)
        }
    }

    override fun openDoubleRevenueFeature() {
        parenLifecycleOwner?.lifecycleScope?.launch {
            triggerSession(type = EnoraKitValueBoostAction.TRIGGER_MULTI_TASK_FLOW)
        }
    }

    override fun refetchConfigAfterSessionEnd() {
        super.refetchConfigAfterSessionEnd()
        parenLifecycleOwner?.lifecycleScope?.launch {
            delay(1000)
            requestChestConfig(fetchData = true)
        }
    }

    private fun requestChestConfig(fetchData: Boolean = false) {
        mEnoraKitConfigViewModel
            .getEnoraKitConfigState()
            .handleEvent(EnoraKitBasicInfoEvent.RequestChestConfig(fetchData = fetchData))
    }

    private var mChestConfig: EnoraKitVaultConfig? = null
    private fun setCurrentChestData(chestConfig: EnoraKitVaultConfig?) {
        if (chestConfig != null && chestConfig.shouldShowFeature) {
            mChestContainer?.show()
            mChestConfig = chestConfig
            mTxtCurrentChest?.text = chestConfig.title
            chestConfig.chestRewardData?.let { chest ->
                mTxtCurrentChestName?.text = chest.getCurrentChestName(chestConfig.textLabel1)
                mTxtSpendTimeToUnlockChest?.text = chest.getRemainingTime()
                mLblSpendTimeToUnlockChest?.text = chestConfig.getRemainingTimeLabel()
                mLblChestRewarded?.text = chestConfig.textLabel4
                mLblChestRewarded?.isVisible = chest.isChestClaimedToday
                mIvChestNextSteps?.isVisible = !chest.isChestClaimedToday
                mTxtChestReward?.text = chest.getEarnedReward()
                mIvChestIcon?.isSelected = chest.isChestClaimedToday
                mIvChestIcon?.setImageResource(chest.getCurrentChestImage())

                mChestReachedProgressBar?.max = chest.getMaxProgress()
                mChestReachedProgressBar?.progress = chest.getCurrentProgress()
                if (chest.isChestClaimedToday) {
                    startCountDownTimer(EnoraKitTimerEngine.Chest(chest))
                }

                mTxtChestNotAvailable?.hide()
                mTxtSpendTimeToUnlockChest?.show()
                mLblSpendTimeToUnlockChest?.show()
                mTxtChestReward?.show()
                mChestReachedProgressBar?.show()
            } ?: run {
                if (chestConfig.shouldShowDefaultView) {
                    mTxtCurrentChestName?.text = chestConfig.featureUnavailableTitle
                    mTxtChestNotAvailable?.text = chestConfig.featureUnavailableSubTitle
                    mIvChestIcon?.setImageResource(
                        context?.getResourceFromAttribute(R.attr.enoraKitChestUnavailable)
                            ?: R.drawable.enora_kit_ic_chest_common_open
                    )
                    mTxtChestNotAvailable?.show()
                    mIvChestNextSteps?.invisible()
                    mTxtSpendTimeToUnlockChest?.invisible()
                    mLblSpendTimeToUnlockChest?.invisible()
                    mLblChestRewarded?.hide()
                    mTxtChestReward?.invisible()
                    mChestReachedProgressBar?.invisible()
                }
            }
        } else {
            mChestContainer?.show()
        }
    }

    private fun requestGiveAwayConfig(fetchData: Boolean = false) {
        mEnoraKitConfigViewModel
            .getEnoraKitConfigState()
            .handleEvent(EnoraKitBasicInfoEvent.RequestGiveAwayConfig(fetchData = fetchData))
    }

    private var mGiveAwayConfig: EnoraKitRewardCenterConfig? = null
    private fun setGiveAwayData(giveAwayConfig: EnoraKitRewardCenterConfig?) {
        if (giveAwayConfig != null && giveAwayConfig.giveAwayAdditionalData != null && giveAwayConfig.giveAwayAdditionalData?.shouldShowFeature == true) {
            mGiveawayContainer?.show()
            mGiveAwayConfig = giveAwayConfig
            mTxtGiveawayTitle?.text = giveAwayConfig.giveAwayAdditionalData?.title
            mLblChanceToWin?.text = giveAwayConfig.giveAwayAdditionalData?.labelWin
            mTxtGiveawayReward?.text = giveAwayConfig.currentGiveaway?.prize
            mBtnInvite?.text = giveAwayConfig.giveAwayAdditionalData?.homePageButtonText
            mTxtGiveawayTimer?.text = giveAwayConfig.currentGiveaway?.getRemainingTime()
            mTxtReferralUsers?.text = giveAwayConfig.currentGiveaway?.currentEntries.toString()
            mTxtReferralTickets?.text = giveAwayConfig.currentGiveaway?.userEntries.toString()
            mLblReferFriends?.text = giveAwayConfig.giveAwayAdditionalData?.subTitle
            startCountDownTimer(EnoraKitTimerEngine.Giveaway(giveAwayConfig))
        } else {
            mGiveawayContainer?.show()
        }
    }

    private var countDownTimerJob: Job? = null
    private var chestTimer: EnoraKitTimerEngine.Chest? = null
    private var giveawayTimer: EnoraKitTimerEngine.Giveaway? = null

    fun startCountDownTimer(type: EnoraKitTimerEngine) {

        when (type) {
            is EnoraKitTimerEngine.Chest -> chestTimer = type
            is EnoraKitTimerEngine.Giveaway -> giveawayTimer = type
        }

        if (countDownTimerJob != null) return

        countDownTimerJob = parenLifecycleOwner?.lifecycleScope?.launch {
            while (isActive) {
                chestTimer?.tickChest()
                giveawayTimer?.tickGiveaway()
                delay(1000)
            }
        }
    }

    private fun EnoraKitTimerEngine.Chest.tickChest() {
        var remaining = chestItem.timeLeftToUnlockInSec

        if (remaining > 0 && chestItem.isChestClaimedToday) {
            mTxtSpendTimeToUnlockChest?.text = chestItem.getRemainingTime()

            remaining--
            chestItem.timeLeftToUnlockInSec = remaining
            mChestConfig?.chestRewardData?.timeLeftToUnlockInSec = remaining

            if (remaining == 0L) requestChestConfig(fetchData = true)
        }
    }

    private fun EnoraKitTimerEngine.Giveaway.tickGiveaway() {
        val giveaway = config.currentGiveaway ?: return
        var remaining = giveaway.timeLeftToUnlockInSec / 1000

        if (remaining > 0) {
            mTxtGiveawayTimer?.text = giveaway.getRemainingTime()

            remaining--
            giveaway.timeLeftToUnlockInSec = remaining * 1000

            if (remaining == 0L) requestGiveAwayConfig()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimerJob?.cancel()
    }
}