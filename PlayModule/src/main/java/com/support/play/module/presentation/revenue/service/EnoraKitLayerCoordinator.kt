package com.support.play.module.presentation.revenue.service

import android.content.Context
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.support.play.module.R
import com.support.play.module.buildora.EnoraKitEngine
import com.support.play.module.presentation.revenue.builder.EnoraKitRevenueViewFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal class EnoraKitLayerCoordinator : EnoraKitPrimeLayerCoordinator() {

    private var mSessionBuilder: EnoraKitRevenueViewFactory? = null

    override fun getLayoutResId(hasFullScreenView: Boolean): Int {
        return if (hasFullScreenView) {
            R.layout.session_lib_overlay_view
        } else {
            R.layout.session_lib_overlay_small_view
        }
    }

    override fun initViews(context: Context, hasFullScreenMode: Boolean, view: View?) {
        if (mSessionBuilder == null) {
            startOrbitAd()
            mSessionBuilder = EnoraKitRevenueViewFactory(
                mContext = context,
                mLifecycleOwner = lifecycleOwner,
                mRootView = view,
                haveFullScreenMode = hasFullScreenMode,
                onNightSessionModeChanged = { isLightMode ->
                    toggleNightMode(isLightMode)
                }
            ).build()
        } else {
            mSessionBuilder?.updateView(view, hasFullScreenMode)
        }
    }

    override fun showEndSession() {
        mSessionBuilder?.showEndSessionDialog()
    }

    override fun showEndSessionWhenAppKill() {
        mSessionBuilder?.endSessionWithMessageInCaseOfKillApp()
    }

    override fun requestToEndSession() {
        mSessionBuilder?.requestToEndSession()
    }

    override fun dailyLimitReached() {
        lifecycleOwner.lifecycleScope.launch {
            if (EnoraKitEngine.shouldShowFloatingMinimizeMode()) {
                mContext?.let { context -> setFullScreenMode(context) }
            }
            delay(100)
            mSessionBuilder?.showDailyLimitReachedDialog { hasMinimizeMode ->
                if (hasMinimizeMode) {
                    mContext?.let { context -> setSmallScreenMode(context) }
                }
            }
        }
    }

    override fun syncDataBeforeForceRestart() {
        mSessionBuilder?.syncDataBeforeForceRestart()
    }

    fun build(context: Context): EnoraKitLayerCoordinator {
        setUpWindowManager(context)
        return this
    }

}
