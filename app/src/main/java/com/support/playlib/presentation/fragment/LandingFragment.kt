package com.support.playlib.presentation.fragment

import android.view.Gravity
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.support.play.module.BuildConfig
import com.support.play.module.buildora.SessionLibManager
import com.support.playlib.R
import com.support.playlib.foundation.BaseFragment
import com.support.playlib.databinding.ActivityLandingBinding
import com.support.playlib.toolkit.forceRestart
import com.support.playlib.toolkit.handleVisualOverlaps
import com.support.playlib.toolkit.toast
import com.support.playlib.screenlogic.UserViewModel
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LandingFragment : BaseFragment<ActivityLandingBinding>(ActivityLandingBinding::inflate) {
    private val userViewModel: UserViewModel by viewModels()
    override fun initUI() {
        mBinding?.root?.handleVisualOverlaps(marginInsteadOfPadding = false, Gravity.NO_GRAVITY)
    }

    override fun initDATA() {
        getUserInformation()
        mBinding?.versionName?.text =
            getString(R.string.lib_version).plus("v-${BuildConfig.LIB_VERSION_NAME}")
    }

    private fun getUserInformation() {
        userViewModel.versionCheck(onError = {
            MainScope().launch {
                mBinding?.loadingIndicator?.hide()
                toast("Active Session : ${SessionLibManager.hasSessionActive()}")
                if (SessionLibManager.hasSessionActive()) {
                    activity?.forceRestart()
                } else {
                    Toast.makeText(requireContext(), "Failed to fetch user", Toast.LENGTH_SHORT)
                        .show()
                }
            }
        }, onProgressComplete = {
            MainScope().launch {
                mBinding?.loadingIndicator?.hide()
                goToHome()
            }
        })
    }

    private fun goToHome() {
        lifecycleScope.launch { launchHome() }
    }

    private fun launchHome() {
        lifecycleScope.launch {
            delay(100)
            findNavController().navigate(LandingFragmentDirections.actionLandingFragmentToNavHome())
        }
    }
}