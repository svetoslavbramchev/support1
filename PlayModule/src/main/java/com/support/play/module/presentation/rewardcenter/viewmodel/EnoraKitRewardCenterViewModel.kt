package com.support.play.module.presentation.rewardcenter.viewmodel


import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.support.play.module.buildora.EnoraKitEngine
import com.support.play.module.foundation.core.EnoraKitProCoreViewModel
import com.support.play.module.foundation.netcore.client.EnoraKitRetroClient.REFERRAL_API_SERVICE
import com.support.play.module.presentation.rewardcenter.event.EnoraKitRewardCenterEvent
import com.support.play.module.presentation.rewardcenter.model.EnoraKitInviteUser
import com.support.play.module.presentation.rewardcenter.repository.EnoraKitInvitePagingSource
import com.support.play.module.presentation.rewardcenter.state.EnoraKitRewardCenterUiState
import com.support.play.module.presentation.rewardcenter.state.EnoraKitRewardCenterUiState.Companion.defaultValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

internal class EnoraKitRewardCenterViewModel :
    EnoraKitProCoreViewModel<EnoraKitRewardCenterEvent, EnoraKitRewardCenterUiState>(
        defaultValue
    ), CoroutineScope {


    override val coroutineContext: CoroutineContext get() = Dispatchers.IO

    fun getGiveAwayUiState() = _state

    override fun reduceState(
        currentState: EnoraKitRewardCenterUiState,
        event: EnoraKitRewardCenterEvent,
    ): EnoraKitRewardCenterUiState = when (event) {
        is EnoraKitRewardCenterEvent.RequestMyReferralUsers -> {
            getLeaderboardUsers()
            if (event.isInitialLoad) {
                currentState.copy(
                    loadingState = Pair(
                        LoadingType.GET_GIVEAWAY_USERS, LoadingState.PROCESSING
                    )
                )
            } else {
                currentState.copy(
                    loadingState = Pair(
                        LoadingType.EMPTY_STATE, LoadingState.PROCESSING
                    ),
                )
            }
        }

        is EnoraKitRewardCenterEvent.OnMyReferralListAvailable -> {
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_GIVEAWAY_USERS, LoadingState.COMPLETED
                ),
                users = event.users
            )
        }


        is EnoraKitRewardCenterEvent.OnMyReferralPageDetailsAvailable -> {
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_GIVEAWAY_USERS, LoadingState.COMPLETED
                ),
                leaderboardProgramInfo = event.programInfo
            )
        }

        is EnoraKitRewardCenterEvent.OnMyReferralPageDetailsFailure -> {
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_GIVEAWAY_USERS, LoadingState.ERROR
                ), errorMessage = event.errorMessage
            )
        }


    }


    private fun getLeaderboardUsers() {
        viewModelScope.launch {
            delay(60)
            leaderboardRepoFlow().collectLatest {
                _state.handleEvent(
                    EnoraKitRewardCenterEvent.OnMyReferralListAvailable(
                        users = it,
                    )
                )
            }
        }
    }

    private fun leaderboardRepoFlow(): Flow<PagingData<EnoraKitInviteUser>> {
        val params = HashMap<String, Any>()
        params["userId"] = EnoraKitEngine.baseAppUserInfo?.userId ?: ""
        params["packageName"] = EnoraKitEngine.baseAppPackageName
        if (EnoraKitEngine.isAppInXPMode()) params["xpMode"] = true
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false,
                prefetchDistance = 5,
                initialLoadSize = 20
            ),
            pagingSourceFactory = {
                EnoraKitInvitePagingSource(
                    REFERRAL_API_SERVICE,
                    params,
                    otherInfo = { pageInfo ->
                        _state.handleEvent(
                            EnoraKitRewardCenterEvent.OnMyReferralPageDetailsAvailable(
                                programInfo = pageInfo,
                                myUser = null
                            )
                        )

                    })
            }
        ).flow.cachedIn(viewModelScope)
    }
}
