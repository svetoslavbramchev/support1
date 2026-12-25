package com.support.play.module.presentation.chest

import android.view.View
import androidx.lifecycle.lifecycleScope
import com.support.play.module.R
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.databinding.SessionLibBottomSheetChestDetailsBinding
import com.support.play.module.foundation.base.viewbase.SessionLibAdvanceBaseBottomSheetFragment
import com.support.play.module.foundation.extension.hide
import com.support.play.module.foundation.extension.setSafeOnClickListener
import com.support.play.module.foundation.extension.show
import com.support.play.module.presentation.chest.model.SessionLibChestConfig
import com.support.play.module.presentation.chest.model.SessionLibChestItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

internal class SessionLibBottomSheetChestDetails :
    SessionLibAdvanceBaseBottomSheetFragment<SessionLibBottomSheetChestDetailsBinding>(
        SessionLibBottomSheetChestDetailsBinding::inflate, true, true
    ), (View) -> Unit {

    private var chestConfig: SessionLibChestConfig? = null
    private var onStartSession: ((Boolean) -> Unit)? = null
    private var onClose: (() -> Unit)? = null

    override fun init() {
        mBinding.root.post {
            setClickListeners()
            mBinding.chestConfig = chestConfig
            manageDailyRewardTimer(chestConfig?.chestRewardData)
            setButtonText()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        dailyRewardJob?.cancel()
    }

    private var dailyRewardJob: Job? = null
    private fun manageDailyRewardTimer(calendar: SessionLibChestItem?) {
        dailyRewardJob?.cancel()
        dailyRewardJob = lifecycleScope.launch {
            if (calendar?.isChestClaimedToday == false) return@launch

            var remainingSec = calendar?.timeLeftToUnlockInSec ?: 0
            while (isActive && remainingSec > 0) {
                chestConfig?.chestRewardData?.timeLeftToUnlockInSec = remainingSec
                chestConfig?.notifyChange()
                delay(1000)
                remainingSec--
            }
        }
    }

    private fun setButtonText() {
        if (SessionLibManager.baseAppShouldShowAdLabel) {
            mBinding.buttonStartSession.subtitleText =
                getString(R.string.session_lib_ad_plays_on_start)
        } else {
            mBinding.buttonStartSession.subtitleText = ""
        }
        if (SessionLibManager.getNightSessionConfig() != null) {
            val config = SessionLibManager.getNightSessionConfig()
            if (config?.shouldShowNightSessionFeature == true && (SessionLibManager.baseAppUserInfo?.isOnProduction == true || (SessionLibManager.isLevelUpMode() || SessionLibManager.isTamagochiMode() || SessionLibManager.isNormalWithNightMode()))) {
                mBinding.buttonNightSession.text = config.buttonText
                if (SessionLibManager.baseAppShouldShowAdLabel) {
                    mBinding.buttonNightSession.subtitleText = config.buttonSubWithAdLabelText
                } else {
                    mBinding.buttonNightSession.subtitleText = config.buttonSubText
                }
                mBinding.buttonNightSession.show()
            } else {
                mBinding.buttonNightSession.hide()
            }
        } else {
            mBinding.buttonNightSession.hide()
        }
    }

    private fun setClickListeners() {
        mBinding.buttonStartSession.setSafeOnClickListener(this)
        mBinding.buttonNightSession.setSafeOnClickListener(this)
        mBinding.buttonClose.setSafeOnClickListener(this)
    }

    companion object {
        fun newInstance(
            chestConfig: SessionLibChestConfig?,
            onStartSession: (Boolean) -> Unit,
            onClose: () -> Unit
        ): SessionLibBottomSheetChestDetails {
            val fragment = SessionLibBottomSheetChestDetails()
            fragment.chestConfig = chestConfig
            fragment.onStartSession = onStartSession
            fragment.onClose = onClose
            return fragment
        }
    }

    override fun invoke(view: View) {
        when (view) {
            mBinding.buttonClose -> {
                dismiss()
            }

            mBinding.buttonStartSession -> {
                onStartSession?.invoke(false)
                dismiss()
            }

            mBinding.buttonNightSession -> {
                onStartSession?.invoke(true)
                dismiss()
            }
        }
    }
}