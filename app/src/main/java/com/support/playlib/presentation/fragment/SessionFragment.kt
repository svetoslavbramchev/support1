package com.support.playlib.presentation.fragment

import android.util.Log
import android.view.WindowManager
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.presentation.earning.builder.SessionLibSessionViewBuilder
import com.support.play.module.presentation.earning.state.SessionLibUiState
import com.support.playlib.foundation.BaseFragment
import com.support.playlib.databinding.SessionLibOverlayViewBinding
import com.support.playlib.toolkit.toast
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SessionFragment :
    BaseFragment<SessionLibOverlayViewBinding>(SessionLibOverlayViewBinding::inflate) {
    private val TAG = "SessionLibGame"
    private var mSessionBuilder: SessionLibSessionViewBuilder? = null

    override fun initDATA() {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    override fun initUI() {
        captureBackPressState()
        initGameModule()
    }

    private fun initGameModule() {
        mBase?.let { activity ->
            mSessionBuilder = SessionLibSessionViewBuilder(
                activity = activity,
                lifecycleOwner = this,
                rootView = mBinding?.root,
                onSessionEnded = {
                    findNavController().popBackStack()
                }
            ).build()
            observeSessionEvents()
        }
    }

    override fun onSuperBackPressed() {
        super.onSuperBackPressed()
        mSessionBuilder?.showEndSessionDialog()
    }

    private fun observeSessionEvents() {
        lifecycleScope.launch {
            //viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            SessionLibManager.getSessionLibUiState().collectLatest {
                when (it) {
                    is SessionLibUiState.EnabledTamagotchiFlow -> {
                        Log.e(TAG, "OnHomePageLoaded")
                        toast("EnabledTamagotchiFlow")

                        lifecycleScope.launch {
                            delay(33000)
                            SessionLibManager.resetTamagotchiTimer()
                        }
                    }

                    is SessionLibUiState.OnForceRestartTrigger -> {
                        Log.e(TAG, "OnForceRestartTrigger")
                        toast("OnForceRestartTrigger")
                    }

                    else -> {}

                }
            }
        }
    }
}