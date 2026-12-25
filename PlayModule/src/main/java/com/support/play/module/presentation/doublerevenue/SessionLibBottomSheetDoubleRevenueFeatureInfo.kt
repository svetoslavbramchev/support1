package com.support.play.module.presentation.doublerevenue

import android.content.DialogInterface
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView
import androidx.fragment.app.FragmentActivity
import com.support.play.module.R
import com.support.play.module.foundation.base.viewbase.SessionLibBaseBottomSheetFragment
import com.support.play.module.foundation.extension.hasValidResourceId
import com.support.play.module.foundation.extension.justTry
import com.support.play.module.foundation.extension.setSafeOnClickListener
import com.support.play.module.presentation.doublerevenue.model.DoubleRewardTask
import com.support.play.module.toolkit.SessionLibViewUtil.openPlayStoreApp

internal class SessionLibBottomSheetDoubleRevenueFeatureInfo :
    SessionLibBaseBottomSheetFragment(true, true), (View) -> Unit {

    private var onCallback: ((Boolean) -> Unit)? = null
    private var mFeature: DoubleRewardTask? = null
    private var isUserConfirmed: Boolean = false

    private var mDoubleRevenueInfoPageIcon: AppCompatImageView? = null
    private var mTxtDoubleRevenueInfoPageTitle: TextView? = null
    private var mTxtDoubleRevenueInfoPageSubTitle: TextView? = null
    private var mTxtDoubleRevenueInfoPageDescription: TextView? = null
    private var mButtonDoubleRevenueInfoPage: Button? = null
    private var mButtonClose: AppCompatImageView? = null

    override fun initViews(view: View?) {
        activity?.let {
            mButtonClose = view?.findViewById(it.hasValidResourceId("buttonClose"))
            mDoubleRevenueInfoPageIcon =
                view?.findViewById(it.hasValidResourceId("ivDoubleRevenueInfoPageIcon"))
            mDoubleRevenueInfoPageIcon =
                view?.findViewById(it.hasValidResourceId("ivDoubleRevenueInfoPageIcon"))
            mTxtDoubleRevenueInfoPageTitle =
                view?.findViewById(it.hasValidResourceId("txtDoubleRevenueInfoPageTitle"))
            mTxtDoubleRevenueInfoPageSubTitle =
                view?.findViewById(it.hasValidResourceId("txtDoubleRevenueInfoPageSubTitle"))
            mTxtDoubleRevenueInfoPageDescription =
                view?.findViewById(it.hasValidResourceId("txtDoubleRevenueInfoPageDescription"))
            mButtonDoubleRevenueInfoPage =
                view?.findViewById(it.hasValidResourceId("buttonDoubleRevenueInfoPage"))
        }
        setData()
        setClickListeners()
    }

    private fun setData() {
        mFeature?.let { data ->
            mTxtDoubleRevenueInfoPageTitle?.text = data.doubleRevenueTitle
            mTxtDoubleRevenueInfoPageSubTitle?.text = data.doubleRevenueSubTitle
            mTxtDoubleRevenueInfoPageDescription?.text = data.doubleRevenueDescription
            mButtonDoubleRevenueInfoPage?.text = data.getDoubleRevenueButtonText(requireContext())
            mDoubleRevenueInfoPageIcon?.let { data.setDoubleRevenueFeatureIcon(it) }
        }
    }

    override fun onResume() {
        super.onResume()
        detectPackageChange(mFeature)
    }

    override fun newAppDetected(feature: DoubleRewardTask?) {
        isUserConfirmed = true
        dismiss()
    }

    private fun setClickListeners() {
        mButtonClose?.setSafeOnClickListener(this)
        mButtonDoubleRevenueInfoPage?.setSafeOnClickListener(this)
    }

    override fun getLayoutResId(): Int {
        return R.layout.session_lib_bottom_sheet_double_revenue_info
    }

    companion object {
        fun newInstance(
            feature: DoubleRewardTask? = null, onCallback: (Boolean) -> Unit
        ): SessionLibBottomSheetDoubleRevenueFeatureInfo {
            val fragment = SessionLibBottomSheetDoubleRevenueFeatureInfo()
            fragment.mFeature = feature
            fragment.onCallback = onCallback
            return fragment
        }
    }

    override fun invoke(view: View) {
        when (view) {
            mButtonClose -> {
                isUserConfirmed = true
                dismiss()
            }

            mButtonDoubleRevenueInfoPage -> {
                activity?.let { activity ->
                    performAction(activity)
                }
            }
        }
    }

    private fun performAction(activity: FragmentActivity) {
        mFeature?.let { feature ->
            if (feature.isAppAlreadyInstalled(activity)) {
                toast(activity.getString(R.string.session_lib_this_app_is_already_downloaded_by_you))
                return@let
            } else {
                justTry {
                    activity.openPlayStoreApp(feature.applicationId)
                }
            }
        } ?: {
            isUserConfirmed = true
            dismiss()
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onCallback?.invoke(isUserConfirmed)
        dismiss()
    }
}