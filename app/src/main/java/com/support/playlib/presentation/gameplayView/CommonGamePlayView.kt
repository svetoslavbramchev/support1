package com.support.playlib.presentation.gameplayView

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Shader
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.util.Log
import android.view.View
import androidx.annotation.ColorInt
import androidx.core.content.ContextCompat
import androidx.core.graphics.scale
import com.support.playlib.R
import com.support.playlib.presentation.gameplayView.gameplayUtils.CollectedCoinsAnimation
import com.support.playlib.presentation.gameplayView.gameplayUtils.GamePlaySoundManager
import com.support.playlib.presentation.gameplayView.gameplayobjects.COLLECTABLE_FACTOR
import com.support.playlib.presentation.gameplayView.gameplayobjects.CoinNew
import com.support.playlib.presentation.gameplayView.gameplayobjects.GameObjectsNew
import com.support.playlib.presentation.gameplayView.gameplayobjects.GamePlayState
import com.support.playlib.presentation.gameplayView.gameplayobjects.GameStateNew
import com.support.playlib.presentation.gameplayView.gameplayobjects.OBSTACLES_FACTOR
import com.support.playlib.presentation.gameplayView.gameplayobjects.ObstacleNew
import com.support.playlib.presentation.gameplayView.gameplayobjects.GamePlayerFacing
import com.support.playlib.presentation.gameplayView.gameplayobjects.TOP_FALLING_PADDING
import com.support.playlib.toolkit.getDrawable
import com.support.playlib.toolkit.toJson
import kotlinx.coroutines.Job
import kotlin.math.roundToInt

abstract class CommonGamePlayView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    protected var gameThreadJob: Job? = null

    protected val canvasPaint by lazy { Paint() }
    protected val gameSoundPlayer by lazy { GamePlaySoundManager(context) }
    private val collectedCoinEffects = mutableListOf<CollectedCoinsAnimation>()
    private var currentPlayerFacing = GamePlayerFacing.FACING_LEFT

    protected var myGameObjects = ArrayList<GameObjectsNew>()
    private var characterObjectAsset =
        ContextCompat.getDrawable(context, R.drawable.ic_player_character_left)
    private val explosionDrawable by lazy {
        ContextCompat.getDrawable(
            context, R.drawable.explosion
        )
    }

    private val collectibleObjectAsset by lazy {
        listOf(
            getDrawable(R.drawable.lib_icon_coin).toBitmap(),
        )
    }
    private val callableObjectAsset by lazy {
        listOf(
            getDrawable(R.drawable.ic_obstacle_first).toBitmap(),
            getDrawable(R.drawable.ic_obstacle_second).toBitmap(),
            getDrawable(R.drawable.ic_obstacle_third).toBitmap(),
            getDrawable(R.drawable.ic_obstacle_forth).toBitmap()
        )
    }

    protected val stringScore by lazy { "Score" }
    protected val stringSpeed by lazy { "Speed" }
    protected val stringDamage by lazy { "Damage" }
    protected val stringAvailableLives by lazy { "Lives" }

    protected var isExplosionVisible = false
    protected var explosionX = 0
    protected var explosionY = 0
    private var explosionDrawableTime = 10


    var gameState = GameStateNew()
    var devGameState = GameStateNew()

    protected var listener: GamePlayListener? = null

    abstract fun gameThread()

    fun setGameListener(listener: GamePlayListener): CommonGamePlayView {
        this.listener = listener
        return this
    }

    fun showGameViewOverLapBox(isNeedToShow: Boolean): CommonGamePlayView {
        devGameState.needToShowOverLayBox = isNeedToShow
        return this
    }

    fun showLineSeparatorGradiant(isNeedToShow: Boolean): CommonGamePlayView {
        devGameState.isNeedToShowLineSeparator = isNeedToShow
        return this
    }

    fun lineSeparatorGradiantColor(
        @ColorInt colorStart: Int,
        @ColorInt colorEnd: Int
    ): CommonGamePlayView {
        devGameState.lineSeparatorColorEnd = colorEnd
        return this
    }

    fun noOfLives(noOfLives: Int): CommonGamePlayView {
        devGameState.playerLives = noOfLives
        return this
    }

    fun noOfCoinAfterIncreaseSpeed(noOfCoinForSpedChange: Int): CommonGamePlayView {
        devGameState.noOfCoinForSpedChange = noOfCoinForSpedChange
        return this
    }

    fun isSoundMute(isSoundMute: Boolean): CommonGamePlayView {
        devGameState.isSoundMute = isSoundMute
        return this
    }

    fun setStartingGameSpeed(startingGameSpeed: Float): CommonGamePlayView {
        devGameState.gameStartSpeed = startingGameSpeed
        return this
    }

    fun setGameSpeedIncrementFactorFactor(incrementFactor: Float): CommonGamePlayView {
        devGameState.incrementFactor = incrementFactor
        return this
    }

    fun build() {
        gameState = devGameState
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        gameState.gameViewWidth = w
        gameState.gameViewHeight = h
        // Calculate robot width and height only once when the size changes
        gameState.playerWidth = (gameState.gameViewWidth / 3.25).toInt()
        gameState.playerHeight = gameState.playerWidth + 10
        gameState.columnWidth = gameState.gameViewWidth / 4

        canvasPaint.setXfermode(PorterDuffXfermode(PorterDuff.Mode.SRC))
        devGameState = gameState
    }

    fun obstacleIterator(
        iterator: IntIterator,
        laneList: MutableList<Int>,
        callback: (MutableList<Int>) -> Unit
    ) {
        if (iterator.hasNext()) {
            val objectNo = iterator.next()
            Log.e("Iterator", "NextItemTriggered ${objectNo}")
            generateObstacles(laneList) {
                Log.e("Iterator", "MoveToNext")
                obstacleIterator(iterator, it, callback)
            }
        } else {
            callback.invoke(laneList)
        }
    }

    fun generateCollectibles(lanes: MutableList<Int>) {
        Log.e("Generate", "Coint:Triggered")
        if (lanes.isEmpty()) {
            return
        } else {
            val lane = lanes.random()
            lanes.remove(lane)
            val reduceFactor = COLLECTABLE_FACTOR
            val reducedWidth = (gameState.playerWidth * reduceFactor).toInt()
            val reducedHeight = (gameState.playerHeight * reduceFactor).toInt()
            myGameObjects.add(
                CoinNew(
                    lane = lane,
                    startY = gameState.currentGameSpeed,
                    bitmap = collectibleObjectAsset.random().scale(reducedWidth, reducedHeight),
                )
            )
        }
    }

    private fun generateObstacles(
        seedRange: MutableList<Int>,
        callback: (MutableList<Int>) -> Unit
    ) {
        if (seedRange.isEmpty()) callback.invoke(seedRange)
        val firstObjectLane = (seedRange).random()
        Log.e("Iterator", "Seed${seedRange.toJson()}")
        seedRange.remove(firstObjectLane)
        val reduceFactor = OBSTACLES_FACTOR // Reduce to 50%
        val reducedWidth = (gameState.playerWidth * reduceFactor).toInt()
        val reducedHeight = (gameState.playerHeight * reduceFactor).toInt()
        myGameObjects.add(
            ObstacleNew(
                lane = firstObjectLane,
                startY = 0f,
                isCollusionHappen = false,
                bitmap = callableObjectAsset.random().scale(reducedWidth, reducedHeight)
            )
        )
        //  }
        callback.invoke(seedRange)

    }

    protected fun drawPlayer(canvas: Canvas) {
        val playerWidth = (gameState.playerWidth) // Desired width
        val playerHeight =
            (characterObjectAsset?.intrinsicHeight
                ?: 1) * playerWidth / (characterObjectAsset?.intrinsicWidth
                ?: 1) * 1 // Maintain aspect ratio

        characterObjectAsset?.setBounds(
            gameState.centerX,
            (gameState.centerY - playerHeight - characterGrowingFactor.roundToInt()),
            gameState.centerX + playerWidth,
            gameState.centerY
        )
        characterObjectAsset?.draw(canvas)
        manageCharacterGrowing()
    }

    private var characterGrowingFactor = 15.0
    private var isCharacterGrowing = false
    private fun manageCharacterGrowing() {
        if (gameState.currentGameState == GamePlayState.RUNNING) {
            if (isCharacterGrowing) {
                characterGrowingFactor -= 0.5
                if (characterGrowingFactor < 0) {
                    isCharacterGrowing = false
                }
            } else {
                characterGrowingFactor += 0.5
                if (characterGrowingFactor > 15) {
                    isCharacterGrowing = true
                }
            }
        }
    }

    protected fun explosionEffect(canvas: Canvas) {
        if (isExplosionVisible) {
            explosionDrawable?.setBounds(
                explosionX,
                (explosionY - gameState.playerHeight),
                explosionX + gameState.playerWidth,
                (explosionY - 20)
            )
            explosionDrawable?.draw(canvas)

            // Optional: Add logic to remove the explosion after a few frames or time
            explosionDrawableTime--
            if (explosionDrawableTime <= 0) {
                isExplosionVisible = false // Hide the explosion after drawing
                explosionDrawableTime = 10
            } else {
                explosionEffect(canvas)
            }

        }
    }

    protected fun drawLaneSeparators(canvas: Canvas) {
        if (gameState.isNeedToShowLineSeparator.not()) return
        val gradient = LinearGradient(
            0f, 0f, 0f, gameState.gameViewHeight.toFloat(),
            gameState.lineSeparatorColorStart,
            gameState.lineSeparatorColorEnd,
            Shader.TileMode.CLAMP
        )

        canvasPaint.color = Color.GRAY // Fallback color if needed
        canvasPaint.strokeWidth = 1.5f // Width of the separators
        canvasPaint.pathEffect =
            DashPathEffect(floatArrayOf(10f, 10f), 0f) // Define dash and gap lengths

        canvasPaint.shader = gradient

        val laneWidth = gameState.gameViewWidth / 4
        for (i in 1 until 4) { // Draw separators between 4 lanes
            val x = (i * laneWidth).toFloat() // Centered between lanes
            canvas.drawLine(
                x,
                TOP_FALLING_PADDING.toFloat(),
                x,
                (gameState.gameViewHeight / 1.2).toFloat(),
                canvasPaint
            )
        }
    }

    protected fun triggerCoinCollectEffect(x: Int, y: Int) {
        collectedCoinEffects.add(CollectedCoinsAnimation(x + (gameState.playerWidth / 2), y - 50, 4.0f))
        collectedCoinEffects.add(CollectedCoinsAnimation(x + (gameState.playerWidth / 2), y - 50, 2.0f))
    }

    protected fun drawCoinCollectEffects(canvas: Canvas) {
        // Iterate through effects and draw them
        val iterator = collectedCoinEffects.iterator()
        while (iterator.hasNext()) {
            val effect = iterator.next()
            effect.update() // Update position, scale, etc.
            if (effect.isFinished()) {
                iterator.remove() // Remove if finished
            } else {
                effect.draw(canvas) // Draw effect
            }
        }
    }

    fun moveCharacterToLeft() {
        if (gameState.playerColumnPosition > 0) {
            if (currentPlayerFacing != GamePlayerFacing.FACING_LEFT) {
                currentPlayerFacing = GamePlayerFacing.FACING_LEFT
                characterObjectAsset = ContextCompat.getDrawable(
                    context, R.drawable.ic_player_character_left
                )
            }
            gameState.playerColumnPosition--
        }
    }

    fun moveCharacterToRight() {
        if (gameState.playerColumnPosition < 3) { // Changed to accommodate 4 lanes
            if (currentPlayerFacing != GamePlayerFacing.FACING_RIGHT) {
                currentPlayerFacing = GamePlayerFacing.FACING_RIGHT
                characterObjectAsset = ContextCompat.getDrawable(
                    context, R.drawable.ic_player_character_right
                )
            }
            gameState.playerColumnPosition++
        }
    }

    fun clearGameView() {
        myGameObjects.clear()
        gameState = devGameState
    }

    fun startGame() {
        if (gameState.currentGameState != GamePlayState.RUNNING) {
            gameState.currentGameState = GamePlayState.RUNNING
            gameThread()
            listener?.onGameStateChange(gameState.currentGameState, gameState.totalScore, false)
        }

    }

    fun pauseGame() {
        gameState.currentGameState = GamePlayState.PAUSE
        gameThreadJob?.cancel()
    }

    fun resumeGame() {
        if (gameState.currentGameState != GamePlayState.RUNNING) {
            gameState.currentGameState = GamePlayState.RUNNING
            gameThread()
        }
    }

    protected fun endGame(hasUserQuit: Boolean) {
        // this.setLayerType(View.LAYER_TYPE_SOFTWARE, null)
        gameThreadJob?.cancel()
        gameState.currentGameState = GamePlayState.ENDED
        listener?.onGameStateChange(gameState.currentGameState, gameState.totalScore, hasUserQuit)
        clearGameView()
    }

    private fun Drawable.toBitmap(): Bitmap {
        if (this is BitmapDrawable) {
            return this.bitmap
        }
        val bitmap = Bitmap.createBitmap(intrinsicWidth, intrinsicHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        return bitmap
    }


}