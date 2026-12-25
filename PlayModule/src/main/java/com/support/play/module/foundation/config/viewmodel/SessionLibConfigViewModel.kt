package com.support.play.module.foundation.config.viewmodel


import androidx.lifecycle.viewModelScope
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.foundation.base.SessionLibAdvanceBaseViewModel
import com.support.play.module.foundation.config.event.SessionLibConfigEvent
import com.support.play.module.foundation.config.repository.SessionLibConfigRepository
import com.support.play.module.foundation.config.state.SessionLibConfigUiState
import com.support.play.module.foundation.extension.getTimeZoneId
import com.support.play.module.foundation.network.SessionLibApiEndpoints.RESPONSE_OK
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

internal class SessionLibConfigViewModel :
    SessionLibAdvanceBaseViewModel<SessionLibConfigEvent, SessionLibConfigUiState>(
        SessionLibConfigUiState.defaultValue
    ), CoroutineScope {


    override val coroutineContext: CoroutineContext get() = Dispatchers.IO

    fun getSessionLibConfigState() = _state

    fun clearState() {
        getSessionLibConfigState().handleEvent(SessionLibConfigEvent.Empty)
    }

    fun clearNewAppConfig() {
        _state.value.newAppsConfig = null
    }

    override fun reduceState(
        currentState: SessionLibConfigUiState, event: SessionLibConfigEvent
    ): SessionLibConfigUiState = when (event) {

        is SessionLibConfigEvent.RequestSessionLibConfig -> {
            getSessionLibConfiguration()
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_SESSION_LIB_CONFIG, LoadingState.PROCESSING
                )
            )
        }

        is SessionLibConfigEvent.ResponseSessionLibConfig -> {
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_SESSION_LIB_CONFIG, LoadingState.COMPLETED
                ), sessionLibConfig = event.sessionLibConfig
            )
        }

        is SessionLibConfigEvent.RequestNewAppsConfig -> {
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

        is SessionLibConfigEvent.ResponseNewAppsConfig -> {
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_NEW_APPS_CONFIG, LoadingState.COMPLETED
                ), newAppsConfig = event.newAppsConfig
            )
        }

        is SessionLibConfigEvent.RequestChestConfig -> {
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

        is SessionLibConfigEvent.ResponseChestConfig -> {
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_CHEST_CONFIG, LoadingState.COMPLETED
                ), chestConfig = event.chestConfig
            )
        }

        is SessionLibConfigEvent.RequestGiveAwayConfig -> {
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

        is SessionLibConfigEvent.ResponseGiveAwayConfig -> {
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_GIVEAWAY_CONFIG, LoadingState.COMPLETED
                ), giveAwayConfig = event.giveAwayConfig
            )
        }

        is SessionLibConfigEvent.ErrorSessionLibConfig -> {
            currentState.copy(
                loadingState = Pair(
                    event.loadingType, LoadingState.ERROR
                ), errorMessage = event.errorMessage
            )
        }

        is SessionLibConfigEvent.Empty -> {
            currentState.copy(loadingState = Pair(LoadingType.EMPTY_STATE, LoadingState.NONE))
        }
    }

    private fun getSessionLibConfiguration() {
        val params: HashMap<String, Any> = HashMap()
        params["userId"] = SessionLibManager.baseAppUserInfo?.userId ?: ""
        params["applicationId"] = SessionLibManager.baseAppPackageName
        params["appName"] = SessionLibManager.baseAppPrefix
        params["shouldCheckTimeValidationInNightSession"] =
            SessionLibManager.baseAppShouldCheckTimeValidationInNightSession
        params["timezone"] = getTimeZoneId()
        params["hasLevelUpGameplay"] = SessionLibManager.isLevelUpMode()
        viewModelScope.launch {
            SessionLibConfigRepository.getSessionLibConfiguration(params).catch { exception ->
                exception.message?.let { message ->
                    getSessionLibConfigState().handleEvent(
                        SessionLibConfigEvent.ErrorSessionLibConfig(
                            LoadingType.GET_SESSION_LIB_CONFIG, message
                        )
                    )
                }
            }.collect { result ->
                if (result?.data != null && result.code == RESPONSE_OK) {
                    getSessionLibConfigState().handleEvent(
                        SessionLibConfigEvent.ResponseSessionLibConfig(
                            sessionLibConfig = result.data
                        )
                    )
                } else {
                    result?.message?.let { message ->
                        getSessionLibConfigState().handleEvent(
                            SessionLibConfigEvent.ErrorSessionLibConfig(
                                LoadingType.GET_SESSION_LIB_CONFIG, message
                            )
                        )
                    }
                }
            }
        }
    }

    private fun getNewAppsConfiguration() {
        val params: HashMap<String, Any> = HashMap()
        params["userId"] = SessionLibManager.baseAppUserInfo?.userId ?: ""
        params["packageName"] = SessionLibManager.baseAppPackageName
        if (SessionLibManager.isAppInXPMode()) params["xpMode"] = true
        viewModelScope.launch {
            SessionLibConfigRepository.getNewAppsConfiguration(params).catch { exception ->
                exception.message?.let { message ->
                    getSessionLibConfigState().handleEvent(
                        SessionLibConfigEvent.ErrorSessionLibConfig(
                            LoadingType.GET_NEW_APPS_CONFIG, message
                        )
                    )
                }
            }.collect { result ->
                if (result?.data != null && result.code == RESPONSE_OK) {
                    getSessionLibConfigState().handleEvent(
                        SessionLibConfigEvent.ResponseNewAppsConfig(
                            newAppsConfig = result.data
                        )
                    )
                } else {
                    result?.message?.let { message ->
                        getSessionLibConfigState().handleEvent(
                            SessionLibConfigEvent.ErrorSessionLibConfig(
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
        params["userId"] = SessionLibManager.baseAppUserInfo?.userId ?: ""
        params["applicationId"] = SessionLibManager.baseAppPackageName
        params["appName"] = SessionLibManager.baseAppPrefix
        params["hasChestReward"] = SessionLibManager.baseAppHasChestReward
        if (SessionLibManager.isAppInXPMode()) params["xpMode"] = true
        viewModelScope.launch {
            SessionLibConfigRepository.getChestConfiguration(params).catch { exception ->
                exception.message?.let { message ->
                    getSessionLibConfigState().handleEvent(
                        SessionLibConfigEvent.ErrorSessionLibConfig(
                            LoadingType.GET_CHEST_CONFIG, message
                        )
                    )
                }
            }.collect { result ->
                if (result?.data != null && result.code == RESPONSE_OK) {
                    getSessionLibConfigState().handleEvent(
                        SessionLibConfigEvent.ResponseChestConfig(
                            chestConfig = result.data
                        )
                    )
                } else {
                    result?.message?.let { message ->
                        getSessionLibConfigState().handleEvent(
                            SessionLibConfigEvent.ErrorSessionLibConfig(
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
        params["userId"] = SessionLibManager.baseAppUserInfo?.userId ?: ""
        params["packageName"] = SessionLibManager.baseAppPackageName
        params["appName"] = SessionLibManager.baseAppPrefix
        if (SessionLibManager.isAppInXPMode()) params["xpMode"] = true
        viewModelScope.launch {
            SessionLibConfigRepository.getGiveAwayConfiguration(params).catch { exception ->
                exception.message?.let { message ->
                    getSessionLibConfigState().handleEvent(
                        SessionLibConfigEvent.ErrorSessionLibConfig(
                            LoadingType.GET_GIVEAWAY_CONFIG, message
                        )
                    )
                }
            }.collect { result ->
                if (result?.data != null && result.code == RESPONSE_OK) {
                    getSessionLibConfigState().handleEvent(
                        SessionLibConfigEvent.ResponseGiveAwayConfig(
                            giveAwayConfig = result.data
                        )
                    )
                } else {
                    result?.message?.let { message ->
                        getSessionLibConfigState().handleEvent(
                            SessionLibConfigEvent.ErrorSessionLibConfig(
                                LoadingType.GET_GIVEAWAY_CONFIG, message
                            )
                        )
                    }
                }
            }
        }
    }
}

