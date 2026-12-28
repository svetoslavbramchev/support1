package com.support.playlib.presentation.gameplayView

import com.support.playlib.presentation.gameplayView.gameplayobjects.GamePlayState

interface GamePlayListener {
    fun onGameStateChange(currentState: GamePlayState, totalScore:Int, hasUserQuit:Boolean)
}

