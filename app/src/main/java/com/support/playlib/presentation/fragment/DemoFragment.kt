package com.support.playlib.presentation.fragment

import android.view.Gravity
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.support.playlib.BuildConfig
import com.support.playlib.R
import com.support.playlib.foundation.CoreFragment
import com.support.playlib.databinding.FragmentDemoBinding
import com.support.playlib.persistentcache.LocalDataStore
import com.support.playlib.persistentcache.LanguageManager
import com.support.playlib.toolkit.ViewHelper.copyToClipboard
import com.support.playlib.toolkit.handleVisualOverlaps
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class DemoFragment : CoreFragment<FragmentDemoBinding>(FragmentDemoBinding::inflate),
    View.OnClickListener {


    override fun initUI() {
        mBinding?.layoutToolbar?.clickListener = this
        mBinding?.root?.handleVisualOverlaps(marginInsteadOfPadding = false, Gravity.NO_GRAVITY)
    }

    override fun initDATA() {
        mBinding?.txtAppName?.text =
            getString(R.string.app_name).plus(" : ").plus(BuildConfig.APP_PREFIX)

        mBinding?.btnCopyUserId?.setOnClickListener {
            copyToClipboard(
                requireContext(),
                LocalDataStore.getUserDetail()?.id ?: "No Id available",
                "User ID has been copied"
            )
        }
    }

    override fun onClick(view: View?) {
        when (view) {
            mBinding?.layoutToolbar?.btnSettings -> {
                showLanguageDialog(LanguageManager.getLanguage()) {
                    lifecycleScope.launch {
                        delay(500)
                        LanguageManager.setLanguage(it)
                    }
                }
            }
        }
    }
}