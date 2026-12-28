package com.support.play.module.presentation.persona

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.support.play.module.presentation.persona.model.EnoraKitPersona

internal class EnoraKitPersonaPagerAdapter(
    fragmentActivity: FragmentActivity,
    var characters: MutableList<EnoraKitPersona>
) :
    FragmentStateAdapter(fragmentActivity) {
    override fun getItemCount(): Int {
        return characters.size
    }

    override fun createFragment(position: Int): Fragment {
        return EnoraKitPersonaInfoFragment.newInstance(characters[position])
    }
}