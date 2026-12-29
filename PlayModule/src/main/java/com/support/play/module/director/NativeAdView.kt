package com.support.play.module.director

import android.util.Log
import android.view.LayoutInflater
import android.widget.FrameLayout
import com.revenuekit.coredata.sponsor.AdContent
import com.revenuekit.coredata.sponsor.FacebookCPMMode
import org.jetbrains.annotations.NotNull
import com.revenuekit.coredata.sponsor.FacebookNativeLargeAdsProvider
import com.revenuekit.coredata.sponsor.EventLogListener
import com.revenuekit.coredata.sponsor.MonotoreType

/**
 * If You are using AdsRowNativeAdBinding then it will be default layout of loading givveWay Layout
 * if you are using ad_large_view then it will take empty constrain layout and add AdView runtime @Ref Check Com.Givvy App Class LeaderboardRankingsAdapter
 * **/
internal class NativeAdView(
    private val binding: FrameLayout?,
    private val layoutInflater: LayoutInflater,
    @NotNull private val nativeAdName: String
) {
    fun bind(position: Int) {

        FacebookNativeLargeAdsProvider.getLargeAdsLoader()?.setLogEventsListener(object :
            EventLogListener {

            override fun onInit() {
                Log.e("NativeAd", "onInit")
            }

            override fun onAsyncInit() {
                Log.e("NativeAd", "onAsyncInit")
            }

            override fun onAlreadyInit() {
                Log.e("NativeAd", "onAlreadyInit")
            }

            override fun onAdLoading() {
                Log.e("NativeAd", "onAdLoading")
            }

            override fun onAdLoaded() {
                Log.e("NativeAd", "onAdLoaded")
            }

            override fun onAdLoadingError(errorCode: Int) {
                Log.e("NativeAd", "onAdLoadingError")
            }

            override fun onLoadingInternalError(errorMessage: String) {
                Log.e("NativeAd", "onLoadingInternalError")
            }

            override fun onAdShown(source: String) {
                Log.e("NativeAd", "onAdShown")
            }

            override fun onReusedAdViewPrepared() {
                Log.e("NativeAd", "onReusedAdViewPrepared")
            }

            override fun onReusedAdViewForced(
                forceAdPublish: Boolean,
                hasRequestExpired: Boolean,
                cpmType: FacebookCPMMode?,
                errorRetries: Int,
                errorCode: Int
            ) {
                Log.e("NativeAd", "onReusedAdViewForced")
            }

            override fun onNewAdViewPrepared() {
                Log.e("NativeAd", "onNewAdViewPrepared")
            }

            override fun onAdCached() {
                Log.e("NativeAd", "onAdCached")
            }

            override fun onInvalidatedShownAd() {
                Log.e("NativeAd", "onInvalidatedShownAd")
            }

            override fun onAdLoadExpiry() {
                Log.e("NativeAd", "onAdLoadExpiry")
            }

            override fun onAdClicked(source: String) {
                Log.e("NativeAd", "onAdClicked")
            }
        })

        val largeLoader = AdContent.getLargeMedsLoader()

        binding?.let {
            largeLoader?.requestNewAd(
                layoutInflater,
                it,
                "",
                null,
                MonotoreType.LARGE,
                null,
                false
            )
        }

       /* binding?.context?.let { largeLoader?.attackContext(it) }
        largeLoader?.startAsyncInit()
        largeLoader?.loadNewAdIfNeeded()*/
    }
}