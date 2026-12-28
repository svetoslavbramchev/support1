package com.support.play.module.presentation.rewardcenter.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isInvisible
import androidx.recyclerview.widget.RecyclerView
import com.support.play.module.databinding.SessionLibRowGiveAwayWinnerBinding
import com.support.play.module.presentation.rewardcenter.model.EnoraKitRewardCenter

internal class EnoraKitRewardCenterWinnerAdapter(
    private var mDataList: MutableList<EnoraKitRewardCenter>
) : RecyclerView.Adapter<EnoraKitRewardCenterWinnerAdapter.ViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            SessionLibRowGiveAwayWinnerBinding.inflate(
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

    inner class ViewHolder(val mBinding: SessionLibRowGiveAwayWinnerBinding) :
        RecyclerView.ViewHolder(mBinding.root) {

        fun bind(data: EnoraKitRewardCenter, position: Int) {
            mBinding.data = data
            mBinding.viewSeparator.isInvisible = position == (mDataList.size - 1)
        }
    }
}