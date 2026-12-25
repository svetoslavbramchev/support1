package com.support.playlib.presentation.fragment

import android.view.Gravity
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.support.playlib.BuildConfig
import com.support.playlib.R
import com.support.playlib.foundation.BaseFragment
import com.support.playlib.databinding.FragmentDemoBinding
import com.support.playlib.persistentcache.LocalDataHelper
import com.support.playlib.persistentcache.LocaleHelper
import com.support.playlib.toolkit.ViewUtil.copyToClipboard
import com.support.playlib.toolkit.handleVisualOverlaps
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class DemoFragment : BaseFragment<FragmentDemoBinding>(FragmentDemoBinding::inflate),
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
                LocalDataHelper.getUserDetail()?.id ?: "No Id available",
                "User ID has been copied"
            )
        }
    }

    override fun onClick(view: View?) {
        when (view) {
            mBinding?.layoutToolbar?.btnSettings -> {
                showLanguageDialog(LocaleHelper.getLanguage()) {
                    lifecycleScope.launch {
                        delay(500)
                        LocaleHelper.setLanguage(it)
                    }
                }
            }
        }
    }
}