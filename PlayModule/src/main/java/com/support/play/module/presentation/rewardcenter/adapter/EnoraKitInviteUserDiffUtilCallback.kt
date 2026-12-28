package com.support.play.module.presentation.rewardcenter.adapter

import androidx.recyclerview.widget.DiffUtil
import com.support.play.module.presentation.rewardcenter.model.EnoraKitInviteUser

internal class EnoraKitInviteUserDiffUtilCallback : DiffUtil.ItemCallback<EnoraKitInviteUser>() {

    override fun areItemsTheSame(
        oldItem: EnoraKitInviteUser,
        newItem: EnoraKitInviteUser
    ): Boolean {
        return oldItem.id == newItem.id &&
                oldItem.credits == newItem.credits
    }

    override fun areContentsTheSame(
        oldItem: EnoraKitInviteUser,
        newItem: EnoraKitInviteUser
    ): Boolean {
        return oldItem.id == newItem.id &&
                oldItem.credits == newItem.credits &&
                oldItem.userName == newItem.userName
    }

}