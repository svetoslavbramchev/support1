package com.support.playlib.screenlogic

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.support.playlib.BuildConfig
import com.support.playlib.persistentcache.LocalDataStore
import com.support.playlib.netcore.ServiceRoutes.RESPONSE_OK
import com.support.playlib.netcore.client.ApiRetroClient
import com.support.playlib.netcore.domain.CoreApiRepository
import com.support.playlib.netcore.safeguard.TimeProvider
import com.support.playlib.toolkit.ViewHelper.getUniquePsuedoID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class AccountViewModel() : ViewModel() {

//    private val _state = StateReducerFlow(
//        initialState = UserState.defaultValue,
//        reduceState = ::reduceState,
//    )


    /**
     * Version check configs.
     */
    fun versionCheck(onError: () -> Unit, onProgressComplete: () -> Unit) {
        val generalRepo = CoreApiRepository(ApiRetroClient().GENERAL_API_SERVICE)
        val params: MutableMap<String, Any> = HashMap()
        params["version"] = BuildConfig.VERSION_NAME
        viewModelScope.launch {
            delay(400)
            generalRepo.versionCheck(params).catch { result ->
                onError.invoke()
            }.collect { result ->
                if (result != null && result.code == RESPONSE_OK) {
                    result.data?.date?.let { date ->
                        TimeProvider.backendTimeStamp = date
                        TimeProvider.completedTimeStamp = System.currentTimeMillis()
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
        repo: CoreApiRepository,
        onError: () -> Unit,
        onSuccess: () -> Unit
    ) {
        val params: MutableMap<String, Any> = HashMap()
        params["deviceId"] = getUniquePsuedoID()
        params["deviceType"] = "Android"
        val user = LocalDataStore.getUserDetail()
        if (user != null && user.externalUserID.isNullOrEmpty().not()) {
            params["externalId"] = user.externalUserID.toString()
        }
        viewModelScope.launch {
            repo.registerDevice(params, Dispatchers.IO).collect {
                if (it != null && it.code == RESPONSE_OK) {
                    val data = it.data
                    LocalDataStore.setSessionId(data?.sessionId)
                    LocalDataStore.setUserConfig(data?.userConfig)
                    LocalDataStore.setUserDetail(data?.user)
                    onSuccess.invoke()
                } else {
                    onError.invoke()
                }
            }
        }
    }

    fun getUserInfo(onSuccess: () -> Unit, onFailure: () -> Unit) {
        val generalRepo = CoreApiRepository(ApiRetroClient().GENERAL_API_SERVICE)
        val params: HashMap<String, Any> = HashMap()
        params["userId"] = LocalDataStore.getUserDetail()?.id ?: ""
        viewModelScope.launch {
            generalRepo.getUser(params, Dispatchers.IO).catch { exception ->
                onFailure.invoke()
            }.collect { result ->
                if (result != null && result.code == RESPONSE_OK) {
                    if (result.data != null) {
                        val savedUser = result.data
                        LocalDataStore.updateUserCoinsData(savedUser)
                        onSuccess.invoke()
                    }
                } else {
                    onFailure.invoke()
                }
            }
        }
    }
}
