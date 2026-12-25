package com.support.play.module.presentation.earning.builder

import androidx.annotation.Keep
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.lifecycleScope
import com.support.play.module.foundation.base.SessionLibAdvanceBaseViewModel
import com.support.play.module.presentation.earning.controller.SessionLibGameFlowController
import com.support.play.module.presentation.earning.event.SessionLibEarningEvent
import com.support.play.module.presentation.earning.state.SessionLibGameUiState
import com.support.play.module.presentation.earning.viewmodel.SessionLibEarningViewModel
import com.support.play.module.toolkit.SessionLibCustomLifecycleDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

@Keep
class SessionLibGameBuilder(
    private val nextSyncTime: Long = 15,
    private val mLifecycleOwner: LifecycleOwner,
) : LifecycleOwner, ViewModelStoreOwner {
    private var syncTime: Long = 0
    private var mTimerJob: Job? = null
    private val mAppViewModelProvider: ViewModelStore by lazy { ViewModelStore() }
    private val mLifecycleDispatcher = SessionLibCustomLifecycleDispatcher(mLifecycleOwner)

    private val mGameFlowController = SessionLibGameFlowController()

    fun getSessionLibGameUiState(): SharedFlow<SessionLibGameUiState> {
        return mGameFlowController.mySharedFlow
    }

    private val lifecycleEventObserver by lazy {
        LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_CREATE -> {
                    mLifecycleDispatcher.onPreSuperOnCreate()
                }

                Lifecycle.Event.ON_RESUME -> {
                    mLifecycleDispatcher.onPreSuperOnResume()
                }

                Lifecycle.Event.ON_PAUSE -> {
                    mLifecycleDispatcher.onPreSuperOnPause()
                }

                Lifecycle.Event.ON_STOP -> {
                    mLifecycleDispatcher.onPreSuperOnStop()
                }

                Lifecycle.Event.ON_DESTROY -> {
                    mLifecycleDispatcher.onPreSuperOnDestroy()
                }

                else -> {}
            }
        }
    }

    override val viewModelStore: ViewModelStore get() = mAppViewModelProvider
    override val lifecycle: Lifecycle get() = mLifecycleDispatcher.lifecycle

    private lateinit var mVideoModel: SessionLibEarningViewModel

    init {
        mLifecycleOwner.lifecycle.addObserver(lifecycleEventObserver)
    }

    fun build(): SessionLibGameBuilder {
        setupViewModels()
        return this
    }

    /**
     * initialize viewmodel
     */
    private fun setupViewModels() {
        mVideoModel = ViewModelProvider(this)[SessionLibEarningViewModel::class.java]
        renderUiState()
    }

    /**
     * Event State observer
     */
    private fun renderUiState() {
        mVideoModel.renderState { state ->
            when (state.loadingState.first) {
                SessionLibAdvanceBaseViewModel.LoadingType.EMPTY_STATE -> {

                }

                SessionLibAdvanceBaseViewModel.LoadingType.GET_ONGOING_SESSION, SessionLibAdvanceBaseViewModel.LoadingType.START_NEW_SESSION -> {
                    when (state.loadingState.second) {
                        SessionLibAdvanceBaseViewModel.LoadingState.PROCESSING -> {
                            mLifecycleOwner.lifecycleScope.launch {
                                mGameFlowController.emitValue(
                                    SessionLibGameUiState.OnShowLoadingView(gameState = SessionLibGameUiState.GameState.GAME_START)
                                )
                            }
                        }

                        SessionLibAdvanceBaseViewModel.LoadingState.COMPLETED -> {
                            mLifecycleOwner.lifecycleScope.launch {
                                mGameFlowController.emitValue(
                                    SessionLibGameUiState.OnHideLoadingView(gameState = SessionLibGameUiState.GameState.GAME_END)
                                )
                            }
                            state.sessionData?.let { info ->
                                if (!info.sessionId.isNullOrEmpty()) {
                                    mLifecycleOwner.lifecycleScope.launch {
                                        delay(5)
                                        mGameFlowController.emitValue(
                                            SessionLibGameUiState.OnGameStarted(
                                                sessionData = state.sessionData,
                                                additionalData = state.additionalData
                                            )
                                        )
                                    }
                                    manageTimer()
                                }
                            }
                        }

                        else -> {
                            mLifecycleOwner.lifecycleScope.launch {
                                mGameFlowController.emitValue(
                                    SessionLibGameUiState.OnGameError(
                                        gameState = SessionLibGameUiState.GameState.GAME_START,
                                        errorMessage = state.errorMessage
                                    )
                                )
                            }
                        }
                    }
                }

                SessionLibAdvanceBaseViewModel.LoadingType.SYNC_FOCUS_TIME -> {
                    when (state.loadingState.second) {
                        SessionLibAdvanceBaseViewModel.LoadingState.PROCESSING -> {
                            mLifecycleOwner.lifecycleScope.launch {
                                mGameFlowController.emitValue(
                                    SessionLibGameUiState.OnShowLoadingView(gameState = SessionLibGameUiState.GameState.GAME_SYNC_DATA)
                                )
                            }
                        }

                        SessionLibAdvanceBaseViewModel.LoadingState.COMPLETED -> {
                            mLifecycleOwner.lifecycleScope.launch {
                                mGameFlowController.emitValue(
                                    SessionLibGameUiState.OnGameUpdatedData(
                                        sessionData = state.sessionData,
                                        additionalData = state.additionalData
                                    )
                                )
                            }
                        }

                        SessionLibAdvanceBaseViewModel.LoadingState.ERROR -> {
                            mLifecycleOwner.lifecycleScope.launch {
                                mGameFlowController.emitValue(
                                    SessionLibGameUiState.OnGameError(
                                        gameState = SessionLibGameUiState.GameState.GAME_SYNC_DATA,
                                        errorMessage = state.errorMessage
                                    )
                                )
                            }
                        }

                        else -> {}
                    }
                }

                SessionLibAdvanceBaseViewModel.LoadingType.SESSION_END -> {
                    when (state.loadingState.second) {
                        SessionLibAdvanceBaseViewModel.LoadingState.PROCESSING -> {
                            mLifecycleOwner.lifecycleScope.launch {
                                mGameFlowController.emitValue(
                                    SessionLibGameUiState.OnShowLoadingView(gameState = SessionLibGameUiState.GameState.GAME_END)
                                )
                            }
                        }

                        SessionLibAdvanceBaseViewModel.LoadingState.COMPLETED -> {
                            mLifecycleOwner.lifecycleScope.launch {
                                mGameFlowController.emitValue(
                                    SessionLibGameUiState.OnHideLoadingView(gameState = SessionLibGameUiState.GameState.GAME_END)
                                )
                                delay(5)
                                mGameFlowController.emitValue(
                                    SessionLibGameUiState.OnGameEnded(
                                        sessionData = state.sessionData,
                                        additionalData = state.additionalData
                                    )
                                )
                            }
                            state.clearState()
                        }

                        SessionLibAdvanceBaseViewModel.LoadingState.ERROR -> {
                            mLifecycleOwner.lifecycleScope.launch {
                                mGameFlowController.emitValue(
                                    SessionLibGameUiState.OnGameError(
                                        gameState = SessionLibGameUiState.GameState.GAME_END,
                                        errorMessage = state.errorMessage
                                    )
                                )
                            }
                        }

                        else -> {
                            mLifecycleOwner.lifecycleScope.launch {
                                mGameFlowController.emitValue(
                                    SessionLibGameUiState.OnHideLoadingView(gameState = SessionLibGameUiState.GameState.GAME_END)
                                )
                            }
                        }
                    }
                }

                else -> {
                    mLifecycleOwner.lifecycleScope.launch {
                        mGameFlowController.emitValue(
                            SessionLibGameUiState.OnGameError(
                                gameState = SessionLibGameUiState.GameState.OTHER,
                                errorMessage = state.errorMessage
                            )
                        )
                    }
                }
            }
        }
    }


    private fun manageTimer() {
        mTimerJob?.cancel()
        mTimerJob = mLifecycleOwner.lifecycleScope.launch {
            syncTime = syncTime.plus(1)
            if (syncTime >= nextSyncTime) {
                mVideoModel.getSessionUiState()
                    .handleEvent(SessionLibEarningEvent.RequestSyncFocusTime(syncTime.toString()))
                syncTime = 0
            }
            delay(1000)
            manageTimer()
        }
    }

    private fun cancelAndResetTimer() {
        mLifecycleOwner.lifecycleScope.launch {
            mTimerJob?.cancel()
            syncTime = 0
        }
    }

    fun startGame() {
        mLifecycleOwner.lifecycleScope.launch {
            mVideoModel.getSessionUiState()
                .handleEvent(SessionLibEarningEvent.RequestOngoingSessionInfo(true))
        }
    }

    fun syncGame() {
        mLifecycleOwner.lifecycleScope.launch {
            mVideoModel.getSessionUiState()
                .handleEvent(SessionLibEarningEvent.RequestSyncFocusTime(syncTime.toString()))
        }
    }

    fun endGame() {
        mLifecycleOwner.lifecycleScope.launch {
            mVideoModel.getSessionUiState()
                .handleEvent(SessionLibEarningEvent.RequestEndSession(syncTime.toString()))
            cancelAndResetTimer()
        }
    }
}