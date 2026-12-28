package com.support.play.module.foundation.core

import androidx.annotation.Keep

@Keep
interface EnoraKitActionAdListener {
    fun interstitialAdsCompleted()
    fun rewardAdsCompleted()
    fun interstitialAdsFail()
    fun rewardAdsFailed()
    fun adsNotLoaded()
    fun onAdLimitReached()
    fun onAdFailedToShow()
    fun onAdShown()
    fun onInterstitialAdHidden()
    fun onAdLoad()
    fun onRewarded()
    fun onAdFailed()
    fun onAdLoaded()
}