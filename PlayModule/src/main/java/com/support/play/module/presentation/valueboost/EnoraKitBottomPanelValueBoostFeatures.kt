package com.support.play.module.presentation.valueboost

import android.content.DialogInterface
import android.view.View
import androidx.appcompat.widget.AppCompatImageView
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.support.play.module.R
import com.support.play.module.foundation.core.viewbase.EnoraKitCoreBottomPanelFragment
import com.support.play.module.foundation.plugins.hasValidResourceId
import com.support.play.module.foundation.plugins.justTry
import com.support.play.module.foundation.plugins.removeItemAnimator
import com.support.play.module.foundation.plugins.setSafeOnClickListener
import com.support.play.module.presentation.valueboost.model.DoubleRewardTask
import com.support.play.module.presentation.valueboost.model.DoubleRewardTaskType
import com.support.play.module.toolkit.EnoraKitViewBridge.openPlayStoreApp
import kotlinx.coroutines.launch

internal class EnoraKitBottomPanelValueBoostFeatures :
    EnoraKitCoreBottomPanelFragment(true, true), (View) -> Unit {

    private var onCallback: ((DoubleRewardTask?) -> Unit)? = null

    private var mSelectedFeature: DoubleRewardTask? = null
    private var mFeatureList: ArrayList<DoubleRewardTask>? = null
    private var mAdapterDoubleRevenueFeature: EnoraKitValueBoostFeatureAdapter? = null

    private var mRvDoubleRevenueFeature: RecyclerView? = null
    private var mButtonClose: AppCompatImageView? = null

    override fun getLayoutResId(): Int {
        return R.layout.session_lib_bottom_sheet_double_revenue_features
    }

    override fun initViews(view: View?) {
        activity?.let {
            mButtonClose = view?.findViewById(it.hasValidResourceId("buttonClose"))
            mRvDoubleRevenueFeature =
                view?.findViewById(it.hasValidResourceId("rvDoubleRevenueFeature"))
        }
        mRvDoubleRevenueFeature?.removeItemAnimator()
        view?.post {
            mFeatureList?.let { setRevenueAdapter(it) }
            setClickListeners()
        }
    }

    private fun setRevenueAdapter(countryList: ArrayList<DoubleRewardTask>) {
        activity?.let { activity ->
            mAdapterDoubleRevenueFeature =
                EnoraKitValueBoostFeatureAdapter(activity, countryList) {
                    performAction(it, activity)
                }
            mRvDoubleRevenueFeature?.adapter = mAdapterDoubleRevenueFeature
        }
    }

    override fun onResume() {
        super.onResume()
        updateDoubleRevenueConfig()
    }

    override fun newAppDetected(feature: DoubleRewardTask?) {
        mSelectedFeature = feature
        dismiss()
    }

    private fun setClickListeners() {
        mButtonClose?.setSafeOnClickListener(this)
    }

    companion object {
        fun newInstance(
            featureList: ArrayList<DoubleRewardTask>? = null,
            onCallback: ((DoubleRewardTask?) -> Unit)?
        ): EnoraKitBottomPanelValueBoostFeatures {
            val fragment = EnoraKitBottomPanelValueBoostFeatures()
            fragment.mFeatureList = featureList
            fragment.onCallback = onCallback
            return fragment
        }
    }

    override fun invoke(view: View) {
        when (view) {
            mButtonClose -> {
                dismiss()
            }
        }
    }

    private fun updateDoubleRevenueConfig() {
        if (mSelectedFeature == null) return
        lifecycleScope.launch {
            mAdapterDoubleRevenueFeature?.notifyItemRangeChanged(
                0, mFeatureList?.size ?: return@launch
            )
            activity?.let { activity ->
                detectPackageChange(mFeatureList?.firstOrNull { it.isAppAlreadyInstalled(activity) }
                    ?: return@launch)
            }
        }
    }

    private fun performAction(doubleRewardTask: DoubleRewardTask?, activity: FragmentActivity) {
        doubleRewardTask?.let { feature ->
            mSelectedFeature = doubleRewardTask
            if (feature.isAppAlreadyInstalled(activity)) {
                toast(activity.getString(R.string.session_lib_this_app_is_already_downloaded_by_you))
                return@let
            } else if (feature.doubleRevenueFeatureType == DoubleRewardTaskType.SINGLE_APP_DOWNLOAD && feature.isAppAlreadyInstalled(
                    activity
                ).not()
            ) {
                justTry {
                    activity.openPlayStoreApp(feature.applicationId)
                }
            } else {
                dismiss()
            }
        } ?: {
            dismiss()
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onCallback?.invoke(mSelectedFeature)
    }
}