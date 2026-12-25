package com.support.playlib.screenlogic

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.support.playlib.BuildConfig
import com.support.playlib.persistentcache.LocalDataHelper
import com.support.playlib.netcore.ApiEndpoints.RESPONSE_OK
import com.support.playlib.netcore.client.RetroClient
import com.support.playlib.netcore.domain.GeneralRepository
import com.support.playlib.netcore.security.TimeStampManager
import com.support.playlib.toolkit.ViewUtil.getUniquePsuedoID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class UserViewModel() : ViewModel() {

//    private val _state = StateReducerFlow(
//        initialState = UserState.defaultValue,
//        reduceState = ::reduceState,
//    )


    /**
     * Version check configs.
     */
    fun versionCheck(onError: () -> Unit, onProgressComplete: () -> Unit) {
        val generalRepo = GeneralRepository(RetroClient().GENERAL_API_SERVICE)
        val params: MutableMap<String, Any> = HashMap()
        params["version"] = BuildConfig.VERSION_NAME
        viewModelScope.launch {
            delay(400)
            generalRepo.versionCheck(params).catch { result ->
                onError.invoke()
            }.collect { result ->
                if (result != null && result.code == RESPONSE_OK) {
                    result.data?.date?.let { date ->
                        TimeStampManager.backendTimeStamp = date
                        TimeStampManager.completedTimeStamp = System.currentTimeMillis()
                    }
                    registerDevice(generalRepo, onError = onError, onSuccess = onProgressComplete)
                } else {
                    onError.invoke()
                }
            }
        }
    }


    /**
     * Device registration and generating user for that device.
     */
    private fun registerDevice(
        repo: GeneralRepository,
        onError: () -> Unit,
        onSuccess: () -> Unit
    ) {
        val params: MutableMap<String, Any> = HashMap()
        params["deviceId"] = getUniquePsuedoID()
        params["deviceType"] = "Android"
        val user = LocalDataHelper.getUserDetail()
        if (user != null && user.externalUserID.isNullOrEmpty().not()) {
            params["externalId"] = user.externalUserID.toString()
        }
        viewModelScope.launch {
            repo.registerDevice(params, Dispatchers.IO).collect {
                if (it != null && it.code == RESPONSE_OK) {
                    val data = it.data
                    LocalDataHelper.setSessionId(data?.sessionId)
                    LocalDataHelper.setUserConfig(data?.userConfig)
                    LocalDataHelper.setUserDetail(data?.user)
                    onSuccess.invoke()
                } else {
                    onError.invoke()
                }
            }
        }
    }

    fun getUserInfo(onSuccess: () -> Unit, onFailure: () -> Unit) {
        val generalRepo = GeneralRepository(RetroClient().GENERAL_API_SERVICE)
        val params: HashMap<String, Any> = HashMap()
        params["userId"] = LocalDataHelper.getUserDetail()?.id ?: ""
        viewModelScope.launch {
            generalRepo.getUser(params, Dispatchers.IO).catch { exception ->
                onFailure.invoke()
            }.collect { result ->
                if (result != null && result.code == RESPONSE_OK) {
                    if (result.data != null) {
                        val savedUser = result.data
                        LocalDataHelper.updateUserCoinsData(savedUser)
                        onSuccess.invoke()
                    }
                } else {
                    onFailure.invoke()
                }
            }
        }
    }
}
