package com.support.play.module.presentation.giveaway

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSnapHelper
import com.support.play.module.R
import com.support.play.module.databinding.SessionLibBottomSheetGiveAwayBinding
import com.support.play.module.foundation.base.SessionLibAdvanceBaseViewModel
import com.support.play.module.foundation.base.viewbase.SessionLibAdvanceBaseBottomSheetFragment
import com.support.play.module.foundation.extension.invisible
import com.support.play.module.foundation.extension.setSafeOnClickListener
import com.support.play.module.foundation.extension.show
import com.support.play.module.foundation.views.SessionLibProminentLayoutManager
import com.support.play.module.foundation.views.SessionLibSnapOnScrollListener
import com.support.play.module.presentation.giveaway.adapter.SessionLibGiveAwayFriendAdapter
import com.support.play.module.presentation.giveaway.adapter.SessionLibGiveAwayWinnerAdapter
import com.support.play.module.presentation.giveaway.adapter.SessionLibLeaderboardLoadStateAdapter
import com.support.play.module.presentation.giveaway.event.SessionLibGiveAwayEvent
import com.support.play.module.presentation.giveaway.model.SessionLibGiveAway
import com.support.play.module.presentation.giveaway.model.SessionLibGiveAwayConfig
import com.support.play.module.presentation.giveaway.model.SessionLibReferralUser
import com.support.play.module.presentation.giveaway.state.SessionLibGiveAwayUiState
import com.support.play.module.presentation.giveaway.viewmodel.SessionLibGiveAwayViewModel
import com.support.play.module.toolkit.SessionLibViewUtil.copyToClipboard
import com.support.play.module.toolkit.SessionLibViewUtil.shareLink
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

internal class SessionLibBottomSheetGiveAway :
    SessionLibAdvanceBaseBottomSheetFragment<SessionLibBottomSheetGiveAwayBinding>(
        SessionLibBottomSheetGiveAwayBinding::inflate, true, true
    ), (View) -> Unit {
    private var defaultSnapPosition = 1
    private var winnerListSize = 0
    private val snapHelper: LinearSnapHelper by lazy {
        LinearSnapHelper()
    }
    private var config: SessionLibGiveAwayConfig? = null
    private var onClose: (() -> Unit)? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        renderState()
    }

    override fun init() {
        setClickListeners()
        mBinding.config = config
        manageGiveAwayTimer(config)
        setGiveAwayWinnerList(config?.pastGiveaways)
        setFriendsListAdapter()
        collectAdapterState()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        dailyRewardJob?.cancel()
    }

    private var dailyRewardJob: Job? = null
    private fun manageGiveAwayTimer(config: SessionLibGiveAwayConfig?) {
        dailyRewardJob?.cancel()
        dailyRewardJob = lifecycleScope.launch {
            var remainingSec = config?.currentGiveaway?.timeLeftToUnlockInSec ?: 0
            while (isActive && remainingSec > 0) {
                config?.currentGiveaway?.timeLeftToUnlockInSec = remainingSec
                config?.notifyChange()
                delay(1000)
                remainingSec -= 1000
            }
        }
    }

    private fun setGiveAwayWinnerList(winnerList: MutableList<SessionLibGiveAway>?) {
        winnerList?.let { list ->
            winnerListSize = list.size
            mBinding.listPastGiveaways.apply {
                isHorizontalFadingEdgeEnabled = true
                setItemViewCacheSize(4)
                this.layoutManager =
                    SessionLibProminentLayoutManager(requireContext(), scaleDownBy = 0f)
                val snapScrollListener = SessionLibSnapOnScrollListener(
                    snapHelper,
                    SessionLibSnapOnScrollListener.Behavior.NOTIFY_ON_SCROLL,
                    object : SessionLibSnapOnScrollListener.OnSnapPositionChangeListener {
                        override fun onSnapPositionChange(position: Int) {
                            if (position != -1) defaultSnapPosition = position
                        }
                    })
                this.addOnScrollListener(snapScrollListener)
                snapHelper.attachToRecyclerView(this)
                adapter = SessionLibGiveAwayWinnerAdapter(list)
            }
        }
    }

    private fun setClickListeners() {
        mBinding.btnInviteFriends.setSafeOnClickListener(this)
        mBinding.buttonClose.setSafeOnClickListener(this)
        mBinding.btnPreviousGiveaways.setSafeOnClickListener(this)
        mBinding.btnNextGiveaways.setSafeOnClickListener(this)
        mBinding.btnCopyCode.setSafeOnClickListener(this)
        mBinding.btnShareCode.setSafeOnClickListener(this)
    }

    companion object {
        fun newInstance(
            config: SessionLibGiveAwayConfig?,
            onClose: () -> Unit
        ): SessionLibBottomSheetGiveAway {
            val fragment = SessionLibBottomSheetGiveAway()
            fragment.config = config
            fragment.onClose = onClose
            return fragment
        }
    }

    override fun invoke(view: View) {
        when (view) {
            mBinding.buttonClose -> {
                onClose?.invoke()
                dismiss()
            }

            mBinding.btnCopyCode -> {
                config?.giveAwayAdditionalData?.referralCode?.let {
                    copyToClipboard(
                        requireContext(),
                        it,
                        getString(R.string.session_lib_code_copied)
                    )
                }
            }

            mBinding.btnInviteFriends, mBinding.btnShareCode -> {
                config?.giveAwayAdditionalData?.referralCode?.let { referralCode ->
                    config?.giveAwayAdditionalData?.let { config ->
                        config.shareLinkMessage?.let { shareLinkMessage ->
                            shareLink(
                                requireActivity(),
                                getString(R.string.session_lib_referral_code).uppercase() + " : " + referralCode,
                                config.getFormattedAppName(),
                                shareLinkMessage
                            )
                        }
                    }
                }
            }

            mBinding.btnPreviousGiveaways -> {
                if (defaultSnapPosition.minus(2) >= 0) {
                    defaultSnapPosition = defaultSnapPosition.minus(2)
                    mBinding.listPastGiveaways.smoothScrollToPosition(defaultSnapPosition)
                }
            }

            mBinding.btnNextGiveaways -> {
                if (defaultSnapPosition.plus(2) <= (winnerListSize - 1)) {
                    defaultSnapPosition = defaultSnapPosition.plus(2)
                    mBinding.listPastGiveaways.smoothScrollToPosition(defaultSnapPosition)
                }
            }
        }
    }

    private val mViewModel: SessionLibGiveAwayViewModel by viewModels()
    private var adapterLeaderboardUser: SessionLibGiveAwayFriendAdapter? = null
    private fun setFriendsListAdapter() {
        mBinding.listGiveAwayFriends.apply {
            layoutManager = LinearLayoutManager(context)
            setHasFixedSize(true)
            adapterLeaderboardUser = SessionLibGiveAwayFriendAdapter()
            adapter =
                adapterLeaderboardUser?.withLoadStateFooter(footer = SessionLibLeaderboardLoadStateAdapter {
                    // make retry request
                })
        }
        lifecycleScope.launch {
            mViewModel.getGiveAwayUiState()
                .handleEvent(SessionLibGiveAwayEvent.RequestMyReferralUsers(false))
        }
    }

    private fun collectAdapterState() {
        lifecycleScope.launch {
            adapterLeaderboardUser?.loadStateFlow?.collectLatest {
                if (it.source.append !is LoadState.Loading && it.source.prepend !is LoadState.Loading) {
                    when (it.source.refresh) {
                        is LoadState.Loading -> {
                            if (adapterLeaderboardUser?.itemCount == 0) {
                                mBinding.loadingLayout.root.show()
                                //mBinding.listGiveAwayFriends.hide()
                            } else {
                                mBinding.loadingLayout.root.invisible()
                                //mBinding.listGiveAwayFriends.show()
                            }
                        }

                        is LoadState.Error -> {
                            mBinding.loadingLayout.root.invisible()
                            //mBinding.listGiveAwayFriends.hide()
                            setErrorView(isErrorPageShow = true)
                        }

                        else -> {
                            mBinding.loadingLayout.root.invisible()
                            if (adapterLeaderboardUser?.itemCount == 0) {
                                //mBinding.listGiveAwayFriends.hide()
                                setErrorView(isErrorPageShow = true)
                            } else {
                                //mBinding.listGiveAwayFriends.show()
                                setErrorView(isErrorPageShow = false)
                            }
                        }
                    }
                }

            }
        }
    }

    private fun setErrorView(isErrorPageShow: Boolean) {
        if (isErrorPageShow) {
            mBinding.txtErrorMessage.show()
            mBinding.txtErrorMessage.text =
                config?.giveAwayAdditionalData?.noFriendsAvailableMessage
                    ?: getString(R.string.session_lib_not_friends_available_message)
        } else {
            mBinding.txtErrorMessage.invisible()
        }
    }

    private fun renderState() {
        lifecycleScope.launch {
            mViewModel._state.collectLatest {
                render(it)
            }
        }
    }

    fun render(state: SessionLibGiveAwayUiState) {
        when (state.loadingState.first) {
            SessionLibAdvanceBaseViewModel.LoadingType.GET_GIVEAWAY_USERS -> {
                when (state.loadingState.second) {
                    SessionLibAdvanceBaseViewModel.LoadingState.COMPLETED -> {
                        //mBinding.listGiveAwayFriends.show()
                        mBinding.loadingLayout.root.invisible()
                        state.users?.let {
                            submitDataToList(it)
                        }
                    }

                    else -> {

                    }

                }
            }


            else -> {

            }
        }
    }


    private fun submitDataToList(users: PagingData<SessionLibReferralUser>?) {
        lifecycleScope.launch {
            if (users != null) {
                adapterLeaderboardUser?.submitData(users)
            }
        }
    }
}