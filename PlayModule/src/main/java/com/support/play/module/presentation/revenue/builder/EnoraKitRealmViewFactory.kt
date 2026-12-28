package com.support.play.module.presentation.revenue.builder

import android.animation.ValueAnimator
import android.view.View
import androidx.annotation.Keep
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.support.play.module.buildora.EnoraKitEngine
import com.support.play.module.buildora.EnoraKitEngine.floatingViewStateObserver
import com.support.play.module.presentation.revenue.state.EnoraKitLayerUiState
import com.support.play.module.toolkit.EnoraKitLifecycleCoordinator
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Keep
class EnoraKitRealmViewFactory(
    private val activity: FragmentActivity,
    private val nextSyncTime: Long = EnoraKitEngine.baseAppNextSyncTime,
    private val lifecycleOwner: LifecycleOwner,
    private var rootView: View?,
    private var onSessionEnded: () -> Unit
) : LifecycleOwner {
    private val mLifecycleDispatcher = EnoraKitLifecycleCoordinator(lifecycleOwner)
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

    private var mEarningViewBuilder: EnoraKitRevenueViewFactory? = null
    fun build(): EnoraKitRealmViewFactory {
        EnoraKitEngine.baseAppNextSyncTime = nextSyncTime
        if (mEarningViewBuilder == null) {
            mEarningViewBuilder = EnoraKitRevenueViewFactory(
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
                    EnoraKitLayerUiState.SESSION_ENDED -> {
                        EnoraKitEngine.getLocalCacheHelper()?.endSession()
                        EnoraKitEngine.getLocalCacheHelper()?.hasActiveNightSession = false
                        onSessionEnded.invoke()
                        EnoraKitEngine.clearFloatingViewState()
                    }

                    else -> {

                    }
                }
            }
        }
    }
}