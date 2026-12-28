package com.support.play.module.presentation.revenue.state

import androidx.annotation.Keep
import com.support.play.module.presentation.revenue.model.EnoraKitRevenueData
import com.google.gson.JsonObject

@Keep
sealed class EnoraKitPlayUiState {
    @Keep
    data class OnShowLoadingView(val gameState: GameState?) : EnoraKitPlayUiState()

    @Keep
    data class OnHideLoadingView(val gameState: GameState?) : EnoraKitPlayUiState()

    @Keep
    data class OnGameStarted(
        val sessionData: EnoraKitRevenueData?, val additionalData: JsonObject?
    ) : EnoraKitPlayUiState()

    @Keep
    data class OnGameEnded(
        val sessionData: EnoraKitRevenueData?, val additionalData: JsonObject?
    ) : EnoraKitPlayUiState()

    @Keep
    data class OnGameUpdatedData(
        val sessionData: EnoraKitRevenueData?, val additionalData: JsonObject?
    ) : EnoraKitPlayUiState()

    @Keep
    data class OnGameError(val gameState: GameState?, val errorMessage: String?) :
        EnoraKitPlayUiState()

    @Keep
    data object EmptyState : EnoraKitPlayUiState()

    @Keep
    enum class GameState {
        GAME_START, GAME_END, GAME_SYNC_DATA, OTHER
    }
}