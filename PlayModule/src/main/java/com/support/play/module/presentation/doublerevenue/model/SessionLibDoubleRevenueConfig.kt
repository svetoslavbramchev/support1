package com.support.play.module.presentation.doublerevenue.model

import android.content.Context
import android.widget.ImageView
import com.support.play.module.R
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.foundation.extension.getResourceFromAttribute
import com.support.play.module.toolkit.SessionLibPackageManagerUtil
import com.google.gson.annotations.SerializedName
import com.monetizationlib.data.base.databinding.BindingAdapters.setImageUrl

internal data class SessionLibDoubleRevenueConfig(
    @SerializedName("doubleRewardTaskList") var taskList: ArrayList<DoubleRewardTask> = arrayListOf(),
    @SerializedName("isUserHaveDoubleRevenueFeature") var isUserHaveDoubleRevenueFeature: Boolean = false
) {
    fun getDownloadFeature(): DoubleRewardTask? {
        return taskList.findLast { it.doubleRevenueFeatureType == DoubleRewardTaskType.SINGLE_APP_DOWNLOAD }
    }
}


data class DoubleRewardTask(
    @SerializedName("id") var id: String? = null,
    @SerializedName("applicationId") var applicationId: String? = null,
    @SerializedName("doubleRevenueFeatureImage") var doubleRevenueFeatureImage: String? = null,
    @SerializedName("doubleRevenueTitle") var doubleRevenueTitle: String? = null,
    @SerializedName("doubleRevenueSubTitle") var doubleRevenueSubTitle: String? = null,
    @SerializedName("doubleRevenueViewType") var doubleRevenueViewType: DoubleRevenueViewType? = DoubleRevenueViewType.NORMAL,
    @SerializedName("doubleRevenueFeatureType") var doubleRevenueFeatureType: DoubleRewardTaskType? = DoubleRewardTaskType.SINGLE_APP_DOWNLOAD,
    @SerializedName("doubleRevenueDescription") var doubleRevenueDescription: String? = null,
    @SerializedName("doubleRevenueButtonText") var doubleRevenueButtonText: String? = null
) {
    fun getDoubleRevenueButtonText(context: Context): String {
        return if (isAppAlreadyInstalled(context)) {
            context.getString(R.string.session_lib_unlock_extra_income)
        } else if (doubleRevenueFeatureType == DoubleRewardTaskType.MULTI_APP_DOWNLOAD) {
            if (SessionLibManager.hasDownLoadFeatureEnabled) {
                doubleRevenueButtonText ?: ""
            } else {
                context.getString(R.string.session_lib_feature_unavailable)
            }
        } else {
            doubleRevenueButtonText ?: ""
        }
    }

    fun getDoubleRevenueTitle(context: Context): String {
        return if (isAppAlreadyInstalled(context)) {
            context.getString(R.string.session_lib_earning_boosted)
        } else {
            doubleRevenueTitle ?: ""
        }
    }

    fun isAppAlreadyInstalled(context: Context): Boolean {
        if (doubleRevenueFeatureType == DoubleRewardTaskType.SINGLE_APP_DOWNLOAD) {
            return SessionLibPackageManagerUtil.isAlreadyAppInstalled(context, applicationId ?: "")
        }
        return false
    }

    fun hasButtonEnabled(): Boolean {
        if (doubleRevenueFeatureType == DoubleRewardTaskType.MULTI_APP_DOWNLOAD) {
            return SessionLibManager.hasDownLoadFeatureEnabled
        }
        return true
    }

    fun setDoubleRevenueFeatureIcon(view: ImageView) {
        val context = view.context
        doubleRevenueFeatureType?.let {
            when (it) {
                DoubleRewardTaskType.SINGLE_APP_DOWNLOAD -> {
                    view.setImageResource(context.getResourceFromAttribute(R.attr.sessionLibIconRevenueEarnMore))
                }

                DoubleRewardTaskType.MULTI_APP_DOWNLOAD -> {
                    view.setImageResource(context.getResourceFromAttribute(R.attr.sessionLibIconRevenueDownloadFeature))
                }

                DoubleRewardTaskType.REFERRAL_FLOW -> {
                    view.setImageResource(context.getResourceFromAttribute(R.attr.sessionLibIconRevenueReferralProgram))
                }

                else -> {
                    if (doubleRevenueFeatureImage.isNullOrEmpty().not()) {
                        setImageUrl(view, doubleRevenueFeatureImage!!, null, false)
                    } else {
                        view.setImageResource(context.getResourceFromAttribute(R.attr.sessionLibIconLogo))
                    }
                }
            }
        }
    }
}

enum class DoubleRewardTaskType {
    @SerializedName("DOUBLE_REVENUE_DOWNLOAD_APP")
    SINGLE_APP_DOWNLOAD,

    @SerializedName("REFERRAL")
    REFERRAL_FLOW,

    @SerializedName("DOWNLOAD_MONETIZATION")
    MULTI_APP_DOWNLOAD,

    NONE
}

enum class DoubleRevenueViewType {
    @SerializedName("LARGE", alternate = ["large"])
    LARGE,

    @SerializedName("NORMAL", alternate = ["normal"])
    NORMAL,
}
