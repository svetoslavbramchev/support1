package com.support.playlib.foundation

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import com.support.play.module.foundation.extension.reAttachedFragment
import com.support.playlib.netcore.model.Language
import com.support.playlib.presentation.activity.MainActivity
import com.support.playlib.presentation.fragment.BottomSheetLanguage

abstract class BaseFragment<VDB : ViewDataBinding>(val bindingFactory: (LayoutInflater) -> VDB) :
    Fragment() {

    var mBase: MainActivity? = null
    private var _binding: VDB? = null
    protected val mBinding get() = _binding
    private var mContext: Context? = null

    private var mOrientation: Int = Configuration.ORIENTATION_PORTRAIT

    open fun parseArguments() {}
    abstract fun initUI()
    abstract fun initDATA()
    open fun onSuperBackPressed() {}
    open fun setVariables() {}
    override fun onAttach(context: Context) {
        super.onAttach(context)
        mContext = context
        if (context is MainActivity) {
            mBase = context
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        parseArguments()
        mOrientation = resources.configuration.orientation
        initObjects()
        return mBinding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initUI()
        initDATA()
        setVariables()
    }

    fun captureBackPressState() {
        requireActivity().onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    onSuperBackPressed()
                }
            })
    }

    val startForResult = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult ->
        onActivityResult(result, result.data)
    }

    open fun onActivityResult(resultCode: ActivityResult, data: Intent?) {}

    private fun initObjects() {
        _binding = bindingFactory(layoutInflater)
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    fun showLanguageDialog(selectedLanguage: Language?, callback: (Language) -> Unit) {
        BottomSheetLanguage.newInstance(selectedLanguage) {
            it?.let {
                val language = it
                callback.invoke(language)
            }
        }.show(childFragmentManager)
    }

    private var resumeBlockToRun: (() -> Unit)? = null
    override fun onResume() {
        super.onResume()
        mBase?.runOnUiThread {
            resumeBlockToRun?.invoke()
            resumeBlockToRun = null
        }
    }

    /**
     * This function is used in case where user is redirected to PlayStore and when the adCheckerJob from HomeFragment finishes and onWaitComplete callback
     * is triggered the navigation happens from findNavController() function but since the app is not in foreground (because user is still in the PlayStore but adCheckerJob timer is finished)
     * the navigate() call gets ignored (This case is only happening in Non-Earning Mode since in Earning mode SessionOverlayService is launched)
     *
     * The fix is to save the navigate() function call into lambda if the fragment is not resumed and call that lambda from onResume() and reset the lambda to null
     */
    fun invokeWhenReady(resumeBlockToRun: () -> Unit) {
        if (!isResumed) {
            this.resumeBlockToRun = resumeBlockToRun
        } else {
            resumeBlockToRun.invoke()
        }
    }

    /**
     * this is the workaround because recreate does not happen when [AppCompatDelegate.setApplicationLocales] is called because
     * in manifest the HomeActivity will have configChanges set as a locale so any locale changes will not invoke the recreation of parentActivity.
     * Here we just detach and attach the fragment with two separate transaction
     */
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        reAttachedFragment()
    }
}
