package com.support.play.module.presentation.giveaway.viewmodel


import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.foundation.base.SessionLibAdvanceBaseViewModel
import com.support.play.module.foundation.network.client.SessionLibRetroClient.REFERRAL_API_SERVICE
import com.support.play.module.presentation.giveaway.event.SessionLibGiveAwayEvent
import com.support.play.module.presentation.giveaway.model.SessionLibReferralUser
import com.support.play.module.presentation.giveaway.repository.SessionLibReferralsPagingSource
import com.support.play.module.presentation.giveaway.state.SessionLibGiveAwayUiState
import com.support.play.module.presentation.giveaway.state.SessionLibGiveAwayUiState.Companion.defaultValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

internal class SessionLibGiveAwayViewModel :
    SessionLibAdvanceBaseViewModel<SessionLibGiveAwayEvent, SessionLibGiveAwayUiState>(
        defaultValue
    ), CoroutineScope {


    override val coroutineContext: CoroutineContext get() = Dispatchers.IO

    fun getGiveAwayUiState() = _state

    override fun reduceState(
        currentState: SessionLibGiveAwayUiState,
        event: SessionLibGiveAwayEvent,
    ): SessionLibGiveAwayUiState = when (event) {
        is SessionLibGiveAwayEvent.RequestMyReferralUsers -> {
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

        is SessionLibGiveAwayEvent.OnMyReferralListAvailable -> {
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_GIVEAWAY_USERS, LoadingState.COMPLETED
                ),
                users = event.users
            )
        }


        is SessionLibGiveAwayEvent.OnMyReferralPageDetailsAvailable -> {
            currentState.copy(
                loadingState = Pair(
                    LoadingType.GET_GIVEAWAY_USERS, LoadingState.COMPLETED
                ),
                leaderboardProgramInfo = event.programInfo
            )
        }

        is SessionLibGiveAwayEvent.OnMyReferralPageDetailsFailure -> {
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
                    SessionLibGiveAwayEvent.OnMyReferralListAvailable(
                        users = it,
                    )
                )
            }
        }
    }

    private fun leaderboardRepoFlow(): Flow<PagingData<SessionLibReferralUser>> {
        val params = HashMap<String, Any>()
        params["userId"] = SessionLibManager.baseAppUserInfo?.userId ?: ""
        params["packageName"] = SessionLibManager.baseAppPackageName
        if (SessionLibManager.isAppInXPMode()) params["xpMode"] = true
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false,
                prefetchDistance = 5,
                initialLoadSize = 20
            ),
            pagingSourceFactory = {
                SessionLibReferralsPagingSource(
                    REFERRAL_API_SERVICE,
                    params,
                    otherInfo = { pageInfo ->
                        _state.handleEvent(
                            SessionLibGiveAwayEvent.OnMyReferralPageDetailsAvailable(
                                programInfo = pageInfo,
                                myUser = null
                            )
                        )

                    })
            }
        ).flow.cachedIn(viewModelScope)
    }
}
