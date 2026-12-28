package com.support.play.module.presentation.revenue.builder

import androidx.annotation.Keep
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.lifecycleScope
import com.support.play.module.foundation.core.EnoraKitProCoreViewModel
import com.support.play.module.presentation.revenue.controller.EnoraKitPlayFlowController
import com.support.play.module.presentation.revenue.event.EnoraKitRevenueEvent
import com.support.play.module.presentation.revenue.state.EnoraKitPlayUiState
import com.support.play.module.presentation.revenue.viewmodel.EnoraKitRevenueViewModel
import com.support.play.module.toolkit.EnoraKitLifecycleCoordinator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

@Keep
class EnoraKitPlayFactory(
    private val nextSyncTime: Long = 15,
    private val mLifecycleOwner: LifecycleOwner,
) : LifecycleOwner, ViewModelStoreOwner {
    private var syncTime: Long = 0
    private var mTimerJob: Job? = null
    private val mAppViewModelProvider: ViewModelStore by lazy { ViewModelStore() }
    private val mLifecycleDispatcher = EnoraKitLifecycleCoordinator(mLifecycleOwner)

    private val mGameFlowController = EnoraKitPlayFlowController()

    fun getEnoraKitPlayUiState(): SharedFlow<EnoraKitPlayUiState> {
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

    private lateinit var mVideoModel: EnoraKitRevenueViewModel

    init {
        mLifecycleOwner.lifecycle.addObserver(lifecycleEventObserver)
    }

    fun build(): EnoraKitPlayFactory {
        setupViewModels()
        return this
    }

    /**
     * initialize viewmodel
     */
    private fun setupViewModels() {
        mVideoModel = ViewModelProvider(this)[EnoraKitRevenueViewModel::class.java]
        renderUiState()
    }

    /**
     * Event State observer
     */
    private fun renderUiState() {
        mVideoModel.renderState { state ->
            when (state.loadingState.first) {
                EnoraKitProCoreViewModel.LoadingType.EMPTY_STATE -> {

                }

                EnoraKitProCoreViewModel.LoadingType.GET_ONGOING_SESSION, EnoraKitProCoreViewModel.LoadingType.START_NEW_SESSION -> {
                    when (state.loadingState.second) {
                        EnoraKitProCoreViewModel.LoadingState.PROCESSING -> {
                            mLifecycleOwner.lifecycleScope.launch {
                                mGameFlowController.emitValue(
                                    EnoraKitPlayUiState.OnShowLoadingView(gameState = EnoraKitPlayUiState.GameState.GAME_START)
                                )
                            }
                        }

                        EnoraKitProCoreViewModel.LoadingState.COMPLETED -> {
                            mLifecycleOwner.lifecycleScope.launch {
                                mGameFlowController.emitValue(
                                    EnoraKitPlayUiState.OnHideLoadingView(gameState = EnoraKitPlayUiState.GameState.GAME_END)
                                )
                            }
                            state.sessionData?.let { info ->
                                if (!info.sessionId.isNullOrEmpty()) {
                                    mLifecycleOwner.lifecycleScope.launch {
                                        delay(5)
                                        mGameFlowController.emitValue(
                                            EnoraKitPlayUiState.OnGameStarted(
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
                                    EnoraKitPlayUiState.OnGameError(
                                        gameState = EnoraKitPlayUiState.GameState.GAME_START,
                                        errorMessage = state.errorMessage
                                    )
                                )
                            }
                        }
                    }
                }

                EnoraKitProCoreViewModel.LoadingType.SYNC_FOCUS_TIME -> {
                    when (state.loadingState.second) {
                        EnoraKitProCoreViewModel.LoadingState.PROCESSING -> {
                            mLifecycleOwner.lifecycleScope.launch {
                                mGameFlowController.emitValue(
                                    EnoraKitPlayUiState.OnShowLoadingView(gameState = EnoraKitPlayUiState.GameState.GAME_SYNC_DATA)
                                )
                            }
                        }

                        EnoraKitProCoreViewModel.LoadingState.COMPLETED -> {
                            mLifecycleOwner.lifecycleScope.launch {
                                mGameFlowController.emitValue(
                                    EnoraKitPlayUiState.OnGameUpdatedData(
                                        sessionData = state.sessionData,
                                        additionalData = state.additionalData
                                    )
                                )
                            }
                        }

                        EnoraKitProCoreViewModel.LoadingState.ERROR -> {
                            mLifecycleOwner.lifecycleScope.launch {
                                mGameFlowController.emitValue(
                                    EnoraKitPlayUiState.OnGameError(
                                        gameState = EnoraKitPlayUiState.GameState.GAME_SYNC_DATA,
                                        errorMessage = state.errorMessage
                                    )
                                )
                            }
                        }

                        else -> {}
                    }
                }

                EnoraKitProCoreViewModel.LoadingType.SESSION_END -> {
                    when (state.loadingState.second) {
                        EnoraKitProCoreViewModel.LoadingState.PROCESSING -> {
                            mLifecycleOwner.lifecycleScope.launch {
                                mGameFlowController.emitValue(
                                    EnoraKitPlayUiState.OnShowLoadingView(gameState = EnoraKitPlayUiState.GameState.GAME_END)
                                )
                            }
                        }

                        EnoraKitProCoreViewModel.LoadingState.COMPLETED -> {
                            mLifecycleOwner.lifecycleScope.launch {
                                mGameFlowController.emitValue(
                                    EnoraKitPlayUiState.OnHideLoadingView(gameState = EnoraKitPlayUiState.GameState.GAME_END)
                                )
                                delay(5)
                                mGameFlowController.emitValue(
                                    EnoraKitPlayUiState.OnGameEnded(
                                        sessionData = state.sessionData,
                                        additionalData = state.additionalData
                                    )
                                )
                            }
                            state.clearState()
                        }

                        EnoraKitProCoreViewModel.LoadingState.ERROR -> {
                            mLifecycleOwner.lifecycleScope.launch {
                                mGameFlowController.emitValue(
                                    EnoraKitPlayUiState.OnGameError(
                                        gameState = EnoraKitPlayUiState.GameState.GAME_END,
                                        errorMessage = state.errorMessage
                                    )
                                )
                            }
                        }

                        else -> {
                            mLifecycleOwner.lifecycleScope.launch {
                                mGameFlowController.emitValue(
                                    EnoraKitPlayUiState.OnHideLoadingView(gameState = EnoraKitPlayUiState.GameState.GAME_END)
                                )
                            }
                        }
                    }
                }

                else -> {
                    mLifecycleOwner.lifecycleScope.launch {
                        mGameFlowController.emitValue(
                            EnoraKitPlayUiState.OnGameError(
                                gameState = EnoraKitPlayUiState.GameState.OTHER,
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
                    .handleEvent(EnoraKitRevenueEvent.RequestSyncFocusTime(syncTime.toString()))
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
                .handleEvent(EnoraKitRevenueEvent.RequestOngoingSessionInfo(true))
        }
    }

    fun syncGame() {
        mLifecycleOwner.lifecycleScope.launch {
            mVideoModel.getSessionUiState()
                .handleEvent(EnoraKitRevenueEvent.RequestSyncFocusTime(syncTime.toString()))
        }
    }

    fun endGame() {
        mLifecycleOwner.lifecycleScope.launch {
            mVideoModel.getSessionUiState()
                .handleEvent(EnoraKitRevenueEvent.RequestEndSession(syncTime.toString()))
            cancelAndResetTimer()
        }
    }
}