package com.support.play.module.foundation.network


import java.net.HttpURLConnection.HTTP_BAD_REQUEST
import java.net.HttpURLConnection.HTTP_CREATED
import java.net.HttpURLConnection.HTTP_OK

internal object SessionLibApiEndpoints {

    //headers
    const val HEADER_LANGUAGE = "language"
    const val HEADER_PACKAGE_NAME = "packageName"
    const val HEADER_VERSION = "version"
    const val HEADER_VERSION_CODE = "versionCode"
    const val HEADER_CURRENCY = "currency"
    const val HEADER_SESSION = "authcode"
    const val HEADER_EMULATOR = "isDeviceEmulator"
    const val HEADER_SESSION_VERSION_NAME = "sessionVersionName"

    // response code
    const val RESPONSE_OK = HTTP_OK
    const val RESPONSE_CREATED = HTTP_CREATED
    const val RESPONSE_ERROR = HTTP_BAD_REQUEST
    const val RESPONSE_VERTS_ERROR = 444
    const val ERROR_CODE_SSL = 499
    const val ERROR_CODE_DEV_MODE = 498
    const val ERROR_CODE_CRITICAL_SECURITY_VIOLATION = 497

    /**
     * Session APis
     */
    const val CREATE_NEW_SESSION = "createNewSession"
    const val GET_ACTIVE_SESSION = "getActiveSession"
    const val SAVE_FOCUSED_TIME = "saveFocusedTime"

    const val LEVEL_UP_SESSION = "levelUpSession"
    const val END_SESSION = "endActiveSession"

    const val GET_CYCLIC_AD_REWARD = "getCycleAdsReward"
    const val GET_SESSION_MILESTONE_REWARD = "getSessionMilestoneReward"

    const val GET_SESSION_LIB_CONFIG = "getSessionLibConfig"

    const val GET_NEW_APPS_CONFIG = "getNewAppsConfig"
    const val GET_CHEST_CONFIG = "getChestRewardData"

    const val GET_GIVEAWAY_CONFIG = "getReferralGiveaways"
    const val SEND_YOUTUBE_PLAYBACK_LOGS = "youtubePlaybackLog"

    /**
     * My referrals
     */
    const val GET_MY_REFERRALS = "getUserReferrals"
}
