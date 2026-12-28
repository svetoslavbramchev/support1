package com.support.play.module.presentation.vault

import android.view.View
import androidx.lifecycle.lifecycleScope
import com.support.play.module.R
import com.support.play.module.buildora.EnoraKitEngine
import com.support.play.module.databinding.SessionLibBottomSheetChestDetailsBinding
import com.support.play.module.foundation.core.viewbase.EnoraKitProCoreBottomPanelFragment
import com.support.play.module.foundation.plugins.hide
import com.support.play.module.foundation.plugins.setSafeOnClickListener
import com.support.play.module.foundation.plugins.show
import com.support.play.module.presentation.vault.model.EnoraKitVaultConfig
import com.support.play.module.presentation.vault.model.EnoraKitVaultItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

internal class EnoraKitBottomPanelVaultInfo :
    EnoraKitProCoreBottomPanelFragment<SessionLibBottomSheetChestDetailsBinding>(
        SessionLibBottomSheetChestDetailsBinding::inflate, true, true
    ), (View) -> Unit {

    private var chestConfig: EnoraKitVaultConfig? = null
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
    private fun manageDailyRewardTimer(calendar: EnoraKitVaultItem?) {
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
        if (EnoraKitEngine.baseAppShouldShowAdLabel) {
            mBinding.buttonStartSession.subtitleText =
                getString(R.string.session_lib_ad_plays_on_start)
        } else {
            mBinding.buttonStartSession.subtitleText = ""
        }
        if (EnoraKitEngine.getNightSessionConfig() != null) {
            val config = EnoraKitEngine.getNightSessionConfig()
            if (config?.shouldShowNightSessionFeature == true && (EnoraKitEngine.baseAppUserInfo?.isOnProduction == true || (EnoraKitEngine.isLevelUpMode() || EnoraKitEngine.isTamagochiMode() || EnoraKitEngine.isNormalWithNightMode()))) {
                mBinding.buttonNightSession.text = config.buttonText
                if (EnoraKitEngine.baseAppShouldShowAdLabel) {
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
            chestConfig: EnoraKitVaultConfig?,
            onStartSession: (Boolean) -> Unit,
            onClose: () -> Unit
        ): EnoraKitBottomPanelVaultInfo {
            val fragment = EnoraKitBottomPanelVaultInfo()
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