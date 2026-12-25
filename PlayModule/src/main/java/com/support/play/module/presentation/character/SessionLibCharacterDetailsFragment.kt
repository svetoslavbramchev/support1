package com.support.play.module.presentation.character

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.support.play.module.R
import com.support.play.module.buildora.SessionLibManager.clearLibUiStateState
import com.support.play.module.buildora.SessionLibManager.sessionLibUiStateObserver
import com.support.play.module.foundation.base.viewbase.SessionLibBaseFragment
import com.support.play.module.foundation.extension.fromHtml
import com.support.play.module.foundation.extension.hasValidResourceId
import com.support.play.module.foundation.extension.loadDrawableFromName
import com.support.play.module.presentation.character.model.SessionLibCharacter
import com.support.play.module.presentation.earning.state.SessionLibUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal class SessionLibCharacterDetailsFragment : SessionLibBaseFragment() {
    private var mCharacter: SessionLibCharacter? = null
    private var mTxtCharacterName: TextView? = null
    private var mTxtCharacterDescription: TextView? = null
    private var mCharacterImage: ImageView? = null
    override fun initViews(view: View?) {
        activity?.let {
            mCharacterImage = view?.findViewById(it.hasValidResourceId("ivCharacterImage"))
            mTxtCharacterName = view?.findViewById(it.hasValidResourceId("txtCharacterName"))
            mTxtCharacterDescription =
                view?.findViewById(it.hasValidResourceId("txtCharacterDescription"))
        }

        mCharacter?.let { data ->
            setData(data)
            viewLifecycleOwner.lifecycleScope.launch {
                sessionLibUiStateObserver.emit(
                    SessionLibUiState.OnCharacterSelectionDetailsPageView(
                        view,
                        data
                    )
                )
                delay(5)
                clearLibUiStateState()
            }
        }
    }

    override fun initData() {

    }

    private fun setData(data: SessionLibCharacter) {
        mTxtCharacterName?.text = data.title
        mTxtCharacterDescription?.text = data.description.fromHtml()

        if (data.image != null) {
            mCharacterImage?.setImageResource(data.image)
        } else {
            context?.loadDrawableFromName(data.characterId ?: "")?.let {
                mCharacterImage?.setImageDrawable(it)
            }
        }
    }

    override fun getLayoutResId(): Int {
        return R.layout.session_lib_fragment_character_details
    }

    companion object {
        fun newInstance(character: SessionLibCharacter?): SessionLibCharacterDetailsFragment {
            val fragment = SessionLibCharacterDetailsFragment()
            fragment.mCharacter = character
            return fragment
        }
    }
}