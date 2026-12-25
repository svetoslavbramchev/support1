package com.support.play.module.persistentcache

import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import android.os.Build
import androidx.core.content.edit
import com.support.play.module.persistentcache.SessionLibSharedPrefConstant.SESSION_LIB_PREF_NAME

internal class SessionLibPreferenceManager {

    companion object {
        private var instance: SessionLibPreferenceManager? = null
        fun getInstance(context: Context): SessionLibPreferenceManager {
            return instance ?: synchronized(this) {
                instance ?: SessionLibPreferenceManager(context).also { instance = it }
            }
        }
    }

    private var sp: SharedPreferences

    private constructor(context: Context) {
        sp=context.getSharedPreferences(SESSION_LIB_PREF_NAME,MODE_PRIVATE)
    }

    fun putString(key: String, value: String?) {
        sp.edit { putString(key, value) }
    }

    fun getString(key: String): String? {
        return sp.getString(key, "")
    }

    fun getString(key: String, defaultString: String?): String? {
        return sp.getString(key, defaultString)
    }

    fun putBoolean(key: String, value: Boolean) {
        sp.edit { putBoolean(key, value) }
    }

    fun getBoolean(key: String): Boolean {
        return sp.getBoolean(key, false)
    }

    fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return sp.getBoolean(key, defaultValue)
    }

    fun putLong(key: String, value: Long) {
        sp.edit { putLong(key, value) }
    }

    fun getLong(key: String): Long {
        return sp.getLong(key, 0)
    }

    fun removeKey(key: String) {
        sp.edit { remove(key) }
    }

    fun putFloat(key: String, value: Float) {
        sp.edit { putFloat(key, value) }
    }

    fun getFloat(key: String, default: Float = 0f): Float {
        return sp.getFloat(key, default)
    }

    fun putInt(key: String, value: Int) {
        sp.edit { putInt(key, value) }
    }

    fun getInt(key: String, default: Int = 0): Int {
        return sp.getInt(key, default)
    }

    fun clearPreference(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.deleteSharedPreferences(SessionLibSharedPrefConstant.SESSION_LIB_PREF_NAME)
        } else {
            val sharedPref = context.getSharedPreferences(SessionLibSharedPrefConstant.SESSION_LIB_PREF_NAME, Context.MODE_PRIVATE)
            sharedPref.edit { clear() }
        }
    }
}