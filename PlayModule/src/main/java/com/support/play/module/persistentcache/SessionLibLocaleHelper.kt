package com.support.play.module.persistentcache

import android.annotation.TargetApi
import android.content.Context
import android.os.Build
import com.support.play.module.buildora.SessionLibManager
import java.util.Locale

internal object SessionLibLocaleHelper {
    fun onAttach(context: Context): Context {
        var locale = SessionLibManager.baseAppLanguageCode
        if (locale.isEmpty()) {
            locale = "en"
        }
        return setLocale(context, locale)
    }

    private fun setLocale(context: Context, language: String?): Context {
        return updateResources(context, language)
    }

    @TargetApi(Build.VERSION_CODES.N)
    private fun updateResources(context: Context, language: String?): Context {
        val locale = Locale(language ?: "en")
        Locale.setDefault(locale)
        val configuration = context.resources.configuration
        configuration.setLocale(locale)
        return context.createConfigurationContext(configuration)
    }

    @Suppress("DEPRECATION")
    private fun updateResourcesLegacy(context: Context, language: String?): Context {
        val locale = Locale(language!!)
        Locale.setDefault(locale)
        val resources = context.resources
        val configuration = resources.configuration
        configuration.locale = locale
        resources.updateConfiguration(configuration, context.resources.displayMetrics)
        return context
    }
}