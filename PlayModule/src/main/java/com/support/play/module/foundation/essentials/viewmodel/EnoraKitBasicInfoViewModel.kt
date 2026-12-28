package com.support.play.module.foundation.essentials.viewmodel


import androidx.lifecycle.viewModelScope
import com.support.play.module.buildora.EnoraKitEngine
import com.support.play.module.foundation.core.EnoraKitProCoreViewModel
import com.support.play.module.foundation.essentials.event.EnoraKitBasicInfoEvent
import com.support.play.module.foundation.essentials.repository.EnoraKitBasicInfoRepository
import com.support.play.module.foundation.essentials.state.EnoraKitBasicInfoUiState
import com.support.play.module.foundation.plugins.getTimeZoneId
import com.support.play.module.foundation.netcore.EnoraKitWebEndpoints.RESPONSE_OK
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

internal class EnoraKitBasicInfoViewModel :
    EnoraKitProCoreViewModel<EnoraKitBasicInfoEvent, EnoraKitBasicInfoUiState>(
        EnoraKitBasicInfoUiState.defaultValue
    ), CoroutineScope {


    override val coroutineContext: CoroutineContext get() = Dispatchers.IO

    fun getEnoraKitConfigState() = _state

    fun clearState() {
        getEnoraKitConfigState().handleEvent(EnoraKitBasicInfoEvent.Empty)
    }

    fun clearNewAppConfig() {
        _state.value.newAppsConfig = null
    }

    override fun reduceState(
        currentState: EnoraKitBasicInfoUiState, event: EnoraKitBasicInfoEvent
    ): EnoraKitBasicInfoUiState = when (event) {

        is EnoraKitBasicInfoEvent.RequestEnoraKitConfig -> {
            getEnoraKitConfiguration()
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_SESSION_CONFIG, LoadingState.PROCESSING
                )
            )
        }

        is EnoraKitBasicInfoEvent.ResponseEnoraKitConfig -> {
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_SESSION_CONFIG, LoadingState.COMPLETED
                ), sessionConfig = event.sessionConfig
            )
        }

        is EnoraKitBasicInfoEvent.RequestNewAppsConfig -> {
            if (currentState.newAppsConfig == null || currentState.newAppsConfig?.newAppsList.isNullOrEmpty()) {
                getNewAppsConfiguration()
                currentState.copy(
                    loadingState = Pair(
                        LoadingType.GET_NEW_APPS_CONFIG, LoadingState.PROCESSING
                    )
                )
            } else {
                currentState.copy(
                    loadingState = Pair(
                        LoadingType.GET_NEW_APPS_CONFIG, LoadingState.COMPLETED
                    ), newAppsConfig = currentState.newAppsConfig
                )
            }
        }

        is EnoraKitBasicInfoEvent.ResponseNewAppsConfig -> {
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_NEW_APPS_CONFIG, LoadingState.COMPLETED
                ), newAppsConfig = event.newAppsConfig
            )
        }

        is EnoraKitBasicInfoEvent.RequestChestConfig -> {
            if (event.fetchData) {
                getChestConfiguration()
            }
            if (currentState.chestConfig == null || currentState.chestConfig?.chestRewardList.isNullOrEmpty()) {
                currentState.copy(
                    loadingState = Pair(
                        LoadingType.GET_CHEST_CONFIG, LoadingState.PROCESSING
                    )
                )
            } else {
                currentState.copy(
                    loadingState = Pair(
                        LoadingType.GET_CHEST_CONFIG, LoadingState.COMPLETED
                    ), chestConfig = currentState.chestConfig
                )
            }
        }

        is EnoraKitBasicInfoEvent.ResponseChestConfig -> {
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_CHEST_CONFIG, LoadingState.COMPLETED
                ), chestConfig = event.chestConfig
            )
        }

        is EnoraKitBasicInfoEvent.RequestGiveAwayConfig -> {
            if (event.fetchData) {
                getGiveAwayConfiguration()
            }
            if (currentState.giveAwayConfig == null) {
                currentState.copy(
                    loadingState = Pair(
                        LoadingType.GET_GIVEAWAY_CONFIG, LoadingState.PROCESSING
                    )
                )
            } else {
                currentState.copy(
                    loadingState = Pair(
                        LoadingType.GET_GIVEAWAY_CONFIG, LoadingState.COMPLETED
                    ), giveAwayConfig = currentState.giveAwayConfig
                )
            }
        }

        is EnoraKitBasicInfoEvent.ResponseGiveAwayConfig -> {
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_GIVEAWAY_CONFIG, LoadingState.COMPLETED
                ), giveAwayConfig = event.giveAwayConfig
            )
        }

        is EnoraKitBasicInfoEvent.ErrorEnoraKitConfig -> {
            currentState.copy(
                loadingState = Pair(
                    event.loadingType, LoadingState.ERROR
                ), errorMessage = event.errorMessage
            )
        }

        is EnoraKitBasicInfoEvent.Empty -> {
            currentState.copy(loadingState = Pair(LoadingType.EMPTY_STATE, LoadingState.NONE))
        }
    }

    private fun getEnoraKitConfiguration() {
        val params: HashMap<String, Any> = HashMap()
        params["userId"] = EnoraKitEngine.baseAppUserInfo?.userId ?: ""
        params["applicationId"] = EnoraKitEngine.baseAppPackageName
        params["appName"] = EnoraKitEngine.baseAppPrefix
        params["shouldCheckTimeValidationInNightSession"] =
            EnoraKitEngine.baseAppShouldCheckTimeValidationInNightSession
        params["timezone"] = getTimeZoneId()
        params["hasLevelUpGameplay"] = EnoraKitEngine.isLevelUpMode()
        viewModelScope.launch {
            EnoraKitBasicInfoRepository.getEnoraKitConfiguration(params).catch { exception ->
                exception.message?.let { message ->
                    getEnoraKitConfigState().handleEvent(
                        EnoraKitBasicInfoEvent.ErrorEnoraKitConfig(
                            LoadingType.GET_SESSION_CONFIG, message
                        )
                    )
                }
            }.collect { result ->
                if (result?.data != null && result.code == RESPONSE_OK) {
                    getEnoraKitConfigState().handleEvent(
                        EnoraKitBasicInfoEvent.ResponseEnoraKitConfig(
                            sessionConfig = result.data
                        )
                    )
                } else {
                    result?.message?.let { message ->
                        getEnoraKitConfigState().handleEvent(
                            EnoraKitBasicInfoEvent.ErrorEnoraKitConfig(
                                LoadingType.GET_SESSION_CONFIG, message
                            )
                        )
                    }
                }
            }
        }
    }

    private fun getNewAppsConfiguration() {
        val params: HashMap<String, Any> = HashMap()
        params["userId"] = EnoraKitEngine.baseAppUserInfo?.userId ?: ""
        params["packageName"] = EnoraKitEngine.baseAppPackageName
        if (EnoraKitEngine.isAppInXPMode()) params["xpMode"] = true
        viewModelScope.launch {
            EnoraKitBasicInfoRepository.getNewAppsConfiguration(params).catch { exception ->
                exception.message?.let { message ->
                    getEnoraKitConfigState().handleEvent(
                        EnoraKitBasicInfoEvent.ErrorEnoraKitConfig(
                            LoadingType.GET_NEW_APPS_CONFIG, message
                        )
                    )
                }
            }.collect { result ->
                if (result?.data != null && result.code == RESPONSE_OK) {
                    getEnoraKitConfigState().handleEvent(
                        EnoraKitBasicInfoEvent.ResponseNewAppsConfig(
                            newAppsConfig = result.data
                        )
                    )
                } else {
                    result?.message?.let { message ->
                        getEnoraKitConfigState().handleEvent(
                            EnoraKitBasicInfoEvent.ErrorEnoraKitConfig(
                                LoadingType.GET_NEW_APPS_CONFIG, message
                            )
                        )
                    }
                }
            }
        }
    }


    private fun getChestConfiguration() {
        val params: HashMap<String, Any> = HashMap()
        params["userId"] = EnoraKitEngine.baseAppUserInfo?.userId ?: ""
        params["applicationId"] = EnoraKitEngine.baseAppPackageName
        params["appName"] = EnoraKitEngine.baseAppPrefix
        params["hasChestReward"] = EnoraKitEngine.baseAppHasChestReward
        if (EnoraKitEngine.isAppInXPMode()) params["xpMode"] = true
        viewModelScope.launch {
            EnoraKitBasicInfoRepository.getChestConfiguration(params).catch { exception ->
                exception.message?.let { message ->
                    getEnoraKitConfigState().handleEvent(
                        EnoraKitBasicInfoEvent.ErrorEnoraKitConfig(
                            LoadingType.GET_CHEST_CONFIG, message
                        )
                    )
                }
            }.collect { result ->
                if (result?.data != null && result.code == RESPONSE_OK) {
                    getEnoraKitConfigState().handleEvent(
                        EnoraKitBasicInfoEvent.ResponseChestConfig(
                            chestConfig = result.data
                        )
                    )
                } else {
                    result?.message?.let { message ->
                        getEnoraKitConfigState().handleEvent(
                            EnoraKitBasicInfoEvent.ErrorEnoraKitConfig(
                                LoadingType.GET_CHEST_CONFIG, message
                            )
                        )
                    }
                }
            }
        }
    }

    private fun getGiveAwayConfiguration() {
        val params: HashMap<String, Any> = HashMap()
        params["userId"] = EnoraKitEngine.baseAppUserInfo?.userId ?: ""
        params["packageName"] = EnoraKitEngine.baseAppPackageName
        params["appName"] = EnoraKitEngine.baseAppPrefix
        if (EnoraKitEngine.isAppInXPMode()) params["xpMode"] = true
        viewModelScope.launch {
            EnoraKitBasicInfoRepository.getGiveAwayConfiguration(params).catch { exception ->
                exception.message?.let { message ->
                    getEnoraKitConfigState().handleEvent(
                        EnoraKitBasicInfoEvent.ErrorEnoraKitConfig(
                            LoadingType.GET_GIVEAWAY_CONFIG, message
                        )
                    )
                }
            }.collect { result ->
                if (result?.data != null && result.code == RESPONSE_OK) {
                    getEnoraKitConfigState().handleEvent(
                        EnoraKitBasicInfoEvent.ResponseGiveAwayConfig(
                            giveAwayConfig = result.data
                        )
                    )
                } else {
                    result?.message?.let { message ->
                        getEnoraKitConfigState().handleEvent(
                            EnoraKitBasicInfoEvent.ErrorEnoraKitConfig(
                                LoadingType.GET_GIVEAWAY_CONFIG, message
                            )
                        )
                    }
                }
            }
        }
    }
}

