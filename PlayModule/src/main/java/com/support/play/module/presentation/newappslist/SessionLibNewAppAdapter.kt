package com.support.play.module.presentation.newappslist

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.support.play.module.databinding.SessionLibRowNewAppBinding
import com.support.play.module.foundation.extension.setSafeOnClickListener
import com.support.play.module.presentation.newappslist.model.SessionLibNewApp

internal class SessionLibNewAppAdapter(
    private var mDataList: MutableList<SessionLibNewApp>,
    private val onItemClick: (SessionLibNewApp) -> Unit
) : RecyclerView.Adapter<SessionLibNewAppAdapter.ViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        return ViewHolder(
            SessionLibRowNewAppBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(mDataList[position])
    }

    override fun getItemCount(): Int {
        return mDataList.size
    }

    inner class ViewHolder(val mBinding: SessionLibRowNewAppBinding) :
        RecyclerView.ViewHolder(mBinding.root) {

        fun bind(data: SessionLibNewApp) {
            mBinding.data = data
            mBinding.root.setSafeOnClickListener { onItemClick.invoke(data) }
        }
    }
}