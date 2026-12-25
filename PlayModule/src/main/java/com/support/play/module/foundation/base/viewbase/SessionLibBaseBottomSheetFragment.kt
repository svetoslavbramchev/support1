package com.support.play.module.foundation.base.viewbase

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.lifecycleScope
import com.support.play.module.R
import com.support.play.module.presentation.doublerevenue.model.DoubleRewardTask
import com.support.play.module.toolkit.SessionLibPackageManagerUtil
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetBehavior.BottomSheetCallback
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.snackbar.Snackbar
import com.monetizationlib.data.base.extensions.changeNavigationBarColorAndroid15
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers.Main
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal abstract class SessionLibBaseBottomSheetFragment(
    private val isExpand: Boolean = true,
    private val isFullScreen: Boolean = false,
    private val isDraggable: Boolean = false,
) : BottomSheetDialogFragment(), CoroutineScope by CoroutineScope(Main) {
    lateinit var mContext: Context

    /**
     * Abstract method to initialize views, to be implemented in child fragments
     * **/
    abstract fun initViews(view: View?)

    open fun newAppDetected(feature: DoubleRewardTask?) {}

    /**
     * Abstract method to provide layout resource ID, to be implemented in child fragments
     * **/
    abstract fun getLayoutResId(): Int

    open fun onBottomSheetStateChange(bottomSheet: View, newState: Int) {}
    open fun onBottomSheetSlide(bottomSheet: View, slideOffset: Float) {}
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(DialogFragment.STYLE_NORMAL, R.style.SessionLibBottomSheetDialogStyle)
    }

    open fun setUpViews() {
        dialog?.let {
            val dialog = it as BottomSheetDialog
            dialog.setOnShowListener {
                if (isExpand) {
                    if (isFullScreen) {
                        setupFullHeight(dialog)
                    } else {
                        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
                    }
                }
            }
            setBottomSheetListeners(dialog)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        activity?.changeNavigationBarColorAndroid15(dialog?.window)
    }

    private fun setBottomSheetListeners(dialog: BottomSheetDialog) {
        dialog.behavior.addBottomSheetCallback(object : BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                onBottomSheetStateChange(bottomSheet, newState)
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) {
                onBottomSheetSlide(bottomSheet, slideOffset)
            }
        })
        dialog.behavior.isDraggable = isDraggable
    }

    open fun setupFullHeight(dialog: BottomSheetDialog) {
        if (isAdded.not()) return

        dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
            ?.let { bottomSheet ->
                val behavior = BottomSheetBehavior.from(bottomSheet)
                val layoutParams = bottomSheet.layoutParams
                if (layoutParams != null) {
                    layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
                }
                bottomSheet.layoutParams = layoutParams
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
                behavior.skipCollapsed = true
            }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mContext = context
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val rootView = inflater.inflate(getLayoutResId(), container, false)
        initViews(rootView)
        setUpViews()
        return rootView
    }

    fun snackBar(msg: String, view: View? = dialog?.window?.decorView) {
        view?.let { Snackbar.make(view, msg, Snackbar.LENGTH_SHORT).show() }
    }

    fun toast(msg: String) {
        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show()
    }

    fun showAlert(
        title: String,
        msg: String? = null,
        @DrawableRes icon: Int? = null,
        setCancelable: Boolean = true,
        buttonName: String,
        buttonClick: () -> Unit,
    ) {
        AlertDialog.Builder(mContext).setTitle(title).also {
            if (msg != null) it.setMessage(msg)
            if (icon != null) it.setIcon(icon)
        }.setCancelable(setCancelable).setNeutralButton(buttonName) { _, _ ->
            buttonClick()
        }.create().show()
    }

    override fun onDestroy() {
        this.cancel()
        super.onDestroy()
    }

    open fun show(fragmentManager: FragmentManager) {
        show(fragmentManager, "")
    }

    protected fun detectPackageChange(feature: DoubleRewardTask?) {
        lifecycleScope.launch {
            activity?.let { activity ->
                feature?.let {
                    val isNewAppDownLoad = SessionLibPackageManagerUtil.isNewAppInstalled(activity)
                    if (isNewAppDownLoad.first) {
                        val downloadedList = isNewAppDownLoad.second
                        val isFeaturedAppDownloaded =
                            downloadedList.any { it.equals(feature.applicationId, true) }
                        if (isFeaturedAppDownloaded) {
                            delay(150)
                            newAppDetected(feature)
                        }
                    }
                }
            }
        }
    }
}
