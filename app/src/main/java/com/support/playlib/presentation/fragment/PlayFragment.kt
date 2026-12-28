package com.support.playlib.presentation.fragment

import android.graphics.Color
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.support.play.module.presentation.revenue.builder.EnoraKitPlayFactory
import com.support.play.module.presentation.revenue.model.EnoraKitRevenueData
import com.support.play.module.presentation.revenue.state.EnoraKitPlayUiState
import com.support.playlib.R
import com.support.playlib.foundation.CoreFragment
import com.support.playlib.databinding.ActivityGameBinding
import com.support.playlib.persistentcache.LocalDataStore
import com.support.playlib.presentation.gameplayView.GamePlayListener
import com.support.playlib.presentation.gameplayView.GamePlayView
import com.support.playlib.presentation.gameplayView.gameplayobjects.GamePlayState
import com.support.playlib.toolkit.handleVisualOverlaps
import com.support.playlib.toolkit.hide
import com.support.playlib.toolkit.show
import com.support.playlib.toolkit.showAlertDialog
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PlayFragment : CoreFragment<ActivityGameBinding>(ActivityGameBinding::inflate),
    View.OnClickListener, GamePlayListener {
    private val TAG = "EnoraKitGame"
    private var gameBuilder: EnoraKitPlayFactory? = null
    private var mGameView: GamePlayView? = null

    override fun initDATA() {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        //mBinding?.layoutParent?.handleVisualOverlaps(true, Gravity.NO_GRAVITY)
        mBinding?.clickListener = this
    }

    override fun initUI() {
        mBinding?.root?.handleVisualOverlaps(marginInsteadOfPadding = false, Gravity.NO_GRAVITY)
        captureBackPressState()
        mBinding?.clickListener = this
        initGameView()
        initGameModule()
    }

    private fun initGameModule() {
        gameBuilder = EnoraKitPlayFactory(mLifecycleOwner = this).build()
        gameBuilder?.startGame()
        getEnoraKitPlayUiState()
    }

    private fun getEnoraKitPlayUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            //viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                gameBuilder?.getEnoraKitPlayUiState()?.collectLatest {
                    when (it) {
                        is EnoraKitPlayUiState.OnGameStarted -> {
                            mGameView?.startGame()
                            updateEarningData(it.sessionData)
                            Log.e(TAG, "OnGameStarted")
                        }

                        is EnoraKitPlayUiState.OnGameEnded -> {
                            showRewardDialog(it.sessionData)
                            Log.e(TAG, "OnGameEnded")
                        }

                        is EnoraKitPlayUiState.OnGameError -> {
                            Log.e(TAG, "OnGameError")
                            mBinding?.layoutLoadingView?.root?.hide()
                            mBinding?.layoutLoadingView?.lottieLoadingView?.frame = 0
                            mBinding?.layoutLoadingView?.lottieLoadingView?.cancelAnimation()
                        }

                        is EnoraKitPlayUiState.OnGameUpdatedData -> {
                            Log.e(TAG, "OnGameUpdatedData")
                            updateEarningData(it.sessionData)
                        }

                        is EnoraKitPlayUiState.OnHideLoadingView -> {
                            Log.e(TAG, "OnHideLoadingView")
                            if (it.gameState != EnoraKitPlayUiState.GameState.GAME_SYNC_DATA) {
                                mBinding?.layoutLoadingView?.root?.hide()
                                mBinding?.layoutLoadingView?.lottieLoadingView?.frame = 0
                                mBinding?.layoutLoadingView?.lottieLoadingView?.cancelAnimation()
                            }
                        }

                        is EnoraKitPlayUiState.OnShowLoadingView -> {
                            Log.e(TAG, "OnShowLoadingView")
                            if (it.gameState != EnoraKitPlayUiState.GameState.GAME_SYNC_DATA) {
                                mBinding?.layoutLoadingView?.root?.show()
                                mBinding?.layoutLoadingView?.lottieLoadingView?.playAnimation()
                            }
                        }

                        EnoraKitPlayUiState.EmptyState -> {
                            Log.e(TAG, "EmptyState")
                        }
                    }
               // }
            }
        }
    }

    private fun updateEarningData(sessionData: EnoraKitRevenueData?) {
        sessionData?.let { info ->
            mBinding?.sessionData = info
            LocalDataStore.setUserDetail(LocalDataStore.getUserDetail()?.apply {
                coinBalance = info.currentEarningsData.userCredits
                userBalance = info.currentEarningsData.userCreditsInUSD
                userBalanceDouble = info.currentEarningsData.userCreditsInUSD
            })
        }
    }

    override fun onClick(view: View?) {
        when (view) {

            mBinding?.layoutToolbar?.btnClose -> {
                showEndSessionDialog()
            }

            mBinding?.btnMoveBack -> {
                mGameView?.moveCharacterToLeft()
            }

            mBinding?.btnMoveForward -> {
                mGameView?.moveCharacterToRight()
            }
        }
    }

    private fun initGameView() {
        mGameView = GamePlayView(requireActivity(), null)
        mGameView?.showGameViewOverLapBox(false)?.showLineSeparatorGradiant(true)
            ?.lineSeparatorGradiantColor(
                Color.parseColor("#FEB018"), // Starting color
                Color.parseColor("#FD4F10"), // Ending color
            )?.noOfLives(1)?.noOfCoinAfterIncreaseSpeed(8)?.isSoundMute(false)
            ?.setStartingGameSpeed(10f)?.setGameSpeedIncrementFactorFactor(0.15f)
            ?.setGameListener(this)?.build()

        mBinding?.gameViewContainer?.addView(mGameView)


    }

    override fun onGameStateChange(currentState: GamePlayState, totalScore: Int, hasUserQuit: Boolean) {
        if (currentState == GamePlayState.ENDED) {
            lifecycleScope.launch {
                gameBuilder?.endGame()
            }
        }
    }

    private fun showRewardDialog(sessionData: EnoraKitRevenueData?) {
        mBase?.showAlertDialog(
            imageRes = R.drawable.icon_reward,
            title = "\n" + getString(R.string.congrats),
            earning = sessionData?.currentEarningsData?.getBalanceWithCurrency(),
            subtitle = getString(R.string.session_ended_title),
            message = getString(R.string.session_ended_message),
            showClose = false,
            cancelable = false,
            positiveRes = R.string.reward,
            positiveClick = {
                findNavController().popBackStack()
            })
    }

    private fun showEndSessionDialog() {
        mGameView?.pauseGame()
        mBase?.showAlertDialog(
            imageRes = R.drawable.icon_end_session,
            title = "\n" + getString(R.string.ending_session),
            subtitle = getString(R.string.you_are_so_close),
            message = getString(R.string.session_end_message),
            positiveRes = R.string.continue_,
            negativeRes = R.string.close,
            showClose = false,
            cancelable = false,
            positiveClick = {
                mGameView?.clearGameView()
                gameBuilder?.endGame()
            },
            negativeClick = {
                mGameView?.resumeGame()
            })
    }

    override fun onSuperBackPressed() {
        super.onSuperBackPressed()
        showEndSessionDialog()
    }
}