package com.support.play.module.presentation.earning.builder

import android.animation.ValueAnimator
import android.view.View
import androidx.annotation.Keep
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.buildora.SessionLibManager.floatingViewStateObserver
import com.support.play.module.presentation.earning.state.SessionLibFloatingState
import com.support.play.module.toolkit.SessionLibCustomLifecycleDispatcher
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Keep
class SessionLibSessionViewBuilder(
    private val activity: FragmentActivity,
    private val nextSyncTime: Long = SessionLibManager.baseAppNextSyncTime,
    private val lifecycleOwner: LifecycleOwner,
    private var rootView: View?,
    private var onSessionEnded: () -> Unit
) : LifecycleOwner {
    private val mLifecycleDispatcher = SessionLibCustomLifecycleDispatcher(lifecycleOwner)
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

    override val lifecycle: Lifecycle get() = mLifecycleDispatcher.lifecycle

    init {
        lifecycleOwner.lifecycle.addObserver(lifecycleEventObserver)
    }

    private var mEarningViewBuilder: SessionLibEarningViewBuilder? = null
    fun build(): SessionLibSessionViewBuilder {
        SessionLibManager.baseAppNextSyncTime = nextSyncTime
        if (mEarningViewBuilder == null) {
            mEarningViewBuilder = SessionLibEarningViewBuilder(
                mContext = activity,
                mLifecycleOwner = lifecycleOwner,
                mRootView = rootView,
                haveFullScreenMode = true,
                onNightSessionModeChanged = { isLightMode ->
                    toggleNightModeAnimated(isLightMode)
                }
            ).build()
            manageUiFlowState()
        }
        return this
    }

    fun toggleNightModeAnimated(isLightMode: Boolean?) {
        val window = activity.window
        val start = window.attributes.screenBrightness
        val end = if (isLightMode == true) 1f else 0.0f

        ValueAnimator.ofFloat(start, end).apply {
            duration = 350
            addUpdateListener { animation ->
                window.attributes = window.attributes.apply {
                    screenBrightness = animation.animatedValue as Float
                }
            }
            start()
        }
    }

    fun showEndSessionDialog() {
        mEarningViewBuilder?.showEndSessionDialog()
    }

    fun requestToSyncData(shouldCancelTimer: Boolean = false) {
        mEarningViewBuilder?.requestToSyncData(shouldCancelTimer)
    }

    fun requestToEndSession() {
        mEarningViewBuilder?.requestToEndSession()
    }

    private fun manageUiFlowState() {
        lifecycleScope.launch {
            floatingViewStateObserver.collectLatest {
                when (it?.floatingState) {
                    SessionLibFloatingState.SESSION_ENDED -> {
                        SessionLibManager.getLocalCacheHelper()?.endSession()
                        SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession = false
                        onSessionEnded.invoke()
                        SessionLibManager.clearFloatingViewState()
                    }

                    else -> {

                    }
                }
            }
        }
    }
}