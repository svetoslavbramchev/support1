package com.support.play.module.presentation.persona

import android.content.DialogInterface
import android.view.View
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.CompositePageTransformer
import androidx.viewpager2.widget.MarginPageTransformer
import androidx.viewpager2.widget.ViewPager2
import com.support.play.module.R
import com.support.play.module.buildora.EnoraKitEngine
import com.support.play.module.buildora.EnoraKitEngine.clearLibUiStateState
import com.support.play.module.buildora.EnoraKitEngine.enoraKitUiStateObserver
import com.support.play.module.foundation.core.viewbase.EnoraKitCoreBottomPanelFragment
import com.support.play.module.foundation.plugins.hasValidResourceId
import com.support.play.module.foundation.plugins.invisible
import com.support.play.module.foundation.plugins.setSafeOnClickListener
import com.support.play.module.foundation.plugins.show
import com.support.play.module.presentation.persona.model.EnoraKitPersona
import com.support.play.module.presentation.revenue.state.EnoraKitUiState
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

internal class EnoraKitBottomPanelPersonaPicker :
    EnoraKitCoreBottomPanelFragment(true, true),
        (View) -> Unit {

    private var mSelectedCharacter: EnoraKitPersona? = null
    private var mCharacterSelectionCallback: ((EnoraKitPersona?) -> Unit)? = null
    private var mCharacterPagerAdapter: EnoraKitPersonaPagerAdapter? = null

    private var isUserConfirmed = false
    private var mButtonNext: View? = null
    private var mButtonStart: View? = null
    private var mButtonClose: View? = null
    private var mButtonPrevious: View? = null
    private var mTabIndicator: TabLayout? = null
    private var mViewPagerCharacters: ViewPager2? = null

    override fun initViews(view: View?) {
        activity?.let {
            mButtonNext = view?.findViewById(it.hasValidResourceId("buttonNext"))
            mButtonStart = view?.findViewById(it.hasValidResourceId("buttonStart"))
            mButtonClose = view?.findViewById(it.hasValidResourceId("buttonClose"))
            mTabIndicator = view?.findViewById(it.hasValidResourceId("tabIndicator"))
            mButtonPrevious = view?.findViewById(it.hasValidResourceId("buttonPrevious"))
            mViewPagerCharacters = view?.findViewById(it.hasValidResourceId("viewPagerCharacters"))
        }
        setClickListeners()
        viewLifecycleOwner.lifecycleScope.launch {
            enoraKitUiStateObserver.emit(EnoraKitUiState.OnCharacterSelectionHomePageView(view))
            delay(5)
            clearLibUiStateState()
        }

        EnoraKitEngine.baseAppCharacters?.let { list -> setPetsAdapter(list) }
    }

    private fun setClickListeners() {
        mButtonNext?.setSafeOnClickListener(this)
        mButtonStart?.setSafeOnClickListener(this)
        mButtonClose?.setSafeOnClickListener(this)
        mButtonPrevious?.setSafeOnClickListener(this)
    }

    override fun getLayoutResId(): Int {
        return R.layout.session_lib_bottom_sheet_character_selection
    }

    private fun setPetsAdapter(characters: MutableList<EnoraKitPersona>) {
        activity?.let { activity ->
            mCharacterPagerAdapter = EnoraKitPersonaPagerAdapter(activity, characters)
            mViewPagerCharacters?.let { viewPager ->
                viewPager.apply {
                    adapter = mCharacterPagerAdapter
                    registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                        override fun onPageSelected(position: Int) {
                            super.onPageSelected(position)
                            manageButton(position)
                        }
                    })
                    mTabIndicator?.let {
                        TabLayoutMediator(it, this) { tab, _ -> tab.text = "" }.attach()
                    }
                    (getChildAt(0) as RecyclerView).apply {
                        setPadding(viewPager.paddingStart, 0, viewPager.paddingEnd, 0)
                        overScrollMode = View.OVER_SCROLL_NEVER
                        clipToPadding = false
                    }
                    //offscreenPageLimit = characters.size
                }
                setPagerTransformer(viewPager)
            }
        }
    }

    private fun setPagerTransformer(viewPager: ViewPager2) {
        val compositePageTransformer = CompositePageTransformer()
        compositePageTransformer.addTransformer(MarginPageTransformer(1))
        compositePageTransformer.addTransformer { page, position ->
            val r = 1 - abs(position)
            page.scaleY = .85f + r * 0.15f
        }
        viewPager.setPageTransformer(compositePageTransformer)
    }

    private fun manageButton(position: Int) {
        mSelectedCharacter = mCharacterPagerAdapter?.characters?.get(position)
        when (position) {
            0 -> {
                mButtonPrevious?.invisible()
                mButtonNext?.show()
            }

            getLastIndex() -> {
                mButtonPrevious?.show()
                mButtonNext?.invisible()
            }

            else -> {
                mButtonPrevious?.show()
                mButtonNext?.show()
            }
        }
    }

    private fun getLastIndex(): Int {
        return mCharacterPagerAdapter?.itemCount?.minus(1) ?: 0
    }

    companion object {
        fun newInstance(
            onCharacterSelectionCallback: (EnoraKitPersona?) -> Unit
        ): EnoraKitBottomPanelPersonaPicker {
            val fragment = EnoraKitBottomPanelPersonaPicker()
            fragment.mCharacterSelectionCallback = onCharacterSelectionCallback
            return fragment
        }
    }

    override fun invoke(view: View) {
        when (view) {
            mButtonClose -> {
                isUserConfirmed = false
                dismiss()
            }

            mButtonStart -> {
                if (mSelectedCharacter != null) {
                    isUserConfirmed = true
                    dismiss()
                } else {
                    toast(getString(R.string.session_lib_character_selection_message))
                }
            }

            mButtonPrevious -> {
                manageNextPreviousButton(isPrevious = true)
            }

            mButtonNext -> {
                manageNextPreviousButton(isPrevious = false)
            }
        }
    }

    private fun manageNextPreviousButton(isPrevious: Boolean) {
        mViewPagerCharacters?.let { pager ->
            if (isPrevious) {
                if (pager.currentItem > 0) {
                    pager.setCurrentItem(pager.currentItem.minus(1), true)
                }
            } else {
                if (pager.currentItem < (mCharacterPagerAdapter?.itemCount ?: 0)) {
                    pager.setCurrentItem(pager.currentItem.plus(1), true)
                }
            }
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        if (isUserConfirmed) {
            mCharacterSelectionCallback?.invoke(mSelectedCharacter)
        } else {
            mCharacterSelectionCallback?.invoke(null)
        }
    }
}