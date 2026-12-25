package com.support.play.module.persistentcache

import android.content.Context
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.persistentcache.SessionLibPreferenceManager.Companion.getInstance
import com.support.play.module.persistentcache.SessionLibSharedPrefConstant.SESSION_LIB_CHARACTER_ID
import com.support.play.module.persistentcache.SessionLibSharedPrefConstant.SESSION_LIB_HAS_NIGHT_SESSION
import com.support.play.module.persistentcache.SessionLibSharedPrefConstant.SESSION_LIB_IS_APP_RESTARTING
import com.support.play.module.persistentcache.SessionLibSharedPrefConstant.SESSION_LIB_NIGHT_SESSION_MODE
import com.support.play.module.persistentcache.SessionLibSharedPrefConstant.SESSION_LIB_SESSION_STATE
import com.support.play.module.persistentcache.SessionLibSharedPrefConstant.SESSION_LIB_TAMAGOTCHI_TIME
import com.support.play.module.persistentcache.SessionLibSharedPrefConstant.SESSION_LIB_YOUTUBE_CASE_RUNNING
import com.support.play.module.persistentcache.SessionLibSharedPrefConstant.SHOW_OVERLAY_TRANSPARENT

internal class SessionLibLocalCache(private val context: Context) {
    companion object {
        var sessionLibLocalCache: SessionLibLocalCache? = null
    }

    fun initDataHelper(): SessionLibLocalCache? {
        if (sessionLibLocalCache == null) sessionLibLocalCache = SessionLibLocalCache(context)
        return sessionLibLocalCache
    }

    fun logout() {
        getInstance(context).clearPreference(context)
    }

    var isAppRestarting: Boolean
        get() {
            return getInstance(context).getBoolean(SESSION_LIB_IS_APP_RESTARTING, false)
        }
        set(value) {
            return getInstance(context).putBoolean(SESSION_LIB_IS_APP_RESTARTING, value)
        }

    var hasActiveSession: Boolean
        get() {
            return getInstance(context).getBoolean(SESSION_LIB_SESSION_STATE, false)
        }
        set(value) {
            return getInstance(context).putBoolean(SESSION_LIB_SESSION_STATE, value)
        }

    var hasActiveNightSession: Boolean
        get() {
            return getInstance(context).getBoolean(SESSION_LIB_HAS_NIGHT_SESSION, false)
        }
        set(value) {
            return getInstance(context).putBoolean(SESSION_LIB_HAS_NIGHT_SESSION, value)
        }

    var hasNightSessionLightMode: Boolean
        get() {
            return getInstance(context).getBoolean(SESSION_LIB_NIGHT_SESSION_MODE, false)
        }
        set(value) {
            return getInstance(context).putBoolean(SESSION_LIB_NIGHT_SESSION_MODE, value)
        }


    //TODO (Pause and Resume session cycle on youtube case)
    var hasYoutubeCase: Boolean
        get() {
            return getInstance(context).getBoolean(SESSION_LIB_YOUTUBE_CASE_RUNNING, false)
        }
        set(value) {
            return getInstance(context).putBoolean(SESSION_LIB_YOUTUBE_CASE_RUNNING, value)
        }

    var characterId: String?
        get() {
            return getInstance(context).getString(SESSION_LIB_CHARACTER_ID, null)
        }
        set(value) {
            return getInstance(context).putString(SESSION_LIB_CHARACTER_ID, value)
        }

    var tamagotchiProgressTime: Int
        get() {
            return getInstance(context).getInt(SESSION_LIB_TAMAGOTCHI_TIME, SessionLibManager.baseAppTamagotchiModeHappinessTime)
        }
        set(value) {
            return getInstance(context).putInt(SESSION_LIB_TAMAGOTCHI_TIME, value)
        }

    fun startSession(character: String?) {
        hasActiveSession = true
        hasYoutubeCase = false
        characterId = character
    }

    fun pauseSession() {
        hasYoutubeCase = true
    }

    fun resumeSession() {
        hasYoutubeCase = false
    }

    fun endSession() {
        hasYoutubeCase = false
        hasActiveSession = false
        characterId = null
    }

    var isOverlayTransparent: Boolean
        get() {
            return getInstance(context).getBoolean(SHOW_OVERLAY_TRANSPARENT, false)
        }
        set(value) {
            return getInstance(context).putBoolean(SHOW_OVERLAY_TRANSPARENT, value)
        }
}