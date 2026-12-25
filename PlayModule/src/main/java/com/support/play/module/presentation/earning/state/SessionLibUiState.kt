package com.support.play.module.presentation.earning.state

import android.view.View
import androidx.annotation.Keep
import androidx.fragment.app.Fragment
import com.support.play.module.foundation.model.LibAppTransferFirebaseEvent
import com.support.play.module.foundation.model.LibMonetizationFirebaseEvent
import com.support.play.module.foundation.model.SessionLibAdditionalEarning
import com.support.play.module.presentation.character.model.SessionLibCharacter
import com.support.play.module.presentation.earning.model.SessionLibEarningData
import com.support.play.module.presentation.earning.model.SessionLibPendingRewardData
import com.google.gson.JsonObject

@Keep
sealed class SessionLibUiState {

    @Keep
    data class OnSessionLibFailure(val errorMessage: String) : SessionLibUiState()

    @Keep
    data class OnHomePageLoaded(val loadingState: LoadingState, val fragment: Fragment?) :
        SessionLibUiState()

    @Keep
    data class OnHomePageView(val rootView: View?) : SessionLibUiState()

    @Keep
    data object OnClickedOnHomeButton : SessionLibUiState()

    @Keep
    data object OnLibInitialized : SessionLibUiState()

    @Keep
    data class OnSessionStarted(val sessionPageView: View?, val endDialogView: View?) :
        SessionLibUiState()

    @Keep
    data class OnSessionSmallView(val smallView: View?) : SessionLibUiState()

    @Keep
    data class OnSessionEarningData(
        val sessionData: SessionLibEarningData?, val additionalData: JsonObject?
    ) : SessionLibUiState()

    @Keep
    data class OnForceRestartTrigger(
        val sessionData: SessionLibEarningData?
    ) : SessionLibUiState()

    @Keep
    data class OnLevelUpTriggered(
        val sessionData: SessionLibEarningData?
    ) : SessionLibUiState()

    @Keep
    data class OnSessionEnded(
        val sessionData: SessionLibEarningData?, val additionalData: JsonObject?
    ) : SessionLibUiState()

    @Keep
    data class OnPendingRewardFaceTecVerification(val pendingRewardData: SessionLibPendingRewardData?) :
        SessionLibUiState()

    @Keep
    data object OnSessionGameStart : SessionLibUiState()

    @Keep
    data object OnEnabledDebugOption : SessionLibUiState()

    @Keep
    data class OnEnabledDownloadFeature(val isAvailable: Boolean) : SessionLibUiState()

    @Keep
    data class OnEnabledYoutubeRewardFeature(val isFeatureViable: Boolean) : SessionLibUiState()

    @Keep
    data class OnEnabledFacebookLoginFeature(val shouldShow: Boolean) : SessionLibUiState()

    @Keep
    data class OnLoadNextAssets(val currentCharacter: String?, val currentLevel: Int?) :
        SessionLibUiState()

    @Keep
    data class OnEarnedAdditionalReward(val earnedCredits: SessionLibAdditionalEarning?) :
        SessionLibUiState()

    @Keep
    data object OnTriggerOtherChildAppFlow : SessionLibUiState()

    @Keep
    data object OnTriggerRatingFlow : SessionLibUiState()

    @Keep
    data object OnCloseAppForcefully : SessionLibUiState()

    @Keep
    data class OnAppTransferFirebaseEvent(val appTransferFirebaseEvent: LibAppTransferFirebaseEvent?) :
        SessionLibUiState()

    @Keep
    data object OnUpdateUserEarningInfo : SessionLibUiState()

    @Keep
    data object OnTriggerCharacterSelection : SessionLibUiState()

    @Keep
    data object OnTriggerReferralFlow : SessionLibUiState()

    @Keep
    data class OnStartSessionFromChildApp(val characterId: String?) : SessionLibUiState()

    @Keep
    data object HasNewAppsListAvailable : SessionLibUiState()

    @Keep
    data class OnCharacterSelectionHomePageView(val rootView: View?) : SessionLibUiState()

    @Keep
    data class OnCharacterSelectionDetailsPageView(
        val rootView: View?, val character: SessionLibCharacter?
    ) : SessionLibUiState()

    @Keep
    data class OnMonetizationFirebaseEvent(val firebaseEvent: LibMonetizationFirebaseEvent?) :
        SessionLibUiState()

    @Keep
    internal data object StartCycleAds : SessionLibUiState()

    @Keep
    internal data object OnResumeHome : SessionLibUiState()

    @Keep
    internal data object StopCycleAds : SessionLibUiState()

    @Keep
    internal data object StopSessionForcefully : SessionLibUiState()
    @Keep
    internal data object InitMonetizationLib : SessionLibUiState()

    @Keep
    data class EnabledTamagotchiFlow(val threshold: Int) : SessionLibUiState()

    @Keep
    internal data object ResetTamagotchiTimer : SessionLibUiState()


    @Keep
    internal class CheckAndStartActiveSession(val shouldFetchConfig: Boolean) : SessionLibUiState()

    @Keep
    internal data object EmptyState : SessionLibUiState()

}

@Keep
enum class LoadingState {
    PROCESSING, COMPLETED, ERROR
}
