package com.support.play.module.persistentcache

import com.support.play.module.buildora.SessionLibManager

internal object SessionLibSharedPrefConstant {
    internal val SESSION_LIB_PREF_NAME = SessionLibManager.baseAppPackageName.plus(".session.lib.new")
    internal const val SESSION_LIB_SESSION_STATE = "have_active_session"
    internal const val SESSION_LIB_YOUTUBE_CASE_RUNNING = "have_youtube_running_session"
    internal const val SHOW_OVERLAY_TRANSPARENT = "show_overlay_transparent"
    internal const val SESSION_LIB_IS_APP_RESTARTING = "is_worker_restarting_app"
    internal const val SESSION_LIB_CHARACTER_ID = "selected_character_id"
    internal const val SESSION_LIB_HAS_NIGHT_SESSION = "has_active_night_session"
    internal const val SESSION_LIB_NIGHT_SESSION_MODE = "night_session_mode"

    internal const val SESSION_LIB_TAMAGOTCHI_TIME = "tamagotchi_time"

    internal const val REQUEST_KEY = "my_request_key"
    internal const val REQUEST_DOUBLE_REVENUE = "open_double_revenue_feature"
}
