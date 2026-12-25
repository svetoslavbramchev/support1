package com.support.play.module.foundation.base.viewbase

import android.app.Activity
import android.content.ContentValues.TAG
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResult
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.support.play.module.R
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.buildora.SessionLibManager.sessionLibUiStateObserver
import com.support.play.module.director.SessionLibAppRestartWorker
import com.support.play.module.foundation.SessionLibBetterActivityResult
import com.support.play.module.foundation.extension.hasOverlayPermission
import com.support.play.module.foundation.extension.hasPostNotificationPermissionGranted
import com.support.play.module.foundation.extension.isValidActivityState
import com.support.play.module.foundation.extension.showAlertDialog
import com.support.play.module.presentation.character.SessionLibBottomSheetCharacterSelection
import com.support.play.module.presentation.character.model.SessionLibCharacter
import com.support.play.module.presentation.earning.state.SessionLibUiState
import com.support.play.module.presentation.home.SessionLibHomeFragment.Companion.parenLifecycleOwner
import com.support.play.module.toolkit.SessionLibViewUtil.isHuaweiDevice
import com.support.play.module.toolkit.SessionLibViewUtil.printLog
import com.monetizationlib.data.manager.AdsManager
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

internal abstract class SessionLibBaseFragment : Fragment() {

    private var mActivityLauncher: SessionLibBetterActivityResult<Intent, ActivityResult>? = null
    private var mWorkManager: WorkManager? = null
    var cycleAdManager: AdsManager? = null
    private var isViewCreated = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isViewCreated = false
        context?.theme?.applyStyle(R.style.Session_Lib_Theme, false)
    }

    /**
     * Abstract method to initialize views, to be implemented in child fragments
     * **/
    abstract fun initViews(view: View?)
    abstract fun initData()

    /**
     * Abstract method to provide layout resource ID, to be implemented in child fragments
     * **/
    abstract fun getLayoutResId(): Int

    private var rootView: View? = null
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        /**Inflate the layout**/
        //if (isViewCreated.not()) {
        rootView = inflater.inflate(getLayoutResId(), container, false)
        //}
        /**Initialize views in the fragment**/
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (isViewCreated.not()) {
            isViewCreated = true
            initObjects()
            initViews(view)
            initData()
        } else {
            initViews(view)
        }
    }

    private fun initObjects() {
        activity?.let { activity ->
            mWorkManager = WorkManager.getInstance(activity)
        }
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.CREATED)) {
            mActivityLauncher = SessionLibBetterActivityResult.registerActivityForResult(this)
        }
    }

    fun requestOverlayPermission(
        shouldCheckNotificationPermission: Boolean = false,
        onPermissionGranted: (Boolean) -> Unit
    ) {
        if ((SessionLibManager.isLevelUpMode() || SessionLibManager.isTamagochiMode() || SessionLibManager.isNormalWithNightMode())
            && SessionLibManager.baseAppUserInfo?.isOnProduction == false
        ) {
            onPermissionGranted.invoke(true)
        } else {
            checkOverlayPermission(shouldCheckNotificationPermission) { isGranted ->
                onPermissionGranted.invoke(isGranted)
            }
        }
    }

    fun checkOverlayPermission(
        shouldCheckNotificationPermission: Boolean = false,
        onPermissionGranted: (Boolean) -> Unit
    ) {
        /*if (shouldCheckNotificationPermission && activity?.hasPostNotificationPermissionGranted() == false) {
            triggerNotificationPermission { isGranted ->
                if (isGranted) {
                    requestOverlayPermission(onPermissionGranted = onPermissionGranted)
                } else {
                    SessionLibManager.getLocalCacheHelper()?.hasActiveNightSession = false
                    SessionLibManager.getLocalCacheHelper()?.endSession()
                    onPermissionGranted.invoke(false)
                }
            }
        } else {*/
            activity?.hasOverlayPermission(
                shouldShowAgainOnCancel = false,
                shouldShowAgainOnBackWithoutPermission = true,
                mActivityLauncher,
            ) { isGranted ->
                onPermissionGranted.invoke(isGranted)
            }
        //}
    }

    open fun triggerNotificationPermission(onPermissionGranted: (Boolean) -> Unit) {
        if (SessionLibManager.baseAppUserInfo?.showCycleAds == false) {
            intimateUserForNotificationPermission { isGranted ->
                onPermissionGranted.invoke(isGranted)
            }
        }
    }

    private fun intimateUserForNotificationPermission(onPermissionGranted: (Boolean) -> Unit) {
        when {
            activity?.hasPostNotificationPermissionGranted() == true -> {
                printLog(TAG, "onCreate: PERMISSION GRANTED")
                onPermissionGranted.invoke(true)
            }

            shouldShowRequestPermissionRationale(android.Manifest.permission.POST_NOTIFICATIONS) -> {
                showNotificationPermissionNotGrantedDialog { isGranted ->
                    onPermissionGranted.invoke(isGranted)
                }
            }
        }
    }

    private fun showNotificationPermissionNotGrantedDialog(onPermissionGranted: (Boolean) -> Unit) =
        activity?.let { activity ->
            if (activity.isValidActivityState()) activity.showAlertDialog(
                titleRes = R.string.session_lib_required_permission,
                messageRes = R.string.session_lib_notification_permission_message,
                positiveRes = R.string.session_lib_ok,
                negativeRes = R.string.session_lib_cancel,
                positiveClick = {
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + activity.packageName)
                    )
                    mActivityLauncher?.launch(intent) {
                        if (it.resultCode == Activity.RESULT_OK && isHuaweiDevice()) {
                            onPermissionGranted.invoke(true)
                        } else {
                            if (activity.hasPostNotificationPermissionGranted()) {
                                onPermissionGranted.invoke(true)
                            } else {
                                onPermissionGranted.invoke(false)
                            }
                        }
                    }
                },
                negativeClick = {
                    onPermissionGranted.invoke(false)
                }).show()
        }

    fun showSecurityDialog(message: String?) {
        activity?.let { activity ->
            if (activity.isValidActivityState()) {
                activity.showAlertDialog(
                    titleRes = R.string.session_lib_security_error,
                    message = message,
                    positiveRes = R.string.session_lib_exit,
                    cancelable = false,
                    showClose = false,
                    positiveClick = {
                        SessionLibManager.getLocalCacheHelper()?.endSession()
                        parenLifecycleOwner?.lifecycleScope?.launch {
                            sessionLibUiStateObserver.emit(SessionLibUiState.OnCloseAppForcefully)
                        }
                    },
                    negativeClick = {

                    },
                    onCancel = {

                    })
            }
        }
    }

    fun registerAppRestartScheduler() {
        if ((SessionLibManager.isLevelUpMode() || SessionLibManager.isTamagochiMode() || SessionLibManager.isNormalWithNightMode())
            && SessionLibManager.baseAppUserInfo?.isOnProduction == false
        ) return

        MainScope().launch {
            if (SessionLibManager.getSessionLibBaseInstance()?.appRestarterWorkerInstance == null) {
                SessionLibManager.getLocalCacheHelper()?.isAppRestarting = false
                SessionLibManager.getSessionLibBaseInstance()?.appRestarterWorkerInstance =
                    SessionLibAppRestartWorker.buildRequest()
                SessionLibManager.getSessionLibBaseInstance()?.appRestarterWorkerInstance?.let { worker ->
                    mWorkManager?.enqueueUniquePeriodicWork(
                        SessionLibAppRestartWorker.TAG,
                        ExistingPeriodicWorkPolicy.KEEP,
                        worker
                    )
                    mWorkManager?.getWorkInfoByIdLiveData(worker.id)
                        ?.observe(this@SessionLibBaseFragment) { info ->
                            info?.let {
                                when (it.state) {
                                    WorkInfo.State.ENQUEUED -> {
                                        printLog("RestartWorker", "Enqueued")
                                        SessionLibManager.getLocalCacheHelper()?.isAppRestarting =
                                            false
                                    }

                                    WorkInfo.State.CANCELLED -> {
                                        printLog("RestartWorker", "Cancelled")
                                        SessionLibManager.getLocalCacheHelper()?.isAppRestarting =
                                            false
                                    }

                                    WorkInfo.State.RUNNING -> {
                                        printLog("RestartWorker", "Running")
                                    }

                                    else -> {
                                        printLog("RestartWorker", "${it.state}")
                                    }
                                }
                            }
                        }
                }
            }
        }
    }

    fun cancelAppRestartWorker() {
        if ((SessionLibManager.isLevelUpMode() || SessionLibManager.isTamagochiMode() || SessionLibManager.isNormalWithNightMode()) && SessionLibManager.baseAppUserInfo?.isOnProduction == false) return

        MainScope().launch {
            /* SessionLibManager.appRestarterWorkerInstance?.let { worker ->
                 mWorkManager?.cancelWorkById(worker.id)
                 SessionLibManager.appRestarterWorkerInstance = null
                 printLog("RestartWorker", "CANCELLED")
             }*/
            mWorkManager?.cancelUniqueWork(SessionLibAppRestartWorker.TAG)
            SessionLibManager.getSessionLibBaseInstance()?.appRestarterWorkerInstance = null
            printLog("RestartWorker", "CANCELLED")
        }
    }

    private var mBottomSheetCharacterSelection: SessionLibBottomSheetCharacterSelection? = null
    fun showCharacterSelection(
        fragmentManager: FragmentManager,
        onCharacterSelectionCallback: (SessionLibCharacter?) -> Unit
    ) {
        if (mBottomSheetCharacterSelection?.isVisible == true) return
        mBottomSheetCharacterSelection =
            SessionLibBottomSheetCharacterSelection.newInstance(onCharacterSelectionCallback)
        mBottomSheetCharacterSelection?.show(fragmentManager)
    }

    /**
     * this is the workaround because recreate does not happen when [AppCompatDelegate.setApplicationLocales] is called because
     * in manifest the HomeActivity will have configChanges set as a locale so any locale changes will not invoke the recreation of parentActivity.
     * Here we just detach and attach the fragment with two separate transaction
     */
    /*override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        reAttachedFragment()
    }*/
}

