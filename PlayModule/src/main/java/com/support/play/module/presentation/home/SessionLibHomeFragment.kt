package com.support.play.module.presentation.home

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
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.buildora.SessionLibManager.clearLibUiStateState
import com.support.play.module.buildora.SessionLibManager.hasActiveMinimizeViewInTamagotchiFlow
import com.support.play.module.buildora.SessionLibManager.sessionLibUiStateObserver
import com.support.play.module.foundation.base.SessionLibAdvanceBaseViewModel.LoadingState
import com.support.play.module.foundation.base.SessionLibAdvanceBaseViewModel.LoadingType
import com.support.play.module.foundation.base.viewbase.SessionLibCyclicAdsBaseFragment
import com.support.play.module.foundation.config.event.SessionLibConfigEvent
import com.support.play.module.foundation.config.viewmodel.SessionLibConfigViewModel
import com.support.play.module.foundation.extension.checkNetworkConnectivity
import com.support.play.module.foundation.extension.forceRestart
import com.support.play.module.foundation.extension.getResourceFromAttribute
import com.support.play.module.foundation.extension.hasValidResourceId
import com.support.play.module.foundation.extension.hide
import com.support.play.module.foundation.extension.invisible
import com.support.play.module.foundation.extension.isFragmentAdded
import com.support.play.module.foundation.extension.isImageAssetsFolderSet
import com.support.play.module.foundation.extension.isNotNullOrEmpty
import com.support.play.module.foundation.extension.isValidActivityState
import com.support.play.module.foundation.extension.safeBind
import com.support.play.module.foundation.extension.setSafeOnClickListener
import com.support.play.module.foundation.extension.show
import com.support.play.module.foundation.extension.toast
import com.support.play.module.foundation.views.SubTitleMaterialButton
import com.support.play.module.presentation.chest.model.SessionLibChestConfig
import com.support.play.module.presentation.doublerevenue.model.DoubleRewardTaskType
import com.support.play.module.presentation.doublerevenue.model.SessionLibDoubleRewardActionType
import com.support.play.module.presentation.earning.service.SessionLibAdvanceBaseFloatingViewManager
import com.support.play.module.presentation.earning.state.SessionLibUiState
import com.support.play.module.presentation.giveaway.model.SessionLibGiveAwayConfig
import com.support.play.module.presentation.newappslist.SessionLibNewAppAdapter
import com.support.play.module.presentation.newappslist.model.SessionLibNewAppsConfig
import com.support.play.module.toolkit.SessionLibCountDownTimer
import com.support.play.module.toolkit.SessionLibViewUtil.checkIfCurrentForegroundActivityIsApp
import com.support.play.module.toolkit.SessionLibViewUtil.openExternalBrowser
import com.support.play.module.toolkit.SessionLibViewUtil.openPlayStoreApp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

internal class SessionLibHomeFragment : SessionLibCyclicAdsBaseFragment(), (View) -> Unit {
    private var mButtonStartSession: SubTitleMaterialButton? = null
    private var mButtonNightSession: SubTitleMaterialButton? = null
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
    private val mSessionLibConfigViewModel: SessionLibConfigViewModel by viewModels()

    /** Here we need to make this flag true when session is active and force restart case triggered**/
    private var shouldStartSessionOnFetchedData = SessionLibManager.hasSessionActive()
    private var hasNightSessionStarted = false

    override fun initViews(view: View?) {
        view?.safeBind {
            parenLifecycleOwner?.lifecycleScope?.launch {
                sessionLibUiStateObserver.emit(SessionLibUiState.OnHomePageView(it))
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
        shouldStartSessionOnFetchedData = SessionLibManager.hasSessionActive()
        if (SessionLibManager.isLanguageChanged()) {
            SessionLibManager.setLanguageChanged(false)
            sendRequestForConfig()
            mSessionLibConfigViewModel.clearNewAppConfig()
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
        if (SessionLibManager.getSessionLibBaseInstance()?.getSessionLibConfig() == null) {
            sendRequestForConfig()
        }
    }

    private fun manageSessionText() {
        if (SessionLibManager.baseAppShouldShowAdLabel) {
            mButtonStartSession?.subtitleText = getString(R.string.session_lib_ad_plays_on_start)
        } else {
            mButtonStartSession?.subtitleText = ""
        }
    }

    private fun setLoadingView(parentLayout: ViewGroup?) {
        if (SessionLibManager.getSessionLibBaseInstance()?.baseAppLoadingView == null) {
            activity?.let { activity ->
                val inflater = LayoutInflater.from(activity)
                val dynamicView =
                    inflater.inflate(R.layout.session_lib_loading_view, parentLayout, false)
                dynamicView.hide()
                parentLayout?.addView(dynamicView)
                SessionLibManager.getSessionLibBaseInstance()?.baseAppLoadingView =
                    dynamicView as ViewGroup
            }
        }
    }

    private fun overlayFlowStates() {
        parenLifecycleOwner?.lifecycleScope?.launch {
            parenLifecycleOwner?.lifecycle?.repeatOnLifecycle(Lifecycle.State.STARTED) {
                SessionLibManager.getSessionLibUiState().collectLatest {
                    when (it) {
                        is SessionLibUiState.OnStartSessionFromChildApp -> {
                            if (it.characterId != null) {
                                SessionLibManager.getLocalCacheHelper()
                                    ?.startSession(character = it.characterId)
                                checkAndStartSession()
                            } else {
                                resumeLottieAnimation()
                            }
                        }

                        is SessionLibUiState.StartCycleAds -> {
                            checkIfSessionIsActive()
                        }

                        is SessionLibUiState.OnResumeHome -> {
                            resumeLottieAnimation()
                        }

                        is SessionLibUiState.StopCycleAds -> {
                            if (checkIfCurrentForegroundActivityIsApp().not()) {
                                SessionLibManager.getSessionLibBaseInstance()?.foregroundActivity?.get()
                                    ?.finish()
                            }
                            cycleAdManager?.stopCycleAds()
                            cycleAdManager?.cancelYoutubePlayback()
                        }

                        is SessionLibUiState.InitMonetizationLib -> {
                            initMonetization()
                        }

                        is SessionLibUiState.StopSessionForcefully -> {
                            if (checkIfCurrentForegroundActivityIsApp().not()) {
                                SessionLibManager.getSessionLibBaseInstance()?.foregroundActivity?.get()
                                    ?.finish()
                            }
                            cycleAdManager?.stopCycleAds()
                            cycleAdManager?.cancelYoutubePlayback()
                            sendEndSessionRequest()
                            delay(1000)
                            activity?.forceRestart()
                        }

                        is SessionLibUiState.CheckAndStartActiveSession -> {
                            if (SessionLibManager.getLocalCacheHelper()?.hasActiveSession == true) {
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
                mSessionLibConfigViewModel.getSessionLibConfigState().collectLatest { uiState ->
                    when (uiState.loadingState.first) {
                        LoadingType.GET_SESSION_LIB_CONFIG -> {
                            when (uiState.loadingState.second) {
                                LoadingState.PROCESSING -> {
                                    showProgressBar(true)
                                }

                                LoadingState.COMPLETED -> {
                                    SessionLibManager.getSessionLibBaseInstance()
                                        ?.onInitCompleteCallback()
                                    showProgressBar(false)
                                    SessionLibManager.getSessionLibBaseInstance()
                                        ?.setSessionLibConfig(uiState.sessionLibConfig)
                                    setNightSessionData()
                                    checkAndStartBaseOnActiveSession()

                                    delay(10)
                                    mSessionLibConfigViewModel.clearState()
                                }

                                LoadingState.ERROR -> {
                                    showProgressBar(false)
                                    SessionLibManager.getSessionLibBaseInstance()
                                        ?.onInitFailureCallback(
                                            uiState.errorMessage
                                                ?: "Something wrong with session lib config api."
                                        )
                                    checkAndStartBaseOnActiveSession()
                                    delay(10)
                                    mSessionLibConfigViewModel.clearState()
                                }

                                LoadingState.SECURITY_ERROR -> {
                                    showProgressBar(false)
                                    showSecurityDialog(uiState.errorMessage)
                                    delay(10)
                                    mSessionLibConfigViewModel.clearState()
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
                                    mSessionLibConfigViewModel.clearState()
                                }

                                else -> {
                                    delay(10)
                                    mSessionLibConfigViewModel.clearState()
                                }
                            }
                        }

                        LoadingType.GET_CHEST_CONFIG -> {
                            when (uiState.loadingState.second) {
                                LoadingState.COMPLETED -> {
                                    setCurrentChestData(uiState.chestConfig)
                                    delay(10)
                                    mSessionLibConfigViewModel.clearState()
                                }

                                else -> {
                                    delay(10)
                                    mSessionLibConfigViewModel.clearState()
                                }
                            }
                        }

                        LoadingType.GET_GIVEAWAY_CONFIG -> {
                            when (uiState.loadingState.second) {
                                LoadingState.COMPLETED -> {
                                    setGiveAwayData(uiState.giveAwayConfig)
                                    delay(10)
                                    mSessionLibConfigViewModel.clearState()
                                }

                                else -> {
                                    delay(10)
                                    mSessionLibConfigViewModel.clearState()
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
    private fun setNewAppsAdapter(config: SessionLibNewAppsConfig?) {
        if (config?.shouldShowFeature != true || config.newAppsList.isNullOrEmpty()) {
            mContainerNewApps?.hide()
            return
        }

        parenLifecycleOwner?.lifecycleScope?.launch {
            sessionLibUiStateObserver.emit(SessionLibUiState.HasNewAppsListAvailable)
            delay(5)
            clearLibUiStateState()
        }
        mContainerNewApps?.show()
        mTxtNewAppTitle?.text = config.title
        config.newAppsList?.let { newAppsList ->
            mListNewApps?.setItemViewCacheSize(4)
            mListNewApps?.adapter = SessionLibNewAppAdapter(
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
        if (SessionLibManager.getNightSessionConfig() != null) {
            val config = SessionLibManager.getNightSessionConfig()
            if (config?.shouldShowNightSessionFeature == true && (SessionLibManager.baseAppUserInfo?.isOnProduction == true ||
                        (SessionLibManager.isLevelUpMode() || SessionLibManager.isTamagochiMode() || SessionLibManager.isNormalWithNightMode()))
            ) {
                mButtonNightSession?.text = config.buttonText
                if (SessionLibManager.baseAppShouldShowAdLabel) {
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

        if (SessionLibManager.getLocalCacheHelper()?.hasActiveSession == false) {
            startSession()
        } else {
            val config = SessionLibManager.getNightSessionConfig()
            if (SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession == true && config?.canStartNightSession == false) {
                SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession = false
                SessionLibManager.getLocalCacheHelper()?.hasActiveSession = false
                toast(
                    config.sessionNotAvailableMessage
                        ?: getString(R.string.session_lib_night_session_is_currently_unavailable)
                )
            } else {
                checkIfSessionIsActive()
            }
        }
    }

    override fun getLayoutResId(): Int {
        return R.layout.session_lib_fragment_home
    }

    companion object {
        var parenLifecycleOwner: LifecycleOwner? = null
        fun newInstance(
            lifecycleOwner: LifecycleOwner?
        ): SessionLibHomeFragment {
            val fragment = SessionLibHomeFragment()
            parenLifecycleOwner = lifecycleOwner
            return fragment
        }
    }

    override fun invoke(view: View) {
        if (SessionLibAdvanceBaseFloatingViewManager.isFloatingViewRunning) return
        if (SessionLibManager.getSessionLibBaseInstance()?.wasMonetizationInitialized == false) return

        when (view) {
            mButtonStartSession -> {
                if (hasActiveMinimizeViewInTamagotchiFlow()) {
                    if (SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession == true) {
                        toast(getString(R.string.session_lib_active_session_message))
                    } else {
                        parenLifecycleOwner?.lifecycleScope?.launch {
                            sessionLibUiStateObserver.emit(SessionLibUiState.OnClickedOnHomeButton)
                        }
                    }
                } else {
                    parenLifecycleOwner?.lifecycleScope?.launch {
                        sessionLibUiStateObserver.emit(SessionLibUiState.OnClickedOnHomeButton)
                    }
                    activity?.checkNetworkConnectivity { isNetworkAvailable ->
                        if (isNetworkAvailable) {
                            checkOverlayPermissionInNonEarningMode {
                                hasNightSessionStarted = false
                                if (SessionLibManager.baseAppUserInfo?.isOnProduction == false) {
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
                    if (SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession == true) {
                        parenLifecycleOwner?.lifecycleScope?.launch {
                            sessionLibUiStateObserver.emit(SessionLibUiState.OnClickedOnHomeButton)
                        }
                    } else {
                        toast(getString(R.string.session_lib_active_session_message))
                    }
                } else {
                    parenLifecycleOwner?.lifecycleScope?.launch {
                        sessionLibUiStateObserver.emit(SessionLibUiState.OnClickedOnHomeButton)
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
                        SessionLibManager.getSessionLibBaseInstance()?.openChestDetailsDialog(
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
                    SessionLibManager.getSessionLibBaseInstance()?.openGiveAwayPageDialog(
                        config = mGiveAwayConfig,
                        fragmentManager = activity?.supportFragmentManager, onClose = {})
                }
            }
        }
    }

    private fun checkOverlayPermissionInNonEarningMode(onPermissionGranted: (Boolean) -> Unit) {
        if (SessionLibManager.baseAppShouldCheckOverlayPermissionNonEarningMode && SessionLibManager.baseAppUserInfo?.isOnProduction == false) {
            checkOverlayPermission(shouldCheckNotificationPermission = true) { isGranted ->
                if (isGranted) {
                    onPermissionGranted.invoke(true)
                } else {
                    if (SessionLibManager.baseAppShouldMandatoryOverlayPermissionNonEarningMode) {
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
        mSessionLibConfigViewModel.getSessionLibConfigState()
            .handleEvent(SessionLibConfigEvent.RequestNewAppsConfig)
    }

    private fun sendRequestForConfig() {
        mSessionLibConfigViewModel.getSessionLibConfigState()
            .handleEvent(SessionLibConfigEvent.RequestSessionLibConfig)
    }

    override fun onPause() {
        super.onPause()
        pauseLottieAnimation()
    }

    override fun onResume() {
        super.onResume()
        mLottieHomeAnimation?.post {
            if (SessionLibManager.getLocalCacheHelper()?.hasActiveSession == false) {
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
                SessionLibManager.getSessionLibBaseInstance()?.onUserInfoUpdate()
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
        if (SessionLibManager.getSessionLibBaseInstance()?.wasMonetizationInitialized == false) return

        parenLifecycleOwner?.lifecycleScope?.launch {
            delay(100)
            SessionLibManager.getSessionLibBaseInstance()?.showAppTransferFeatureDialog(
                activity = activity,
                onStartSession = { shouldStartSession ->
                    if (shouldStartSession) {
                        pauseLottieAnimation()
                        if (SessionLibManager.baseAppUserInfo?.isOnProduction == false
                            && SessionLibManager.isLevelUpMode().not()
                            && SessionLibManager.isTamagochiMode().not()
                            && SessionLibManager.isNormalWithNightMode().not()
                        ) {
                            if (SessionLibManager.baseAppUserInfo?.dailyEarningLimitReached == false) {
                                sendAdRequestBeforeSession()
                            } else {
                                triggerSession()
                            }
                        } else {
                            requestOverlayPermission(shouldCheckNotificationPermission = true) { isGranted ->
                                if (isGranted) {
                                    if (hasNightSessionStarted) {
                                        SessionLibManager.getSessionLibBaseInstance()
                                            ?.triggerNightSessionFeatures(fragmentManager = activity?.supportFragmentManager) { shouldSessionStart, hasFeatureAvailable ->
                                                if (shouldSessionStart == true) {
                                                    SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession =
                                                        true
                                                    if (SessionLibManager.baseAppUserInfo?.dailyEarningLimitReached == false) {
                                                        sendAdRequestBeforeSession()
                                                    } else {
                                                        triggerSession()
                                                    }
                                                } else {
                                                    if (hasFeatureAvailable.not()) {
                                                        toast(getString(R.string.session_lib_night_session_is_currently_unavailable))
                                                        setNightSessionData()
                                                    }
                                                    resumeLottieAnimation()
                                                }
                                            }
                                    } else {
                                        SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession =
                                            false
                                        if (SessionLibManager.baseAppUserInfo?.dailyEarningLimitReached == false) {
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
                SessionLibManager.getSessionLibBaseInstance()?.onUserInfoUpdate()
                triggerSession()
            }, onHideLoader = {
                showProgressBar(false)
                SessionLibManager.getSessionLibBaseInstance()?.onUserInfoUpdate()
            })
        }
    }

    private fun triggerSession(type: SessionLibDoubleRewardActionType = SessionLibDoubleRewardActionType.TRIGGER_SINGLE_TASK_FLOW) {
        parenLifecycleOwner?.lifecycleScope?.launch {
            delay(100)
            showProgressBar(false)
            shouldShowDoubleRevenueFeature(type) { shouldSessionStart ->
                if (shouldSessionStart) {
                    if (SessionLibManager.baseAppShouldShowCharacterSelectionFromChildApp) {
                        parenLifecycleOwner?.lifecycleScope?.launch {
                            sessionLibUiStateObserver.emit(SessionLibUiState.OnTriggerCharacterSelection)
                        }
                    } else if (SessionLibManager.baseAppCharacters.isNullOrEmpty()
                            .not() && SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession == false
                    ) {
                        activity?.let { activity ->
                            if (activity.isValidActivityState()) {
                                showCharacterSelection(activity.supportFragmentManager) { character ->
                                    if (character != null) {
                                        SessionLibManager.getLocalCacheHelper()
                                            ?.startSession(character = character.characterId)
                                        checkAndStartSession()
                                    } else {
                                        resumeLottieAnimation()
                                    }
                                }
                            } else {
                                SessionLibManager.getLocalCacheHelper()
                                    ?.startSession(character = null)
                                checkAndStartSession()
                            }
                        } ?: {
                            SessionLibManager.getLocalCacheHelper()?.startSession(character = null)
                            checkAndStartSession()
                        }
                    } else {
                        SessionLibManager.getLocalCacheHelper()?.startSession(character = null)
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
        doubleRewardActionType: SessionLibDoubleRewardActionType = SessionLibDoubleRewardActionType.TRIGGER_SINGLE_TASK_FLOW,
        onCanContinueWithSession: ((Boolean) -> Unit)?
    ) {
        if (SessionLibManager.isLevelUpMode() || SessionLibManager.isTamagochiMode() || SessionLibManager.isNormalWithNightMode()) {
            onCanContinueWithSession?.invoke(true)
            return
        }
        if (SessionLibManager.getSessionLibBaseInstance()?.wasMonetizationInitialized == true && SessionLibManager.baseAppUserInfo?.isOnProduction == true) {
            parenLifecycleOwner?.lifecycleScope?.launch {
                delay(100)
                val shouldCheckAppInstalled =
                    doubleRewardActionType == SessionLibDoubleRewardActionType.TRIGGER_SINGLE_TASK_FLOW
                SessionLibManager.checkDoubleRevenueFeatureAvailability(shouldCheckAppInstalled = shouldCheckAppInstalled) { isAvailable ->
                    if (isAvailable) {
                        activity?.let { activity ->
                            if (activity.isValidActivityState()) {
                                SessionLibManager.triggerDoubleRevenueFeature(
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
                                                    SessionLibManager.getSessionLibBaseInstance()
                                                        ?.openDownloadFeatureFlow()
                                                }
                                            }

                                            DoubleRewardTaskType.REFERRAL_FLOW -> {
                                                parenLifecycleOwner?.lifecycleScope?.launch {
                                                    sendEndSessionRequest()
                                                    delay(100)
                                                    sessionLibUiStateObserver.emit(SessionLibUiState.OnTriggerReferralFlow)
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
            triggerSession(type = SessionLibDoubleRewardActionType.TRIGGER_MULTI_TASK_FLOW)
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
        mSessionLibConfigViewModel
            .getSessionLibConfigState()
            .handleEvent(SessionLibConfigEvent.RequestChestConfig(fetchData = fetchData))
    }

    private var mChestConfig: SessionLibChestConfig? = null
    private fun setCurrentChestData(chestConfig: SessionLibChestConfig?) {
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
                    startCountDownTimer(SessionLibCountDownTimer.Chest(chest))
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
                        context?.getResourceFromAttribute(R.attr.sessionLibChestUnavailable)
                            ?: R.drawable.session_lib_ic_chest_common_open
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
        mSessionLibConfigViewModel
            .getSessionLibConfigState()
            .handleEvent(SessionLibConfigEvent.RequestGiveAwayConfig(fetchData = fetchData))
    }

    private var mGiveAwayConfig: SessionLibGiveAwayConfig? = null
    private fun setGiveAwayData(giveAwayConfig: SessionLibGiveAwayConfig?) {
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
            startCountDownTimer(SessionLibCountDownTimer.Giveaway(giveAwayConfig))
        } else {
            mGiveawayContainer?.show()
        }
    }

    private var countDownTimerJob: Job? = null
    private var chestTimer: SessionLibCountDownTimer.Chest? = null
    private var giveawayTimer: SessionLibCountDownTimer.Giveaway? = null

    fun startCountDownTimer(type: SessionLibCountDownTimer) {

        when (type) {
            is SessionLibCountDownTimer.Chest -> chestTimer = type
            is SessionLibCountDownTimer.Giveaway -> giveawayTimer = type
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

    private fun SessionLibCountDownTimer.Chest.tickChest() {
        var remaining = chestItem.timeLeftToUnlockInSec

        if (remaining > 0 && chestItem.isChestClaimedToday) {
            mTxtSpendTimeToUnlockChest?.text = chestItem.getRemainingTime()

            remaining--
            chestItem.timeLeftToUnlockInSec = remaining
            mChestConfig?.chestRewardData?.timeLeftToUnlockInSec = remaining

            if (remaining == 0L) requestChestConfig(fetchData = true)
        }
    }

    private fun SessionLibCountDownTimer.Giveaway.tickGiveaway() {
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