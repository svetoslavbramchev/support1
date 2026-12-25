package com.support.play.module.presentation.giveaway.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isInvisible
import androidx.recyclerview.widget.RecyclerView
import com.support.play.module.databinding.SessionLibRowGiveAwayWinnerBinding
import com.support.play.module.presentation.giveaway.model.SessionLibGiveAway

internal class SessionLibGiveAwayWinnerAdapter(
    private var mDataList: MutableList<SessionLibGiveAway>
) : RecyclerView.Adapter<SessionLibGiveAwayWinnerAdapter.ViewHolder>() {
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

        fun bind(data: SessionLibGiveAway, position: Int) {
            mBinding.data = data
            mBinding.viewSeparator.isInvisible = position == (mDataList.size - 1)
        }
    }
}