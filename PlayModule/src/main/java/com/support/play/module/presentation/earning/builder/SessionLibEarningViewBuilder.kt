package com.support.play.module.presentation.earning.builder

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import androidx.core.view.updatePaddingRelative
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.RecyclerView
import com.airbnb.lottie.LottieAnimationView
import com.support.play.module.R
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.buildora.SessionLibManager.clearLibUiStateState
import com.support.play.module.buildora.SessionLibManager.floatingViewStateObserver
import com.support.play.module.buildora.SessionLibManager.sessionLibUiStateObserver
import com.support.play.module.director.NativeAdView
import com.support.play.module.foundation.base.SessionLibAdvanceBaseViewModel
import com.support.play.module.foundation.extension.UNDEFINED_RES
import com.support.play.module.foundation.extension.getColorFromAttr
import com.support.play.module.foundation.extension.getFontFromAttr
import com.support.play.module.foundation.extension.getResourceFromAttribute
import com.support.play.module.foundation.extension.hasValidResourceId
import com.support.play.module.foundation.extension.hide
import com.support.play.module.foundation.extension.invisible
import com.support.play.module.foundation.extension.isImageAssetsFolderSet
import com.support.play.module.foundation.extension.isNotNullOrEmpty
import com.support.play.module.foundation.extension.makeColor
import com.support.play.module.foundation.extension.removeItemAnimator
import com.support.play.module.foundation.extension.setColoredTextFromHtml
import com.support.play.module.foundation.extension.setSafeOnClickListener
import com.support.play.module.foundation.extension.setTextOrGone
import com.support.play.module.foundation.extension.show
import com.support.play.module.foundation.extension.toPx
import com.support.play.module.foundation.extension.updateMargin
import com.support.play.module.foundation.views.AnimatedReplaceTextView
import com.support.play.module.foundation.views.ToggleTextSwitch
import com.support.play.module.foundation.views.stepprogress.SessionLibStageStepBar
import com.support.play.module.presentation.chest.model.SessionLibChestItem
import com.support.play.module.presentation.earning.adapter.SessionLibMilestoneStepAdapter
import com.support.play.module.presentation.earning.adapter.SessionLibMilestoneStepHeaderAdapter
import com.support.play.module.presentation.earning.event.SessionLibEarningEvent
import com.support.play.module.presentation.earning.model.MilestoneViewType
import com.support.play.module.presentation.earning.model.SessionLibEarningData
import com.support.play.module.presentation.earning.model.SessionLibMilestone
import com.support.play.module.presentation.earning.service.SessionLibAdvanceBaseFloatingViewManager.Companion.isNavigationBarActionTriggered
import com.support.play.module.presentation.earning.service.SessionLibFloatingViewState
import com.support.play.module.presentation.earning.state.SessionLibFloatingState
import com.support.play.module.presentation.earning.state.SessionLibUiState
import com.support.play.module.presentation.earning.viewmodel.SessionLibEarningViewModel
import com.support.play.module.toolkit.SessionLibCustomLifecycleDispatcher
import com.support.play.module.toolkit.SessionLibOverlapItemDecoration
import com.support.play.module.toolkit.SessionLibViewUtil
import com.support.play.module.toolkit.SessionLibViewUtil.animateRotation
import com.support.play.module.toolkit.SessionLibViewUtil.setNumericAdverb
import com.google.gson.JsonObject
import com.monetizationlib.data.base.extensions.ViewUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

internal class SessionLibEarningViewBuilder(
    private val mContext: Context,
    private val mLifecycleOwner: LifecycleOwner,
    private var mRootView: View?,
    private var haveFullScreenMode: Boolean,
    private var onNightSessionModeChanged: (Boolean?) -> Unit
) : LifecycleOwner, ViewModelStoreOwner, (View) -> Unit {
    private var syncTime: Long = 0
    private var makeTransparentCounter = 0
    private var mSessionData: SessionLibEarningData? = null
    private var mAdditionalData: JsonObject? = null
    private var mTimerJob: Job? = null
    private var hasDailyLimitReached = false
    private var hasMilestoneClaimForReward = false
    private var hasSessionEnded = false
    private var hasForceRestart = false
    private var hasSecurityException = false
    private var isRewardClaimInProcess: Boolean = false
    private var hasNetworkIssue: Boolean = false
    private var autoDismissJob: Job? = null

    private var nativeAdView: NativeAdView? = null
    var adsCounter = 1

    private val mAppViewModelProvider: ViewModelStore by lazy { ViewModelStore() }
    private val mLifecycleDispatcher = SessionLibCustomLifecycleDispatcher(mLifecycleOwner)

    private val lifecycleEventObserver by lazy {
        LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_CREATE -> {
                    mLifecycleDispatcher.onPreSuperOnCreate()
                }

                Lifecycle.Event.ON_RESUME -> {
                    mLifecycleDispatcher.onPreSuperOnResume()
                }

                Lifecycle.Event.ON_PAUSE -> {
                    mLifecycleDispatcher.onPreSuperOnPause()
                }

                Lifecycle.Event.ON_STOP -> {
                    mLifecycleDispatcher.onPreSuperOnStop()
                }

                Lifecycle.Event.ON_DESTROY -> {
                    mLifecycleDispatcher.onPreSuperOnDestroy()
                }

                else -> {}
            }
        }
    }

    override val viewModelStore: ViewModelStore
        get() = mAppViewModelProvider
    override val lifecycle: Lifecycle
        get() = mLifecycleDispatcher.lifecycle

    private lateinit var mVideoModel: SessionLibEarningViewModel

    init {
        mLifecycleOwner.lifecycle.addObserver(lifecycleEventObserver)
    }

    private var mDialogRootView: View? = null
    private var mLoadingRootView: View? = null
    private var mLayoutMainContainer: View? = null

    /** Session related information views**/
    private var mButtonClose: View? = null
    private var mButtonSessionInfo: View? = null
    private var mButtonMakeTransparent: View? = null
    private var mButtonEndSession: Button? = null
    private var mSessionDetailsContainer: View? = null
    private var mGroupSessionDetails: View? = null
    private var mTxtCurrentLevel: TextView? = null
    private var mTxtEarningInUsd: AnimatedReplaceTextView? = null
    private var mTxtEarningTitle: TextView? = null
    private var mTxtEarningInCredits: TextView? = null
    private var mTxtSpentSessionTime: TextView? = null
    private var mTxtEarningInGivvyCoins: TextView? = null
    private var mTxtTimeLeftForNextLevel: TextView? = null
    private var mTxtGCminingSpeedPerHour: TextView? = null
    private var mTxtTotalFocusedTimeInToday: TextView? = null
    private var mTxtPercentageLeftForNextLevel: TextView? = null
    private var mTxtEarningPercentageInstruction: TextView? = null
    private var mTxtPercentageLeftToCompleteGrowth: TextView? = null
    private var mEarningProgressBar: SessionLibStageStepBar? = null

    /** Double revenue features views**/
    private var mButtonDoubleRevenue: Button? = null
    private var mDoubleRevenueInfoContainer: View? = null
    private var mDoubleRevenueFeatureIcon: ImageView? = null
    private var mTxtDoubleRevenueFeatureTitle: TextView? = null
    private var mTxtDoubleRevenueFeatureSubTitle: TextView? = null
    private var mTxtDoubleRevenueFeatureDescription: TextView? = null

    /** Alert dialog views**/
    private var mProgressDialogView: View? = null
    private var mButtonDialogPositive: Button? = null
    private var mButtonDialogNegative: Button? = null
    private var mTxtDialogTitle: TextView? = null
    private var mTxtDialogSubTitle: TextView? = null
    private var mTxtDialogMessage: TextView? = null
    private var mTxtDialogEarning: TextView? = null
    private var mTxtDialogAdditionalEarning: TextView? = null
    private var mLayoutDialogEarning: View? = null
    private var mTxtDialogInstruction: TextView? = null
    private var mDialogIcon: ImageView? = null
    private var mButtonDialogClose: View? = null

    /** Loading layout views**/
    private var mLottieLoadingView: LottieAnimationView? = null
    private var mTxtErrorMessage: TextView? = null

    /** Milestone feature layout views**/
    private var mMilestoneDetailsContainer: View? = null
    private var mTxtMilestoneRewardSubTitle: TextView? = null
    private var mTxtMilestoneRewardInfo: TextView? = null
    private var mMileStoneProgressBar: RecyclerView? = null
    private var mNightSessionMileStoneProgressBar: RecyclerView? = null

    /** Night Session module layout views**/
    private var mNightSessionContainer: View? = null
    private var mNightSessionContent: View? = null
    private var mTxtNightSessionEarningInUsd: AnimatedReplaceTextView? = null
    private var mTxtNightSessionMilestoneRewardInfo: TextView? = null
    private var mTxtNightSessionMilestoneRewardSubTitle: TextView? = null
    private var mTxtNightSessionTotalFocusedTimeInToday: TextView? = null
    private var mLblNightSessionInstruction: TextView? = null
    private var mTxtNightSessionCurrentTime: TextView? = null
    private var mTxtNightSessionTime: TextView? = null
    private var mButtonEndNightSession: Button? = null
    private var mSwitchNightMode: ToggleTextSwitch? = null
    private var mNightSessionBackground: View? = null

    private var mAdHolderView: FrameLayout? = null

    /** Level up views**/
    private var mLevelProgressBar: ProgressBar? = null
    private var mTxtLevelProgressLabelStart: TextView? = null
    private var mTxtLevelProgressLabelEnd: TextView? = null
    private var mTxtLevelProgressLabelCenter: TextView? = null

    /** Night session level up views**/
    private var mButtonNightSessionClose: View? = null
    private var mNightSessionGroupInfoContainer: View? = null
    private var mIvNightSessionLevelUpIcon: ImageView? = null
    private var mTxtNightSessionLevelUpTitle: TextView? = null
    private var mNightSessionLevelProgressBar: ProgressBar? = null
    private var mTxtNightSessionLevelUpDescription: TextView? = null
    private var mTxtNightSessionLevelProgressLabelStart: TextView? = null
    private var mTxtNightSessionLevelProgressLabelEnd: TextView? = null
    private var mTxtNightSessionLevelProgressLabelCenter: TextView? = null


    private var layoutChestRewardDialog: View? = null
    private var txtTotalReward: TextView? = null
    private var txtSessionRewardSpentTime: TextView? = null
    private var txtSessionReward: TextView? = null
    private var txtNightSessionReward: TextView? = null
    private var txtChestRewardSpentTime: TextView? = null
    private var txtChestReward: TextView? = null
    private var txtBonusRewardSpentTime: TextView? = null
    private var txtBonusReward: TextView? = null
    private var layoutChestReward: View? = null
    private var layoutBonusReward: View? = null
    private var ivChestReward: AppCompatImageView? = null

    fun build(): SessionLibEarningViewBuilder {
        init()
        setupViewModels()
        return this
    }

    fun updateView(view: View?, isFullScreenMode: Boolean) {
        mRootView = view
        haveFullScreenMode = isFullScreenMode
        mMilestoneStepAdapter = null
        init()
        setSessionInfo(mSessionData, mAdditionalData)
    }

    private var mDialogIconAnimator: Animation? = null
    private fun init() {
        idMapping()
        makeOverlayTransparent(hasValueUpdate = false)
        setWindowProperties()
        setClickListeners()

        mDialogRootView?.invisible()
        mLifecycleOwner.lifecycleScope.launch {
            if (haveFullScreenMode) {
                sessionLibUiStateObserver.emit(
                    SessionLibUiState.OnSessionStarted(
                        mRootView,
                        mDialogRootView
                    )
                )
            } else {
                sessionLibUiStateObserver.emit(SessionLibUiState.OnSessionSmallView(mRootView))
            }
            delay(5)
            clearLibUiStateState()
            mDialogIconAnimator = mDialogIcon?.animation
        }
        setNightSessionData()
        configNativeAds()
        overlayFlowStates()
    }

    private fun overlayFlowStates() {
        mLifecycleOwner.lifecycleScope.launch {
            SessionLibManager.getSessionLibUiState().collectLatest {
                when (it) {
                    is SessionLibUiState.ResetTamagotchiTimer -> {
                        mSessionData?.let {
                            happinessProgressTime =
                                SessionLibManager.baseAppTamagotchiModeHappinessTime
                            setTamagotchiTimer()
                        }
                    }

                    else -> {

                    }
                }
            }
        }
    }

    private fun configNativeAds() {
        mAdHolderView?.let { adHolderView ->
            if (SessionLibManager.shouldShowNativeAds) {
                nativeAdView =
                    NativeAdView(
                        binding = adHolderView,
                        LayoutInflater.from(adHolderView.context),
                        "randomName"
                    )
                setNativeAds()
            }
        }
    }

    private fun setNativeAds() {
        mLifecycleOwner.lifecycleScope.launch {
            nativeAdView?.bind(adsCounter)
            delay(SessionLibManager.nativeAdsRefreshTime)
            adsCounter++
        }
    }

    private fun idMapping() {
        mContext.let {
            mLoadingRootView =
                mRootView?.findViewById<ViewGroup>(it.hasValidResourceId("layoutLoadingView"))
            mDialogRootView =
                mRootView?.findViewById<ViewGroup>(it.hasValidResourceId("layoutAlertDialog"))

            mLayoutMainContainer =
                mRootView?.findViewById<ViewGroup>(it.hasValidResourceId("layoutMainContainer"))

            mButtonClose = mRootView?.findViewById(it.hasValidResourceId("buttonClose"))
            mButtonSessionInfo = mRootView?.findViewById(it.hasValidResourceId("buttonSessionInfo"))
            mButtonMakeTransparent =
                mRootView?.findViewById(it.hasValidResourceId("buttonMakeTransparent"))
            mButtonEndSession = mRootView?.findViewById(it.hasValidResourceId("buttonEndSession"))

            mSessionDetailsContainer =
                mRootView?.findViewById(it.hasValidResourceId("sessionDetailsContainer"))
            mGroupSessionDetails =
                mRootView?.findViewById(it.hasValidResourceId("groupSessionDetails"))

            mTxtCurrentLevel = mRootView?.findViewById(it.hasValidResourceId("txtCurrentLevel"))
            mTxtEarningInUsd = mRootView?.findViewById(it.hasValidResourceId("txtEarningInUsd"))
            mTxtEarningTitle = mRootView?.findViewById(it.hasValidResourceId("txtEarningTitle"))
            mTxtEarningInCredits =
                mRootView?.findViewById(it.hasValidResourceId("txtEarningInCredits"))
            mTxtSpentSessionTime =
                mRootView?.findViewById(it.hasValidResourceId("txtSpentSessionTime"))
            mEarningProgressBar =
                mRootView?.findViewById(it.hasValidResourceId("earningProgressBar"))
            mTxtGCminingSpeedPerHour =
                mRootView?.findViewById(it.hasValidResourceId("txtGCminingSpeedPerHour"))
            mTxtPercentageLeftForNextLevel =
                mRootView?.findViewById(it.hasValidResourceId("txtPercentageLeftForNextLevel"))
            mTxtPercentageLeftToCompleteGrowth =
                mRootView?.findViewById(it.hasValidResourceId("txtPercentageLeftToCompleteGrowth"))
            mTxtEarningPercentageInstruction =
                mRootView?.findViewById(it.hasValidResourceId("txtEarningPercentageInstruction"))

            mTxtEarningInGivvyCoins =
                mRootView?.findViewById(it.hasValidResourceId("txtEarningInGivvyCoins"))

            mTxtTimeLeftForNextLevel =
                mRootView?.findViewById(it.hasValidResourceId("txtTimeLeftForNextLevel"))
            mTxtTotalFocusedTimeInToday =
                mRootView?.findViewById(it.hasValidResourceId("txtTotalFocusedTimeInToday"))


            /** Double revenue features views**/
            mDoubleRevenueInfoContainer =
                mRootView?.findViewById(it.hasValidResourceId("groupDoubleRevenueInfo"))
            mTxtDoubleRevenueFeatureTitle =
                mRootView?.findViewById(it.hasValidResourceId("txtDoubleRevenueFeatureTitle"))
            mTxtDoubleRevenueFeatureSubTitle =
                mRootView?.findViewById(it.hasValidResourceId("txtDoubleRevenueFeatureSubTitle"))
            mTxtDoubleRevenueFeatureDescription =
                mRootView?.findViewById(it.hasValidResourceId("txtDoubleRevenueFeatureDescription"))
            mButtonDoubleRevenue =
                mRootView?.findViewById(it.hasValidResourceId("buttonDoubleRevenue"))
            mDoubleRevenueFeatureIcon =
                mRootView?.findViewById(it.hasValidResourceId("ivDoubleRevenueFeatureIcon"))


            /** Alert dialog views**/
            mProgressDialogView = if (haveFullScreenMode) {
                mDialogRootView?.findViewById(it.hasValidResourceId("progressDialogView"))
            } else {
                mRootView?.findViewById(it.hasValidResourceId("progressView"))
            }
            mButtonDialogPositive =
                mDialogRootView?.findViewById(it.hasValidResourceId("buttonDialogPositive"))
            mButtonDialogNegative =
                mDialogRootView?.findViewById(it.hasValidResourceId("buttonDialogNegative"))

            mTxtDialogTitle = mDialogRootView?.findViewById(it.hasValidResourceId("txtDialogTitle"))
            mTxtDialogSubTitle =
                mDialogRootView?.findViewById(it.hasValidResourceId("txtDialogSubTitle"))
            mTxtDialogMessage =
                mDialogRootView?.findViewById(it.hasValidResourceId("txtDialogMessage"))
            mTxtDialogEarning =
                mDialogRootView?.findViewById(it.hasValidResourceId("txtDialogEarning"))
            mTxtDialogAdditionalEarning =
                mDialogRootView?.findViewById(it.hasValidResourceId("txtDialogAdditionalEarning"))

            mLayoutDialogEarning =
                mDialogRootView?.findViewById(it.hasValidResourceId("layoutDialogEarning"))
            mDialogIcon = mDialogRootView?.findViewById(it.hasValidResourceId("ivDialogIcon"))
            mButtonDialogClose =
                mDialogRootView?.findViewById(it.hasValidResourceId("buttonDialogClose"))

            mTxtDialogInstruction = if (haveFullScreenMode) {
                mDialogRootView?.findViewById(it.hasValidResourceId("txtDialogInstruction"))
            } else {
                mRootView?.findViewById(it.hasValidResourceId("txtDialogInstruction"))
            }

            /** Loading layout views**/
            mLottieLoadingView =
                mLoadingRootView?.findViewById(it.hasValidResourceId("lottieLoadingView"))

            mTxtErrorMessage = if (haveFullScreenMode) {
                mLoadingRootView?.findViewById(it.hasValidResourceId("txtErrorMessage"))
            } else {
                mRootView?.findViewById(it.hasValidResourceId("txtErrorMessage"))
            }

            /** Milestone feature layout views**/
            mMilestoneDetailsContainer =
                mRootView?.findViewById(it.hasValidResourceId("milestoneDetailsContainer"))
            mTxtMilestoneRewardSubTitle =
                mRootView?.findViewById(it.hasValidResourceId("txtMilestoneRewardSubTitle"))
            mTxtMilestoneRewardInfo =
                mRootView?.findViewById(it.hasValidResourceId("txtMilestoneRewardInfo"))
            mMileStoneProgressBar =
                mRootView?.findViewById(it.hasValidResourceId("mileStoneProgressBar"))

            /** Night session module views**/
            mNightSessionContainer =
                mRootView?.findViewById(it.hasValidResourceId("layoutNightSessionContainer"))
            mNightSessionContent =
                mNightSessionContainer?.findViewById(it.hasValidResourceId("layoutNightSessionContent"))
            mTxtNightSessionEarningInUsd =
                mNightSessionContainer?.findViewById(it.hasValidResourceId("txtNightSessionEarningInUsd"))
            mTxtNightSessionMilestoneRewardInfo =
                mNightSessionContainer?.findViewById(it.hasValidResourceId("txtNightSessionMilestoneRewardInfo"))
            mTxtNightSessionMilestoneRewardSubTitle =
                mNightSessionContainer?.findViewById(it.hasValidResourceId("txtNightSessionMilestoneRewardSubTitle"))
            mTxtNightSessionTotalFocusedTimeInToday =
                mNightSessionContainer?.findViewById(it.hasValidResourceId("txtNightSessionTotalFocusedTimeInToday"))
            mLblNightSessionInstruction =
                mNightSessionContainer?.findViewById(it.hasValidResourceId("lblNightSessionInstruction"))
            mTxtNightSessionCurrentTime =
                mNightSessionContainer?.findViewById(it.hasValidResourceId("txtNightSessionCurrentTime"))
            mTxtNightSessionTime =
                mNightSessionContainer?.findViewById(it.hasValidResourceId("txtNightSessionTime"))
            mButtonEndNightSession =
                mNightSessionContainer?.findViewById(it.hasValidResourceId("buttonEndNightSession"))
            mSwitchNightMode =
                mNightSessionContainer?.findViewById(it.hasValidResourceId("switchNightMode"))
            mNightSessionBackground =
                mNightSessionContainer?.findViewById(it.hasValidResourceId("nightSessionBackground"))

            mNightSessionMileStoneProgressBar =
                mNightSessionContainer?.findViewById(it.hasValidResourceId("nightSessionMileStoneProgressBar"))

            mAdHolderView =
                mNightSessionContainer?.findViewById(it.hasValidResourceId("adHolderView"))
            mAdHolderView?.show()

            /** Level up views**/
            mLevelProgressBar =
                mRootView?.findViewById(it.hasValidResourceId("levelProgressBar"))
            mTxtLevelProgressLabelStart =
                mRootView?.findViewById(it.hasValidResourceId("txtLevelProgressLabelStart"))
            mTxtLevelProgressLabelCenter =
                mRootView?.findViewById(it.hasValidResourceId("txtLevelProgressLabelCenter"))
            mTxtLevelProgressLabelEnd =
                mRootView?.findViewById(it.hasValidResourceId("txtLevelProgressLabelEnd"))


            /** Night session level up views**/
            mButtonNightSessionClose =
                mRootView?.findViewById(it.hasValidResourceId("buttonNightSessionClose"))
            mNightSessionGroupInfoContainer =
                mRootView?.findViewById(it.hasValidResourceId("groupNightSessionGroupInfo"))
            mIvNightSessionLevelUpIcon =
                mRootView?.findViewById(it.hasValidResourceId("ivNightSessionLevelUpIcon"))

            mTxtNightSessionLevelUpTitle =
                mRootView?.findViewById(it.hasValidResourceId("txtNightSessionLevelUpTitle"))
            mNightSessionLevelProgressBar =
                mRootView?.findViewById(it.hasValidResourceId("nightSessionLevelProgressBar"))
            mTxtNightSessionLevelUpDescription =
                mRootView?.findViewById(it.hasValidResourceId("txtNightSessionLevelUpDescription"))
            mTxtNightSessionLevelProgressLabelStart =
                mRootView?.findViewById(it.hasValidResourceId("txtNightSessionLevelProgressLabelStart"))
            mTxtNightSessionLevelProgressLabelEnd =
                mRootView?.findViewById(it.hasValidResourceId("txtNightSessionLevelProgressLabelEnd"))
            mTxtNightSessionLevelProgressLabelCenter =
                mRootView?.findViewById(it.hasValidResourceId("txtNightSessionLevelProgressLabelCenter"))


            mChestContainer =
                if (SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession == true) {
                    mNightSessionContainer?.findViewById(it.hasValidResourceId("chestContainer"))
                } else {
                    mRootView?.findViewById(it.hasValidResourceId("chestContainer"))
                }

            mTxtCurrentChestName =
                mChestContainer?.findViewById(it.hasValidResourceId("txtCurrentChestName"))
            mTxtSpendTimeToUnlockChest =
                mChestContainer?.findViewById(it.hasValidResourceId("txtSpendTimeToUnlockChest"))
            mLblSpendTimeToUnlockChest =
                mChestContainer?.findViewById(it.hasValidResourceId("lblSpendTimeToUnlockChest"))
            mLblChestRewarded =
                mChestContainer?.findViewById(it.hasValidResourceId("lblChestRewarded"))
            mTxtChestReward = mChestContainer?.findViewById(it.hasValidResourceId("txtChestReward"))
            mIvChestIcon = mChestContainer?.findViewById(it.hasValidResourceId("ivChestIcon"))
            mChestReachedProgressBar =
                mChestContainer?.findViewById(it.hasValidResourceId("chestReachedProgressBar"))
            mIvChestNextSteps =
                mChestContainer?.findViewById(it.hasValidResourceId("ivChestNextSteps"))


            layoutChestRewardDialog =
                mDialogRootView?.findViewById(it.hasValidResourceId("layoutChestRewardDialog"))

            txtTotalReward =
                mDialogRootView?.findViewById(it.hasValidResourceId("txtTotalReward"))
            txtSessionRewardSpentTime =
                mDialogRootView?.findViewById(it.hasValidResourceId("txtSessionRewardSpentTime"))
            txtSessionReward =
                mDialogRootView?.findViewById(it.hasValidResourceId("txtSessionReward"))
            txtNightSessionReward =
                mDialogRootView?.findViewById(it.hasValidResourceId("txtNightSessionReward"))
            txtChestRewardSpentTime =
                mDialogRootView?.findViewById(it.hasValidResourceId("txtChestRewardSpentTime"))
            txtChestReward =
                mDialogRootView?.findViewById(it.hasValidResourceId("txtChestReward"))
            txtBonusRewardSpentTime =
                mDialogRootView?.findViewById(it.hasValidResourceId("txtBonusRewardSpentTime"))
            txtBonusReward =
                mDialogRootView?.findViewById(it.hasValidResourceId("txtBonusReward"))
            layoutChestReward =
                mDialogRootView?.findViewById(it.hasValidResourceId("layoutChestReward"))
            layoutBonusReward =
                mDialogRootView?.findViewById(it.hasValidResourceId("layoutBonusReward"))
            ivChestReward =
                mDialogRootView?.findViewById(it.hasValidResourceId("ivChestReward"))
        }
    }

    private fun setNightSessionData() {
        if (SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession == true) {
            mNightSessionContainer?.show()
            mLayoutMainContainer?.invisible()
            val config = SessionLibManager.getNightSessionConfig()
            mTxtNightSessionEarningInUsd?.text =
                if (SessionLibManager.isAppInXPMode()) "${SessionLibManager.getXpCurrencyValue()}0.0000" else "$0.0000"
            mLblNightSessionInstruction?.text = config?.sessionPageDescription ?: ""
            mSwitchNightMode?.setOnCheckedChangeListener(object :
                ToggleTextSwitch.OnCheckedChangeListener {
                override fun onCheckedChanged(view: View, isChecked: Boolean) {
                    SessionLibManager.getLocalCacheHelper()?.hasNightSessionLightMode = !isChecked
                    setNightSessionMode(SessionLibManager.getLocalCacheHelper()?.hasNightSessionLightMode)
                }
            })

            lifecycleScope.launch {
                delay(100)
                setNightSessionMode(SessionLibManager.getLocalCacheHelper()?.hasNightSessionLightMode)
            }
        } else {
            mNightSessionContainer?.hide()
            mLayoutMainContainer?.show()
        }
    }


    private fun setNightSessionMode(
        isLightMode: Boolean?,
        shouldChangeSwitchState: Boolean = true
    ) {
        if (SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession == true) {
            if (isLightMode == true) {
                if (shouldChangeSwitchState) {
                    mSwitchNightMode?.isChecked = false
                }
                mNightSessionBackground?.alpha = 1.0f
            } else {
                if (shouldChangeSwitchState) {
                    mSwitchNightMode?.isChecked = true
                }
                mNightSessionBackground?.alpha = 0.50f
            }
            onNightSessionModeChanged(isLightMode)
        }
    }

    private fun setForcefullyNightMode(isLightMode: Boolean) {
        if (SessionLibManager.getLocalCacheHelper()?.hasNightSessionLightMode == false) {
            setNightSessionMode(isLightMode = isLightMode, shouldChangeSwitchState = false)
        }
    }

    private fun setSessionInfo(sessionData: SessionLibEarningData?, additionalData: JsonObject?) {
        sessionData?.let { info ->
            checkNextAssetsAvailability(info) {
                mLifecycleOwner.lifecycleScope.launch {
                    sessionLibUiStateObserver.emit(
                        SessionLibUiState.OnSessionEarningData(info, additionalData)
                    )
                }
                mSessionData = info
                mAdditionalData = additionalData
                setData(info)
                setCurrentChestData(info.chestConfig)
                setMileStoneDetails()
                manageTimer()
                if (SessionLibManager.isLevelUpMode() || SessionLibManager.isTamagochiMode()) {
                    if (SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession == true) {
                        setNightSessionLevelUpData()
                    } else {
                        setLevelUpData()
                    }
                } else if (SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession == true && SessionLibManager.isNormalWithNightMode()) {
                    setNightSessionLevelUpData()
                } else {
                    setDoubleRevenueFeature()
                }
            }
        }
    }

    private fun checkNextAssetsAvailability(info: SessionLibEarningData, callback: () -> Unit) {
        mLifecycleOwner.lifecycleScope.launch {
            if (mSessionData == null || mSessionData?.character != info.character || mSessionData?.currentLevel != info.currentLevel) {
                if (info.currentLevel.isEmpty()) {
                    callback.invoke()
                } else {
                    sessionLibUiStateObserver.emit(
                        SessionLibUiState.OnLoadNextAssets(
                            info.character, info.currentLevel.toInt()
                        )
                    )
                    delay(5)
                    callback.invoke()
                }
            } else {
                callback.invoke()
            }
        }
    }

    private fun setData(data: SessionLibEarningData) {
        mTxtCurrentLevel?.text = data.currentLevel
        mTxtEarningInUsd?.text = data.currentEarningsData.getBalanceWithCurrency()
        mTxtNightSessionEarningInUsd?.text = data.currentEarningsData.getBalanceWithCurrency()
        mTxtGCminingSpeedPerHour?.text = data.currentEarningsData.getGcmSpeed()
        mTxtPercentageLeftForNextLevel?.text = data.getPercentageLeftForNextLevel()
        mTxtPercentageLeftToCompleteGrowth?.text =
            data.currentEarningsData.getLeftGrowthPercentage()
        mTxtEarningPercentageInstruction?.text = mContext.getString(
            R.string.session_lib_gain_coin_message,
            data.currentEarningsData.earningPercentForACoin.toString()
        )

        mTxtEarningInCredits?.text =
            setNumericAdverb(data.currentEarningsData.earningInCredits, null)
        mTxtEarningInGivvyCoins?.text = data.currentEarningsData.getEarningInGivvyCoins()

        mEarningProgressBar?.let { earningProgressBar ->
            val stage = (20 - (data.currentEarningsData.earningPercentForACoin.div(5))) - 1
            val step = 5 - (data.currentEarningsData.earningPercentForACoin % 5)
            if (stage >= 0) {
                earningProgressBar.setCurrentState(SessionLibStageStepBar.State(stage, step))
            }
        }
        setTimerData()
    }

    private fun setTimerData() {
        mSessionData?.let { data ->
            setLevelProgressData(data)
            mTxtSpentSessionTime?.text =
                SessionLibViewUtil.convertToHHMMSS(data.totalSpentSessionTime * 1000)
            mTxtTimeLeftForNextLevel?.text =
                SessionLibViewUtil.convertToHHMMSS(data.timeLeftForNextLevel * 1000)
            mTxtTotalFocusedTimeInToday?.text =
                SessionLibViewUtil.convertToHHMMSS(data.totalSpentSessionTimeToday * 1000)
            mTxtNightSessionTotalFocusedTimeInToday?.text =
                SessionLibViewUtil.convertToHHMMSS(data.totalSpentSessionTimeToday * 1000)

            if (SessionLibManager.isLevelUpMode() || SessionLibManager.isTamagochiMode() || SessionLibManager.isNormalWithNightMode()) {
                mTxtNightSessionTime?.text =
                    SessionLibViewUtil.convertToHHMMSS(data.totalSpentSessionTime * 1000)
            } else {
                mTxtNightSessionTime?.text =
                    mContext.getString(R.string.session_lib_session).plus(" : ")
                        .plus(SessionLibViewUtil.convertToHHMMSS(data.totalSpentSessionTime * 1000))
            }
        }

        mTxtNightSessionCurrentTime?.let { currentTime ->
            currentTime.text = ViewUtil.getFormattedDate(System.currentTimeMillis(), "HH:mm")
        }
    }

    fun getSyncTime(): String {
        return syncTime.toString()
    }

    fun getSessionData(): SessionLibEarningData? {
        return mSessionData
    }

    private fun setLevelUpData() {
        mSessionData?.let { data ->
            mDoubleRevenueInfoContainer?.show()
            mTxtDoubleRevenueFeatureTitle?.text =
                mContext.getString(R.string.session_lib_level).plus(" : ")
                    .plus(data.currentLevel)

            mTxtDoubleRevenueFeatureSubTitle?.text =
                mContext.getString(R.string.session_lib_level_up_instruction)
            mTxtDoubleRevenueFeatureDescription?.hide()
            mButtonDoubleRevenue?.text =
                mContext.getString(R.string.session_lib_level_up_button)
            mDoubleRevenueFeatureIcon?.setImageResource(mContext.getResourceFromAttribute(R.attr.sessionLibIconLevelUp))
            mTxtLevelProgressLabelStart?.text = data.getLevelUpLabelMin(mContext)
            mTxtLevelProgressLabelCenter?.text = data.getLevelUpLabelMiddle(mContext)
            mTxtLevelProgressLabelEnd?.text = data.getLevelUpLabelMax(mContext)

            mLevelProgressBar?.show()
            mTxtLevelProgressLabelStart?.show()
            mTxtLevelProgressLabelEnd?.show()
            mTxtLevelProgressLabelCenter?.show()
        } ?: { mDoubleRevenueInfoContainer?.hide() }
    }

    private fun setNightSessionLevelUpData() {
        mSessionData?.let { data ->
            if (SessionLibManager.isLevelUpMode() || SessionLibManager.isTamagochiMode() || SessionLibManager.isNormalWithNightMode()) {
                mNightSessionGroupInfoContainer?.show()
                mTxtNightSessionLevelUpTitle?.text =
                    mContext.getString(R.string.session_lib_level).plus(" : ")
                        .plus(data.currentLevel)

                mTxtNightSessionLevelUpDescription?.text =
                    mContext.getString(R.string.session_lib_level_up_instruction)
                mIvNightSessionLevelUpIcon?.setImageResource(mContext.getResourceFromAttribute(R.attr.sessionLibIconNightSessionLevelUp))
                mTxtNightSessionLevelProgressLabelStart?.text = data.getLevelUpLabelMin(mContext)
                mTxtNightSessionLevelProgressLabelCenter?.text =
                    data.getLevelUpLabelMiddle(mContext)
                mTxtNightSessionLevelProgressLabelEnd?.text = data.getLevelUpLabelMax(mContext)
            } else {
                mNightSessionGroupInfoContainer?.hide()
            }
        } ?: { mNightSessionGroupInfoContainer?.hide() }
    }

    private fun setLevelProgressData(data: SessionLibEarningData) {
        if (SessionLibManager.isLevelUpMode()) {
            val maxTime = data.maxFocusedTimeInSec.toInt()
            val currentTime = data.getCurrentLevelProgress()
            mNightSessionLevelProgressBar?.max = maxTime
            mNightSessionLevelProgressBar?.progress = currentTime

            mLevelProgressBar?.max = maxTime
            mLevelProgressBar?.progress = currentTime
            mButtonDoubleRevenue?.isEnabled = data.hasLevelCompleted()

            if ((SessionLibManager.isLevelUpAutoMode()
                        || SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession == true)
                && data.hasLevelCompleted()
            ) {
                requestLevelUp()
            }
        }
    }

    private fun setDoubleRevenueFeature() {
        if (SessionLibManager.getSessionLibBaseInstance()
                ?.hasDoubleRevenueFeatureAvailable(shouldCheckAppInstalled = false) == true
        ) {
            SessionLibManager.getSessionLibBaseInstance()
                ?.getSessionLibConfig()?.doubleRevenueConfig?.getDownloadFeature()
                ?.let { data ->
                    if (mDoubleRevenueInfoContainer?.isVisible == false) {
                        mDoubleRevenueInfoContainer?.show()
                        mTxtDoubleRevenueFeatureTitle?.text = data.getDoubleRevenueTitle(mContext)
                        mTxtDoubleRevenueFeatureSubTitle?.text = data.doubleRevenueSubTitle
                        mTxtDoubleRevenueFeatureDescription?.text = data.doubleRevenueDescription
                        mButtonDoubleRevenue?.text = data.getDoubleRevenueButtonText(mContext)
                        mDoubleRevenueFeatureIcon?.let { data.setDoubleRevenueFeatureIcon(it) }

                        mLevelProgressBar?.hide()
                        mTxtLevelProgressLabelStart?.hide()
                        mTxtLevelProgressLabelEnd?.hide()
                        mTxtLevelProgressLabelCenter?.hide()
                    }
                } ?: { mDoubleRevenueInfoContainer?.hide() }
        } else {
            mDoubleRevenueInfoContainer?.hide()
        }
    }

    private fun setWindowProperties() {
        val statusBarHeight = SessionLibManager.getSessionLibBaseInstance()?.statusBarHeight ?: 0
        val navigationBarHeight =
            SessionLibManager.getSessionLibBaseInstance()?.navigationBarHeight ?: 0
        mButtonMakeTransparent?.updateMargin(top = statusBarHeight)
        mDialogRootView?.updatePaddingRelative(top = statusBarHeight, bottom = navigationBarHeight)
        mLoadingRootView?.updatePaddingRelative(top = statusBarHeight, bottom = navigationBarHeight)
        mLayoutMainContainer?.updatePaddingRelative(
            top = statusBarHeight,
            bottom = navigationBarHeight
        )
        mNightSessionContent?.updatePaddingRelative(
            top = statusBarHeight,
            bottom = navigationBarHeight
        )
    }

    private fun setClickListeners() {
        mButtonEndSession?.setSafeOnClickListener(this)
        mButtonClose?.setSafeOnClickListener(this)
        mButtonSessionInfo?.setSafeOnClickListener(this)
        mButtonMakeTransparent?.setSafeOnClickListener(this)
        mButtonDoubleRevenue?.setSafeOnClickListener(this)
        mButtonEndNightSession?.setSafeOnClickListener(this)
        mButtonNightSessionClose?.setSafeOnClickListener(this)
    }

    /**
     * initialize viewmodel
     */
    private fun setupViewModels() {
        mVideoModel = ViewModelProvider(this)[SessionLibEarningViewModel::class.java]
        renderUiState()
        mVideoModel.getSessionUiState()
            .handleEvent(SessionLibEarningEvent.RequestOngoingSessionInfo(true))
    }


    /**
     * Event State observer
     */
    private fun renderUiState() {
        mVideoModel.renderState { state ->
            when (state.loadingState.first) {
                SessionLibAdvanceBaseViewModel.LoadingType.EMPTY_STATE -> {

                }

                SessionLibAdvanceBaseViewModel.LoadingType.GET_ONGOING_SESSION, SessionLibAdvanceBaseViewModel.LoadingType.START_NEW_SESSION -> {
                    when (state.loadingState.second) {
                        SessionLibAdvanceBaseViewModel.LoadingState.PROCESSING -> {
                            if (haveFullScreenMode) showLoadingView()
                            else showProgressBar()
                        }

                        SessionLibAdvanceBaseViewModel.LoadingState.COMPLETED -> {
                            hideLoadingView()
                            hideProgressBar()
                            state.sessionData?.let { info ->
                                if (!info.sessionId.isNullOrEmpty()) {
                                    setSessionInfo(state.sessionData, state.additionalData)
                                    setTamagotchiTimer()
                                }
                            }
                        }

                        SessionLibAdvanceBaseViewModel.LoadingState.ERROR -> {
                            hideLoadingView()
                            hideProgressBar()
                            if (haveFullScreenMode) {
                                showAlertDialog(
                                    title = mContext.getString(R.string.session_lib_error),
                                    message = state.errorMessage,
                                    positiveButtonText = mContext.getString(R.string.session_lib_ok),
                                    onPositiveCallback = {
                                        sendSessionEndEvent()
                                    })
                            } else {
                                sendSessionEndEvent()
                            }
                        }

                        SessionLibAdvanceBaseViewModel.LoadingState.SECURITY_ERROR -> {
                            hideLoadingView()
                            showSecurityDialog(state.errorMessage)
                        }

                        else -> {

                        }
                    }
                }

                SessionLibAdvanceBaseViewModel.LoadingType.SYNC_FOCUS_TIME -> {
                    when (state.loadingState.second) {
                        SessionLibAdvanceBaseViewModel.LoadingState.COMPLETED -> {
                            if (isRewardClaimInProcess) {
                                isRewardClaimInProcess = false
                            }
                            if (hasForceRestart) {
                                triggerForceRestart()
                            } else {
                                setSessionInfo(state.sessionData, state.additionalData)
                            }
                            if (hasNetworkIssue
                                && hasDailyLimitReached.not()
                                && hasMilestoneClaimForReward.not()
                                && hasSessionEnded.not()
                            ) {
                                hasNetworkIssue = false
                                hideDialog()
                            }
                        }

                        SessionLibAdvanceBaseViewModel.LoadingState.ERROR -> {
                            if (state.errorMessage == mContext.getString(R.string.session_lib_error_network)) {
                                if (hasForceRestart) {
                                    hasNetworkIssue = false
                                    triggerForceRestart()
                                } else if (hasNetworkIssue.not()
                                    && hasDailyLimitReached.not()
                                    && hasMilestoneClaimForReward.not()
                                    && hasSessionEnded.not()
                                ) {
                                    hasNetworkIssue = true
                                    showAlertDialog(
                                        title = mContext.getString(R.string.session_lib_error),
                                        message = state.errorMessage,
                                        positiveButtonText = mContext.getString(R.string.session_lib_ok),
                                        onPositiveCallback = {})
                                }
                            }
                        }

                        SessionLibAdvanceBaseViewModel.LoadingState.SECURITY_ERROR -> {
                            hideLoadingView()
                            showSecurityDialog(state.errorMessage)
                        }

                        else -> {

                        }
                    }
                }

                SessionLibAdvanceBaseViewModel.LoadingType.SESSION_END -> {
                    when (state.loadingState.second) {
                        SessionLibAdvanceBaseViewModel.LoadingState.PROCESSING -> {
                            showProgressBar()
                        }

                        SessionLibAdvanceBaseViewModel.LoadingState.COMPLETED -> {
                            if (haveFullScreenMode) {
                                hideProgressBar()
                                setSessionInfo(state.sessionData, state.additionalData)
                                delay(5)
                                showRewardDialog(state.sessionData, state.additionalData)
                                state.clearState()
                            } else {
                                sendSessionEndEvent()
                            }
                        }

                        SessionLibAdvanceBaseViewModel.LoadingState.ERROR -> {
                            sendSessionEndEvent()
                        }

                        SessionLibAdvanceBaseViewModel.LoadingState.SECURITY_ERROR -> {
                            hideLoadingView()
                            showSecurityDialog(state.errorMessage)
                        }

                        else -> {
                            hideProgressBar()
                        }
                    }
                }

                SessionLibAdvanceBaseViewModel.LoadingType.CLAIM_SESSION_MILESTONE -> {
                    when (state.loadingState.second) {
                        SessionLibAdvanceBaseViewModel.LoadingState.COMPLETED -> {
                            isRewardClaimInProcess = false
                            mSessionData?.apply {
                                if (dailySessionMilestone.isNullOrEmpty().not()) {
                                    dailySessionMilestone = dailySessionMilestone?.onEach {
                                        if (it.durationToCompleteMilestone == state.previouslyClaimedMileStone?.milestoneLevelDuration) {
                                            it.isMilestoneCompleted = true
                                        }
                                    }
                                }
                            }
                            setMileStoneDetails()
                            showMilestoneClaimedDialog(
                                state.previouslyClaimedMileStone?.milestoneRewardInUSD ?: ""
                            )
                        }

                        SessionLibAdvanceBaseViewModel.LoadingState.SECURITY_ERROR -> {
                            showSecurityDialog(state.errorMessage)
                        }

                        SessionLibAdvanceBaseViewModel.LoadingState.ERROR -> {

                        }

                        else -> {
                            hideProgressBar()
                        }
                    }
                }

                SessionLibAdvanceBaseViewModel.LoadingType.LEVEL_UP -> {
                    when (state.loadingState.second) {
                        SessionLibAdvanceBaseViewModel.LoadingState.PROCESSING -> {
                            if (!(SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession == true
                                        || SessionLibManager.isLevelUpAutoMode())
                            ) {
                                showLoadingView()
                            }
                        }

                        SessionLibAdvanceBaseViewModel.LoadingState.COMPLETED -> {
                            hasLevelUpRequestSend = false
                            hideLoadingView()
                            state.sessionData?.let { info ->
                                setSessionInfo(info, state.additionalData)
                            }
                            delay(10)
                            showLevelUpDialog()
                        }

                        else -> {
                            hasLevelUpRequestSend = false
                            hideLoadingView()
                        }
                    }
                }

                else -> {
                    hideLoadingView()
                    hideProgressBar()
                    showAlertDialog(
                        title = mContext.getString(R.string.session_lib_error),
                        message = state.errorMessage,
                        positiveButtonText = mContext.getString(R.string.session_lib_ok)
                    )
                }
            }
        }
    }

    private var happinessProgressTime =
        SessionLibManager.getLocalCacheHelper()?.tamagotchiProgressTime
            ?: SessionLibManager.baseAppTamagotchiModeHappinessTime
    private var mTamagotchiTimerJob: Job? = null
    private val maxHappiness = SessionLibManager.baseAppTamagotchiModeHappinessTime
    private fun setTamagotchiTimer() {
        // 1. Guard clause: Exit early if mode is inactive
        if (SessionLibManager.isTamagochiMode()
            || (SessionLibManager.isNormalWithNightMode() && SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession == true)
        ) {
            // 2. Single Job Management: Cancel previous job to avoid overlapping timers
            mTamagotchiTimerJob?.cancel()
            mTamagotchiTimerJob = mLifecycleOwner.lifecycleScope.launch {

                val cache = SessionLibManager.getLocalCacheHelper()
                val unHappinessThreshold = SessionLibManager.baseAppTamagotchiModeUnHappinessTime

                // 3. Use a Loop instead of Recursion
                while (happinessProgressTime >= 0) {
                    val isNightSession = cache?.hasActiveNightSession == true

                    // Update UI based on current session type
                    val progressBar =
                        if (isNightSession) mNightSessionLevelProgressBar else mLevelProgressBar
                    progressBar?.apply {
                        max = maxHappiness
                        progress = happinessProgressTime
                    }

                    // Logic logic for Night Session vs Standard Session
                    if (isNightSession) {
                        if (happinessProgressTime <= 1) {
                            happinessProgressTime = maxHappiness // Reset for night mode loop
                        }
                    } else if (happinessProgressTime == unHappinessThreshold) {
                        sessionLibUiStateObserver.emit(
                            SessionLibUiState.EnabledTamagotchiFlow(
                                happinessProgressTime
                            )
                        )
                    } else if (happinessProgressTime == 0) {
                        sessionLibUiStateObserver.emit(SessionLibUiState.EnabledTamagotchiFlow(0))
                    }

                    // Persist progress and tick down
                    SessionLibManager.getLocalCacheHelper()?.tamagotchiProgressTime =
                        happinessProgressTime

                    delay(1000L)
                    happinessProgressTime--
                }
            }
        }
    }

    private fun sendSessionEndEvent() {
        SessionLibManager.getLocalCacheHelper()?.tamagotchiProgressTime =
            SessionLibManager.baseAppTamagotchiModeHappinessTime
        mLifecycleOwner.lifecycleScope.launch {
            floatingViewStateObserver.emit(
                SessionLibFloatingViewState(
                    floatingState = SessionLibFloatingState.SESSION_ENDED
                )
            )
        }
    }

    private fun triggerForceRestart() {
        hasForceRestart = false
        mLifecycleOwner.lifecycleScope.launch {
            floatingViewStateObserver.emit(
                SessionLibFloatingViewState(
                    floatingState = SessionLibFloatingState.TRIGGER_FORCE_RESTART
                )
            )
        }
    }

    private fun showSecurityDialog(errorMessage: String?) {
        hideProgressBar()
        if (hasSecurityException) return
        if (hasForceRestart) {
            triggerForceRestart()
        } else {
            hasSecurityException = true
            cancelAndResetTimer()
            mLifecycleOwner.lifecycleScope.launch {
                floatingViewStateObserver.emit(
                    SessionLibFloatingViewState(
                        floatingState = SessionLibFloatingState.STOP_CYCLE_ADS
                    )
                )
            }
            showAlertDialog(
                title = mContext.getString(R.string.session_lib_security_error),
                message = errorMessage,
                positiveButtonText = mContext.getString(R.string.session_lib_exit),
                onPositiveCallback = {
                    hasSecurityException = false
                    mLifecycleOwner.lifecycleScope.launch {
                        floatingViewStateObserver.emit(
                            SessionLibFloatingViewState(
                                floatingState = SessionLibFloatingState.CLOSE_APP_TO_SECURITY_REASON
                            )
                        )
                    }
                })
        }
    }


    /**
     * Force sync session state with backend
     */
    fun syncDataBeforeForceRestart() {
        if (hasForceRestart) return

        mLifecycleOwner.lifecycleScope.launch {
            syncTime = 0
            hasForceRestart = true
            sessionLibUiStateObserver.emit(SessionLibUiState.OnForceRestartTrigger(mSessionData))
            /**
             * Don't remove the delay, because it's require,
             * to show sync dialog before force restart in some apps.
             * **/
            delay(500)
            clearLibUiStateState()
            mVideoModel.getSessionUiState()
                .handleEvent(SessionLibEarningEvent.RequestSyncFocusTime(syncTime.toString()))
        }
    }

    fun requestToSyncData(shouldCancelTimer: Boolean = false) {
        mVideoModel.getSessionUiState()
            .handleEvent(SessionLibEarningEvent.RequestSyncFocusTime(syncTime.toString()))
        if (shouldCancelTimer) {
            cancelAndResetTimer()
        }
    }

    fun requestToEndSession() {
        sendEndSessionRequest()
    }

    /**
     * Trigger session end state
     */
    private fun sendEndSessionRequest() {
        mLifecycleOwner.lifecycleScope.launch {
            mVideoModel.getSessionUiState()
                .handleEvent(SessionLibEarningEvent.RequestEndSession(syncTime.toString()))
            cancelAndResetTimer()
        }
    }

    private fun scheduleAppRestartCase() {
        mLifecycleOwner.lifecycleScope.launch {
            floatingViewStateObserver.emit(
                SessionLibFloatingViewState(
                    floatingState = SessionLibFloatingState.APP_RESTART_SCHEDULER
                )
            )
        }
    }

    private fun hideProgressBar() {
        mProgressDialogView?.hide()
        mButtonEndSession?.isEnabled = true
        mButtonDialogPositive?.isEnabled = true
        mButtonDialogNegative?.isEnabled = true
        mButtonEndNightSession?.isEnabled = true
        mButtonNightSessionClose?.isEnabled = true
    }

    private fun showProgressBar() {
        mProgressDialogView?.show()
        mButtonEndSession?.isEnabled = false
        mButtonDialogPositive?.isEnabled = false
        mButtonDialogNegative?.isEnabled = false
        mButtonEndNightSession?.isEnabled = false
        mButtonNightSessionClose?.isEnabled = false
    }

    private fun showLoadingView(message: String? = mContext.getString(R.string.session_lib_loading)) {
        mLoadingRootView?.let { dialog ->
            dialog.show()
            mLottieLoadingView?.let {
                if (it.isImageAssetsFolderSet() && it.isAnimating.not()) {
                    it.playAnimation()
                }
            }
            mTxtErrorMessage?.let { txtErrorMessage ->
                if (message.isNullOrEmpty().not()) {
                    txtErrorMessage.text = message
                    txtErrorMessage.show()
                } else {
                    txtErrorMessage.hide()
                }
            }
        }
    }

    private fun hideLoadingView() {
        mLoadingRootView?.let { dialog ->
            mLottieLoadingView?.let {
                if (it.isImageAssetsFolderSet() && it.isAnimating) {
                    it.frame = 0
                    it.cancelAnimation()
                }
            }
            dialog.hide()
        }
    }

    private fun manageTimer() {
        if (hasSessionEnded) {
            cancelAndResetTimer()
        } else {
            mTimerJob?.cancel()
            mTimerJob = mLifecycleOwner.lifecycleScope.launch {
                mSessionData?.let { info: SessionLibEarningData ->
                    if (info.needToClaimMileStoneLevel() && isRewardClaimInProcess.not()) {
                        isRewardClaimInProcess = true
                        if (syncTime > 40) {
                            syncTime = 40
                        }
                        mVideoModel.getSessionUiState().handleEvent(
                            SessionLibEarningEvent.RequestClaimMilestoneLevel(
                                syncTime.plus(5).toString()
                            )
                        )
                        syncTime = 0
                    }
                    if (!(SessionLibManager.isLevelUpCoinMode() && info.hasLevelCompleted())) {
                        info.totalSpentSessionTime++
                        info.timeLeftForNextLevel = (info.timeLeftForNextLevel - 1).coerceAtLeast(0)
                    }

                    info.totalSpentSessionTimeToday++

                    syncTime = syncTime.plus(1)
                    if (syncTime >= SessionLibManager.baseAppNextSyncTime) {
                        mVideoModel.getSessionUiState()
                            .handleEvent(SessionLibEarningEvent.RequestSyncFocusTime(syncTime.toString()))
                        syncTime = 0
                    }
                    setTimerData()
                    delay(1000)
                    manageTimer()
                }
            }
        }
    }

    private fun cancelAndResetTimer() {
        mLifecycleOwner.lifecycleScope.launch {
            mTimerJob?.cancel()
            mTamagotchiTimerJob?.cancel()
            syncTime = 0
        }
    }

    override fun invoke(view: View) {
        when (view) {
            mButtonClose, mButtonEndSession, mButtonEndNightSession, mButtonNightSessionClose -> {
                isNavigationBarActionTriggered = false
                if (haveFullScreenMode) {
                    showEndSessionDialog()
                } else {
                    sendEndSessionRequest()
                }
            }

            mButtonMakeTransparent -> {
                makeOverlayTransparent(hasValueUpdate = true)
            }

            mButtonSessionInfo -> {
                manageSliderViewStats(view)
            }

            mButtonDoubleRevenue -> {
                if (SessionLibManager.isTamagochiMode() || SessionLibManager.isNormalWithNightMode()) return

                if (SessionLibManager.isLevelUpMode()) {
                    requestLevelUp()
                } else {
                    openDoubleRevenueFlow()
                }
            }
        }
    }

    private var hasLevelUpRequestSend = false
    private fun requestLevelUp() {
        if (hasLevelUpRequestSend.not()) {
            hasLevelUpRequestSend = true
            mVideoModel.getSessionUiState()
                .handleEvent(SessionLibEarningEvent.RequestLevelUp(mSessionData?.currentLevel))
        }
    }

    private fun openDoubleRevenueFlow() {
        mLifecycleOwner.lifecycleScope.launch {
            mVideoModel.getSessionUiState()
                .handleEvent(SessionLibEarningEvent.RequestSyncFocusTime(syncTime.toString()))
            floatingViewStateObserver.emit(
                SessionLibFloatingViewState(
                    floatingState = SessionLibFloatingState.OPEN_DOUBLE_REVENUE_FEATURE
                )
            )
        }
    }

    private fun manageSliderViewStats(view: View) {
        mSessionDetailsContainer?.let { layoutSessionDetails ->
            val isProfileShow = mGroupSessionDetails?.isVisible
            val animateRotation = 180f
            animateRotation(view, animateRotation)
            mGroupSessionDetails?.isVisible = isProfileShow == false
            val param = layoutSessionDetails.layoutParams as? ConstraintLayout.LayoutParams
            if (layoutSessionDetails.isVisible) {
                param?.marginStart = mContext.let { (0).toPx(context = it) }
            } else {
                param?.marginStart = mContext.let { (-15).toPx(context = it) }
            }
            layoutSessionDetails.layoutParams = param
        }
    }

    private fun makeOverlayTransparent(hasValueUpdate: Boolean) {
        mButtonMakeTransparent?.let { btnMakeTransparent ->
            SessionLibManager.getLocalCacheHelper()?.let { localCache ->
                if (SessionLibManager.baseAppUserInfo?.canUseTransparentOverlay == true) {
                    btnMakeTransparent.show()
                    if (hasValueUpdate) {
                        if (makeTransparentCounter > 2) {
                            makeTransparentCounter = 1
                            localCache.isOverlayTransparent = (!localCache.isOverlayTransparent)
                        } else {
                            makeTransparentCounter += 1
                        }
                    }
                    if (localCache.isOverlayTransparent) {
                        mRootView?.alpha = 0.70f
                    } else {
                        mRootView?.alpha = 1.0f
                    }
                } else {
                    btnMakeTransparent.hide()
                    localCache.isOverlayTransparent = false
                    mRootView?.alpha = 1.0f
                }
            }
        }
    }

    private fun showLevelUpDialog() {
        if (hasSecurityException
            || SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession == true
        ) return
        showAlertDialog(
            icon = mContext.getResourceFromAttribute(R.attr.sessionLibIconLevelUp),
            title = mContext.getString(R.string.session_lib_level_up_title),
            subTitle = mContext.getString(R.string.session_lib_level_up_sub_title),
            positiveButtonText = mContext.getString(R.string.session_lib_ok),
            earningData = "<b>${mContext.getString(R.string.session_lib_next_level)} :</b> ${mSessionData?.currentLevel}",
            message = mContext.getString(R.string.session_lib_level_up_message),
            onPositiveCallback = {
                mLifecycleOwner.lifecycleScope.launch {
                    sessionLibUiStateObserver.emit(SessionLibUiState.OnLevelUpTriggered(mSessionData))
                    delay(5)
                    clearLibUiStateState()
                }
                //syncTime = 0
            }
        )
    }

    private fun showMilestoneClaimedDialog(stepReward: String) {
        if (hasSecurityException) return

        hasMilestoneClaimForReward = true

        var milestoneInfo = mContext.getString(
            R.string.session_lib_milestone_claimed_message,
            stepReward
        )
        val currency =
            if (SessionLibManager.isAppInXPMode()) SessionLibManager.getXpCurrencyValue() else "$"
        if (SessionLibManager.isAppInXPMode()) {
            milestoneInfo = milestoneInfo.replace("$", SessionLibManager.getXpCurrencyValue())
        }
        showAlertDialog(
            icon = mContext.getResourceFromAttribute(R.attr.sessionLibIconMilestoneReward),
            title = mContext.getString(R.string.session_lib_milestone_claimed_title),
            subTitle = mContext.getString(R.string.session_lib_milestone_claimed_subtitle),
            positiveButtonText = mContext.getString(R.string.session_lib_milestone_claimed_button_text),
            earningData = "<b>$currency</b>".plus(stepReward),
            message = milestoneInfo,
            onPositiveCallback = {
                hasMilestoneClaimForReward = false
            }
        )
    }

    fun showDailyLimitReachedDialog(minimizeOverlayModeCallback: (Boolean) -> Unit) {
        if (hasSecurityException) return

        hasDailyLimitReached = true
        showAlertDialog(
            title = mContext.getString(R.string.session_lib_daily_limit_reached),
            message = mContext.getString(R.string.session_lib_daily_limit_reached_message),
            positiveButtonText = mContext.getString(R.string.session_lib_continue),
            isShowClose = true,
            onPositiveCallback = {
                hasDailyLimitReached = false
                scheduleAppRestartCase()
                startSessionAgainInCaseOfEnded()
                minimizeOverlayModeCallback.invoke(SessionLibManager.shouldShowFloatingMinimizeMode())
            },
            onCloseCallback = {
                minimizeOverlayModeCallback.invoke(SessionLibManager.shouldShowFloatingMinimizeMode())
                hasDailyLimitReached = false
                sendEndSessionRequest()
            })
    }

    /** This should be triggered again when the user finishes the session and remains in the reward dialog.
     * At that moment, the reward dialog will close, and the daily limit dialog will show up.**/
    private fun startSessionAgainInCaseOfEnded() {
        if (hasSessionEnded) {
            hasSessionEnded = false
            mVideoModel.getSessionUiState()
                .handleEvent(SessionLibEarningEvent.RequestOngoingSessionInfo(true))
        }
    }

    private fun showRewardDialog(sessionData: SessionLibEarningData?, additionalData: JsonObject?) {
        hasSessionEnded = true

        mLifecycleOwner.lifecycleScope.launch {
            floatingViewStateObserver.emit(
                SessionLibFloatingViewState(
                    floatingState = SessionLibFloatingState.STOP_CYCLE_ADS
                )
            )
        }
        val message: String?
        val earningData: String?
        val additionalEarningData: String?
        if (SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession == true
            && mSessionData?.currentEarningsData?.hasValidNightSessionEarning() == true
        ) {
            val config = SessionLibManager.getNightSessionConfig()
            earningData = mSessionData?.currentEarningsData?.getNightSessionEarning()
            message = config?.sessionRewardMessage
                ?: mContext.getString(R.string.session_lib_reward_page_message)
            additionalEarningData =
                mSessionData?.currentEarningsData?.getBalanceWithCurrencyFormatted() + " <b>+</b> " + config?.earnedPercentage + "%"
        } else {
            message = mContext.getString(R.string.session_lib_reward_page_message)
            earningData = mSessionData?.currentEarningsData?.getBalanceWithCurrencyFormatted()
            additionalEarningData = null
        }
        showAlertDialog(
            icon = mContext.getResourceFromAttribute(R.attr.sessionLibIconReward),
            title = mContext.getString(R.string.session_lib_reward_page_title),
            subTitle = mContext.getString(R.string.session_lib_reward_page_subtitle),
            message = message,
            earningData = earningData,
            additionalEarningData = additionalEarningData,
            positiveButtonText = mContext.getString(R.string.session_lib_reward_page_button_text),
            isCloseDialog = false,
            onPositiveCallback = {
                sendSessionEndEvent()
            })

        mLifecycleOwner.lifecycleScope.launch {
            sessionLibUiStateObserver.emit(
                SessionLibUiState.OnSessionEnded(
                    sessionData, additionalData
                )
            )
        }
        managedChestRewardDialog(sessionData)
        SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession = false
    }

    private fun managedChestRewardDialog(sessionData: SessionLibEarningData?) {
        sessionData?.let { earningData ->
            if (SessionLibManager.baseAppHasChestReward) {
                mLayoutDialogEarning?.invisible()
                mTxtDialogTitle?.invisible()
                mDialogIcon?.invisible()
                mTxtDialogSubTitle?.invisible()
                mLayoutDialogEarning?.invisible()
                layoutChestRewardDialog?.show()
                mButtonDialogClose?.hide()
                mDialogIcon?.clearAnimation()
                if (earningData.milestoneRewardInSessionUSD != null) {
                    layoutBonusReward?.isVisible = true
                    mButtonDialogPositive?.layoutParams?.let { layoutParams ->
                        val params = layoutParams as ConstraintLayout.LayoutParams
                        params.goneBottomMargin = 15.toPx()
                        mButtonDialogPositive?.layoutParams = params
                    }
                }

                if (SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession == true
                    && mSessionData?.currentEarningsData?.hasValidNightSessionEarning() == true
                ) {
                    txtNightSessionReward?.isVisible = true
                }
                val sessionReward =
                    earningData.currentEarningsData.getBalanceWithCurrencyFormatted(true)
                        .setColoredTextFromHtml(
                            color = mContext.getColorFromAttr(R.attr.sessionLibHighlightSecondaryColor)
                        )

                val nightSessionReward =
                    earningData.currentEarningsData.getNightSessionEarning(true)
                        .setColoredTextFromHtml(
                            color = mContext.getColorFromAttr(R.attr.sessionLibHighlightSecondaryColor)
                        )

                val chestReward =
                    earningData.getChestRewardWithCurrency().setColoredTextFromHtml(
                        color = mContext.getColorFromAttr(R.attr.sessionLibHighlightSecondaryColor)
                    )

                val bonusReward =
                    earningData.getMilestoneRewardWithCurrency().setColoredTextFromHtml(
                        color = mContext.getColorFromAttr(R.attr.sessionLibHighlightSecondaryColor)
                    )

                val config = SessionLibManager.getNightSessionConfig()

                txtTotalReward?.text = earningData.getTotalBalanceWithCurrency()
                txtSessionReward?.text = sessionReward
                txtNightSessionReward?.text =
                    nightSessionReward.append("\n+\n${config?.earnedPercentage}%")
                txtChestReward?.text = chestReward
                txtBonusReward?.text = bonusReward

                txtSessionRewardSpentTime?.text =
                    mContext.getString(
                        R.string.session_lib_session_reward_hint,
                        SessionLibViewUtil.convertToHHMMSSLabel(earningData.focusedTimeInSec * 1000)
                    ).setColoredTextFromHtml(
                        color = mContext.getColorFromAttr(R.attr.sessionLibHighlightSecondaryColor),
                        typeface = mContext.getFontFromAttr(R.attr.sessionLibHighlightBoldFontFamily)
                    )
                txtChestRewardSpentTime?.text =
                    mContext.getString(
                        if (earningData.chestConfig?.isChestClaimedToday == true) R.string.session_lib_chest_rewarded_hint else R.string.session_lib_chest_reward_hint,
                        earningData.chestConfig?.getRemainingTime()
                    ).setColoredTextFromHtml(
                        color = mContext.getColorFromAttr(R.attr.sessionLibHighlightSecondaryColor),
                        typeface = mContext.getFontFromAttr(R.attr.sessionLibHighlightBoldFontFamily)
                    )

                ivChestReward?.isSelected = earningData.chestConfig?.isChestClaimedToday ?: false
                ivChestReward?.setImageResource(
                    earningData.chestConfig?.getCurrentChestImage()
                        ?: R.drawable.session_lib_ic_chest_common
                )
            }
        }
    }

    fun endSessionWithMessageInCaseOfKillApp() {
        mGroupSessionDetails?.hide()
        mTxtErrorMessage?.show()
        mTxtDialogInstruction?.show()
        mTxtEarningTitle?.text = mContext.getString(R.string.session_lib_end_session_page_title)
        mTxtErrorMessage?.text =
            mContext.getString(R.string.session_lib_end_session_on_kill_app)

        startTimerToAutoDismiss()
    }

    private fun startTimerToAutoDismiss() {
        mLifecycleOwner.lifecycleScope.launch {
            if (sessionEndDialogCounter > 0) {
                sessionEndDialogCounter -= 1
                mTxtDialogInstruction?.text =
                    SessionLibViewUtil.convertToHHMMSS(sessionEndDialogCounter * 1000L)
                delay(1000)
                if (sessionEndDialogCounter < 4 && mProgressDialogView?.isVisible == false) {
                    sendEndSessionRequest()
                }
                startTimerToAutoDismiss()
            }
        }
    }

    fun showEndSessionDialog() {
        if (hasDailyLimitReached || hasSessionEnded || hasMilestoneClaimForReward || hasNetworkIssue || hasSecurityException) return

        setForcefullyNightMode(isLightMode = true)

        val message =
            if (SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession == true) SessionLibManager.getNightSessionConfig()?.sessionEndMessage
            else mContext.getString(R.string.session_lib_end_session_page_message)

        showAlertDialog(
            icon = mContext.getResourceFromAttribute(R.attr.sessionLibIconEndSession),
            title = mContext.getString(R.string.session_lib_end_session_page_title),
            subTitle = mContext.getString(R.string.session_lib_end_session_page_subtitle),
            message = message,
            positiveButtonText = mContext.getString(R.string.session_lib_session_lib_end_session_page_button_text),
            isShowClose = true,
            isCloseDialog = false,
            onPositiveCallback = {
                resetSessionEndDialogAutoDismissState(shouldHideDialog = false)
                sendEndSessionRequest()
            },
            onCloseCallback = {
                setForcefullyNightMode(isLightMode = false)
                resetSessionEndDialogAutoDismissState()
            })
        autoHideEndSessionDialog()
    }

    private var sessionEndDialogCounter = 11
    private fun autoHideEndSessionDialog() {
        if (SessionLibManager.baseAppUserInfo?.isOnProduction == false) return

        mDialogRootView?.let { dialog ->
            mTxtDialogInstruction?.show()
            if (dialog.isShown) {
                autoDismissJob = CoroutineScope(Dispatchers.Main).launch {
                    while (sessionEndDialogCounter != 0) {
                        sessionEndDialogCounter -= 1
                        mTxtDialogInstruction?.text = mContext.getString(
                            R.string.session_lib_active_session_after_seconds_message,
                            sessionEndDialogCounter.toString()
                        )
                        delay(1000)
                    }
                    resetSessionEndDialogAutoDismissState()
                }
            }
        }
    }

    private fun resetSessionEndDialogAutoDismissState(shouldHideDialog: Boolean = true) {
        autoDismissJob?.cancel()
        mDialogRootView?.let { dialog ->
            mTxtDialogInstruction?.hide()
            sessionEndDialogCounter = 11
            if (shouldHideDialog) {
                setForcefullyNightMode(isLightMode = false)
                isNavigationBarActionTriggered = false
                if (hasDailyLimitReached.not() && hasMilestoneClaimForReward.not() && hasNetworkIssue.not()) {
                    dialog.hide()
                }
            }
        }
    }

    private fun showAlertDialog(
        icon: Int? = mContext.getResourceFromAttribute(R.attr.sessionLibIconLogo),
        title: String? = "",
        subTitle: String? = "",
        message: String? = "",
        earningData: String? = "",
        additionalEarningData: String? = "",
        positiveButtonText: String? = "",
        isShowClose: Boolean = false,
        isCloseDialog: Boolean = true,
        onPositiveCallback: (() -> Unit)? = null,
        onCloseCallback: (() -> Unit)? = null,
    ) {
        mDialogRootView?.let { dialog ->
            layoutChestRewardDialog?.hide()
            dialog.show()
            mTxtDialogTitle?.setTextOrGone(title)
            mTxtDialogSubTitle?.setTextOrGone(subTitle)
            mTxtDialogMessage?.setTextOrGone(message)
            mTxtDialogEarning?.setTextOrGone(earningData)
            mTxtDialogAdditionalEarning?.setTextOrGone(additionalEarningData)

            mTxtDialogEarning?.text = earningData?.setColoredTextFromHtml(
                color = mContext.getColorFromAttr(R.attr.sessionLibHighlightSecondaryColor)
            )

            mTxtDialogAdditionalEarning?.text = additionalEarningData?.setColoredTextFromHtml(
                color = mContext.getColorFromAttr(R.attr.sessionLibHighlightSecondaryColor)
            )

            if (earningData?.isNotNullOrEmpty() == true || additionalEarningData?.isNotNullOrEmpty() == true) {
                mLayoutDialogEarning?.show()
            } else {
                mLayoutDialogEarning?.hide()
            }

            mDialogIcon?.let { imageViewIcon ->
                when {
                    icon != UNDEFINED_RES -> {
                        imageViewIcon.isVisible = true
                        imageViewIcon.setImageResource(icon ?: 0)
                    }

                    else -> imageViewIcon.isVisible = false
                }
                mDialogIconAnimator?.let { animation ->
                    imageViewIcon.startAnimation(animation)
                }
            }

            mButtonDialogPositive?.let { buttonPositive ->
                buttonPositive.text = positiveButtonText
                buttonPositive.setSafeOnClickListener {
                    if (isCloseDialog) {
                        hideDialog()
                    }
                    onPositiveCallback?.invoke()
                }
            }

            mButtonDialogClose?.let { buttonClose ->
                buttonClose.isInvisible = !isShowClose
                buttonClose.setSafeOnClickListener {
                    hideDialog()
                    onCloseCallback?.invoke()
                }
            }
        }
    }

    private fun hideDialog() {
        mDialogRootView?.let { dialog ->
            dialog.invisible()
            mLifecycleOwner.lifecycleScope.launch {
                delay(500)
                mDialogIcon?.let { imageViewIcon ->
                    imageViewIcon.animate()?.cancel()
                    imageViewIcon.clearAnimation()
                }
            }
        }
    }

    private fun isDialogShown(): Boolean {
        mDialogRootView?.let { dialog ->
            return dialog.isVisible
        }
        return false
    }

    private fun setMileStoneDetails() {
        if (SessionLibManager.baseAppUserInfo?.isOnProduction == true || SessionLibManager.isLevelUpMode() || SessionLibManager.isTamagochiMode() || SessionLibManager.isNormalWithNightMode()) {
            mSessionData?.let { sessionData ->
                if (sessionData.dailySessionMilestone?.isNotEmpty() == true) {
                    mMilestoneDetailsContainer?.show()
                    sessionData.dailySessionMilestone?.toMutableList()?.let {
                        if (mMilestoneStepAdapter == null) {
                            val totalHours =
                                TimeUnit.SECONDS.toHours(it.last().durationToCompleteMilestone)
                                    .toString()
                            val totalResetInterval =
                                TimeUnit.SECONDS.toHours(sessionData.sessionMilestoneResetInterval)
                                    .toString()

                            mTxtMilestoneRewardSubTitle?.let { txtMilestoneRewardSubTitle ->
                                txtMilestoneRewardSubTitle.text = mContext.getString(
                                    R.string.session_lib_milestone_reset_message,
                                    totalHours,
                                    totalResetInterval
                                )
                            }
                            mTxtNightSessionMilestoneRewardSubTitle?.let { txtMilestoneRewardSubTitle ->
                                txtMilestoneRewardSubTitle.text = mContext.getString(
                                    R.string.session_lib_milestone_reset_message,
                                    totalHours,
                                    totalResetInterval
                                )
                            }
                            var milestoneInfo = mContext.getString(
                                R.string.session_lib_earn_an_extra_0_50_every_hour,
                                it.first().rewardForMilestoneInUSD
                            )
                            val currency =
                                if (SessionLibManager.isAppInXPMode()) SessionLibManager.getXpCurrencyValue() else "$"
                            if (SessionLibManager.isAppInXPMode()) {
                                milestoneInfo = milestoneInfo.replace(
                                    "$",
                                    SessionLibManager.getXpCurrencyValue()
                                )
                            }
                            val estimateEarning =
                                mutableListOf("$currency${it.first().rewardForMilestoneInUSD}")
                            mTxtMilestoneRewardInfo?.let { textView ->
                                if (textView.text.isNullOrEmpty()) {
                                    textView.text = milestoneInfo
                                    textView.makeColor(links = estimateEarning)
                                }
                            }
                            mTxtNightSessionMilestoneRewardInfo?.let { textView ->
                                if (textView.text.isNullOrEmpty()) {
                                    textView.text = milestoneInfo
                                    textView.makeColor(links = estimateEarning)
                                }
                            }

                            txtBonusRewardSpentTime?.let { textView ->
                                if (textView.text.isNullOrEmpty()) {
                                    textView.text = mContext.getString(
                                        R.string.session_lib_bonus_reward_hint,
                                        "$currency${it.first().rewardForMilestoneInUSD}"
                                    ).setColoredTextFromHtml(
                                        color = mContext.getColorFromAttr(R.attr.sessionLibHighlightSecondaryColor),
                                        typeface = mContext.getFontFromAttr(R.attr.sessionLibHighlightBoldFontFamily)
                                    )
                                }
                            }
                        }
                        setMileStoneAdapter(sessionData, it)
                    }
                } else {
                    mMilestoneDetailsContainer?.hide()
                }
            }
        }
    }

    private var mMilestoneStepAdapter: SessionLibMilestoneStepAdapter? = null
    private fun setMileStoneAdapter(
        sessionData: SessionLibEarningData, milestones: MutableList<SessionLibMilestone>
    ) {
        val milestoneView: RecyclerView?
        val milestoneViewType: MilestoneViewType
        if (SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession == true) {
            milestoneView = mNightSessionMileStoneProgressBar
            milestoneViewType =
                if (SessionLibManager.isLevelUpMode() || SessionLibManager.isTamagochiMode() || SessionLibManager.isNormalWithNightMode()) {
                    MilestoneViewType.NORMAL_SESSION
                } else {
                    MilestoneViewType.NIGHT_SESSION
                }
        } else {
            milestoneView = mMileStoneProgressBar
            milestoneViewType = MilestoneViewType.NORMAL_SESSION
        }

        milestoneView?.let { mileStoneProgressBar ->
            if (mMilestoneStepAdapter == null) {
                mileStoneProgressBar.removeItemAnimator()
                mMilestoneStepAdapter = SessionLibMilestoneStepAdapter(
                    milestoneViewType = milestoneViewType,
                    milestones
                )
                mileStoneProgressBar.addItemDecoration(
                    SessionLibOverlapItemDecoration(mContext, 6.toPx())
                )
                mileStoneProgressBar.adapter =
                    ConcatAdapter(
                        SessionLibMilestoneStepHeaderAdapter(milestoneViewType = milestoneViewType),
                        mMilestoneStepAdapter
                    )
                sessionData.focusedTimeInSecToday.let { timeSpentInSecs ->
                    mMilestoneStepAdapter?.setCurrentTimeSpent(timeSpentInSecs)
                }
            } else {
                sessionData.focusedTimeInSecToday.let { timeSpentInSecs ->
                    mMilestoneStepAdapter?.updateItems(milestones, timeSpentInSecs)
                }
            }
        }
    }

    private var mChestContainer: ConstraintLayout? = null
    private var mTxtCurrentChestName: AppCompatTextView? = null
    private var mTxtSpendTimeToUnlockChest: AppCompatTextView? = null
    private var mLblSpendTimeToUnlockChest: AppCompatTextView? = null
    private var mLblChestRewarded: AppCompatTextView? = null
    private var mTxtChestReward: AppCompatTextView? = null
    private var mIvChestIcon: AppCompatImageView? = null
    private var mChestReachedProgressBar: ProgressBar? = null
    private var mIvChestNextSteps: AppCompatImageView? = null
    private fun setCurrentChestData(chestConfig: SessionLibChestItem?) {
        if (chestConfig != null) {
            mChestContainer?.show()
            mTxtCurrentChestName?.text = chestConfig.getCurrentChestName(chestConfig.textLabel1)
            mTxtSpendTimeToUnlockChest?.text = chestConfig.getRemainingTime()
            mLblSpendTimeToUnlockChest?.text = chestConfig.getRemainingTimeLabel()
            mLblChestRewarded?.text = chestConfig.textLabel4
            mLblChestRewarded?.isVisible = chestConfig.isChestClaimedToday
            mIvChestNextSteps?.isVisible = !chestConfig.isChestClaimedToday
            mTxtChestReward?.text = chestConfig.getEarnedReward()
            mIvChestIcon?.isSelected = chestConfig.isChestClaimedToday
            mIvChestIcon?.setImageResource(chestConfig.getCurrentChestImage())

            mChestReachedProgressBar?.max = chestConfig.getMaxProgress()
            mChestReachedProgressBar?.progress = chestConfig.getCurrentProgress()
        } else {
            mChestContainer?.show()
        }
    }
}