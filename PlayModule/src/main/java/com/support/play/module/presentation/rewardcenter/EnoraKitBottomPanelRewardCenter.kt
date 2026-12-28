package com.support.play.module.presentation.rewardcenter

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
import com.support.play.module.foundation.core.EnoraKitProCoreViewModel
import com.support.play.module.foundation.core.viewbase.EnoraKitProCoreBottomPanelFragment
import com.support.play.module.foundation.plugins.invisible
import com.support.play.module.foundation.plugins.setSafeOnClickListener
import com.support.play.module.foundation.plugins.show
import com.support.play.module.foundation.widgets.EnoraKitPrimaryLayoutController
import com.support.play.module.foundation.widgets.EnoraKitScrollPositionObserver
import com.support.play.module.presentation.rewardcenter.adapter.EnoraKitRewardCenterFriendAdapter
import com.support.play.module.presentation.rewardcenter.adapter.EnoraKitRewardCenterWinnerAdapter
import com.support.play.module.presentation.rewardcenter.adapter.EnoraKitInviteLoadStateAdapter
import com.support.play.module.presentation.rewardcenter.event.EnoraKitRewardCenterEvent
import com.support.play.module.presentation.rewardcenter.model.EnoraKitRewardCenter
import com.support.play.module.presentation.rewardcenter.model.EnoraKitRewardCenterConfig
import com.support.play.module.presentation.rewardcenter.model.EnoraKitInviteUser
import com.support.play.module.presentation.rewardcenter.state.EnoraKitRewardCenterUiState
import com.support.play.module.presentation.rewardcenter.viewmodel.EnoraKitRewardCenterViewModel
import com.support.play.module.toolkit.EnoraKitViewBridge.copyToClipboard
import com.support.play.module.toolkit.EnoraKitViewBridge.shareLink
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

internal class EnoraKitBottomPanelRewardCenter :
    EnoraKitProCoreBottomPanelFragment<SessionLibBottomSheetGiveAwayBinding>(
        SessionLibBottomSheetGiveAwayBinding::inflate, true, true
    ), (View) -> Unit {
    private var defaultSnapPosition = 1
    private var winnerListSize = 0
    private val snapHelper: LinearSnapHelper by lazy {
        LinearSnapHelper()
    }
    private var config: EnoraKitRewardCenterConfig? = null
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
    private fun manageGiveAwayTimer(config: EnoraKitRewardCenterConfig?) {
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

    private fun setGiveAwayWinnerList(winnerList: MutableList<EnoraKitRewardCenter>?) {
        winnerList?.let { list ->
            winnerListSize = list.size
            mBinding.listPastGiveaways.apply {
                isHorizontalFadingEdgeEnabled = true
                setItemViewCacheSize(4)
                this.layoutManager =
                    EnoraKitPrimaryLayoutController(requireContext(), scaleDownBy = 0f)
                val snapScrollListener = EnoraKitScrollPositionObserver(
                    snapHelper,
                    EnoraKitScrollPositionObserver.Behavior.NOTIFY_ON_SCROLL,
                    object : EnoraKitScrollPositionObserver.OnSnapPositionChangeListener {
                        override fun onSnapPositionChange(position: Int) {
                            if (position != -1) defaultSnapPosition = position
                        }
                    })
                this.addOnScrollListener(snapScrollListener)
                snapHelper.attachToRecyclerView(this)
                adapter = EnoraKitRewardCenterWinnerAdapter(list)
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
            config: EnoraKitRewardCenterConfig?,
            onClose: () -> Unit
        ): EnoraKitBottomPanelRewardCenter {
            val fragment = EnoraKitBottomPanelRewardCenter()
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

    private val mViewModel: EnoraKitRewardCenterViewModel by viewModels()
    private var adapterLeaderboardUser: EnoraKitRewardCenterFriendAdapter? = null
    private fun setFriendsListAdapter() {
        mBinding.listGiveAwayFriends.apply {
            layoutManager = LinearLayoutManager(context)
            setHasFixedSize(true)
            adapterLeaderboardUser = EnoraKitRewardCenterFriendAdapter()
            adapter =
                adapterLeaderboardUser?.withLoadStateFooter(footer = EnoraKitInviteLoadStateAdapter {
                    // make retry request
                })
        }
        lifecycleScope.launch {
            mViewModel.getGiveAwayUiState()
                .handleEvent(EnoraKitRewardCenterEvent.RequestMyReferralUsers(false))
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

    fun render(state: EnoraKitRewardCenterUiState) {
        when (state.loadingState.first) {
            EnoraKitProCoreViewModel.LoadingType.GET_GIVEAWAY_USERS -> {
                when (state.loadingState.second) {
                    EnoraKitProCoreViewModel.LoadingState.COMPLETED -> {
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


    private fun submitDataToList(users: PagingData<EnoraKitInviteUser>?) {
        lifecycleScope.launch {
            if (users != null) {
                adapterLeaderboardUser?.submitData(users)
            }
        }
    }
}