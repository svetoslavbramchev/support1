package com.support.playlib.presentation.fragment

import android.os.Bundle
import android.view.View
import androidx.fragment.app.setFragmentResult
import com.support.playlib.foundation.CoreBottomPanelFragment
import com.support.playlib.observers.ItemActionListener
import com.support.playlib.databinding.BottomSheetLanguageBinding
import com.support.playlib.persistentcache.LanguageManager
import com.support.playlib.netcore.model.Language
import com.support.playlib.presentation.adapter.LanguageAdapter
import com.support.playlib.toolkit.hapticFeedbackEnabled

class BottomPanelLanguage : CoreBottomPanelFragment<BottomSheetLanguageBinding>(
    BottomSheetLanguageBinding::inflate, true, true
), ItemActionListener, View.OnClickListener {

    private var mListeners: ((Language?) -> Unit)? = null
    private var mSelectedLanguage: Language? = null

    override fun init() {
        super.init()
        initUi()
    }

    private fun initUi() {
        mBinding.clickListener = this
        setLanguageSelectionAdapter(Language.getLanguagesList())
    }

    private fun setLanguageSelectionAdapter(list: ArrayList<Language>) {
        if (mBinding.adapter == null) {
            mBinding.adapter = LanguageAdapter(list, this)
        } else {
            mBinding.adapter?.updateItems(list)
        }
        mBinding.adapter?.setSelectedItem(
            mSelectedLanguage?.name ?: LanguageManager.getLanguage().name
        )
    }

    companion object {
        val REQUEST_KEY: String = "change_language"
        val LANGUAGE: String = "language"
        fun newInstance(
            selectedLanguage: Language?, dialogButtonClick: (Language?) -> Unit
        ): BottomPanelLanguage {
            val fragment = BottomPanelLanguage()
            fragment.mSelectedLanguage = selectedLanguage
            fragment.mListeners = dialogButtonClick
            return fragment
        }
    }

    override fun onClick(view: View?) {
        view?.hapticFeedbackEnabled()
        when (view) {
            mBinding.layoutToolbar.btnBack -> {
                dismiss()
            }
        }
    }

    override fun onItemClick(view: View?, position: Int?, actionType: Int?, vararg objects: Any?) {
        val data = objects[0] as Language?
        data?.let { language ->
            if (mListeners != null) {
                mListeners?.invoke(language)
            } else {
                val bundle = Bundle()
                bundle.putParcelable(LANGUAGE, data)
                setFragmentResult(REQUEST_KEY, bundle)
            }
        }
        dismiss()
    }
}