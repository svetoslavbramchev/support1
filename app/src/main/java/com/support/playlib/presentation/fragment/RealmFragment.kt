package com.support.playlib.presentation.fragment

import android.util.Log
import android.view.WindowManager
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.support.play.module.buildora.EnoraKitEngine
import com.support.play.module.presentation.revenue.builder.EnoraKitRealmViewFactory
import com.support.play.module.presentation.revenue.state.EnoraKitUiState
import com.support.playlib.foundation.CoreFragment
import com.support.playlib.databinding.SessionLibOverlayViewBinding
import com.support.playlib.toolkit.toast
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class RealmFragment :
    CoreFragment<SessionLibOverlayViewBinding>(SessionLibOverlayViewBinding::inflate) {
    private val TAG = "EnoraKitGame"
    private var mSessionBuilder: EnoraKitRealmViewFactory? = null

    override fun initDATA() {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    override fun initUI() {
        captureBackPressState()
        initGameModule()
    }

    private fun initGameModule() {
        mBase?.let { activity ->
            mSessionBuilder = EnoraKitRealmViewFactory(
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
            EnoraKitEngine.getEnoraKitUiState().collectLatest {
                when (it) {
                    is EnoraKitUiState.EnabledTamagotchiFlow -> {
                        Log.e(TAG, "OnHomePageLoaded")
                        toast("EnabledTamagotchiFlow")

                        lifecycleScope.launch {
                            delay(33000)
                            EnoraKitEngine.resetTamagotchiTimer()
                        }
                    }

                    is EnoraKitUiState.OnForceRestartTrigger -> {
                        Log.e(TAG, "OnForceRestartTrigger")
                        toast("OnForceRestartTrigger")
                    }

                    else -> {}

                }
            }
        }
    }
}