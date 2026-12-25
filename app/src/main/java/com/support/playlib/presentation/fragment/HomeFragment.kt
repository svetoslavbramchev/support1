package com.support.playlib.presentation.fragment

import android.util.Log
import android.view.Gravity
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.foundation.base.RewardAdsListener
import com.support.play.module.foundation.extension.closeAppForcefully
import com.support.play.module.foundation.extension.lifecycleOwner
import com.support.play.module.foundation.extension.safeBind
import com.support.play.module.foundation.extension.toJson
import com.support.play.module.presentation.character.model.SessionLibCharacter
import com.support.play.module.presentation.earning.state.SessionLibUiState
import com.support.playlib.R
import com.support.playlib.foundation.BaseFragment
import com.support.playlib.databinding.FragmentHomeBinding
import com.support.playlib.persistentcache.LocalDataHelper
import com.support.playlib.persistentcache.LocaleHelper
import com.support.playlib.presentation.activity.MainActivity
import com.support.playlib.presentation.activity.MainActivity.Companion.isDebuggerOptionAvailable
import com.support.playlib.presentation.activity.MainActivity.Companion.isDownloadFeatureAvailable
import com.support.playlib.presentation.activity.MainActivity.Companion.isFacebookLoginFeatureAvailable
import com.support.playlib.presentation.activity.MainActivity.Companion.isYoutubeRewardFeatureAvailable
import com.support.playlib.toolkit.handleVisualOverlaps
import com.support.playlib.toolkit.toast
import com.support.playlib.screenlogic.UserViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HomeFragment : BaseFragment<FragmentHomeBinding>(FragmentHomeBinding::inflate),
    View.OnClickListener, RewardAdsListener {
    private val TAG = "SessionLibManager"
    private var sessionLibHomeFragment: Fragment? = null

    // private var mSessionBinding: SessionLibOverlayViewBinding? = null
  /*  private var mHomeBinding: SessionLibFragmentHomeBinding? = null*/
    private val userViewModel: UserViewModel by viewModels()
    override fun initUI() {
        mBinding?.root?.handleVisualOverlaps(marginInsteadOfPadding = false, Gravity.NO_GRAVITY)
        mBinding?.layoutToolbar?.clickListener = this
        SessionLibManager.setMonetizationObserver()
    }

    override fun onDestroy() {
        super.onDestroy()
        SessionLibManager.destroyMonetizationObserver()
    }

    override fun initDATA() {
        mBinding?.layoutToolbar?.showAdDebuggerOption = isDebuggerOptionAvailable
        mBinding?.layoutToolbar?.showDownloadFeature = isDownloadFeatureAvailable
        mBinding?.layoutToolbar?.showFacebookLoginFeature = isFacebookLoginFeatureAvailable
        mBinding?.layoutToolbar?.showYoutubeRewardFeature = isYoutubeRewardFeatureAvailable
        sessionLibHomeFragment
            ?.also {
                loadFragment(it)
            }
            ?: run {
                observeSessionEvents()
                requestToLoadHomeFragment()
            }
    }

    private fun observeSessionEvents() {
        lifecycleScope.launch {
            //viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            SessionLibManager.getSessionLibUiState().collectLatest {
                when (it) {
                    is SessionLibUiState.OnHomePageLoaded -> {
                        Log.e(TAG, "OnHomePageLoaded")
                        it.fragment?.let { fragment ->
                            sessionLibHomeFragment = fragment
                            loadFragment(fragment)
                        }
                    }

                    is SessionLibUiState.OnHomePageView -> {
                        Log.e(TAG, "OnHomePageView")
                        it.rootView?.safeBind { view ->
                            Log.e(TAG, "OnHomePageView : Created")
                         /*   mHomeBinding = SessionLibFragmentHomeBinding.bind(view)
                            mHomeBinding?.executePendingBindings()*/
                        }
                    }

                    is SessionLibUiState.OnClickedOnHomeButton -> {
                        Log.e(TAG, "OnClickedOnHomeButton")
                        /*SessionLibManager.triggerGeneralAds(
                            AdRequestType.NONE,
                            shouldTryToMuteAdsSound = false,
                            this@HomeFragment
                        )*/
                    }

                    is SessionLibUiState.OnLibInitialized -> {
                        Log.e(TAG, "OnLibInitialized")
                        checkAndTriggersWebViewFeature()
                    }

                    is SessionLibUiState.OnSessionStarted -> {
                        Log.e(TAG, "OnSessionStarted")
                        it.sessionPageView?.safeBind { view ->
                            /*mSessionBinding = SessionLibOverlayViewBinding.bind(view)
                            mSessionBinding?.executePendingBindings()*/
                        }
                    }

                    is SessionLibUiState.OnSessionSmallView -> {
                        Log.e(TAG, "OnSessionSmallView")
                    }

                    is SessionLibUiState.OnSessionGameStart -> {
                        Log.e(TAG, "OnSessionGameStart")
                        /* invokeWhenReady {
                             findNavController().navigate(HomeFragmentDirections.actionNavHomeToGameFragment())
                         }*/

                        invokeWhenReady {
                            findNavController().navigate(HomeFragmentDirections.actionNavHomeToSessionFragment())
                        }
                    }

                    is SessionLibUiState.OnLoadNextAssets -> {
                        Log.e(
                            TAG,
                            "OnLoadNextAssets: ${it.currentCharacter}[Lvl:${it.currentLevel}]"
                        )
                    }

                    is SessionLibUiState.OnSessionEarningData -> {
                        Log.e(TAG, "OnSessionEarningData")
                        it.sessionData?.let { info ->
                            LocalDataHelper.setUserDetail(
                                LocalDataHelper.getUserDetail()?.apply {
                                    coinBalance = info.currentEarningsData.userCredits
                                    userBalance = info.currentEarningsData.userCreditsInUSD
                                    userBalanceDouble =
                                        info.currentEarningsData.userCreditsInUSD
                                })
                        }
                    }

                    is SessionLibUiState.OnEarnedAdditionalReward -> {
                        Log.e(TAG, "OnEarnedAdditionalReward")
                        it.earnedCredits?.let { earnedCredits ->
                            LocalDataHelper.setUserDetail(
                                LocalDataHelper.getUserDetail()?.apply {
                                    coinBalance = earnedCredits.credits
                                    userBalance = earnedCredits.userBalance.toFloat()
                                    userBalanceDouble =
                                        earnedCredits.userBalanceDouble.toFloat()
                                })
                        }
                    }

                    is SessionLibUiState.OnUpdateUserEarningInfo -> {
                        Log.e(TAG, "OnUpdateUserEarningInfo")
                        userViewModel.getUserInfo(onSuccess = {}, onFailure = {})
                    }

                    is SessionLibUiState.OnSessionEnded -> {
                        Log.e(TAG, "OnSessionEnded")
                    }

                    is SessionLibUiState.OnCloseAppForcefully -> {
                        Log.e(TAG, "OnCloseAppToSecurityReason")
                        activity?.closeAppForcefully()
                    }

                    is SessionLibUiState.OnEnabledDownloadFeature -> {
                        Log.e(TAG, "OnEnabledDownloadFeature : ${it.isAvailable}")
                        if (LocalDataHelper.isOnProduction() && it.isAvailable) {
                            isDownloadFeatureAvailable = true
                            mBinding?.layoutToolbar?.showDownloadFeature =
                                isDownloadFeatureAvailable
                        }
                    }

                    is SessionLibUiState.OnEnabledDebugOption -> {
                        Log.e(TAG, "OnEnabledDebugOption")
                        if (LocalDataHelper.isOnProduction()) {
                            isDebuggerOptionAvailable = true
                            mBinding?.layoutToolbar?.showAdDebuggerOption =
                                isDebuggerOptionAvailable
                        }
                    }

                    is SessionLibUiState.OnEnabledFacebookLoginFeature -> {
                        Log.e(TAG, "OnEnabledFacebookLoginFeature")
                        if (LocalDataHelper.isOnProduction()) {
                            isFacebookLoginFeatureAvailable = it.shouldShow  /*true*/
                            mBinding?.layoutToolbar?.showFacebookLoginFeature =
                                isFacebookLoginFeatureAvailable
                        }
                    }

                    is SessionLibUiState.OnEnabledYoutubeRewardFeature -> {
                        Log.e(TAG, "OnEnabledYoutubeRewardFeature")
                        if (LocalDataHelper.isOnProduction()) {
                            isYoutubeRewardFeatureAvailable = it.isFeatureViable /*true*/
                            mBinding?.layoutToolbar?.showYoutubeRewardFeature =
                                isYoutubeRewardFeatureAvailable
                        }
                    }

                    is SessionLibUiState.OnPendingRewardFaceTecVerification -> {
                        Log.e(TAG, "OnPendingRewardFaceTecVerification")
                    }

                    is SessionLibUiState.OnSessionLibFailure -> {
                        Log.e(TAG, "OnSessionLibFailure")
                    }

                    is SessionLibUiState.OnTriggerOtherChildAppFlow -> {
                        Log.e(TAG, "OnTriggerOtherChildAppFlow")
                    }

                    is SessionLibUiState.OnCharacterSelectionDetailsPageView -> {
                        Log.e(TAG, "OnCharacterSelectionDetailsView")
                    }

                    is SessionLibUiState.OnCharacterSelectionHomePageView -> {
                        Log.e(TAG, "OnCharacterSelectionHomeView")
                    }

                    is SessionLibUiState.OnTriggerReferralFlow -> {
                        Log.e(TAG, "OnTriggerReferralFlow")
                        activity?.let { act ->
                            (act as MainActivity).changeTab(R.id.navReferral)
                        }
                    }

                    is SessionLibUiState.EnabledTamagotchiFlow -> {
                        Log.e(TAG, "OnHomePageLoaded")
                        toast("EnabledTamagotchiFlow")

                        lifecycleScope.launch {
                            delay(33000)
                            SessionLibManager.resetTamagotchiTimer()
                        }
                    }

                    is SessionLibUiState.OnTriggerCharacterSelection -> {
                        Log.e(TAG, "OnTriggerCharacterSelection")
                        SessionLibManager.startSessionFromChildApp(getCharacterList()[0].characterId)
                    }

                    is SessionLibUiState.OnForceRestartTrigger -> {
                        Log.e(TAG, "OnForceRestartTrigger")
                        toast("OnForceRestartTrigger")
                    }

                    is SessionLibUiState.OnAppTransferFirebaseEvent -> {
                        Log.e(
                            TAG,
                            "OnAppTransferFirebaseEvent : ${it.appTransferFirebaseEvent.toJson()}"
                        )
                    }

                    else -> {}

                }
            }
            //}
        }
    }

    private fun requestToLoadHomeFragment() {
        requireContext().lifecycleOwner()?.let {
            LocalDataHelper.getSessionUserInfo()?.let { user ->
                SessionLibManager.getSessionHomeFragment(
                    lifecycleOwner = it,
                    userInfo = user,
                    characters = null/*getCharacterList()*/,
                    shouldShowAdsBeforeSession = false,
                    shouldShowAdLabel = true,
                    shouldShowCharacterSelectionFromChildApp = false,
                    baseAppLoadingView = activity?.findViewById(R.id.layoutLoadingView)
                )
            }
        }
    }

    private fun getCharacterList(): MutableList<SessionLibCharacter> {
        val items: ArrayList<SessionLibCharacter> = ArrayList()
        items.add(
            SessionLibCharacter(
                characterId = "character_1",
                title = "Nyx, The Phantom Blade",
                description = "Silent as the night and deadly as a shadow, Nyx is a master of speed and precision. Her dual-wielding daggers slice through enemies before they even sense her presence. With unmatched agility and a relentless pursuit of treasure, she is both a ghost and a nightmare to those who stand in her way.",
            )
        )
        items.add(
            SessionLibCharacter(
                characterId = "character_2",
                title = "Raven, The Shadow Reaper",
                description = "A figure of darkness and death, Raven is a cold-blooded warrior who strikes with brutal efficiency. Armed with a curved blade and throwing knives, he eliminates foes from both close and long range. His strength and cunning make him an unstoppable force on the hunt for treasure and vengeance.",
            )
        )
        items.addAll(items)
        return items
    }

    private fun loadFragment(fragment: Fragment) {
        val manager: FragmentManager = childFragmentManager
        val transaction: FragmentTransaction = manager.beginTransaction()
        transaction.replace(R.id.layoutSessionContainer, fragment)
        transaction.commitAllowingStateLoss()
    }

    override fun onClick(view: View?) {
        when (view) {
            mBinding?.layoutToolbar?.btnDownloadFeature -> {
                SessionLibManager.openDownloadFeature()
            }

            mBinding?.layoutToolbar?.btnAdDebugger -> {
                SessionLibManager.openDebuggerOption()
            }

            mBinding?.layoutToolbar?.btnFacebookLogin -> {
                SessionLibManager.openFacebookLoginFeature()
            }

            mBinding?.layoutToolbar?.btnYoutube -> {
                SessionLibManager.openYouTubeRewardFeature()
            }

            mBinding?.layoutToolbar?.btnSettings -> {
                showLanguageDialog(LocaleHelper.getLanguage()) {
                    lifecycleScope.launch {
                        LocaleHelper.setLanguage(it)
                        /* delay(200)
                         activity?.forceRestart()*/
                    }
                }
                /*lifecycleScope.launch {
                    activity?.forceRestart()
                }*/
            }
        }
    }


    override fun interstitialAdsCompleted() {
        Log.e("ADS_CALLBACK", "interstitialAdsCompleted")
    }

    override fun rewardAdsCompleted() {
        Log.e("ADS_CALLBACK", "rewardAdsCompleted")

    }

    override fun interstitialAdsFail() {
        Log.e("ADS_CALLBACK", "interstitialAdsFail")

    }

    override fun rewardAdsFailed() {
        Log.e("ADS_CALLBACK", "rewardAdsFailed")

    }

    override fun adsNotLoaded() {
        Log.e("ADS_CALLBACK", "adsNotLoaded")

    }

    override fun onAdLimitReached() {
        Log.e("ADS_CALLBACK", "onAdLimitReached")

    }

    override fun onAdFailedToShow() {
        Log.e("ADS_CALLBACK", "onAdFailedToShow")

    }

    override fun onAdShown() {
        Log.e("ADS_CALLBACK", "onAdShown")

    }

    override fun onInterstitialAdHidden() {
        Log.e("ADS_CALLBACK", "onInterstitialAdHidden")

    }

    override fun onAdLoad() {
        Log.e("ADS_CALLBACK", "onAdLoad")
    }

    override fun onRewarded() {
        Log.e("ADS_CALLBACK", "onRewarded")
    }

    override fun onAdFailed() {
        Log.e("ADS_CALLBACK", "onAdFailed")
    }

    override fun onAdLoaded() {
        Log.e("ADS_CALLBACK", "onAdLoaded")
    }

    private fun checkAndTriggersWebViewFeature() {
        SessionLibManager.checkAndTriggersWebViewFeature(
            onUpdateCoins = {
                Log.e("WebViewFeature", "onUpdateCoins")
            },
            onWebViewClosed = {
                Log.e("WebViewFeature", "onWebViewClosed")
            },
            onLoadingProgress = { isLoading ->
                Log.e("WebViewFeature", "onLoadingProgress - $isLoading")
            }
        )
    }
}