package com.support.playlib.presentation.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.support.playlib.observers.ItemActionListener
import com.support.playlib.databinding.RowLanguageBinding
import com.support.playlib.netcore.model.Language
import com.support.playlib.presentation.fragment.BottomPanelLanguage
import com.support.playlib.toolkit.hapticFeedbackEnabled
import com.support.playlib.toolkit.invisible
import com.support.playlib.toolkit.show

class LanguageAdapter(
    private var mArrayList: ArrayList<Language>, private val mListener: BottomPanelLanguage,
) : RecyclerView.Adapter<LanguageAdapter.ViewHolder>() {
    var mSelected: Language? = null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            RowLanguageBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = mArrayList[position]
        holder.mBinding.language = data
        if (position == 0) {
            holder.mBinding.lblAutoTranslated.invisible()
        } else {
            holder.mBinding.lblAutoTranslated.show()
        }
        holder.mBinding.executePendingBindings()
    }

    override fun getItemCount(): Int {
        return mArrayList.size
    }

    fun getItems(): ArrayList<Language> {
        return mArrayList
    }

    fun updateItems(myList: ArrayList<Language>) {
        mArrayList = myList
        notifyItemRangeChanged(0, mArrayList.size)
    }

    fun filterItem(filter: String?, items: ArrayList<Language>?) {
        val filteredList = items?.filter { item -> item.name.equals(filter) }
        updateItems(ArrayList(filteredList!!))
    }

    inner class ViewHolder(val mBinding: RowLanguageBinding) :
        RecyclerView.ViewHolder(mBinding.root), View.OnClickListener {
        override fun onClick(view: View) {
            view.hapticFeedbackEnabled()
            val position = bindingAdapterPosition
            view.post {
                setSelectedItem(mArrayList[position].name)
                mListener.onItemClick(
                    view, position, ItemActionListener.CLICK, mArrayList[position]
                )
            }
        }

        init {
            mBinding.root.setOnClickListener(this)
        }
    }

    fun setSelectedItem(name: String?) {
        for (country in mArrayList) {
            country.selectedCountry = (country.name == name)
            if (country.selectedCountry) {
                mSelected = country
            }
        }
    }
}