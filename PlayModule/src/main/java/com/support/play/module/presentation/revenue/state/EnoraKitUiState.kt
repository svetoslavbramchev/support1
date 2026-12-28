package com.support.play.module.presentation.revenue.state

import android.view.View
import androidx.annotation.Keep
import androidx.fragment.app.Fragment
import com.support.play.module.foundation.entities.EnoraKitAppMigrationEvent
import com.support.play.module.foundation.entities.EnoraKitValueTrackingEvent
import com.support.play.module.foundation.entities.EnoraKitIncentives
import com.support.play.module.presentation.persona.model.EnoraKitPersona
import com.support.play.module.presentation.revenue.model.EnoraKitRevenueData
import com.support.play.module.presentation.revenue.model.EnoraKitDeferredData
import com.google.gson.JsonObject

@Keep
sealed class EnoraKitUiState {

    @Keep
    data class OnEnoraKitFailure(val errorMessage: String) : EnoraKitUiState()

    @Keep
    data class OnHomePageLoaded(val loadingState: LoadingState, val fragment: Fragment?) :
        EnoraKitUiState()

    @Keep
    data class OnHomePageView(val rootView: View?) : EnoraKitUiState()

    @Keep
    data object OnClickedOnHomeButton : EnoraKitUiState()

    @Keep
    data object OnLibInitialized : EnoraKitUiState()

    @Keep
    data class OnSessionStarted(val sessionPageView: View?, val endDialogView: View?) :
        EnoraKitUiState()

    @Keep
    data class OnSessionSmallView(val smallView: View?) : EnoraKitUiState()

    @Keep
    data class OnSessionEarningData(
        val sessionData: EnoraKitRevenueData?, val additionalData: JsonObject?
    ) : EnoraKitUiState()

    @Keep
    data class OnForceRestartTrigger(
        val sessionData: EnoraKitRevenueData?
    ) : EnoraKitUiState()

    @Keep
    data class OnLevelUpTriggered(
        val sessionData: EnoraKitRevenueData?
    ) : EnoraKitUiState()

    @Keep
    data class OnSessionEnded(
        val sessionData: EnoraKitRevenueData?, val additionalData: JsonObject?
    ) : EnoraKitUiState()

    @Keep
    data class OnPendingRewardFaceTecVerification(val pendingRewardData: EnoraKitDeferredData?) :
        EnoraKitUiState()

    @Keep
    data object OnSessionGameStart : EnoraKitUiState()

    @Keep
    data object OnEnabledDebugOption : EnoraKitUiState()

    @Keep
    data class OnEnabledDownloadFeature(val isAvailable: Boolean) : EnoraKitUiState()

    @Keep
    data class OnEnabledYoutubeRewardFeature(val isFeatureViable: Boolean) : EnoraKitUiState()

    @Keep
    data class OnEnabledFacebookLoginFeature(val shouldShow: Boolean) : EnoraKitUiState()

    @Keep
    data class OnLoadNextAssets(val currentCharacter: String?, val currentLevel: Int?) :
        EnoraKitUiState()

    @Keep
    data class OnEarnedAdditionalReward(val earnedCredits: EnoraKitIncentives?) :
        EnoraKitUiState()

    @Keep
    data object OnTriggerOtherChildAppFlow : EnoraKitUiState()

    @Keep
    data object OnTriggerRatingFlow : EnoraKitUiState()

    @Keep
    data object OnCloseAppForcefully : EnoraKitUiState()

    @Keep
    data class OnAppTransferFirebaseEvent(val appTransferFirebaseEvent: EnoraKitAppMigrationEvent?) :
        EnoraKitUiState()

    @Keep
    data object OnUpdateUserEarningInfo : EnoraKitUiState()

    @Keep
    data object OnTriggerCharacterSelection : EnoraKitUiState()

    @Keep
    data object OnTriggerReferralFlow : EnoraKitUiState()

    @Keep
    data class OnStartSessionFromChildApp(val characterId: String?) : EnoraKitUiState()

    @Keep
    data object HasNewAppsListAvailable : EnoraKitUiState()

    @Keep
    data class OnCharacterSelectionHomePageView(val rootView: View?) : EnoraKitUiState()

    @Keep
    data class OnCharacterSelectionDetailsPageView(
        val rootView: View?, val character: EnoraKitPersona?
    ) : EnoraKitUiState()

    @Keep
    data class OnEnoraKitValueTrackingEvent(val firebaseEvent: EnoraKitValueTrackingEvent?) :
        EnoraKitUiState()

    @Keep
    internal data object StartOrbitAds : EnoraKitUiState()

    @Keep
    internal data object OnResumeHome : EnoraKitUiState()

    @Keep
    internal data object StopOrbitAds : EnoraKitUiState()

    @Keep
    internal data object StopSessionForcefully : EnoraKitUiState()
    @Keep
    internal data object InitRevenueLib : EnoraKitUiState()

    @Keep
    data class EnabledTamagotchiFlow(val threshold: Int) : EnoraKitUiState()

    @Keep
    internal data object ResetTamagotchiTimer : EnoraKitUiState()


    @Keep
    internal class CheckAndStartActiveSession(val shouldFetchConfig: Boolean) : EnoraKitUiState()

    @Keep
    internal data object EmptyState : EnoraKitUiState()

}

@Keep
enum class LoadingState {
    PROCESSING, COMPLETED, ERROR
}
