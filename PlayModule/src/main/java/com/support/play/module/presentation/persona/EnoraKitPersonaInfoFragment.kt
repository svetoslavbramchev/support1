package com.support.play.module.presentation.persona

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.support.play.module.R
import com.support.play.module.buildora.EnoraKitEngine.clearLibUiStateState
import com.support.play.module.buildora.EnoraKitEngine.enoraKitUiStateObserver
import com.support.play.module.foundation.core.viewbase.EnoraKitCoreFragment
import com.support.play.module.foundation.plugins.fromHtml
import com.support.play.module.foundation.plugins.hasValidResourceId
import com.support.play.module.foundation.plugins.loadDrawableFromName
import com.support.play.module.presentation.persona.model.EnoraKitPersona
import com.support.play.module.presentation.revenue.state.EnoraKitUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal class EnoraKitPersonaInfoFragment : EnoraKitCoreFragment() {
    private var mCharacter: EnoraKitPersona? = null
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
                enoraKitUiStateObserver.emit(
                    EnoraKitUiState.OnCharacterSelectionDetailsPageView(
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

    private fun setData(data: EnoraKitPersona) {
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
        fun newInstance(character: EnoraKitPersona?): EnoraKitPersonaInfoFragment {
            val fragment = EnoraKitPersonaInfoFragment()
            fragment.mCharacter = character
            return fragment
        }
    }
}