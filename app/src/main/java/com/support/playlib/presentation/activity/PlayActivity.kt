package com.support.playlib.presentation.activity

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.support.play.module.presentation.revenue.builder.EnoraKitPlayFactory
import com.support.play.module.presentation.revenue.model.EnoraKitRevenueData
import com.support.play.module.presentation.revenue.state.EnoraKitPlayUiState
import com.support.playlib.R
import com.support.playlib.databinding.ActivityGameBinding
import com.support.playlib.persistentcache.LocalDataStore
import com.support.playlib.persistentcache.LanguageManager
import com.support.playlib.presentation.gameplayView.GamePlayListener
import com.support.playlib.presentation.gameplayView.GamePlayView
import com.support.playlib.presentation.gameplayView.gameplayobjects.GamePlayState
import com.support.playlib.toolkit.handleVisualOverlaps
import com.support.playlib.toolkit.hide
import com.support.playlib.toolkit.show
import com.support.playlib.toolkit.showAlertDialog
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PlayActivity : AppCompatActivity(), View.OnClickListener, GamePlayListener {
    private val TAG = "EnoraKitGame"
    private var mBinding: ActivityGameBinding? = null
    private var gameBuilder: EnoraKitPlayFactory? = null

    private var mGameView: GamePlayView? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = ActivityGameBinding.inflate(layoutInflater)
        setContentView(mBinding?.root)

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        mBinding?.layoutParent?.handleVisualOverlaps(true, Gravity.NO_GRAVITY)
        mBinding?.clickListener = this
        initGameView()
        initGameModule()
    }

    override fun attachBaseContext(base: Context?) {
        base?.let { super.attachBaseContext(LanguageManager.onAttach(it)) }
    }

    private fun initGameModule() {
        gameBuilder = EnoraKitPlayFactory(mLifecycleOwner = this).build()
        gameBuilder?.startGame()
        getEnoraKitGameUiState()
    }

    private fun getEnoraKitGameUiState() {
        lifecycleScope.launch {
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
        mGameView = GamePlayView(this, null)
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
        showAlertDialog(
            imageRes = R.drawable.icon_reward,
            title = "\n" + getString(R.string.congrats),
            earning = sessionData?.currentEarningsData?.getBalanceWithCurrency(),
            subtitle = getString(R.string.session_ended_title),
            message = getString(R.string.session_ended_message),
            showClose = false,
            cancelable = false,
            positiveRes = R.string.reward,
            positiveClick = {
                finish()
            })
    }

    private fun showEndSessionDialog() {
        mGameView?.pauseGame()
        showAlertDialog(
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
}