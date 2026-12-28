package com.support.play.module.presentation.revenue.viewmodel

import androidx.lifecycle.viewModelScope
import com.support.play.module.buildora.EnoraKitEngine
import com.support.play.module.foundation.core.EnoraKitProCoreViewModel
import com.support.play.module.foundation.netcore.EnoraKitWebEndpoints.RESPONSE_OK
import com.support.play.module.presentation.revenue.domain.EnoraKitRevenueRepository
import com.support.play.module.presentation.revenue.event.EnoraKitRevenueEvent
import com.support.play.module.presentation.revenue.model.EnoraKitRevenueData
import com.support.play.module.presentation.revenue.state.EnoraKitRevenueUiState
import com.support.play.module.presentation.revenue.state.EnoraKitRevenueUiState.Companion.defaultValue
import com.support.play.module.toolkit.EnoraKitViewBridge
import com.google.gson.Gson
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

internal class EnoraKitRevenueViewModel :
    EnoraKitProCoreViewModel<EnoraKitRevenueEvent, EnoraKitRevenueUiState>(defaultValue) {
    fun getSessionUiState() = _state
    override fun reduceState(
        currentState: EnoraKitRevenueUiState,
        event: EnoraKitRevenueEvent,
    ): EnoraKitRevenueUiState = when (event) {
        is EnoraKitRevenueEvent.RequestOngoingSessionInfo -> {
            getActiveSession(event.wantToCreateSession)
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_ONGOING_SESSION, LoadingState.PROCESSING
                )
            )
        }

        is EnoraKitRevenueEvent.ResponseOngoingSessionInfo -> {
            if (event.sessionData == null || event.sessionData.sessionId.isNullOrEmpty() && event.wantToCreateSession) {
                createNewSession()
                currentState.copy(
                    loadingState = Pair(
                        LoadingType.START_NEW_SESSION, LoadingState.PROCESSING
                    )
                )
            } else {
                currentState.copy(
                    loadingState = Pair(LoadingType.GET_ONGOING_SESSION, LoadingState.COMPLETED),
                    sessionData = event.sessionData, additionalData = event.additionalData
                )
            }
        }

        is EnoraKitRevenueEvent.ResponseNewSessionInfo -> {
            currentState.copy(
                loadingState = Pair(LoadingType.START_NEW_SESSION, LoadingState.COMPLETED),
                sessionData = event.sessionData, additionalData = event.additionalData
            )
        }


        is EnoraKitRevenueEvent.RequestSyncFocusTime -> {
            saveFocusedTime(event.focusTimeInSec)
            currentState.copy(
                loadingState = Pair(
                    LoadingType.SYNC_FOCUS_TIME, LoadingState.PROCESSING
                )
            )

        }

        is EnoraKitRevenueEvent.ResponseSyncFocusTime -> {
            currentState.copy(
                sessionData = event.sessionData,
                additionalData = event.additionalData,
                loadingState = Pair(LoadingType.SYNC_FOCUS_TIME, LoadingState.COMPLETED)
            )
        }

        is EnoraKitRevenueEvent.RequestEndSession -> {
            endSession(event.focusTimeInSec)
            currentState.copy(
                loadingState = Pair(
                    LoadingType.SESSION_END, LoadingState.PROCESSING
                )
            )

        }

        is EnoraKitRevenueEvent.ResponseEndSession -> {
            currentState.copy(
                sessionData = event.sessionData, additionalData = event.additionalData,
                loadingState = Pair(LoadingType.SESSION_END, LoadingState.COMPLETED)
            )
        }

        is EnoraKitRevenueEvent.RequestRewardForAd -> {
            requestAdReward()
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_CYCLE_AD_REWARD, LoadingState.PROCESSING
                ), orbitAdsEarning = null
            )
        }

        is EnoraKitRevenueEvent.ResponseRewardForAd -> {
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_CYCLE_AD_REWARD, LoadingState.COMPLETED
                ), orbitAdsEarning = event.reward
            )
        }

        /* is SessionEvent.RequestUserStatistics -> {
             getUserStatistics(event.focusTimeInSec)
             currentState.copy(
                 loadingState = Pair(
                     LoadingType.USER_STATE_DATA, LoadingState.PROCESSING
                 )
             )
         }

         is SessionEvent.ResponseUserStatistics -> {
             currentState.copy(
                 loadingState = Pair(
                     LoadingType.USER_STATE_DATA, LoadingState.COMPLETED
                 ), userXpStateData = event.userState
             )
         }
 */

        is EnoraKitRevenueEvent.RequestClaimMilestoneLevel -> {
            claimMilestoneLevelReward(event.focusTimeInSec)
            currentState.copy(
                loadingState = Pair(
                    LoadingType.CLAIM_SESSION_MILESTONE, LoadingState.PROCESSING
                )
            )
        }

        is EnoraKitRevenueEvent.ResponseMilestoneLevelClaimed -> {
            currentState.copy(
                loadingState = Pair(
                    LoadingType.CLAIM_SESSION_MILESTONE, LoadingState.COMPLETED
                ),
                previouslyClaimedMileStone = event.milestoneReward
            )
        }

        is EnoraKitRevenueEvent.ErrorSessionInfo -> {
            currentState.copy(
                loadingState = Pair(
                    event.loadingType, LoadingState.ERROR
                ), errorMessage = event.errorMessage
            )
        }

        is EnoraKitRevenueEvent.OnSecurityException -> {
            currentState.copy(
                loadingState = Pair(
                    event.loadingType, LoadingState.SECURITY_ERROR
                ), errorMessage = event.errorMessage
            )
        }

        is EnoraKitRevenueEvent.RequestLevelUp -> {
            levelUpSession()
            currentState.copy(
                loadingState = Pair(
                    LoadingType.LEVEL_UP, LoadingState.PROCESSING
                )
            )

        }

        is EnoraKitRevenueEvent.ResponseLevelUp -> {
            currentState.copy(
                sessionData = event.sessionData,
                additionalData = event.additionalData,
                loadingState = Pair(LoadingType.LEVEL_UP, LoadingState.COMPLETED)
            )
        }
    }

    private fun requestAdReward() {
        val params: MutableMap<String, Any> = HashMap()
        params["userId"] = EnoraKitEngine.baseAppUserInfo?.userId ?: ""
        params["appName"] = EnoraKitEngine.baseAppPrefix
        params["isYoutubePlaybackOverlayEnabled"] = true
        params["isWebsiteOpenIntegrated"] = true

        viewModelScope.launch {
            EnoraKitRevenueRepository.getOrbitAdsReward(params).catch { exception ->
                exception.message?.let { message ->
                    getSessionUiState().handleEvent(
                        EnoraKitRevenueEvent.ErrorSessionInfo(
                            LoadingType.GET_CYCLE_AD_REWARD,
                            message
                        )
                    )
                }
            }.collect { result ->
                if (result?.data != null && result.code == RESPONSE_OK) {
                    getSessionUiState().handleEvent(
                        EnoraKitRevenueEvent.ResponseRewardForAd(reward = result.data)
                    )
                } else {
                    result?.message?.let { message ->
                        if (result.isSecurityException()) {
                            getSessionUiState().handleEvent(
                                EnoraKitRevenueEvent.OnSecurityException(
                                    LoadingType.GET_CYCLE_AD_REWARD, message
                                )
                            )
                        } else {
                            getSessionUiState().handleEvent(
                                EnoraKitRevenueEvent.ErrorSessionInfo(
                                    LoadingType.GET_CYCLE_AD_REWARD, message
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Start new game session and for new deck generation.
     */
    private fun createNewSession() {
        val params: MutableMap<String, Any> = HashMap()
        params["userId"] = EnoraKitEngine.baseAppUserInfo?.userId ?: ""
        params["appName"] = EnoraKitEngine.baseAppPrefix
        params["hasLevelUpGameplay"] = EnoraKitEngine.isLevelUpMode()
        params["hasTamagotchiGameplay"] = EnoraKitEngine.isTamagochiMode()
        params["hasChestReward"] = EnoraKitEngine.baseAppHasChestReward
        params["isNightSession"] =
            EnoraKitEngine.getLocalCacheHelper()?.hasActiveNightSession ?: false
        if (EnoraKitEngine.isAppInXPMode()) params["xpMode"] = true
        EnoraKitEngine.getLocalCacheHelper()?.characterId?.let { characterId ->
            if (characterId.isNotEmpty()) {
                params["character"] = characterId
            }
        }
        viewModelScope.launch {
            EnoraKitRevenueRepository.createNewSession(params).catch { exception ->
                exception.message?.let { message ->
                    getSessionUiState().handleEvent(
                        EnoraKitRevenueEvent.ErrorSessionInfo(
                            LoadingType.START_NEW_SESSION,
                            message
                        )
                    )
                }
            }.collect { result ->
                if (result?.data != null && result.code == RESPONSE_OK) {
                    val sessionData =
                        Gson().fromJson(result.data, EnoraKitRevenueData::class.java)
                    getSessionUiState().handleEvent(
                        EnoraKitRevenueEvent.ResponseNewSessionInfo(
                            sessionData = sessionData,
                            additionalData = result.data
                        )
                    )
                } else {
                    result?.message?.let { message ->
                        if (result.isSecurityException()) {
                            getSessionUiState().handleEvent(
                                EnoraKitRevenueEvent.OnSecurityException(
                                    LoadingType.START_NEW_SESSION, message
                                )
                            )
                        } else {
                            getSessionUiState().handleEvent(
                                EnoraKitRevenueEvent.ErrorSessionInfo(
                                    LoadingType.START_NEW_SESSION, message
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Request backend to claim milestone reward.
     */
    private fun claimMilestoneLevelReward(focusedTimeInSec: String?) {
        val params: MutableMap<String, Any> = HashMap()
        params["userId"] = EnoraKitEngine.baseAppUserInfo?.userId ?: ""
        params["appName"] = EnoraKitEngine.baseAppPrefix
        params["focusedTimeInSec"] = focusedTimeInSec ?: ""
        params["hasLevelUpGameplay"] = EnoraKitEngine.isLevelUpMode()
        params["hasTamagotchiGameplay"] = EnoraKitEngine.isTamagochiMode()
        params["hasChestReward"] = EnoraKitEngine.baseAppHasChestReward
        if (EnoraKitEngine.isAppInXPMode()) params["xpMode"] = true
        viewModelScope.launch {
            EnoraKitRevenueRepository.claimSessionMileStone(params).catch { exception ->
                exception.message?.let { message ->
                    getSessionUiState().handleEvent(
                        EnoraKitRevenueEvent.ErrorSessionInfo(
                            LoadingType.CLAIM_SESSION_MILESTONE, message
                        )
                    )
                }
            }.collect { result ->
                if (result?.data != null && result.code == RESPONSE_OK) {
                    getSessionUiState().handleEvent(
                        EnoraKitRevenueEvent.ResponseMilestoneLevelClaimed(result.data)
                    )
                } else {
                    result?.message?.let { message ->
                        if (result.isSecurityException()) {
                            getSessionUiState().handleEvent(
                                EnoraKitRevenueEvent.OnSecurityException(
                                    LoadingType.CLAIM_SESSION_MILESTONE, message
                                )
                            )
                        } else {
                            getSessionUiState().handleEvent(
                                EnoraKitRevenueEvent.ErrorSessionInfo(
                                    LoadingType.CLAIM_SESSION_MILESTONE, message
                                )
                            )
                        }
                    }
                }
            }
        }
    }


    /**
     * Check for any active game session and restore.
     */
    private fun getActiveSession(wantToCreateSession: Boolean) {
        val params: MutableMap<String, Any> = HashMap()
        params["userId"] = EnoraKitEngine.baseAppUserInfo?.userId ?: ""
        params["appName"] = EnoraKitEngine.baseAppPrefix
        params["isNightSession"] =
            EnoraKitEngine.getLocalCacheHelper()?.hasActiveNightSession ?: false
        params["hasLevelUpGameplay"] = EnoraKitEngine.isLevelUpMode()
        params["hasTamagotchiGameplay"] = EnoraKitEngine.isTamagochiMode()
        params["hasChestReward"] = EnoraKitEngine.baseAppHasChestReward
        if (EnoraKitEngine.isAppInXPMode()) params["xpMode"] = true
        viewModelScope.launch {
            EnoraKitRevenueRepository.getActiveSession(params).catch { exception ->
                exception.message?.let { message ->
                    getSessionUiState().handleEvent(
                        EnoraKitRevenueEvent.ErrorSessionInfo(
                            LoadingType.GET_ONGOING_SESSION,
                            message
                        )
                    )
                }
            }.collect { result ->
                if (result?.code == RESPONSE_OK && result.data != null) {
                    val sessionData =
                        Gson().fromJson(result.data, EnoraKitRevenueData::class.java)
                    getSessionUiState().handleEvent(
                        EnoraKitRevenueEvent.ResponseOngoingSessionInfo(
                            sessionData = sessionData,
                            additionalData = result.data, wantToCreateSession
                        )
                    )

                } else {
                    result?.message?.let { message ->
                        if (result.isSecurityException()) {
                            getSessionUiState().handleEvent(
                                EnoraKitRevenueEvent.OnSecurityException(
                                    LoadingType.GET_ONGOING_SESSION, message
                                )
                            )
                        } else {
                            getSessionUiState().handleEvent(
                                EnoraKitRevenueEvent.ResponseOngoingSessionInfo(
                                    sessionData = null,
                                    additionalData = null,
                                    wantToCreateSession
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Check for any active game session and restore.
     */
    private fun endSession(focusTimeInSec: String?) {
        val params: MutableMap<String, Any> = HashMap()
        params["userId"] = EnoraKitEngine.baseAppUserInfo?.userId ?: ""
        params["appName"] = EnoraKitEngine.baseAppPrefix
        params["focusedTimeInSec"] = focusTimeInSec ?: ""
        params["hasLevelUpGameplay"] = EnoraKitEngine.isLevelUpMode()
        params["hasTamagotchiGameplay"] = EnoraKitEngine.isTamagochiMode()
        params["hasChestReward"] = EnoraKitEngine.baseAppHasChestReward
        params["isNightSession"] =
            EnoraKitEngine.getLocalCacheHelper()?.hasActiveNightSession ?: false
        if (EnoraKitEngine.isAppInXPMode()) params["xpMode"] = true
        viewModelScope.launch {
            EnoraKitRevenueRepository.endActiveSession(params).catch { exception ->
                exception.message?.let { message ->
                    getSessionUiState().handleEvent(
                        EnoraKitRevenueEvent.ErrorSessionInfo(LoadingType.SESSION_END, message)
                    )
                }
            }.collect { result ->
                if (result != null && result.code == RESPONSE_OK) {
                    if (result.data != null) {
                        val sessionData =
                            Gson().fromJson(result.data, EnoraKitRevenueData::class.java)
                        getSessionUiState().handleEvent(
                            EnoraKitRevenueEvent.ResponseEndSession(
                                sessionData = sessionData, additionalData = result.data
                            )
                        )
                    } else {
                        result.message.let { message ->
                            getSessionUiState().handleEvent(
                                EnoraKitRevenueEvent.ErrorSessionInfo(
                                    LoadingType.SESSION_END, message
                                )
                            )
                        }
                    }
                } else {
                    result?.message?.let { message ->
                        if (result.isSecurityException()) {
                            getSessionUiState().handleEvent(
                                EnoraKitRevenueEvent.OnSecurityException(
                                    LoadingType.SESSION_END, message
                                )
                            )
                        } else {
                            getSessionUiState().handleEvent(
                                EnoraKitRevenueEvent.ErrorSessionInfo(
                                    LoadingType.SESSION_END, message
                                )
                            )
                        }
                    }
                }
            }
        }
    }


    /**
     * Save game board state.
     */
    private fun saveFocusedTime(focusedTimeInSec: String?) {
        val params: MutableMap<String, Any> = HashMap()
        params["userId"] = EnoraKitEngine.baseAppUserInfo?.userId ?: ""
        params["appName"] = EnoraKitEngine.baseAppPrefix
        params["focusedTimeInSec"] = focusedTimeInSec ?: ""
        params["hasLevelUpGameplay"] = EnoraKitEngine.isLevelUpMode()
        params["hasTamagotchiGameplay"] = EnoraKitEngine.isTamagochiMode()
        params["hasChestReward"] = EnoraKitEngine.baseAppHasChestReward
        params["isNightSession"] =
            EnoraKitEngine.getLocalCacheHelper()?.hasActiveNightSession ?: false
        if (EnoraKitEngine.isAppInXPMode()) params["xpMode"] = true
        viewModelScope.launch {
            EnoraKitRevenueRepository.saveFocusedTime(params).catch { exception ->
                exception.message?.let { message ->
                    getSessionUiState().handleEvent(
                        EnoraKitRevenueEvent.ErrorSessionInfo(
                            LoadingType.SYNC_FOCUS_TIME,
                            message
                        )
                    )
                }
            }.collect { result ->
                if (result != null && result.code == RESPONSE_OK) {
                    if (result.data != null) {
                        val sessionData =
                            Gson().fromJson(result.data, EnoraKitRevenueData::class.java)
                        getSessionUiState().handleEvent(
                            EnoraKitRevenueEvent.ResponseSyncFocusTime(
                                sessionData = sessionData, additionalData = result.data
                            )
                        )
                    } else {
                        result.message.let { message ->
                            getSessionUiState().handleEvent(
                                EnoraKitRevenueEvent.ErrorSessionInfo(
                                    LoadingType.SYNC_FOCUS_TIME, message
                                )
                            )
                        }
                    }
                } else {
                    result?.message?.let { message ->
                        if (result.isSecurityException()) {
                            getSessionUiState().handleEvent(
                                EnoraKitRevenueEvent.OnSecurityException(
                                    LoadingType.SYNC_FOCUS_TIME, message
                                )
                            )
                        } else {
                            getSessionUiState().handleEvent(
                                EnoraKitRevenueEvent.ErrorSessionInfo(
                                    LoadingType.SYNC_FOCUS_TIME, message
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Save game board state.
     */
    private fun levelUpSession() {
        val params: MutableMap<String, Any> = HashMap()
        params["userId"] = EnoraKitEngine.baseAppUserInfo?.userId ?: ""
        params["appName"] = EnoraKitEngine.baseAppPrefix
        params["hasLevelUpGameplay"] = EnoraKitEngine.isLevelUpMode()
        params["hasChestReward"] = EnoraKitEngine.baseAppHasChestReward
        if (EnoraKitEngine.isAppInXPMode()) params["xpMode"] = true
        viewModelScope.launch {
            EnoraKitRevenueRepository.levelUpSession(params).catch { exception ->
                exception.message?.let { message ->
                    getSessionUiState().handleEvent(
                        EnoraKitRevenueEvent.ErrorSessionInfo(
                            LoadingType.LEVEL_UP,
                            message
                        )
                    )
                }
            }.collect { result ->
                if (result != null && result.code == RESPONSE_OK) {
                    if (result.data != null) {
                        val sessionData =
                            Gson().fromJson(result.data, EnoraKitRevenueData::class.java)
                        getSessionUiState().handleEvent(
                            EnoraKitRevenueEvent.ResponseLevelUp(
                                sessionData = sessionData, additionalData = result.data
                            )
                        )
                    } else {
                        result.message.let { message ->
                            getSessionUiState().handleEvent(
                                EnoraKitRevenueEvent.ErrorSessionInfo(
                                    LoadingType.LEVEL_UP, message
                                )
                            )
                        }
                    }
                } else {
                    result?.message?.let { message ->
                        if (result.isSecurityException()) {
                            getSessionUiState().handleEvent(
                                EnoraKitRevenueEvent.OnSecurityException(
                                    LoadingType.LEVEL_UP, message
                                )
                            )
                        } else {
                            getSessionUiState().handleEvent(
                                EnoraKitRevenueEvent.ErrorSessionInfo(
                                    LoadingType.LEVEL_UP, message
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    fun sentYoutubePlaybackLogs(
        requestParam: MutableMap<String, Any>,
        callback: ((wasSuccess: Boolean) -> Unit)? = null
    ) {
        viewModelScope.launch {
            EnoraKitRevenueRepository.sendYoutubePlayEvent(requestParam).catch { exception ->
                EnoraKitViewBridge.printLog("Error", exception.message.toString())
                callback?.invoke(false)
            }.collect { result ->
                if (result != null && result.code == RESPONSE_OK) {
                    if (result.data != null) {
                        callback?.invoke(true)
                    } else {
                        callback?.invoke(false)
                    }
                } else {
                    callback?.invoke(false)
                }
            }
        }
    }
}