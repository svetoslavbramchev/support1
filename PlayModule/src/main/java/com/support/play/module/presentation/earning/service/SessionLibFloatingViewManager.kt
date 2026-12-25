package com.support.play.module.presentation.earning.service

import android.content.Context
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.support.play.module.R
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.presentation.earning.builder.SessionLibEarningViewBuilder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal class SessionLibFloatingViewManager : SessionLibAdvanceBaseFloatingViewManager() {

    private var mSessionBuilder: SessionLibEarningViewBuilder? = null

    override fun getLayoutResId(hasFullScreenView: Boolean): Int {
        return if (hasFullScreenView) {
            R.layout.session_lib_overlay_view
        } else {
            R.layout.session_lib_overlay_small_view
        }
    }

    override fun initViews(context: Context, hasFullScreenMode: Boolean, view: View?) {
        if (mSessionBuilder == null) {
            startCycle()
            mSessionBuilder = SessionLibEarningViewBuilder(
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
            if (SessionLibManager.shouldShowFloatingMinimizeMode()) {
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

    fun build(context: Context): SessionLibFloatingViewManager {
        setUpWindowManager(context)
        return this
    }

}
