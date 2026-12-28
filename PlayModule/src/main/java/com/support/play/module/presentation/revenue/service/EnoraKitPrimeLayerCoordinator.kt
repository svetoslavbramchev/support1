package com.support.play.module.presentation.revenue.service

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.PixelFormat
import android.media.AudioManager
import android.os.Build
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.View.OnTouchListener
import android.view.WindowManager
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.support.play.module.buildora.EnoraKitEngine
import com.support.play.module.buildora.EnoraKitEngine.floatingViewStateObserver
import com.support.play.module.foundation.plugins.invisible
import com.support.play.module.foundation.plugins.justTry
import com.support.play.module.foundation.plugins.show
import com.support.play.module.presentation.revenue.state.EnoraKitLayerUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

internal abstract class EnoraKitPrimeLayerCoordinator {
    abstract fun getLayoutResId(hasFullScreenView: Boolean): Int
    abstract fun initViews(context: Context, hasFullScreenMode: Boolean, view: View?)
    open fun showEndSession() {}
    open fun showEndSessionWhenAppKill() {}
    open fun dailyLimitReached() {}
    open fun syncDataBeforeForceRestart() {}

    open fun requestToEndSession() {}
    private var isStopToUpdateLayout = false
    private var mWindowManager: WindowManager? = null
    private var mWindowParams: WindowManager.LayoutParams? = null
    private var mRootView: View? = null
    protected var mContext: Context? = null

    protected val lifecycleOwner = ProcessLifecycleOwner.get()
    fun toggleNightMode(isLightMode: Boolean?) {
        mWindowParams?.let { layoutParams ->
            if (isLightMode == true) {
                layoutParams.dimAmount = 1.0f
                layoutParams.screenBrightness = 1.0f
            } else {
                layoutParams.dimAmount = 0.0f
                layoutParams.screenBrightness = 0.0f
            }
            layoutParams.flags = layoutParams.flags or WindowManager.LayoutParams.FLAG_DIM_BEHIND
            mWindowManager?.updateViewLayout(mRootView, layoutParams)
        }
    }

    private fun manageUiFlowState() {
        lifecycleOwner.lifecycleScope.launch {
            floatingViewStateObserver.collectLatest {
                when (it?.floatingState) {
                    EnoraKitLayerUiState.ACTION_NAVIGATION_BAR -> {
                        isNavigationBarActionTriggered = true
                        showEndSession()
                    }

                    EnoraKitLayerUiState.ON_BACK_PRESSED -> {
                        isNavigationBarActionTriggered = false
                        showEndSession()
                    }

                    EnoraKitLayerUiState.REQUIRE_FORCE_RESTART -> {
                        syncDataBeforeForceRestart()
                    }

                    EnoraKitLayerUiState.REQUEST_TO_END_SESSION -> {
                        requestToEndSession()
                    }

                    EnoraKitLayerUiState.LIMIT_REACHED -> {
                        isStopToUpdateLayout = true
                        dailyLimitReached()
                        EnoraKitEngine.clearFloatingViewState()
                    }

                    EnoraKitLayerUiState.SESSION_ENDED -> {
                        EnoraKitEngine.getLocalCacheHelper()?.endSession()
                        EnoraKitEngine.getLocalCacheHelper()?.hasActiveNightSession = false/*if (isNavigationBarActionTriggered) {
                            endCycleAndMinimizeApp()
                        } else {
                            endCycle()
                        }*/
                        endOrbitAd()
                    }

                    EnoraKitLayerUiState.OPEN_DOUBLE_REVENUE_FEATURE -> {
                        lifecycleOwner.lifecycleScope.launch {
                            delay(350)
                            stopService()
                        }
                    }

                    EnoraKitLayerUiState.STOP_CYCLE_ADS -> {
                        lifecycleOwner.lifecycleScope.launch {
                            EnoraKitEngine.getLocalCacheHelper()?.endSession()
                        }
                    }

                    EnoraKitLayerUiState.CLOSE_APP_TO_SECURITY_REASON -> {
                        lifecycleOwner.lifecycleScope.launch {
                            EnoraKitEngine.getLocalCacheHelper()?.endSession()
                            EnoraKitEngine.getLocalCacheHelper()?.hasActiveNightSession = false
                            delay(350)
                            stopService()
                        }
                    }

                    else -> {

                    }
                }
            }
        }
    }

    fun setUpWindowManager(context: Context) {
        mContext = context
        manageUiFlowState()
        isFloatingViewRunning = true
        mWindowManager = context.getSystemService(WindowManager::class.java)
        initWidgetView(context)
    }

    private var inflater: LayoutInflater? = null
    private fun initWidgetView(context: Context) {
        inflater = LayoutInflater.from(context)
        if (EnoraKitEngine.shouldShowFloatingMinimizeMode() && EnoraKitEngine.getLocalCacheHelper()?.hasActiveNightSession == false) {
            setSmallScreenMode(context)
        } else {
            setFullScreenMode(context)
        }
    }

    fun setFullScreenMode(context: Context) {
        getWindowParams(hasFullScreenMode = true).let { windowParams ->
            mRootView?.let { mWindowManager?.removeView(it) }
            mRootView = inflater?.inflate(getLayoutResId(hasFullScreenView = true), null)
            mRootView?.invisible()
            mWindowManager?.addView(mRootView, windowParams)
            mRootView?.post { mRootView?.show() }
            mRootView?.setOnTouchListener(null)
            initViews(context = context, hasFullScreenMode = true, mRootView)
        }
    }

    fun setSmallScreenMode(context: Context) {
        getWindowParams(hasFullScreenMode = false).let { windowParams ->
            mRootView?.let { mWindowManager?.removeView(it) }
            mRootView = inflater?.inflate(getLayoutResId(hasFullScreenView = false), null)
            mRootView?.invisible()
            mWindowManager?.addView(mRootView, windowParams)
            mRootView?.post {
                val metrics = context.resources.displayMetrics
                val height = (metrics.heightPixels.minus(mRootView?.height ?: 0))
                val width = (metrics.widthPixels.minus(mRootView?.width ?: 0)).div(2)
                windowParams.y = height
                windowParams.x = width
                mWindowManager?.updateViewLayout(mRootView, windowParams)
                mRootView?.show()
            }
            setFloatingTouchListener(windowParams)
            initViews(context, hasFullScreenMode = false, mRootView)
        }
    }

    private fun getWindowParams(
        hasFullScreenMode: Boolean,
        screenOrientation: Int = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    ): WindowManager.LayoutParams {
        val params = WindowManager.LayoutParams()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            params.type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            params.type = WindowManager.LayoutParams.TYPE_PHONE
        }
        params.format = PixelFormat.TRANSPARENT
        params.gravity = Gravity.START or Gravity.TOP
        if (hasFullScreenMode) {
            params.width = WindowManager.LayoutParams.MATCH_PARENT
            val windowHeight = EnoraKitEngine.getEnoraKitBaseInstance()?.windowHeight ?: 0
            params.height =
                if (windowHeight > 0) windowHeight else WindowManager.LayoutParams.MATCH_PARENT
        } else {
            params.width = WindowManager.LayoutParams.WRAP_CONTENT
            params.height = WindowManager.LayoutParams.WRAP_CONTENT
        }
        params.flags =
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL /*or WindowManager.LayoutParams.FLAG_LAYOUT_INSET_DECOR or WindowManager.LayoutParams.FLAG_FULLSCREEN*/
        params.screenOrientation = screenOrientation
        mWindowParams = params
        return params
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setFloatingTouchListener(windowParam: WindowManager.LayoutParams) {
        isStopToUpdateLayout = false
        mRootView?.setOnTouchListener(object : OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f
            private var initialTouchTime = System.currentTimeMillis()
            override fun onTouch(view: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = windowParam.x
                        initialY = windowParam.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        initialTouchTime = System.currentTimeMillis()
                    }

                    MotionEvent.ACTION_UP -> {
                        if (isStopToUpdateLayout) return true

                        val x = initialX + (event.rawX - initialTouchX).toInt()
                        val y = initialY + (event.rawY - initialTouchY).toInt()
                        checkAndUpdate(windowParam, x, y, view)
                    }

                    MotionEvent.ACTION_MOVE -> {
                        if (isStopToUpdateLayout) return true

                        windowParam.x = initialX + (event.rawX - initialTouchX).toInt()
                        windowParam.y = initialY + (event.rawY - initialTouchY).toInt()
                        mWindowManager?.updateViewLayout(mRootView, windowParam)
                    }
                }
                return false
            }
        })
    }

    private fun checkAndUpdate(
        windowParam: WindowManager.LayoutParams, x: Int, y: Int, view: View
    ) {
        val deviceWidth = view.resources.displayMetrics.widthPixels
        val deviceHeight = view.resources.displayMetrics.heightPixels
        val viewWidth = view.width
        val viewHeight = view.height
        if (x > (deviceWidth - viewWidth)) {
            windowParam.x = deviceWidth - viewWidth
        } else if (x < 0) {
            windowParam.x = 0
        } else {
            windowParam.x = x
        }
        val statusBarHeight = EnoraKitEngine.getEnoraKitBaseInstance()?.statusBarHeight ?: 0
        if (y < statusBarHeight) {
            windowParam.y = statusBarHeight
        } else if (y + viewHeight > deviceHeight) {
            windowParam.y = deviceHeight - viewHeight
        } else {
            windowParam.y = y
        }
        mWindowManager?.updateViewLayout(mRootView, windowParam)
    }

    fun makeOrientationLandscape() {
        mWindowManager?.updateViewLayout(
            mRootView, getWindowParams(
                hasFullScreenMode = true,
                screenOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            )
        )
    }

    fun makeOrientationPortrait() {
        mWindowManager?.updateViewLayout(
            mRootView, getWindowParams(
                hasFullScreenMode = true,
                screenOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            )
        )
    }

    fun muteSound(context: Context) {
        val mAudioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        mAudioManager.setStreamVolume(
            AudioManager.STREAM_MUSIC, 0, AudioManager.FLAG_PLAY_SOUND
        )
    }

    private fun removeFloatingView() {
        isFloatingViewRunning = false
        isNavigationBarActionTriggered = false
        mRootView?.let { view ->
            if (mWindowManager != null && view.windowToken != null && view.parent != null && view.isShown) {
                justTry { mWindowManager?.removeView(view) }
            }
        }
    }

    companion object {
        var isFloatingViewRunning: Boolean = false
        var isNavigationBarActionTriggered: Boolean = false
    }

    fun startOrbitAd() {
        if (EnoraKitEngine.baseAppUserInfo?.isOnProduction == false) return

        lifecycleOwner.lifecycleScope.launch {
            delay(1000)
            floatingViewStateObserver.emit(
                EnoraKitLayerState(
                    floatingState = EnoraKitLayerUiState.CYCLE_ADS_STARTED
                )
            )
        }
    }

    /*
    * Working
    * */
    private fun endOrbitAd() {
        if (EnoraKitEngine.baseAppUserInfo?.isOnProduction == false) return

        lifecycleOwner.lifecycleScope.launch {
            floatingViewStateObserver.emit(
                EnoraKitLayerState(
                    floatingState = EnoraKitLayerUiState.CYCLE_ADS_ENDED
                )
            )
            delay(500)
            stopService()
        }
    }

    /**
     * End service lifecycle
     */
    fun stopService() {
        removeFloatingView()
        isNavigationBarActionTriggered = false
        isFloatingViewRunning = false
        mRootView = null
        mContext = null
    }
}