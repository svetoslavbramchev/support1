package com.support.play.module.presentation.rewardcenter.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.RecyclerView
import com.support.play.module.databinding.EnoraKitRowGiveAwayFriendBinding
import com.support.play.module.presentation.rewardcenter.model.EnoraKitInviteUser

internal class EnoraKitRewardCenterFriendAdapter(
) : PagingDataAdapter<EnoraKitInviteUser, EnoraKitRewardCenterFriendAdapter.ViewHolder>(
    EnoraKitInviteUserDiffUtilCallback()
) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            EnoraKitRowGiveAwayFriendBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = getItem(position)
        holder.mBinding.data = data
    }

    inner class ViewHolder(val mBinding: EnoraKitRowGiveAwayFriendBinding) :
        RecyclerView.ViewHolder(mBinding.root)
}