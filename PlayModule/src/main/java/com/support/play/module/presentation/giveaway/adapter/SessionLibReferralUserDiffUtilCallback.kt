package com.support.play.module.presentation.giveaway.adapter

import androidx.recyclerview.widget.DiffUtil
import com.support.play.module.presentation.giveaway.model.SessionLibReferralUser

internal class SessionLibReferralUserDiffUtilCallback : DiffUtil.ItemCallback<SessionLibReferralUser>() {

    override fun areItemsTheSame(
        oldItem: SessionLibReferralUser,
        newItem: SessionLibReferralUser
    ): Boolean {
        return oldItem.id == newItem.id &&
                oldItem.credits == newItem.credits
    }

    override fun areContentsTheSame(
        oldItem: SessionLibReferralUser,
        newItem: SessionLibReferralUser
    ): Boolean {
        return oldItem.id == newItem.id &&
                oldItem.credits == newItem.credits &&
                oldItem.userName == newItem.userName
    }

}