package com.support.play.module.presentation.doublerevenue

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.support.play.module.R
import com.support.play.module.foundation.extension.hasValidResourceId
import com.support.play.module.foundation.extension.setSafeOnClickListener
import com.support.play.module.presentation.doublerevenue.model.DoubleRevenueViewType
import com.support.play.module.presentation.doublerevenue.model.DoubleRewardTask

internal class SessionLibDoubleRevenueFeatureAdapter(
    private val context: Context,
    private var mDataList: MutableList<DoubleRewardTask>,
    private val onItemClick: (DoubleRewardTask?) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        return when (viewType) {
            1 -> {
                ViewHolderLarge(
                    LayoutInflater.from(parent.context).inflate(
                        R.layout.session_lib_row_double_revenue_feature_large, parent, false
                    )
                )
            }

            else -> {
                ViewHolderNormal(
                    LayoutInflater.from(parent.context)
                        .inflate(R.layout.session_lib_row_double_revenue_feature, parent, false)
                )
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val data = mDataList[position]
        when (holder) {
            is ViewHolderLarge -> {
                holder.bind(data)
            }

            is ViewHolderNormal -> {
                holder.bind(data)
            }
        }

    }

    override fun getItemViewType(position: Int): Int {
        val data = mDataList[position]
        return if (data.doubleRevenueViewType == DoubleRevenueViewType.LARGE) {
            if (data.isAppAlreadyInstalled(context)) 0 else 1
        } else {
            0
        }
    }

    override fun getItemCount(): Int {
        return mDataList.size
    }

    inner class ViewHolderLarge(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val context = itemView.context
        private val mDoubleRevenueFeatureIcon =
            itemView.findViewById<AppCompatImageView>(context.hasValidResourceId("ivDoubleRevenueFeatureIcon"))
        private val mTxtDoubleRevenueFeatureTitle =
            itemView.findViewById<TextView>(context.hasValidResourceId("txtDoubleRevenueFeatureTitle"))
        private val mTxtDoubleRevenueFeatureSubTitle =
            itemView.findViewById<TextView>(context.hasValidResourceId("txtDoubleRevenueFeatureSubTitle"))
        private val mTxtDoubleRevenueFeatureDescription =
            itemView.findViewById<TextView>(context.hasValidResourceId("txtDoubleRevenueFeatureDescription"))
        private val mButtonDoubleRevenue =
            itemView.findViewById<Button>(context.hasValidResourceId("buttonDoubleRevenue"))

        fun bind(data: DoubleRewardTask) {
            mTxtDoubleRevenueFeatureTitle?.text = data.getDoubleRevenueTitle(context)
            mTxtDoubleRevenueFeatureSubTitle?.text = data.doubleRevenueSubTitle
            mTxtDoubleRevenueFeatureDescription?.text = data.doubleRevenueDescription
            mButtonDoubleRevenue?.text = data.getDoubleRevenueButtonText(context)
            mButtonDoubleRevenue?.isVisible = data.isAppAlreadyInstalled(context).not()
            mTxtDoubleRevenueFeatureSubTitle?.isVisible = data.doubleRevenueSubTitle.isNullOrEmpty().not()
            data.setDoubleRevenueFeatureIcon(mDoubleRevenueFeatureIcon)
            mButtonDoubleRevenue?.setSafeOnClickListener { onItemClick.invoke(data) }
        }
    }

    inner class ViewHolderNormal(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val mDoubleRevenueFeatureIcon =
            itemView.findViewById<AppCompatImageView>(context.hasValidResourceId("ivDoubleRevenueFeatureIcon"))
        private val mTxtDoubleRevenueFeatureTitle =
            itemView.findViewById<TextView>(context.hasValidResourceId("txtDoubleRevenueFeatureTitle"))
        private val mTxtDoubleRevenueFeatureSubTitle =
            itemView.findViewById<TextView>(context.hasValidResourceId("txtDoubleRevenueFeatureSubTitle"))
        private val mTxtDoubleRevenueFeatureDescription =
            itemView.findViewById<TextView>(context.hasValidResourceId("txtDoubleRevenueFeatureDescription"))
        private val mButtonDoubleRevenue =
            itemView.findViewById<Button>(context.hasValidResourceId("buttonDoubleRevenue"))

        fun bind(data: DoubleRewardTask) {
            mTxtDoubleRevenueFeatureTitle?.text = data.getDoubleRevenueTitle(context)
            mTxtDoubleRevenueFeatureSubTitle?.text = data.doubleRevenueSubTitle
            mTxtDoubleRevenueFeatureDescription?.text = data.doubleRevenueDescription
            mButtonDoubleRevenue?.text = data.getDoubleRevenueButtonText(context)
            mButtonDoubleRevenue?.isVisible = data.isAppAlreadyInstalled(context).not()
            mButtonDoubleRevenue?.isEnabled = data.hasButtonEnabled()
            mTxtDoubleRevenueFeatureSubTitle?.isVisible = data.doubleRevenueSubTitle.isNullOrEmpty().not()
            data.setDoubleRevenueFeatureIcon(mDoubleRevenueFeatureIcon)
            mButtonDoubleRevenue?.setSafeOnClickListener { onItemClick.invoke(data) }
        }
    }
}