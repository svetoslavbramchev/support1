package com.support.playlib.presentation.gameplayView.gameplayobjects

import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import com.support.playlib.toolkit.toPx

data class GameStateNew(
    var playerWidth: Int = 0,
    var playerHeight: Int = 0,
    var columnWidth: Int = 0,
    var currentLevelSpeed: Int = 0,
    var devAddedLives: Int = 1,
    var playerLives: Int = 1,
    var noOfCoinForSpedChange: Int = 10,
    var totalScore: Int = 0,
    var totalHitObstacles: Int = 0,
    var playerColumnPosition: Int = 0,
    var gameViewWidth: Int = 0,
    var gameViewHeight: Int = 0,
    val robotBottomPadding: Int = PLAYER_BOTTOM_PADDING,
    var gameStartSpeed: Float = 12f,
    var currentGameSpeed: Float = gameStartSpeed,
    var currentGameSpeedFactor: Float = 1.5f,
    var incrementFactor: Float = 0.18f,
    var currentGameState: GamePlayState = GamePlayState.DEFAULT,
    var currentGameScoreFactor: Int = -1,
    var needToGenerateNewObject: Boolean = false,
    var needToShowOverLayBox: Boolean = false,
    var isNeedToShowLineSeparator: Boolean = false,
    var isSoundMute: Boolean = false,
    var lineSeparatorColorStart: Int = Color.WHITE,
    var lineSeparatorColorEnd: Int = Color.WHITE,

    val boxPaint: Paint = Paint().apply {
        color = Color.parseColor("#4D000000"); // Set color to blue
        style = Paint.Style.FILL // Set style to fill
    }
) {
    fun resetGameValue() {
        currentGameState = GamePlayState.DEFAULT
        playerLives = devAddedLives
        playerLives = 1
        totalScore = 0
        totalHitObstacles = 0
        playerColumnPosition = 0
        currentGameSpeedFactor = 1.5f
    }


    val centerX
        get() =
            (playerColumnPosition * columnWidth) + (columnWidth / 2) - (playerWidth / 2)
    val centerY
        get() =
            gameViewHeight - (playerHeight) - robotBottomPadding // Ad

    val playerReact
        get() = RectF(
            /* left = */ centerX.toFloat(),
            /* top = */ centerY.toFloat() - playerHeight,
            /* right = */ (centerX + playerWidth).toFloat(),
            /* bottom = */ (centerY).toFloat()
        )
}


const val WIDTH_REDUCE_FACTOR = 0.5f
const val HEIGHT_REDUCE_FACTOR = 0.5f

const val WIDTH_INCREASE_FACTOR = 0.5f
const val HEIGHT_INCREASE_FACTOR = 0.5f


const val PLAYER_BOTTOM_PADDING = 1

const val COLLECTABLE_FACTOR = 0.40f
const val OBSTACLES_FACTOR = 0.35f

val TOP_FALLING_PADDING = 90.toPx()

