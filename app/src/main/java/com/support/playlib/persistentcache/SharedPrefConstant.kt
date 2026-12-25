package com.support.playlib.persistentcache

import com.support.playlib.BuildConfig


object SharedPrefConstant {
    const val PREF_NAME = BuildConfig.APPLICATION_ID
    const val USER_DETAILS = "user_details"
    const val APP_CONFIG = "app_config"
    const val USER_CONFIG = "user_config"
    const val SESSION_ID = "session_id"
    const val APP_LANGUAGE="app_language"
}
