package com.support.play.module.presentation.discoverapps

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.support.play.module.databinding.SessionLibRowNewAppBinding
import com.support.play.module.foundation.plugins.setSafeOnClickListener
import com.support.play.module.presentation.discoverapps.model.EnoraKitDiscoverApp

internal class EnoraKitDiscoverAppAdapter(
    private var mDataList: MutableList<EnoraKitDiscoverApp>,
    private val onItemClick: (EnoraKitDiscoverApp) -> Unit
) : RecyclerView.Adapter<EnoraKitDiscoverAppAdapter.ViewHolder>() {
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

        fun bind(data: EnoraKitDiscoverApp) {
            mBinding.data = data
            mBinding.root.setSafeOnClickListener { onItemClick.invoke(data) }
        }
    }
}