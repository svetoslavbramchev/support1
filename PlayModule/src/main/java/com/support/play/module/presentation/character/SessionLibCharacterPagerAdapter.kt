package com.support.play.module.presentation.character

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.support.play.module.presentation.character.model.SessionLibCharacter

internal class SessionLibCharacterPagerAdapter(
    fragmentActivity: FragmentActivity,
    var characters: MutableList<SessionLibCharacter>
) :
    FragmentStateAdapter(fragmentActivity) {
    override fun getItemCount(): Int {
        return characters.size
    }

    override fun createFragment(position: Int): Fragment {
        return SessionLibCharacterDetailsFragment.newInstance(characters[position])
    }
}