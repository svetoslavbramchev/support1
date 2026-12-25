package com.support.playlib.presentation.gameView

import com.support.playlib.presentation.gameView.gameobjects.GameState

interface GameListener {
    fun onGameStateChange(currentState: GameState, totalScore:Int, hasUserQuit:Boolean)
}

