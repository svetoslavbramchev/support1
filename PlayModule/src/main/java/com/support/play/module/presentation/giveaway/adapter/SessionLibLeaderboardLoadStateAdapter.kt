package com.support.play.module.presentation.giveaway.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.paging.LoadState
import androidx.paging.LoadStateAdapter
import androidx.recyclerview.widget.RecyclerView
import com.support.play.module.databinding.SessionLibRowPagingStateBinding
import com.support.play.module.foundation.extension.hide
import com.support.play.module.foundation.extension.show

class SessionLibLeaderboardLoadStateAdapter(
    private val retry: () -> Unit,
) : LoadStateAdapter<SessionLibLeaderboardLoadStateAdapter.LoadStateViewHolder>() {

    override fun onBindViewHolder(holder: LoadStateViewHolder, loadState: LoadState) {


        if (loadState is LoadState.Error) {
            holder.mBinding.loadStateRetry.hide()
            holder.mBinding.loadStateErrorMessage.hide()
            holder.mBinding.loadStateProgressFriends.root.hide()
            loadState.error.localizedMessage?.let { Log.e("error", it) }
        } else if (loadState is LoadState.Loading) {
            holder.mBinding.loadStateProgressFriends.root.show()
            holder.mBinding.loadStateRetry.hide()
            holder.mBinding.loadStateErrorMessage.hide()
        }

        holder.mBinding.loadStateRetry.setOnClickListener {
            retry.invoke()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, loadState: LoadState): LoadStateViewHolder {

        return LoadStateViewHolder(
            SessionLibRowPagingStateBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )

    }

    inner class LoadStateViewHolder(val mBinding: SessionLibRowPagingStateBinding) :
        RecyclerView.ViewHolder(mBinding.root), View.OnClickListener {
        override fun onClick(view: View) {

        }

        init {
            mBinding.loadStateProgressFriends.root.hide()
        }
    }
}