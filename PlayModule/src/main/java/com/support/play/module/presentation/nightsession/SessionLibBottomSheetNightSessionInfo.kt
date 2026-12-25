package com.support.play.module.presentation.nightsession

import android.content.DialogInterface
import android.view.View
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView
import com.support.play.module.R
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.foundation.base.viewbase.SessionLibBaseBottomSheetFragment
import com.support.play.module.foundation.extension.getResourceFromAttribute
import com.support.play.module.foundation.extension.hasValidResourceId
import com.support.play.module.foundation.extension.setSafeOnClickListener
import com.support.play.module.foundation.views.SubTitleMaterialButton
import com.support.play.module.presentation.nightsession.model.SessionLibNightSessionConfig

internal class SessionLibBottomSheetNightSessionInfo :
    SessionLibBaseBottomSheetFragment(true, true), (View) -> Unit {

    private var onCallback: ((Boolean?) -> Unit)? = null
    private var hasNightSessionStarted = false
    private var mNightSessionInfo: SessionLibNightSessionConfig? = null
    private var mButtonClose: AppCompatImageView? = null
    private var mButtonNightSession: SubTitleMaterialButton? = null

    private var mTxtTitle: TextView? = null
    private var mTxtNightSessionTitle: TextView? = null
    private var mTxtNightSessionDescription: TextView? = null
    private var mTxtChargeUpTitle: TextView? = null
    private var mTxtChargeUpDescription: TextView? = null
    private var mTxtDoubleEarningTitle: TextView? = null
    private var mTxtDoubleEarningDescription: TextView? = null
    private var mIvChargeUp: AppCompatImageView? = null
    private var mIvDoubleEarning: AppCompatImageView? = null

    override fun getLayoutResId(): Int {
        return R.layout.session_lib_bottom_sheet_night_session_info
    }

    override fun initViews(view: View?) {
        activity?.let {
            mTxtTitle = view?.findViewById(it.hasValidResourceId("txtTitle"))
            mIvChargeUp = view?.findViewById(it.hasValidResourceId("ivChargeUp"))
            mButtonClose = view?.findViewById(it.hasValidResourceId("buttonClose"))
            mIvDoubleEarning = view?.findViewById(it.hasValidResourceId("ivDoubleEarning"))
            mTxtChargeUpTitle = view?.findViewById(it.hasValidResourceId("txtChargeUpTitle"))
            mButtonNightSession = view?.findViewById(it.hasValidResourceId("buttonNightSession"))
            mTxtNightSessionTitle = view?.findViewById(it.hasValidResourceId("txtNightSessionTitle"))
            mTxtDoubleEarningTitle = view?.findViewById(it.hasValidResourceId("txtDoubleEarningTitle"))
            mTxtChargeUpDescription = view?.findViewById(it.hasValidResourceId("txtChargeUpDescription"))
            mTxtNightSessionDescription = view?.findViewById(it.hasValidResourceId("txtNightSessionDescription"))
            mTxtDoubleEarningDescription = view?.findViewById(it.hasValidResourceId("txtDoubleEarningDescription"))

            setClickListeners()
            mNightSessionInfo?.let { nightSessionInfo ->
                setNightSessionInfo(nightSessionInfo)
            }
        }
    }

    private fun setNightSessionInfo(config: SessionLibNightSessionConfig) {
        activity?.let { context ->
            mTxtTitle?.text = config.title
            mTxtNightSessionTitle?.text = config.getFormattedSessionTitle(context)
            mTxtNightSessionDescription?.text = config.getFormattedSessionDescription(context)
            mTxtChargeUpTitle?.text = config.getFormattedChargeUpTitle(context)
            mTxtChargeUpDescription?.text = config.getFormattedChargeUpDescription(context)
            mTxtDoubleEarningTitle?.text = config.getFormattedDoubleEarningTitle(context)
            mTxtDoubleEarningDescription?.text = config.getFormattedDoubleEarningDescription(context)

            mButtonNightSession?.text = config.buttonText
            if (SessionLibManager.baseAppShouldShowAdLabel) {
                mButtonNightSession?.subtitleText = config.buttonSubWithAdLabelText
            } else {
                mButtonNightSession?.subtitleText = config.buttonSubText
            }

            mIvChargeUp?.setImageResource(context.getResourceFromAttribute(R.attr.sessionLibNightSessionIconChargeUp))
            mIvDoubleEarning?.setImageResource(context.getResourceFromAttribute(R.attr.sessionLibNightSessionIconDoubleEarning))

            mButtonNightSession?.isActivated = config.canStartNightSession.not()
        }
    }

    private fun setClickListeners() {
        mButtonClose?.setSafeOnClickListener(this)
        mButtonNightSession?.setSafeOnClickListener(this)
    }

    companion object {
        fun newInstance(
            nightSessionInfo: SessionLibNightSessionConfig? = null,
            onCallback: ((Boolean?) -> Unit)?
        ): SessionLibBottomSheetNightSessionInfo {
            val fragment = SessionLibBottomSheetNightSessionInfo()
            fragment.mNightSessionInfo = nightSessionInfo
            fragment.onCallback = onCallback
            return fragment
        }
    }

    override fun invoke(view: View) {
        when (view) {
            mButtonNightSession -> {
                if (mNightSessionInfo?.canStartNightSession == true) {
                    hasNightSessionStarted = true
                    dismiss()
                } else {
                    hasNightSessionStarted = false
                    toast(mNightSessionInfo?.sessionNotAvailableMessage?:getString(R.string.session_lib_night_session_is_currently_unavailable))
                }
            }

            mButtonClose -> {
                hasNightSessionStarted = false
                dismiss()
            }
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onCallback?.invoke(hasNightSessionStarted)
    }
}