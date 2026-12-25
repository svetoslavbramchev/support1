package com.support.play.module.presentation.earning.state

import androidx.annotation.Keep
import com.support.play.module.presentation.earning.model.SessionLibEarningData
import com.google.gson.JsonObject

@Keep
sealed class SessionLibGameUiState {
    @Keep
    data class OnShowLoadingView(val gameState: GameState?) : SessionLibGameUiState()

    @Keep
    data class OnHideLoadingView(val gameState: GameState?) : SessionLibGameUiState()

    @Keep
    data class OnGameStarted(
        val sessionData: SessionLibEarningData?, val additionalData: JsonObject?
    ) : SessionLibGameUiState()

    @Keep
    data class OnGameEnded(
        val sessionData: SessionLibEarningData?, val additionalData: JsonObject?
    ) : SessionLibGameUiState()

    @Keep
    data class OnGameUpdatedData(
        val sessionData: SessionLibEarningData?, val additionalData: JsonObject?
    ) : SessionLibGameUiState()

    @Keep
    data class OnGameError(val gameState: GameState?, val errorMessage: String?) :
        SessionLibGameUiState()

    @Keep
    data object EmptyState : SessionLibGameUiState()

    @Keep
    enum class GameState {
        GAME_START, GAME_END, GAME_SYNC_DATA, OTHER
    }
}