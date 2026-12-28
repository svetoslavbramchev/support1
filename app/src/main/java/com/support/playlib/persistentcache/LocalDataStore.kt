package com.support.playlib.persistentcache

import com.support.play.module.foundation.entities.EnoraKitAccountDetails
import com.support.playlib.persistentcache.SettingsStore.Companion.getInstance
import com.support.playlib.persistentcache.PreferenceKeys.SESSION_ID
import com.support.playlib.persistentcache.PreferenceKeys.USER_CONFIG
import com.support.playlib.persistentcache.PreferenceKeys.USER_DETAILS
import com.support.playlib.netcore.model.User
import com.support.playlib.netcore.model.UserConfig
import com.support.playlib.toolkit.ViewHelper
import com.google.gson.Gson

object LocalDataStore {
    private var user: User? = null
    fun setSessionId(token: String?) {
        token ?: return
        return getInstance().putString(SESSION_ID, token)
    }

    fun getSessionId(): String? {
        return getInstance().getString(SESSION_ID)
    }

    fun getAuthCode(): String {
        var authCode = ""
        getSessionId()?.let { id ->
            if (id.isNotEmpty()) authCode =
                authCode.plus(ViewHelper.sessionIdEncode(id.substring(3, 8), 4))
        }

        getUserDetail()?.id?.let { id ->
            if (id.isNotEmpty()) authCode =
                authCode.plus(ViewHelper.sessionIdEncode(id.substring(5, 11), 5))
        }
        return authCode
    }


    fun setUserDetail(updatedUser: User?) {
        user = updatedUser
        user?.notifyChange()
        getInstance().putString(USER_DETAILS, Gson().toJson(updatedUser))
    }

    fun getUserDetail(): User? {
        if (user == null) {
            user = Gson().fromJson(getInstance().getString(USER_DETAILS), User::class.java)
        }
        return user
    }

    fun getSessionUserInfo(): EnoraKitAccountDetails? {
        getUserDetail()?.let { user ->
            return EnoraKitAccountDetails(
                userId = user.id,
                userName = user.name,
                email = user._email,
                showOrbitAds = user.showOrbitAds,
                canUseTransparentOverlay = true /*user.canUseTransparentOverlay*/,
                isOnProduction = user.isOnProduction,
                xpCurrencyValue = "XP",
                usdCurrencyValue = "usd"
            )
        }
        return null
    }

    fun setUserConfig(user: UserConfig?) {
        getInstance().putString(USER_CONFIG, Gson().toJson(user))
    }

    fun getUserConfig(): UserConfig? {
        return Gson().fromJson(getInstance().getString(USER_CONFIG), UserConfig::class.java)
    }

    fun updateUserCoinsData(externalUser: User?) {
        externalUser?.let {
            user?.coinBalance = it.coinBalance
            user?.userBalance = it.userBalance
            user?.userBalanceDouble = it.userBalanceDouble
        }
        setUserDetail(user)
    }

    fun isOnProduction(): Boolean {
        if (getUserDetail()?.showOrbitAds == true) return true
        return getUserDetail()?.isOnProduction ?: false
    }
}