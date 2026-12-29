package com.support.play.module.toolkit

import android.animation.Animator
import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.view.WindowMetrics
import android.widget.Toast
import androidx.core.app.ShareCompat
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.core.view.children
import androidx.fragment.app.FragmentActivity
import com.support.play.module.buildora.EnoraKitEngine
import com.support.play.module.buildora.EnoraKitEngine.baseAppIsSingleActivityArchitecture
import com.support.play.module.persistentcache.EnoraKitSettingsKeys.REQUEST_KEY
import com.support.play.module.foundation.plugins.justTry
import com.revenuekit.coredata.isBaseApp
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.system.exitProcess

internal object EnoraKitViewBridge {
    fun openPlayStore(context: Context) {
        val uri: Uri =
            Uri.parse("http://play.google.com/store/apps/details?id=" + context.packageName)
        val goToMarket = Intent(Intent.ACTION_VIEW, uri)
        goToMarket.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY or Intent.FLAG_ACTIVITY_NEW_DOCUMENT or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
        try {
            context.startActivity(goToMarket)
        } catch (e: ActivityNotFoundException) {

        }
    }

    fun Context.openPlayStoreApp(packageName: String?) {
        if (!packageName.isNullOrEmpty()) {
            try {
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")
                    )
                )
            } catch (e: ActivityNotFoundException) {
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
                    )
                )
            }
        }
    }

    fun Context.openExternalBrowser(url: String?) {
        if (url.isNullOrEmpty()) return

        try {
            var formattedUrl = url.trim()
            if (!formattedUrl.startsWith("http://") && !formattedUrl.startsWith("https://") && !formattedUrl.contains(
                    "://"
                )
            ) {
                formattedUrl = "https://$formattedUrl"
            }

            val uri = formattedUrl.toUri()
            val intent = Intent(Intent.ACTION_VIEW, uri)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

            val packageManager = packageManager

            // 1. Create a "Browser-only" probe intent
            val browserProbeIntent = Intent(Intent.ACTION_VIEW, "https://www.google.com".toUri())
            val resolveInfos = packageManager.queryIntentActivities(
                browserProbeIntent,
                PackageManager.MATCH_DEFAULT_ONLY
            )

            val targetIntents = mutableListOf<Intent>()

            for (info in resolveInfos) {
                val packageName = info.activityInfo.packageName
                // 2. Filter: Not this app AND it must be a known browser/web handler
                // This naturally excludes the Play Store because it doesn't claim to be a general 'https' browser
                if (packageName != this.packageName) {
                    val targetIntent = Intent(intent) // Use the ORIGINAL URL intent
                    targetIntent.setPackage(packageName)
                    targetIntents.add(targetIntent)
                }
            }

            if (targetIntents.isNotEmpty()) {
                if (targetIntents.size == 1) {
                    startActivity(targetIntents[0])
                } else {
                    val chooserIntent =
                        Intent.createChooser(targetIntents.removeAt(0), "Open with Browser")
                    chooserIntent.putExtra(
                        Intent.EXTRA_INITIAL_INTENTS,
                        targetIntents.toTypedArray()
                    )
                    chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(chooserIntent)
                }
            } else {
                // Fallback: Just try to launch the intent normally if no specific browser is found
                startActivity(intent)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @JvmStatic
    fun convertToHHMMSS(seconds: Long): String {
        var seconds = seconds
        seconds /= 1000
        val s = seconds % 60
        val m = seconds / 60 % 60
        val h = seconds / (60 * 60) % 24
        val d = seconds / (60 * 60 * 24) % 365
        return if (h > 0) {
            String.format(Locale.ENGLISH, "%02d:%02d:%02d", h, m, s)
        } else if (m > 0) {
            String.format(Locale.ENGLISH, "00:%02d:%02d", m, s)
        } else {
            String.format(Locale.ENGLISH, "00:00:%02d", s)
        }
    }

    @JvmStatic
    fun convertToHHMMSSLabel(seconds: Long): String {
        var seconds = seconds
        seconds /= 1000
        val s = seconds % 60
        val m = seconds / 60 % 60
        val h = seconds / (60 * 60) % 24
        val d = seconds / (60 * 60 * 24) % 365
        return String.format(Locale.ENGLISH, "%dh %dm", h, m)
    }

    private fun isAndroidVersionBelow10(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
    }

    private fun isOtherAppOnTopInAndroidVersionBelow10(): Boolean {
        return isAndroidVersionBelow10() && (!EnoraKitEngine.isAppInForeground())
    }

    fun killApp(context: Activity) {
        context.finishAndRemoveTask()
        exitProcess(0)
    }

    fun killApp(context: Activity, posId: Int) {
        context.finishAndRemoveTask()
        exitProcess(posId)
    }

    fun restartApp(context: FragmentActivity, value: String? = "") {
        if (isOtherAppOnTopInAndroidVersionBelow10()) {
            context.onBackPressedDispatcher.onBackPressed()
        }
        val intent = if (baseAppIsSingleActivityArchitecture) {
            context.packageManager?.getLaunchIntentForPackage(context.packageName)
        } else {
            context.intent
        }
        intent?.let { i ->
            i.addFlags(Intent.FLAG_ACTIVITY_BROUGHT_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK)
            if (value != null) {
                i.putExtra(REQUEST_KEY, value)
            }
            i.putExtra("isSoftRestart", true)
            context.startActivity(i)
        }
    }

    fun minimizeApp(activity: Activity) {
        activity.moveTaskToBack(true)
        val sentAppToBackground: Boolean = activity.moveTaskToBack(true)
        if (!sentAppToBackground) {
            val i = Intent()
            i.setAction(Intent.ACTION_MAIN)
            i.addCategory(Intent.CATEGORY_HOME)
            activity.startActivity(i)
        }
    }

    fun getEnoraKitDeviceHeight(context: Activity): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val metrics: WindowMetrics? =
                context.getSystemService(WindowManager::class.java)?.maximumWindowMetrics
            metrics?.bounds?.height() ?: 0
        } else {
            val metrics = DisplayMetrics()
            context.windowManager.defaultDisplay.getMetrics(metrics)
            metrics.heightPixels.plus(getEnoraKitNavigationBarHeight(context))
                .plus(getEnoraKitStatusBarHeight(context))
        }
    }

    fun getEnoraKitStatusBarHeight(context: Activity): Int {
        val resourceId: Int =
            context.resources.getIdentifier("status_bar_height", "dimen", "android")
        val statusBarHeight = if (resourceId > 0) {
            context.resources.getDimensionPixelSize(resourceId)
        } else {
            val rectangle = Rect()
            val window: Window = context.window
            window.decorView.getWindowVisibleDisplayFrame(rectangle)
            rectangle.top
        }
        return statusBarHeight
    }

    @SuppressLint("InternalInsetResource", "DiscouragedApi")
    fun getEnoraKitNavigationBarHeight(activity: Activity): Int {
        var navigationBarHeight = 0
        val resourceId: Int =
            activity.resources.getIdentifier("navigation_bar_height", "dimen", "android")
        if (resourceId > 0) {
            navigationBarHeight = activity.resources.getDimensionPixelSize(resourceId)
        }
        return navigationBarHeight
    }

    @Suppress("unused")
    fun getEnoraKitDeviceWidth(context: Context): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val metrics: WindowMetrics? =
                (context as Activity).getSystemService(WindowManager::class.java)?.currentWindowMetrics
            metrics?.bounds?.height() ?: 0
        } else {
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION") (context as Activity).windowManager.defaultDisplay.getMetrics(
                metrics
            )
            metrics.widthPixels
        }
    }

    fun ViewGroup.makeAllChildViewVisible() {
        this.visibility = View.VISIBLE
        this.children.forEach {
            it.visibility = View.VISIBLE
        }
    }

    fun ViewGroup.makeAllChildViewHidden() {
        this.visibility = View.GONE
        this.children.forEach {
            it.visibility = View.GONE
        }
    }

    fun isHuaweiDevice(): Boolean {
        val manufacturer = Build.MANUFACTURER
        val brand = Build.BRAND
        return manufacturer.lowercase(Locale.getDefault()).contains("huawei") || brand.lowercase(
            Locale.getDefault()
        ).contains("huawei")
    }

    fun animateRotation(view: View, rotationDegree: Float) {
        val rotationAnimator =
            ObjectAnimator.ofFloat(view, "rotation", view.rotation, view.rotation + rotationDegree)
        rotationAnimator.duration = 500
        rotationAnimator.addListener(object : Animator.AnimatorListener {
            override fun onAnimationStart(animation: Animator) {
                view.isEnabled = false
            }

            override fun onAnimationEnd(animation: Animator) {
                view.isEnabled = true
            }

            override fun onAnimationCancel(animation: Animator) {
            }

            override fun onAnimationRepeat(animation: Animator) {
            }
        })
        rotationAnimator.start()
    }

    fun setNumericAdverb(actualValue: Double, decimalScale: String?): String {
        val formattedString =
            DecimalFormat(decimalScale ?: "###,###,###,###,###").format(actualValue)
        return formattedString
    }

    fun executeDelay(delay: Long, callback: () -> Unit) {
        Handler(Looper.getMainLooper()).postDelayed({
            callback.invoke()
        }, delay)
    }

    fun printLog(key: String, message: String) {
        if (EnoraKitEngine.baseAppIsLogEnabled) {
            Log.e(key, message)
        }
    }

    fun checkIfCurrentForegroundActivityIsApp(): Boolean {
        return EnoraKitEngine.getEnoraKitBaseInstance()?.foregroundActivity?.get()
            ?.isBaseApp() == true
    }

    fun getResourceId(fieldName: String): Int {
        return try {
            // Load the R.id class dynamically
            val rClass = Class.forName("com.support.play.module.R\$id")

            // Get the field (ID) by name
            val field = rClass.getDeclaredField(fieldName)

            // Return the value of the field (the resource ID)
            field.getInt(null)
        } catch (e: Exception) {
            // Handle exceptions (ClassNotFoundException, NoSuchFieldException, IllegalAccessException)
            e.printStackTrace()
            -1 // Return -1 (or any other default value) if the field is missing
        }
    }

    internal fun shareLink(
        activity: FragmentActivity?,
        referralCode: String,
        appName: String,
        shareMessage: String?,
    ) {
        justTry {
            val subject = String.format(appName)
            val invitationLink: String = referralCode
            val msg =
                (shareMessage ?: "Let's grow together in $appName. Use my referrer link:").plus(" ")
                    .plus(invitationLink)
            ShareCompat.IntentBuilder.from(activity!!).setType("text/plain").setSubject(subject)
                .setChooserTitle(subject).setText(msg).startChooser()
        }
    }

    internal fun copyToClipboard(context: Context, text: String, message: String) {
        val clipboard =
            context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        val clip = ClipData.newPlainText("Copied Text", text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    @JvmStatic
    fun getFormattedDate(time: Long, format: String? = "dd/MM/yy"): String? {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = time
        return SimpleDateFormat(format, Locale.ENGLISH).format(calendar.time)
    }

    fun Context.changeNavigationBarColorAndroid15(window: Window?) {
        window?.let {
            // Set the navigation bar color programmatically
            it.navigationBarColor = Color.parseColor("#01000000")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowCompat.setDecorFitsSystemWindows(it, false)
                it.isNavigationBarContrastEnforced = false
            }
        }
    }

    fun isDeviceEmulator(): Boolean {

        return (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic")
                || Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.HARDWARE.contains("goldfish")
                || Build.HARDWARE.contains("ranchu")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || Build.PRODUCT.contains("sdk_google")
                || Build.PRODUCT.contains("google_sdk")
                || Build.PRODUCT.contains("sdk")
                || Build.PRODUCT.contains("sdk_x86")
                || Build.PRODUCT.contains("sdk_gphone64_arm64")
                || Build.PRODUCT.contains("vbox86p")
                || Build.PRODUCT.contains("emulator")
                || Build.PRODUCT.contains("simulator"))
    }
}