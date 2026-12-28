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
import com.support.play.module.buildora.EnoraKitEngine
import com.support.play.module.foundation.core.EnoraKitActionAdListener
import com.support.play.module.foundation.plugins.closeAppForcefully
import com.support.play.module.foundation.plugins.lifecycleOwner
import com.support.play.module.foundation.plugins.safeBind
import com.support.play.module.foundation.plugins.toJson
import com.support.play.module.presentation.persona.model.EnoraKitPersona
import com.support.play.module.presentation.revenue.state.EnoraKitUiState
import com.support.playlib.R
import com.support.playlib.foundation.CoreFragment
import com.support.playlib.databinding.FragmentHomeBinding
import com.support.playlib.persistentcache.LocalDataStore
import com.support.playlib.persistentcache.LanguageManager
import com.support.playlib.presentation.activity.HomeActivity
import com.support.playlib.presentation.activity.HomeActivity.Companion.isDebuggerOptionAvailable
import com.support.playlib.presentation.activity.HomeActivity.Companion.isDownloadFeatureAvailable
import com.support.playlib.presentation.activity.HomeActivity.Companion.isFacebookLoginFeatureAvailable
import com.support.playlib.presentation.activity.HomeActivity.Companion.isYoutubeRewardFeatureAvailable
import com.support.playlib.toolkit.handleVisualOverlaps
import com.support.playlib.toolkit.toast
import com.support.playlib.screenlogic.AccountViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HomeFragment : CoreFragment<FragmentHomeBinding>(FragmentHomeBinding::inflate),
    View.OnClickListener, EnoraKitActionAdListener {
    private val TAG = "EnoraKitManager"
    private var sessionLibHomeFragment: Fragment? = null

    // private var mSessionBinding: SessionLibOverlayViewBinding? = null
  /*  private var mHomeBinding: SessionLibFragmentHomeBinding? = null*/
    private val userViewModel: AccountViewModel by viewModels()
    override fun initUI() {
        mBinding?.root?.handleVisualOverlaps(marginInsteadOfPadding = false, Gravity.NO_GRAVITY)
        mBinding?.layoutToolbar?.clickListener = this
        EnoraKitEngine.setMonetizationObserver()
    }

    override fun onDestroy() {
        super.onDestroy()
        EnoraKitEngine.destroyMonetizationObserver()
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
            EnoraKitEngine.getEnoraKitUiState().collectLatest {
                when (it) {
                    is EnoraKitUiState.OnHomePageLoaded -> {
                        Log.e(TAG, "OnHomePageLoaded")
                        it.fragment?.let { fragment ->
                            sessionLibHomeFragment = fragment
                            loadFragment(fragment)
                        }
                    }

                    is EnoraKitUiState.OnHomePageView -> {
                        Log.e(TAG, "OnHomePageView")
                        it.rootView?.safeBind { view ->
                            Log.e(TAG, "OnHomePageView : Created")
                         /*   mHomeBinding = SessionLibFragmentHomeBinding.bind(view)
                            mHomeBinding?.executePendingBindings()*/
                        }
                    }

                    is EnoraKitUiState.OnClickedOnHomeButton -> {
                        Log.e(TAG, "OnClickedOnHomeButton")
                        /*EnoraKitEngine.triggerGeneralAds(
                            AdRequestType.NONE,
                            shouldTryToMuteAdsSound = false,
                            this@HomeFragment
                        )*/
                    }

                    is EnoraKitUiState.OnLibInitialized -> {
                        Log.e(TAG, "OnLibInitialized")
                        checkAndTriggersWebViewFeature()
                    }

                    is EnoraKitUiState.OnSessionStarted -> {
                        Log.e(TAG, "OnSessionStarted")
                        it.sessionPageView?.safeBind { view ->
                            /*mSessionBinding = SessionLibOverlayViewBinding.bind(view)
                            mSessionBinding?.executePendingBindings()*/
                        }
                    }

                    is EnoraKitUiState.OnSessionSmallView -> {
                        Log.e(TAG, "OnSessionSmallView")
                    }

                    is EnoraKitUiState.OnSessionGameStart -> {
                        Log.e(TAG, "OnSessionGameStart")
                        /* invokeWhenReady {
                             findNavController().navigate(HomeFragmentDirections.actionNavHomeToGameFragment())
                         }*/

                        invokeWhenReady {
                            findNavController().navigate(HomeFragmentDirections.actionNavHomeToSessionFragment())
                        }
                    }

                    is EnoraKitUiState.OnLoadNextAssets -> {
                        Log.e(
                            TAG,
                            "OnLoadNextAssets: ${it.currentCharacter}[Lvl:${it.currentLevel}]"
                        )
                    }

                    is EnoraKitUiState.OnSessionEarningData -> {
                        Log.e(TAG, "OnSessionEarningData")
                        it.sessionData?.let { info ->
                            LocalDataStore.setUserDetail(
                                LocalDataStore.getUserDetail()?.apply {
                                    coinBalance = info.currentEarningsData.userCredits
                                    userBalance = info.currentEarningsData.userCreditsInUSD
                                    userBalanceDouble =
                                        info.currentEarningsData.userCreditsInUSD
                                })
                        }
                    }

                    is EnoraKitUiState.OnEarnedAdditionalReward -> {
                        Log.e(TAG, "OnEarnedAdditionalReward")
                        it.earnedCredits?.let { earnedCredits ->
                            LocalDataStore.setUserDetail(
                                LocalDataStore.getUserDetail()?.apply {
                                    coinBalance = earnedCredits.credits
                                    userBalance = earnedCredits.userBalance.toFloat()
                                    userBalanceDouble =
                                        earnedCredits.userBalanceDouble.toFloat()
                                })
                        }
                    }

                    is EnoraKitUiState.OnUpdateUserEarningInfo -> {
                        Log.e(TAG, "OnUpdateUserEarningInfo")
                        userViewModel.getUserInfo(onSuccess = {}, onFailure = {})
                    }

                    is EnoraKitUiState.OnSessionEnded -> {
                        Log.e(TAG, "OnSessionEnded")
                    }

                    is EnoraKitUiState.OnCloseAppForcefully -> {
                        Log.e(TAG, "OnCloseAppToSecurityReason")
                        activity?.closeAppForcefully()
                    }

                    is EnoraKitUiState.OnEnabledDownloadFeature -> {
                        Log.e(TAG, "OnEnabledDownloadFeature : ${it.isAvailable}")
                        if (LocalDataStore.isOnProduction() && it.isAvailable) {
                            isDownloadFeatureAvailable = true
                            mBinding?.layoutToolbar?.showDownloadFeature =
                                isDownloadFeatureAvailable
                        }
                    }

                    is EnoraKitUiState.OnEnabledDebugOption -> {
                        Log.e(TAG, "OnEnabledDebugOption")
                        if (LocalDataStore.isOnProduction()) {
                            isDebuggerOptionAvailable = true
                            mBinding?.layoutToolbar?.showAdDebuggerOption =
                                isDebuggerOptionAvailable
                        }
                    }

                    is EnoraKitUiState.OnEnabledFacebookLoginFeature -> {
                        Log.e(TAG, "OnEnabledFacebookLoginFeature")
                        if (LocalDataStore.isOnProduction()) {
                            isFacebookLoginFeatureAvailable = it.shouldShow  /*true*/
                            mBinding?.layoutToolbar?.showFacebookLoginFeature =
                                isFacebookLoginFeatureAvailable
                        }
                    }

                    is EnoraKitUiState.OnEnabledYoutubeRewardFeature -> {
                        Log.e(TAG, "OnEnabledYoutubeRewardFeature")
                        if (LocalDataStore.isOnProduction()) {
                            isYoutubeRewardFeatureAvailable = it.isFeatureViable /*true*/
                            mBinding?.layoutToolbar?.showYoutubeRewardFeature =
                                isYoutubeRewardFeatureAvailable
                        }
                    }

                    is EnoraKitUiState.OnPendingRewardFaceTecVerification -> {
                        Log.e(TAG, "OnPendingRewardFaceTecVerification")
                    }

                    is EnoraKitUiState.OnEnoraKitFailure -> {
                        Log.e(TAG, "OnSessionLibFailure")
                    }

                    is EnoraKitUiState.OnTriggerOtherChildAppFlow -> {
                        Log.e(TAG, "OnTriggerOtherChildAppFlow")
                    }

                    is EnoraKitUiState.OnCharacterSelectionDetailsPageView -> {
                        Log.e(TAG, "OnCharacterSelectionDetailsView")
                    }

                    is EnoraKitUiState.OnCharacterSelectionHomePageView -> {
                        Log.e(TAG, "OnCharacterSelectionHomeView")
                    }

                    is EnoraKitUiState.OnTriggerReferralFlow -> {
                        Log.e(TAG, "OnTriggerReferralFlow")
                        activity?.let { act ->
                            (act as HomeActivity).changeTab(R.id.navReferral)
                        }
                    }

                    is EnoraKitUiState.EnabledTamagotchiFlow -> {
                        Log.e(TAG, "OnHomePageLoaded")
                        toast("EnabledTamagotchiFlow")

                        lifecycleScope.launch {
                            delay(33000)
                            EnoraKitEngine.resetTamagotchiTimer()
                        }
                    }

                    is EnoraKitUiState.OnTriggerCharacterSelection -> {
                        Log.e(TAG, "OnTriggerCharacterSelection")
                        EnoraKitEngine.startSessionFromChildApp(getCharacterList()[0].characterId)
                    }

                    is EnoraKitUiState.OnForceRestartTrigger -> {
                        Log.e(TAG, "OnForceRestartTrigger")
                        toast("OnForceRestartTrigger")
                    }

                    is EnoraKitUiState.OnAppTransferFirebaseEvent -> {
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
            LocalDataStore.getSessionUserInfo()?.let { user ->
                EnoraKitEngine.getSessionHomeFragment(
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

    private fun getCharacterList(): MutableList<EnoraKitPersona> {
        val items: ArrayList<EnoraKitPersona> = ArrayList()
        items.add(
            EnoraKitPersona(
                characterId = "character_1",
                title = "Nyx, The Phantom Blade",
                description = "Silent as the night and deadly as a shadow, Nyx is a master of speed and precision. Her dual-wielding daggers slice through enemies before they even sense her presence. With unmatched agility and a relentless pursuit of treasure, she is both a ghost and a nightmare to those who stand in her way.",
            )
        )
        items.add(
            EnoraKitPersona(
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
                EnoraKitEngine.openDownloadFeature()
            }

            mBinding?.layoutToolbar?.btnAdDebugger -> {
                EnoraKitEngine.openDebuggerOption()
            }

            mBinding?.layoutToolbar?.btnFacebookLogin -> {
                EnoraKitEngine.openFacebookLoginFeature()
            }

            mBinding?.layoutToolbar?.btnYoutube -> {
                EnoraKitEngine.openYouTubeRewardFeature()
            }

            mBinding?.layoutToolbar?.btnSettings -> {
                showLanguageDialog(LanguageManager.getLanguage()) {
                    lifecycleScope.launch {
                        LanguageManager.setLanguage(it)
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
        EnoraKitEngine.checkAndTriggersWebViewFeature(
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