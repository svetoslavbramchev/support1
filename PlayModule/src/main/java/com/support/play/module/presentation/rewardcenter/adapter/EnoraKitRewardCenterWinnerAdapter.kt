package com.support.play.module.presentation.rewardcenter.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isInvisible
import androidx.recyclerview.widget.RecyclerView
import com.support.play.module.databinding.EnoraKitRowGiveAwayWinnerBinding
import com.support.play.module.presentation.rewardcenter.model.EnoraKitRewardCenter

internal class EnoraKitRewardCenterWinnerAdapter(
    private var mDataList: MutableList<EnoraKitRewardCenter>
) : RecyclerView.Adapter<EnoraKitRewardCenterWinnerAdapter.ViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            EnoraKitRowGiveAwayWinnerBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(mDataList[position], position)
    }

    override fun getItemCount(): Int {
        return mDataList.size
    }

    inner class ViewHolder(val mBinding: EnoraKitRowGiveAwayWinnerBinding) :
        RecyclerView.ViewHolder(mBinding.root) {

        fun bind(data: EnoraKitRewardCenter, position: Int) {
            mBinding.data = data
            mBinding.viewSeparator.isInvisible = position == (mDataList.size - 1)
        }
    }
}