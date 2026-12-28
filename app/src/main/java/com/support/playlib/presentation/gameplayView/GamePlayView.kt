package com.support.playlib.presentation.gameplayView

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.util.Log
import com.support.playlib.presentation.gameplayView.gameplayobjects.CoinNew
import com.support.playlib.presentation.gameplayView.gameplayobjects.GamePlayState
import com.support.playlib.presentation.gameplayView.gameplayobjects.ObstacleNew
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

class GamePlayView(context: Context, attrs: AttributeSet?) : CommonGamePlayView(context, attrs) {

    private var objectGenerationOffset = 0
    private var previousTime: Long = 0
    private var isCanvasDrawing = false
    private var duration = 50
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        // Draw lane separators (pipes)
        canvasPaint.style = Paint.Style.FILL
        drawLaneSeparators(canvas)
        drawPlayer(canvas)

        if (gameState.currentGameState == GamePlayState.RUNNING) {
            isCanvasDrawing = true

            objectGenerationOffset = (gameState.gameStartSpeed + getCurrentGameLevel()).roundToInt()

            // Generate objects
            if (myGameObjects.isEmpty() || myGameObjects.size < 3) {
                generateInitialObstacles { generateCollectibles(it) }
            }

            synchronized(myGameObjects) {
                val copyOfObstacleList = myGameObjects.toMutableList()
                copyOfObstacleList.forEachIndexed { _, objectsCopy ->
                    objectsCopy.draw(
                        canvas = canvas, gameState = gameState
                    )
                    if (objectsCopy.generateNewObject(gameState = gameState)) {
//                        generateInitialObstacles {
//                            generateCollectibles(it)
//                        }
                    }
                    if (objectsCopy.isDestroyed(gameState)) {
                        if (objectsCopy is ObstacleNew) {
                            gameState.playerLives--
                            gameState.totalHitObstacles += 1
                            performHapticFeedback(1)
                            explosionX = gameState.centerX
                            explosionY = gameState.centerY - gameState.playerHeight
                            myGameObjects.remove(objectsCopy)
                            isExplosionVisible = true
                            if (gameState.isSoundMute.not()) {
                                gameSoundPlayer.playExplosionSound()
                            }

                            if (gameState.playerLives <= 0) {
                                endGame(hasUserQuit = false)
                            }
                        }

                        if (objectsCopy is CoinNew) {
                            gameState.totalScore += 1
                            myGameObjects.remove(objectsCopy)
                            triggerCoinCollectEffect(
                                gameState.centerX, (gameState.centerY - gameState.playerHeight)
                            )
                            if (gameState.isSoundMute.not()) {
                                gameSoundPlayer.playCongratulationSound()
                            }

                        }

                    }
                    if (objectsCopy.isOutOfScreen(gameState)) {
                        myGameObjects.remove(objectsCopy)
                        gameState.needToGenerateNewObject = true
                    }
                }
            }

            explosionEffect(canvas)
            drawCoinCollectEffects(canvas)
            isCanvasDrawing = false
        }
        drawDebugTextScore(canvas)
        invalidate()
    }

    private fun drawDebugTextScore(canvas: Canvas) {
       /* canvasPaint.color = Color.WHITE
        canvasPaint.textSize = 30f
        if (BuildConfig.DEBUG) {
            canvas.drawText("$stringScore : ${gameState.totalScore}", 20f, 70f, canvasPaint)
            canvas.drawText("$stringSpeed : ${gameState.currentGameSpeed}", 20f, 100f, canvasPaint)
            canvas.drawText(
                "$stringAvailableLives : ${gameState.playerLives}",
                20f,
                130f,
                canvasPaint
            )
            canvas.drawText("Current Level : ${getCurrentGameLevel()}", 20f, 160f, canvasPaint)
        }*/
    }

    private fun generateInitialObstacles(callback: (list: MutableList<Int>) -> Unit) {
        Log.e("Generate", "Object:Triggered ${getCurrentGameLevel()}")
        val iterator = (1..2).iterator()
        val laneList = mutableListOf(0, 1, 2, 3)
        obstacleIterator(iterator, laneList, callback)
    }

    /**
     * Game thread
     */
    override fun gameThread() {
        if (gameState.currentGameState != GamePlayState.RUNNING) return
        previousTime = System.nanoTime()
        val refreshRate: Float = display.refreshRate
        val frameTime = 1e9f / refreshRate // Frame time in nanoseconds
        gameThreadJob = CoroutineScope(Dispatchers.Default).launch {
            while (gameState.currentGameState == GamePlayState.RUNNING) {

                val currentTime = System.nanoTime()
                val deltaTime = currentTime - previousTime

                if (deltaTime >= frameTime) {
                    // Update the game state
                    updateGameSpeed() // convert deltaTime to seconds

                    // Render the game frame

                    Log.e("GameFrame", "Rendered")
                    // Set previous time for next loop iteration
                    previousTime = currentTime
                }
            }
        }
        invalidate()
    }

    private fun getCurrentGameLevel(): Int {
        return abs(gameState.totalScore / gameState.noOfCoinForSpedChange)
    }

    private fun updateGameSpeed() {
        if (gameState.currentGameScoreFactor != getCurrentGameLevel()) {
            gameState.currentGameScoreFactor = getCurrentGameLevel()
            gameState.currentGameSpeed = if (gameState.currentGameScoreFactor > 0) {
                gameState.currentGameSpeedFactor =
                    gameState.currentGameSpeedFactor.plus(gameState.incrementFactor)
                gameState.gameStartSpeed.times(gameState.currentGameSpeedFactor)
            } else {
                gameState.gameStartSpeed.times(gameState.currentGameSpeedFactor)
            }
            if (gameState.currentGameSpeed > 50f) {
                gameState.currentGameSpeed = 50f
            }
        }
    }

}




