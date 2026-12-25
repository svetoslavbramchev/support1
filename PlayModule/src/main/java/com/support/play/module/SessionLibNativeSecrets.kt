package com.support.play.module

internal object SessionLibNativeSecrets {
    fun getServerURL() = BuildConfig.SERVER_URL
    fun getGeneralURL() = BuildConfig.GENERAL_SERVER_URL

    fun getReferralURL() = BuildConfig.REFERRAL_SERVER_URL
    fun getAESKey() = BuildConfig.AES_KEY

    fun getAESReferralKey() = BuildConfig.AES_REFERRAL_KEY
}