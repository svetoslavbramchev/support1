package com.support.play.module.presentation.earning.viewmodel

import androidx.lifecycle.viewModelScope
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.foundation.base.SessionLibAdvanceBaseViewModel
import com.support.play.module.foundation.network.SessionLibApiEndpoints.RESPONSE_OK
import com.support.play.module.presentation.earning.domain.SessionLibEarningRepository
import com.support.play.module.presentation.earning.event.SessionLibEarningEvent
import com.support.play.module.presentation.earning.model.SessionLibEarningData
import com.support.play.module.presentation.earning.state.SessionLibEarningUiState
import com.support.play.module.presentation.earning.state.SessionLibEarningUiState.Companion.defaultValue
import com.support.play.module.toolkit.SessionLibViewUtil
import com.google.gson.Gson
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

internal class SessionLibEarningViewModel :
    SessionLibAdvanceBaseViewModel<SessionLibEarningEvent, SessionLibEarningUiState>(defaultValue) {
    fun getSessionUiState() = _state
    override fun reduceState(
        currentState: SessionLibEarningUiState,
        event: SessionLibEarningEvent,
    ): SessionLibEarningUiState = when (event) {
        is SessionLibEarningEvent.RequestOngoingSessionInfo -> {
            getActiveSession(event.wantToCreateSession)
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_ONGOING_SESSION, LoadingState.PROCESSING
                )
            )
        }

        is SessionLibEarningEvent.ResponseOngoingSessionInfo -> {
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

        is SessionLibEarningEvent.ResponseNewSessionInfo -> {
            currentState.copy(
                loadingState = Pair(LoadingType.START_NEW_SESSION, LoadingState.COMPLETED),
                sessionData = event.sessionData, additionalData = event.additionalData
            )
        }


        is SessionLibEarningEvent.RequestSyncFocusTime -> {
            saveFocusedTime(event.focusTimeInSec)
            currentState.copy(
                loadingState = Pair(
                    LoadingType.SYNC_FOCUS_TIME, LoadingState.PROCESSING
                )
            )

        }

        is SessionLibEarningEvent.ResponseSyncFocusTime -> {
            currentState.copy(
                sessionData = event.sessionData,
                additionalData = event.additionalData,
                loadingState = Pair(LoadingType.SYNC_FOCUS_TIME, LoadingState.COMPLETED)
            )
        }

        is SessionLibEarningEvent.RequestEndSession -> {
            endSession(event.focusTimeInSec)
            currentState.copy(
                loadingState = Pair(
                    LoadingType.SESSION_END, LoadingState.PROCESSING
                )
            )

        }

        is SessionLibEarningEvent.ResponseEndSession -> {
            currentState.copy(
                sessionData = event.sessionData, additionalData = event.additionalData,
                loadingState = Pair(LoadingType.SESSION_END, LoadingState.COMPLETED)
            )
        }

        is SessionLibEarningEvent.RequestRewardForAd -> {
            requestAdReward()
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_CYCLE_AD_REWARD, LoadingState.PROCESSING
                ), cycleAdsEarning = null
            )
        }

        is SessionLibEarningEvent.ResponseRewardForAd -> {
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_CYCLE_AD_REWARD, LoadingState.COMPLETED
                ), cycleAdsEarning = event.reward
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

        is SessionLibEarningEvent.RequestClaimMilestoneLevel -> {
            claimMilestoneLevelReward(event.focusTimeInSec)
            currentState.copy(
                loadingState = Pair(
                    LoadingType.CLAIM_SESSION_MILESTONE, LoadingState.PROCESSING
                )
            )
        }

        is SessionLibEarningEvent.ResponseMilestoneLevelClaimed -> {
            currentState.copy(
                loadingState = Pair(
                    LoadingType.CLAIM_SESSION_MILESTONE, LoadingState.COMPLETED
                ),
                previouslyClaimedMileStone = event.milestoneReward
            )
        }

        is SessionLibEarningEvent.ErrorSessionInfo -> {
            currentState.copy(
                loadingState = Pair(
                    event.loadingType, LoadingState.ERROR
                ), errorMessage = event.errorMessage
            )
        }

        is SessionLibEarningEvent.OnSecurityException -> {
            currentState.copy(
                loadingState = Pair(
                    event.loadingType, LoadingState.SECURITY_ERROR
                ), errorMessage = event.errorMessage
            )
        }

        is SessionLibEarningEvent.RequestLevelUp -> {
            levelUpSession()
            currentState.copy(
                loadingState = Pair(
                    LoadingType.LEVEL_UP, LoadingState.PROCESSING
                )
            )

        }

        is SessionLibEarningEvent.ResponseLevelUp -> {
            currentState.copy(
                sessionData = event.sessionData,
                additionalData = event.additionalData,
                loadingState = Pair(LoadingType.LEVEL_UP, LoadingState.COMPLETED)
            )
        }
    }

    private fun requestAdReward() {
        val params: MutableMap<String, Any> = HashMap()
        params["userId"] = SessionLibManager.baseAppUserInfo?.userId ?: ""
        params["appName"] = SessionLibManager.baseAppPrefix
        params["isYoutubePlaybackOverlayEnabled"] = true
        params["isWebsiteOpenIntegrated"] = true

        viewModelScope.launch {
            SessionLibEarningRepository.getCyclicAdsReward(params).catch { exception ->
                exception.message?.let { message ->
                    getSessionUiState().handleEvent(
                        SessionLibEarningEvent.ErrorSessionInfo(
                            LoadingType.GET_CYCLE_AD_REWARD,
                            message
                        )
                    )
                }
            }.collect { result ->
                if (result?.data != null && result.code == RESPONSE_OK) {
                    getSessionUiState().handleEvent(
                        SessionLibEarningEvent.ResponseRewardForAd(reward = result.data)
                    )
                } else {
                    result?.message?.let { message ->
                        if (result.isSecurityException()) {
                            getSessionUiState().handleEvent(
                                SessionLibEarningEvent.OnSecurityException(
                                    LoadingType.GET_CYCLE_AD_REWARD, message
                                )
                            )
                        } else {
                            getSessionUiState().handleEvent(
                                SessionLibEarningEvent.ErrorSessionInfo(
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
        params["userId"] = SessionLibManager.baseAppUserInfo?.userId ?: ""
        params["appName"] = SessionLibManager.baseAppPrefix
        params["hasLevelUpGameplay"] = SessionLibManager.isLevelUpMode()
        params["hasTamagotchiGameplay"] = SessionLibManager.isTamagochiMode()
        params["hasChestReward"] = SessionLibManager.baseAppHasChestReward
        params["isNightSession"] =
            SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession ?: false
        if (SessionLibManager.isAppInXPMode()) params["xpMode"] = true
        SessionLibManager.getLocalCacheHelper()?.characterId?.let { characterId ->
            if (characterId.isNotEmpty()) {
                params["character"] = characterId
            }
        }
        viewModelScope.launch {
            SessionLibEarningRepository.createNewSession(params).catch { exception ->
                exception.message?.let { message ->
                    getSessionUiState().handleEvent(
                        SessionLibEarningEvent.ErrorSessionInfo(
                            LoadingType.START_NEW_SESSION,
                            message
                        )
                    )
                }
            }.collect { result ->
                if (result?.data != null && result.code == RESPONSE_OK) {
                    val sessionData =
                        Gson().fromJson(result.data, SessionLibEarningData::class.java)
                    getSessionUiState().handleEvent(
                        SessionLibEarningEvent.ResponseNewSessionInfo(
                            sessionData = sessionData,
                            additionalData = result.data
                        )
                    )
                } else {
                    result?.message?.let { message ->
                        if (result.isSecurityException()) {
                            getSessionUiState().handleEvent(
                                SessionLibEarningEvent.OnSecurityException(
                                    LoadingType.START_NEW_SESSION, message
                                )
                            )
                        } else {
                            getSessionUiState().handleEvent(
                                SessionLibEarningEvent.ErrorSessionInfo(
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
        params["userId"] = SessionLibManager.baseAppUserInfo?.userId ?: ""
        params["appName"] = SessionLibManager.baseAppPrefix
        params["focusedTimeInSec"] = focusedTimeInSec ?: ""
        params["hasLevelUpGameplay"] = SessionLibManager.isLevelUpMode()
        params["hasTamagotchiGameplay"] = SessionLibManager.isTamagochiMode()
        params["hasChestReward"] = SessionLibManager.baseAppHasChestReward
        if (SessionLibManager.isAppInXPMode()) params["xpMode"] = true
        viewModelScope.launch {
            SessionLibEarningRepository.claimSessionMileStone(params).catch { exception ->
                exception.message?.let { message ->
                    getSessionUiState().handleEvent(
                        SessionLibEarningEvent.ErrorSessionInfo(
                            LoadingType.CLAIM_SESSION_MILESTONE, message
                        )
                    )
                }
            }.collect { result ->
                if (result?.data != null && result.code == RESPONSE_OK) {
                    getSessionUiState().handleEvent(
                        SessionLibEarningEvent.ResponseMilestoneLevelClaimed(result.data)
                    )
                } else {
                    result?.message?.let { message ->
                        if (result.isSecurityException()) {
                            getSessionUiState().handleEvent(
                                SessionLibEarningEvent.OnSecurityException(
                                    LoadingType.CLAIM_SESSION_MILESTONE, message
                                )
                            )
                        } else {
                            getSessionUiState().handleEvent(
                                SessionLibEarningEvent.ErrorSessionInfo(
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
        params["userId"] = SessionLibManager.baseAppUserInfo?.userId ?: ""
        params["appName"] = SessionLibManager.baseAppPrefix
        params["isNightSession"] =
            SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession ?: false
        params["hasLevelUpGameplay"] = SessionLibManager.isLevelUpMode()
        params["hasTamagotchiGameplay"] = SessionLibManager.isTamagochiMode()
        params["hasChestReward"] = SessionLibManager.baseAppHasChestReward
        if (SessionLibManager.isAppInXPMode()) params["xpMode"] = true
        viewModelScope.launch {
            SessionLibEarningRepository.getActiveSession(params).catch { exception ->
                exception.message?.let { message ->
                    getSessionUiState().handleEvent(
                        SessionLibEarningEvent.ErrorSessionInfo(
                            LoadingType.GET_ONGOING_SESSION,
                            message
                        )
                    )
                }
            }.collect { result ->
                if (result?.code == RESPONSE_OK && result.data != null) {
                    val sessionData =
                        Gson().fromJson(result.data, SessionLibEarningData::class.java)
                    getSessionUiState().handleEvent(
                        SessionLibEarningEvent.ResponseOngoingSessionInfo(
                            sessionData = sessionData,
                            additionalData = result.data, wantToCreateSession
                        )
                    )

                } else {
                    result?.message?.let { message ->
                        if (result.isSecurityException()) {
                            getSessionUiState().handleEvent(
                                SessionLibEarningEvent.OnSecurityException(
                                    LoadingType.GET_ONGOING_SESSION, message
                                )
                            )
                        } else {
                            getSessionUiState().handleEvent(
                                SessionLibEarningEvent.ResponseOngoingSessionInfo(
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
        params["userId"] = SessionLibManager.baseAppUserInfo?.userId ?: ""
        params["appName"] = SessionLibManager.baseAppPrefix
        params["focusedTimeInSec"] = focusTimeInSec ?: ""
        params["hasLevelUpGameplay"] = SessionLibManager.isLevelUpMode()
        params["hasTamagotchiGameplay"] = SessionLibManager.isTamagochiMode()
        params["hasChestReward"] = SessionLibManager.baseAppHasChestReward
        params["isNightSession"] =
            SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession ?: false
        if (SessionLibManager.isAppInXPMode()) params["xpMode"] = true
        viewModelScope.launch {
            SessionLibEarningRepository.endActiveSession(params).catch { exception ->
                exception.message?.let { message ->
                    getSessionUiState().handleEvent(
                        SessionLibEarningEvent.ErrorSessionInfo(LoadingType.SESSION_END, message)
                    )
                }
            }.collect { result ->
                if (result != null && result.code == RESPONSE_OK) {
                    if (result.data != null) {
                        val sessionData =
                            Gson().fromJson(result.data, SessionLibEarningData::class.java)
                        getSessionUiState().handleEvent(
                            SessionLibEarningEvent.ResponseEndSession(
                                sessionData = sessionData, additionalData = result.data
                            )
                        )
                    } else {
                        result.message.let { message ->
                            getSessionUiState().handleEvent(
                                SessionLibEarningEvent.ErrorSessionInfo(
                                    LoadingType.SESSION_END, message
                                )
                            )
                        }
                    }
                } else {
                    result?.message?.let { message ->
                        if (result.isSecurityException()) {
                            getSessionUiState().handleEvent(
                                SessionLibEarningEvent.OnSecurityException(
                                    LoadingType.SESSION_END, message
                                )
                            )
                        } else {
                            getSessionUiState().handleEvent(
                                SessionLibEarningEvent.ErrorSessionInfo(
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
        params["userId"] = SessionLibManager.baseAppUserInfo?.userId ?: ""
        params["appName"] = SessionLibManager.baseAppPrefix
        params["focusedTimeInSec"] = focusedTimeInSec ?: ""
        params["hasLevelUpGameplay"] = SessionLibManager.isLevelUpMode()
        params["hasTamagotchiGameplay"] = SessionLibManager.isTamagochiMode()
        params["hasChestReward"] = SessionLibManager.baseAppHasChestReward
        params["isNightSession"] =
            SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession ?: false
        if (SessionLibManager.isAppInXPMode()) params["xpMode"] = true
        viewModelScope.launch {
            SessionLibEarningRepository.saveFocusedTime(params).catch { exception ->
                exception.message?.let { message ->
                    getSessionUiState().handleEvent(
                        SessionLibEarningEvent.ErrorSessionInfo(
                            LoadingType.SYNC_FOCUS_TIME,
                            message
                        )
                    )
                }
            }.collect { result ->
                if (result != null && result.code == RESPONSE_OK) {
                    if (result.data != null) {
                        val sessionData =
                            Gson().fromJson(result.data, SessionLibEarningData::class.java)
                        getSessionUiState().handleEvent(
                            SessionLibEarningEvent.ResponseSyncFocusTime(
                                sessionData = sessionData, additionalData = result.data
                            )
                        )
                    } else {
                        result.message.let { message ->
                            getSessionUiState().handleEvent(
                                SessionLibEarningEvent.ErrorSessionInfo(
                                    LoadingType.SYNC_FOCUS_TIME, message
                                )
                            )
                        }
                    }
                } else {
                    result?.message?.let { message ->
                        if (result.isSecurityException()) {
                            getSessionUiState().handleEvent(
                                SessionLibEarningEvent.OnSecurityException(
                                    LoadingType.SYNC_FOCUS_TIME, message
                                )
                            )
                        } else {
                            getSessionUiState().handleEvent(
                                SessionLibEarningEvent.ErrorSessionInfo(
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
        params["userId"] = SessionLibManager.baseAppUserInfo?.userId ?: ""
        params["appName"] = SessionLibManager.baseAppPrefix
        params["hasLevelUpGameplay"] = SessionLibManager.isLevelUpMode()
        params["hasChestReward"] = SessionLibManager.baseAppHasChestReward
        if (SessionLibManager.isAppInXPMode()) params["xpMode"] = true
        viewModelScope.launch {
            SessionLibEarningRepository.levelUpSession(params).catch { exception ->
                exception.message?.let { message ->
                    getSessionUiState().handleEvent(
                        SessionLibEarningEvent.ErrorSessionInfo(
                            LoadingType.LEVEL_UP,
                            message
                        )
                    )
                }
            }.collect { result ->
                if (result != null && result.code == RESPONSE_OK) {
                    if (result.data != null) {
                        val sessionData =
                            Gson().fromJson(result.data, SessionLibEarningData::class.java)
                        getSessionUiState().handleEvent(
                            SessionLibEarningEvent.ResponseLevelUp(
                                sessionData = sessionData, additionalData = result.data
                            )
                        )
                    } else {
                        result.message.let { message ->
                            getSessionUiState().handleEvent(
                                SessionLibEarningEvent.ErrorSessionInfo(
                                    LoadingType.LEVEL_UP, message
                                )
                            )
                        }
                    }
                } else {
                    result?.message?.let { message ->
                        if (result.isSecurityException()) {
                            getSessionUiState().handleEvent(
                                SessionLibEarningEvent.OnSecurityException(
                                    LoadingType.LEVEL_UP, message
                                )
                            )
                        } else {
                            getSessionUiState().handleEvent(
                                SessionLibEarningEvent.ErrorSessionInfo(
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
            SessionLibEarningRepository.sendYoutubePlayEvent(requestParam).catch { exception ->
                SessionLibViewUtil.printLog("Error", exception.message.toString())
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