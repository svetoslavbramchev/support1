@file:Suppress("DEPRECATION")

package com.support.play.module.foundation.extension

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.app.Application.POWER_SERVICE
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.content.res.Resources
import android.content.res.TypedArray
import android.graphics.Color
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.net.ConnectivityManager
import android.net.NetworkInfo
import android.net.Uri
import android.os.Build
import android.os.Build.VERSION.SDK_INT
import android.os.Bundle
import android.os.Parcel
import android.os.Parcelable
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import android.text.Html
import android.text.Selection
import android.text.Spannable
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.TextUtils
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.util.DisplayMetrics
import android.util.Log
import android.util.Patterns
import android.util.TypedValue
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.annotation.FontRes
import androidx.annotation.Px
import androidx.annotation.StringRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.isVisible
import androidx.core.view.marginBottom
import androidx.core.view.marginEnd
import androidx.core.view.marginLeft
import androidx.core.view.marginRight
import androidx.core.view.marginStart
import androidx.core.view.marginTop
import androidx.core.view.updatePaddingRelative
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import com.airbnb.lottie.LottieAnimationView
import com.support.play.module.R
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.foundation.SessionLibBetterActivityResult
import com.support.play.module.toolkit.SessionLibCustomTypefaceSpan
import com.support.play.module.toolkit.SessionLibOverlayWorker
import com.support.play.module.toolkit.SessionLibSafeClickListener
import com.support.play.module.toolkit.SessionLibViewUtil.getResourceId
import com.support.play.module.toolkit.SessionLibViewUtil.isHuaweiDevice
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.Serializable
import java.time.ZoneId
import java.util.Random
import java.util.TimeZone

/**
 * puts a key value pair in shared prefs if doesn't exists, otherwise updates value o`n given [key]
 */
inline operator fun SharedPreferences.set(key: String, value: Any?) {
    when (value) {
        is String? -> edit { it.putString(key, value) }
        is Int -> edit { it.putInt(key, value) }
        is Boolean -> edit { it.putBoolean(key, value) }
        is Float -> edit { it.putFloat(key, value) }
        is Long -> edit { it.putLong(key, value) }
        else -> throw UnsupportedOperationException("Not yet implemented")
    }
}

inline fun SharedPreferences.edit(operation: (SharedPreferences.Editor) -> Unit) {
    val editor = this.edit()
    operation(editor)
    editor.apply()
}

/**
 * finds value on given key.
 * [T] is the type of value
 * @param defaultValue optional default value - will take null for strings, false for bool and -1 for numeric values if [defaultValue] is not specified
 */
inline operator fun <reified T : Any> SharedPreferences.get(
    key: String,
    defaultValue: T? = null,
): T? {
    return when (T::class) {
        String::class -> getString(key, defaultValue as? String) as T?
        Int::class -> getInt(key, defaultValue as? Int ?: -1) as T?
        Boolean::class -> getBoolean(key, defaultValue as? Boolean ?: false) as T?
        Float::class -> getFloat(key, defaultValue as? Float ?: -1f) as T?
        Long::class -> getLong(key, defaultValue as? Long ?: -1) as T?
        else -> throw UnsupportedOperationException("Not yet implemented")
    }
}

/**
 * Return trimmed text of EditText
 * */
inline fun EditText.getTrimText(): String = text.toString().trim()

inline fun TextView.getTrimText(): String = text.toString().trim()

/**
 * Return true If EditText is empty otherwise false
 * */
inline fun EditText.isEmpty(): Boolean = TextUtils.isEmpty(text.toString().trim())

inline fun String.isEmailValid(): Boolean {
    return !TextUtils.isEmpty(this) && Patterns.EMAIL_ADDRESS.matcher(this).matches()
}

inline fun String?.isNumber(): Boolean {
    return if (this.isNullOrEmpty()) false else this.all { Character.isDigit(it) }
}

/**
 * Return true If EditText is not empty otherwise false
 * */
inline fun EditText.isNotEmpty(): Boolean = !isEmpty()

inline fun View.hapticFeedbackEnabled() {
    this.isHapticFeedbackEnabled = true
    if (SDK_INT >= Build.VERSION_CODES.P) {
        this.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_PRESS)
    } else {
        this.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }
}

/*
* Execute block into try...catch
* */
inline fun <T> justTry(tryBlock: () -> T) = try {
    tryBlock()
} catch (e: Exception) {
    e.printStackTrace()
}

inline fun <reified T : Any> newIntent(context: Context): Intent = Intent(context, T::class.java)

inline fun Context.getAppVersionName(): String? {
    return packageManager.getPackageInfo(packageName, 0).versionName
}

inline fun Context.showToast(
    message: String?,
    duration: Int = Toast.LENGTH_SHORT,
    gravity: Int = Gravity.CENTER,
) {
    if (!message.isNullOrEmpty()) Toast.makeText(this, message, duration).run {
        setGravity(gravity, 0, 0)
        show()
    }
}

/*
* Return true if view is visible otherwise return false
* */
inline fun View.isVisible() = visibility == View.VISIBLE
inline fun View.isGone(): Boolean = visibility == View.GONE
inline fun View.isInvisible(): Boolean = visibility == View.INVISIBLE

inline fun View.hide() {
    visibility = View.GONE
}

inline fun View.show() {
    visibility = View.VISIBLE
}

inline fun View.invisible() {
    visibility = View.INVISIBLE
}

inline fun String?.nullSafe(defaultValue: String = ""): String {
    return this ?: defaultValue
}

inline fun Int?.nullSafe(defaultValue: Int = 0): Int {
    return this ?: defaultValue
}

inline fun Float?.nullSafe(defaultValue: Float = 0f): Float {
    return this ?: defaultValue
}

inline fun Long?.nullSafe(defaultValue: Long = 0L): Long {
    return this ?: defaultValue
}

inline fun Double?.nullSafe(defaultValue: Double = 0.0): Double {
    return this ?: defaultValue
}

inline fun Boolean?.nullSafe(defaultValue: Boolean = false): Boolean {
    return this ?: defaultValue
}

inline fun <T> List<T>?.nullSafe(): List<T> {
    return this ?: ArrayList()
}


inline fun String?.toLongOrDefaultValue(defaultValue: Long = 0L): Long {
    return if (isNullOrEmpty()) defaultValue
    else {
        try {
            this.toLong().nullSafe()
        } catch (e: Exception) {
            e.printStackTrace()
            defaultValue
        }
    }
}


inline fun String?.fromHtml(): Spanned {
    return if (this == null) SpannableString("")
    else if (SDK_INT >= Build.VERSION_CODES.N) {
        return Html.fromHtml(this.trim(), Html.FROM_HTML_MODE_LEGACY);
    } else {
        return Html.fromHtml(this.trim())
    }
}

inline fun String?.int(defaultValue: Int = 0): Int {
    return if (isNullOrEmpty()) {
        defaultValue
    } else {
        try {
            this.toInt().nullSafe()
        } catch (e: Exception) {
            e.printStackTrace()
            defaultValue
        }
    }
}

inline fun String?.double(defaultValue: Double = 0.0): Double {
    return if (isNullOrEmpty()) {
        defaultValue
    } else {
        try {
            this.toDouble().nullSafe()
        } catch (e: Exception) {
            e.printStackTrace()
            defaultValue
        }
    }
}

inline fun View.tag(): String = if (tag == null) "" else tag.toString()


inline fun TextView.makeLinks(
    color: String? = null,
    isLinkBold: Boolean = false,
    vararg links: Pair<String, View.OnClickListener>
) {
    val spannableString = SpannableString(this.text)
    var startIndexOfLink = -1
    for (link in links) {
        val clickableSpan = object : ClickableSpan() {
            override fun updateDrawState(textPaint: TextPaint) {
                // use this to change the link color
                if (color.isNullOrEmpty()) {
                    textPaint.color = textPaint.linkColor
                } else {
                    textPaint.color = Color.parseColor(color)
                }
                // toggle below value to enable/disable
                // the underline shown below the clickable text
                //textPaint.isUnderlineText = true
                //textPaint.isUnderlineText = true
                if (isLinkBold) {
                    textPaint.typeface = Typeface.DEFAULT_BOLD
                }
            }

            override fun onClick(view: View) {
                view.hapticFeedbackEnabled()
                Selection.setSelection((view as TextView).text as Spannable, 0)
                view.invalidate()
                link.second.onClick(view)
            }
        }
        startIndexOfLink = this.text.toString().indexOf(link.first, startIndexOfLink + 1)
        if (startIndexOfLink == -1) continue // todo if you want to verify your texts contains links text
        spannableString.setSpan(
            clickableSpan,
            startIndexOfLink,
            startIndexOfLink + link.first.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
    }
    this.movementMethod =
        LinkMovementMethod.getInstance() // without LinkMovementMethod, link can not click
    this.setText(spannableString, TextView.BufferType.SPANNABLE)
}

inline fun TextView.makeLinks(color: Int, vararg links: Pair<String, View.OnClickListener>) {
    val spannableString = SpannableString(this.text)
    var startIndexOfLink = -1
    for (link in links) {
        val clickableSpan = object : ClickableSpan() {
            override fun updateDrawState(textPaint: TextPaint) {
                // use this to change the link color
                textPaint.color = resources.getColor(color) //textPaint.linkColor
                // toggle below value to enable/disable
                // the underline shown below the clickable text
                //textPaint.isUnderlineText = true
                //textPaint.isUnderlineText = true
                textPaint.typeface =
                    ResourcesCompat.getFont(context, R.font.session_lib_primary_font_bold)
            }

            override fun onClick(view: View) {
                Selection.setSelection((view as TextView).text as Spannable, 0)
                view.invalidate()
                link.second.onClick(view)
            }
        }
        startIndexOfLink = this.text.toString().indexOf(link.first, startIndexOfLink + 1)
        if (startIndexOfLink == -1) continue // todo if you want to verify your texts contains links text
        spannableString.setSpan(
            clickableSpan,
            startIndexOfLink,
            startIndexOfLink + link.first.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
    }
    this.movementMethod =
        LinkMovementMethod.getInstance() // without LinkMovementMethod, link can not click
    this.setText(spannableString, TextView.BufferType.SPANNABLE)
}

inline fun TextView.makePrimaryColorAndBold(vararg links: String, foregroundColorSpan: Int) {
    val spannableString = SpannableString(this.text)
    var startIndexOfLink = -1
    for (link in links) {
        startIndexOfLink = this.text.toString().indexOf(link, startIndexOfLink + 1)
        if (startIndexOfLink == -1) continue // todo if you want to verify your texts contains links text
        spannableString.setSpan(
            ForegroundColorSpan(foregroundColorSpan),
            startIndexOfLink,
            startIndexOfLink + link.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        val typeface = ResourcesCompat.getFont(context, R.font.session_lib_primary_font_bold)
        spannableString.setSpan(
            typeface,
            startIndexOfLink,
            startIndexOfLink + link.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannableString.setSpan(
            RelativeSizeSpan(1.25f),
            startIndexOfLink,
            startIndexOfLink + link.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
    }
    this.movementMethod =
        LinkMovementMethod.getInstance() // without LinkMovementMethod, link can not click
    this.setText(spannableString, TextView.BufferType.SPANNABLE)
}

inline fun TextView.makeColorAndBold(vararg links: String, color: Int) {
    val spannableString = SpannableString(this.text)
    var startIndexOfLink = -1
    for (link in links) {
        startIndexOfLink = this.text.toString().indexOf(link, startIndexOfLink + 1)
        if (startIndexOfLink == -1) continue // todo if you want to verify your texts contains links text
        spannableString.setSpan(
            ForegroundColorSpan(resources.getColor(color)),
            startIndexOfLink,
            startIndexOfLink + link.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        val typeface = ResourcesCompat.getFont(context, R.font.session_lib_primary_font_bold)
        spannableString.setSpan(
            typeface,
            startIndexOfLink,
            startIndexOfLink + link.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
    }
    this.movementMethod =
        LinkMovementMethod.getInstance() // without LinkMovementMethod, link can not click
    this.post {
        this.setText(spannableString, TextView.BufferType.SPANNABLE)
    }
}

inline fun TextView.makeColorAndBold(links: ArrayList<String>, color: Int) {
    val spannableString = SpannableString(this.text)
    var startIndexOfLink = -1
    links.forEach {
        startIndexOfLink = this.text.toString().indexOf(it, startIndexOfLink + 1)
        if (startIndexOfLink == -1) return@forEach
        spannableString.setSpan(
            ForegroundColorSpan(resources.getColor(color)),
            startIndexOfLink,
            startIndexOfLink + it.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        val typeface = ResourcesCompat.getFont(context, R.font.session_lib_primary_font_bold)
        spannableString.setSpan(
            typeface,
            startIndexOfLink,
            startIndexOfLink + it.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
    }
    this.movementMethod =
        LinkMovementMethod.getInstance() // without LinkMovementMethod, link can not click
    this.post {
        this.setText(spannableString, TextView.BufferType.SPANNABLE)
    }
}

inline fun TextView.makeColor(vararg links: String, color: Int) {
    val spannableString = SpannableString(this.text)
    var startIndexOfLink = -1
    for (link in links) {
        startIndexOfLink = this.text.toString().indexOf(link, startIndexOfLink + 1)
        if (startIndexOfLink == -1) continue // todo if you want to verify your texts contains links text
        spannableString.setSpan(
            ForegroundColorSpan(resources.getColor(color)),
            startIndexOfLink,
            startIndexOfLink + link.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannableString.setSpan(
            StyleSpan(Typeface.NORMAL),
            startIndexOfLink,
            startIndexOfLink + link.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
    }
    this.movementMethod =
        LinkMovementMethod.getInstance() // without LinkMovementMethod, link can not click
    this.setText(spannableString, TextView.BufferType.SPANNABLE)
}


inline fun View.handleVisualOverlaps(
    marginInsteadOfPadding: Boolean = true,
    gravity: Int,
    isLandScape: Boolean = false,
) {
    val marginTop = marginTop
    val marginBottom = marginBottom
    val marginLeft = marginLeft
    val marginRight = marginRight

    val paddingTop = paddingTop
    val paddingBottom = paddingBottom
    val paddingLeft = paddingLeft
    val paddingRight = paddingRight

    setOnApplyWindowInsetsListener { view, insets ->
        if (isActivated.not()) {
            val insetLeft = insets.systemWindowInsetLeft
            val insetRight = insets.systemWindowInsetRight
            val insetTop = insets.systemWindowInsetTop
            val insetBottom = insets.systemWindowInsetBottom

            if (isLandScape) {
                if (marginInsteadOfPadding) {
                    when (gravity) {
                        Gravity.TOP -> {
                            view.updateMargin(start = insetLeft + marginLeft)
                        }

                        Gravity.BOTTOM -> {
                            view.updateMargin(end = insetRight + marginRight)
                        }

                        else -> {
                            view.updateMargin(
                                start = insetLeft + marginLeft, end = insetRight + marginRight
                            )
                        }
                    }
                } else {
                    when (gravity) {
                        Gravity.TOP -> {
                            view.updatePaddingRelative(start = insetLeft + paddingLeft)
                        }

                        Gravity.BOTTOM -> {
                            view.updatePaddingRelative(end = insetRight + paddingRight)
                        }

                        else -> {
                            view.updatePaddingRelative(
                                start = insetLeft + paddingLeft, end = insetRight + paddingRight
                            )
                        }
                    }
                }
            } else {
                if (marginInsteadOfPadding) {
                    when (gravity) {
                        Gravity.TOP -> {
                            view.updateMargin(top = insetTop + marginTop)
                        }

                        Gravity.BOTTOM -> {
                            view.updateMargin(bottom = insetBottom + marginBottom)
                        }

                        else -> {
                            view.updateMargin(
                                top = insetTop + marginTop,
                                bottom = insetBottom + marginBottom
                            )
                        }
                    }
                } else {
                    when (gravity) {
                        Gravity.TOP -> {
                            view.updatePaddingRelative(top = insetTop + paddingTop)
                        }

                        Gravity.BOTTOM -> {
                            view.updatePaddingRelative(bottom = insetBottom + paddingBottom)
                        }

                        else -> {
                            view.updatePaddingRelative(
                                top = insetTop + paddingTop,
                                bottom = insetBottom + paddingBottom
                            )
                        }
                    }
                }
            }
            post { isActivated = true }
        }
        insets
    }
}

inline fun RecyclerView.changeItemAnimatorDuration(value: Long) {
    itemAnimator?.addDuration = value
    itemAnimator?.moveDuration = value
    itemAnimator?.changeDuration = value
    itemAnimator?.removeDuration = value
}

inline fun View.locationOnScreen(): IntArray {
    val location = IntArray(2)
    this.getLocationInWindow(location)
    return location
}

inline fun View.updateMargin(
    @Px top: Int = 0, @Px bottom: Int = 0, @Px start: Int = 0, @Px end: Int = 0,
) {
    val params = layoutParams as ViewGroup.MarginLayoutParams
    params.setMargins(
        if (start == 0) marginStart else start,
        if (top == 0) marginTop else top,
        if (end == 0) marginEnd else end,
        if (bottom == 0) marginBottom else bottom
    )
    layoutParams = params
}

val gson: Gson = GsonBuilder().disableHtmlEscaping().create()
inline fun Any?.toJSONObject(): JSONObject {
    return JSONObject(this.toJson())
}

inline fun Any?.toJson(): String = gson.toJson(this)

inline fun randomInt(max: Int): Int {
    return Random().nextInt(max)
}

inline fun <T> shuffle(list: MutableList<T>) {
    list.shuffle()
}

inline fun <reified T : Parcelable> Intent.parcelable(key: String): T? = when {
    SDK_INT >= 33 -> getParcelableExtra(key, T::class.java)
    else -> @Suppress("DEPRECATION") getParcelableExtra(key) as? T
}

inline fun <reified T : Parcelable> Parcel.parcelable(key: ClassLoader?): T? = when {
    SDK_INT >= 33 -> readParcelable(key, T::class.java)
    else -> @Suppress("DEPRECATION") readParcelable(key) as? T
}

inline fun <reified T : Parcelable> Bundle.parcelable(key: String): T? = when {
    SDK_INT >= 33 -> getParcelable(key, T::class.java)
    else -> @Suppress("DEPRECATION") getParcelable(key) as? T
}

inline fun <reified T : Parcelable> Bundle.parcelableArrayList(key: String): ArrayList<T>? = when {
    SDK_INT >= 33 -> getParcelableArrayList(key, T::class.java)
    else -> @Suppress("DEPRECATION") getParcelableArrayList(key)
}

inline fun <reified T : Parcelable> Intent.parcelableArrayList(key: String): ArrayList<T>? = when {
    SDK_INT >= 33 -> getParcelableArrayListExtra(key, T::class.java)
    else -> @Suppress("DEPRECATION") getParcelableArrayListExtra(key)
}

inline fun <reified T : Serializable> Intent.serializable(key: String): T? = when {
    SDK_INT >= 33 -> getSerializableExtra(key, T::class.java)
    else -> @Suppress("DEPRECATION") getSerializableExtra(key) as? T
}

inline fun <reified T : Serializable> Bundle.serializable(key: String): T? = when {
    SDK_INT >= 33 -> getSerializable(key, T::class.java)
    else -> @Suppress("DEPRECATION") getSerializable(key) as? T
}

inline fun <reified T : Serializable> Bundle.serializableArrayList(key: String): T? = when {
    SDK_INT >= 33 -> getSerializable(key, T::class.java)
    else -> @Suppress("DEPRECATION") (getSerializable(key) as T?)
}

inline fun <reified T : Serializable> Intent.serializableArrayList(key: String): T? = when {
    SDK_INT >= 33 -> getSerializableExtra(key, T::class.java)
    else -> @Suppress("DEPRECATION") (getSerializableExtra(key) as T?)
}

fun Fragment.toast(msg: String) {
    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
}

inline fun Context.hasOverLayPermissionGranted(): Boolean {
    return Settings.canDrawOverlays(this)
}

fun CharSequence?.isNotNullOrEmpty() = !isNullOrEmpty()
fun CharSequence?.isNotNullOrBlank() = !isNullOrBlank()

fun TextView.setTextOrGone(text: CharSequence?) {
    isVisible = text.isNotNullOrEmpty()
    this.text = text
}

fun TextView.setTextResOrGone(@StringRes res: Int) {
    isVisible = res != 0
    if (res != 0) {
        setText(res)
    }
}

fun View.setSafeOnClickListener(onSafeClick: (View) -> Unit) {
    val safeClickListener = SessionLibSafeClickListener {
        it.hapticFeedbackEnabled()
        onSafeClick(it)
    }
    setOnClickListener(safeClickListener)
}

fun View.setSafeOnClickListener(
    onSafeClick: (View) -> Unit,
    onDoubleClick: ((View) -> Unit)? = null,
) {
    val safeClickListener = SessionLibSafeClickListener(onSafeCLick = {
        it.hapticFeedbackEnabled()
        onSafeClick(it)
    }, onDoubleClick = {
        it.hapticFeedbackEnabled()
        onDoubleClick?.invoke(it)
    })
    setOnClickListener(safeClickListener)
}

fun Activity.openAppSetting() {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    val uri: Uri = Uri.fromParts("package", packageName, null)
    intent.data = uri
    startActivity(intent)
}

inline fun Context.hasPostNotificationPermissionGranted(): Boolean {
    return if (SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            this, android.Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
}

const val UNDEFINED_RES = 0

private var hasPermissionDialogShown = false
fun Activity.hasOverlayPermission(
    shouldShowAgainOnCancel: Boolean = false,
    shouldShowAgainOnBackWithoutPermission: Boolean = false,
    activityLauncher: SessionLibBetterActivityResult<Intent, ActivityResult>?,
    onPermissionGranted: (Boolean) -> Unit
) {
    try {
        if (!isFinishing && !isDestroyed) {
            if (!hasOverLayPermissionGranted()) {
                if (hasPermissionDialogShown) return

                val message =
                    if (SessionLibManager.baseAppShouldCheckOverlayPermissionNonEarningMode && SessionLibManager.baseAppUserInfo?.isOnProduction == false) R.string.session_lib_overlay_permission_message_non_earning_mode
                    else R.string.session_lib_overlay_permission_message
                hasPermissionDialogShown = true
                showAlertDialog(
                    titleRes = R.string.session_lib_required_permission,
                    messageRes = message,
                    positiveRes = R.string.session_lib_grant,
                    negativeRes = R.string.session_lib_cancel,
                    showClose = false,
                    cancelable = false,
                    positiveClick = {
                        hasPermissionDialogShown = false
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + applicationContext.packageName)
                        )
                        activityLauncher?.launch(intent) {
                            if (it.resultCode == Activity.RESULT_OK && isHuaweiDevice()) {
                                onPermissionGranted.invoke(true)
                            } else {
                                if (!Settings.canDrawOverlays(this)) {
                                    if (shouldShowAgainOnBackWithoutPermission) {
                                        hasOverlayPermission(
                                            shouldShowAgainOnCancel,
                                            shouldShowAgainOnBackWithoutPermission,
                                            activityLauncher,
                                            onPermissionGranted
                                        )
                                    } else {
                                        onPermissionGranted.invoke(false)
                                    }
                                } else {
                                    onPermissionGranted.invoke(true)
                                }
                            }
                        }
                    },
                    negativeClick = {
                        hasPermissionDialogShown = false
                        if (shouldShowAgainOnCancel) {
                            hasOverlayPermission(
                                shouldShowAgainOnCancel,
                                shouldShowAgainOnBackWithoutPermission,
                                activityLauncher,
                                onPermissionGranted
                            )
                        } else {
                            onPermissionGranted.invoke(false)
                        }
                    },
                    onCancel = {
                        hasPermissionDialogShown = false
                        if (shouldShowAgainOnCancel) {
                            hasOverlayPermission(
                                shouldShowAgainOnCancel,
                                shouldShowAgainOnBackWithoutPermission,
                                activityLauncher,
                                onPermissionGranted
                            )
                        } else {
                            onPermissionGranted.invoke(false)
                        }
                    })
            } else {
                hasPermissionDialogShown = false
                onPermissionGranted.invoke(true)
            }
        }
    } catch (e: ActivityNotFoundException) {
        onPermissionGranted.invoke(false)
        e.printStackTrace()
    }
}

@Suppress("LongParameterList")
fun Context.showAlertDialog(
    @StringRes titleRes: Int = UNDEFINED_RES,
    @StringRes subtitleRes: Int = UNDEFINED_RES,
    @StringRes messageRes: Int = UNDEFINED_RES,
    title: String? = null,
    subtitle: String? = null,
    message: String? = null,
    @StringRes positiveRes: Int = R.string.session_lib_ok,
    positiveClick: ((itf: DialogInterface) -> Unit)? = null,
    @StringRes negativeRes: Int = UNDEFINED_RES,
    negativeClick: ((itf: DialogInterface) -> Unit)? = null,
    cancelable: Boolean = true,
    showClose: Boolean = false,
    onCancel: (() -> Unit)? = null,
    @DrawableRes imageRes: Int = UNDEFINED_RES,
    onDismiss: (() -> Unit)? = null,
): AlertDialog {
    return createAlertDialog(
        titleRes = titleRes,
        subtitleRes = subtitleRes,
        messageRes = messageRes,
        title = title,
        subtitle = subtitle,
        message = message,
        positiveRes = positiveRes,
        positiveClick = positiveClick,
        negativeRes = negativeRes,
        negativeClick = negativeClick,
        cancelable = cancelable,
        showClose = showClose,
        onCancel = onCancel,
        imageRes = imageRes,
        onDismiss = onDismiss,
    ).apply {
        MainScope().launch {
            val activity = this@showAlertDialog as Activity
            if (activity.isFinishing.not() && activity.isDestroyed.not()) {
                activity.runOnUiThread { show() }
            }
        }
    }
}

@Suppress("LongParameterList")
fun Context.createAlertDialog(
    @StringRes titleRes: Int = UNDEFINED_RES,
    @StringRes subtitleRes: Int = UNDEFINED_RES,
    @StringRes messageRes: Int = UNDEFINED_RES,
    title: String? = null,
    subtitle: String? = null,
    message: String? = null,
    @StringRes positiveRes: Int = R.string.session_lib_ok,
    positiveClick: ((itf: DialogInterface) -> Unit)? = null,
    @StringRes negativeRes: Int = UNDEFINED_RES,
    negativeClick: ((itf: DialogInterface) -> Unit)? = null,
    cancelable: Boolean = true,
    showClose: Boolean = false,
    onCancel: (() -> Unit)? = null,
    @DrawableRes imageRes: Int = UNDEFINED_RES,
    onDismiss: (() -> Unit)? = null,
): AlertDialog {
    val inflater = LayoutInflater.from(this)
    val alertDialogView: View? = inflater.inflate(R.layout.session_lib_alert_dialog, null)
    val dialog = MaterialAlertDialogBuilder(this).setView(alertDialogView).setCancelable(cancelable)
        .setOnCancelListener {
            it.dismiss()
            onCancel?.invoke()
        }.setOnDismissListener {
            onDismiss?.invoke()
        }.create()
    dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
    dialog.window?.decorView?.elevation = 0f
    dialog.window?.setLayout(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )
    dialog.window?.attributes?.windowAnimations = R.style.Session_Lib_Dialog_Animation
    val imageResource = if (imageRes == UNDEFINED_RES) {
        getResourceFromAttribute(R.attr.sessionLibIconLogo)
    } else {
        imageRes
    }
    dialog.window?.setDimAmount(SessionLibManager.baseAppDialogDimAmount)
    alertDialogView?.let { parent ->
        parent.findViewById<AppCompatImageView>(hasValidResourceId("blurView"))?.let { view ->
            SessionLibManager.getForegroundActivity()?.let { activity ->
                if (SessionLibManager.isAppInForeground()) {
                    view.setBackgroundDrawable(activity.window.decorView.background)
                }
            }
            view.updateMargin(
                top = -(SessionLibManager.getSessionLibBaseInstance()?.statusBarHeight ?: 0),
                bottom = -(SessionLibManager.getSessionLibBaseInstance()?.navigationBarHeight ?: 0)
            )
        }
        parent.findViewById<AppCompatImageView>(hasValidResourceId("imageViewIcon"))
            ?.let { imageViewIcon ->
                when {
                    imageResource != UNDEFINED_RES -> {
                        imageViewIcon.isVisible = true
                        imageViewIcon.setImageResource(imageResource)
                    }

                    else -> imageViewIcon.isVisible = false
                }
            }

        val titleResult = when {
            title != null -> title
            titleRes != UNDEFINED_RES -> getString(titleRes).fromHtml()
            else -> ""
        }
        parent.findViewById<TextView>(hasValidResourceId("txtTitle"))?.text = titleResult.toString()

        val subtitleResult = when {
            subtitle != null -> subtitle
            subtitleRes != UNDEFINED_RES -> getString(subtitleRes).fromHtml()
            else -> null
        }
        parent.findViewById<TextView>(hasValidResourceId("txtSubTitle"))
            ?.setTextOrGone(subtitleResult)

        val messageResult = when {
            message != null -> message
            messageRes != UNDEFINED_RES -> getString(messageRes)
            else -> null
        }
        parent.findViewById<TextView>(hasValidResourceId("txtMessage"))
            ?.setTextOrGone(messageResult)

        parent.findViewById<View>(hasValidResourceId("buttonClose"))?.let { buttonClose ->
            buttonClose.isVisible = showClose
            buttonClose.setSafeOnClickListener {
                onCancel?.invoke()
                dialog.dismiss()
            }
        }

        parent.findViewById<Button>(hasValidResourceId("buttonPositive"))?.let { buttonPositive ->
            buttonPositive.setTextResOrGone(positiveRes)
            buttonPositive.setSafeOnClickListener {
                dialog.dismiss()
                positiveClick?.invoke(dialog)
            }
        }
        parent.findViewById<Button>(hasValidResourceId("buttonNegative"))?.let { buttonNegative ->
            buttonNegative.setTextResOrGone(negativeRes)
            buttonNegative.setSafeOnClickListener {
                dialog.dismiss()
                negativeClick?.invoke(dialog)
            }
        }
    }
    return dialog
}

inline fun WindowManager.getDeviceHeight(): Int {
    if (SDK_INT >= Build.VERSION_CODES.R) {
        val windowMetrics = currentWindowMetrics
        return windowMetrics.bounds.height()
    } else {
        val display = defaultDisplay
        return display.height
    }
}

inline fun WindowManager.getDeviceWidth(): Int {
    if (SDK_INT >= Build.VERSION_CODES.R) {
        val windowMetrics = currentWindowMetrics
        return windowMetrics.bounds.width()
    } else {
        val display = defaultDisplay
        return display.width
    }
}

inline fun Activity.getStatusBarHeight(): Int {
    return if (SDK_INT >= Build.VERSION_CODES.R) {
        val rectangle = Rect()
        val window: Window = window
        window.decorView.getWindowVisibleDisplayFrame(rectangle)
        rectangle.top
    } else {
        val resourceId = resources.getIdentifier("status_bar_height", "dimen", "android")
        if (resourceId > 0) {
            resources.getDimensionPixelSize(resourceId)
        } else {
            0
        }
    }
}

@SuppressLint("InternalInsetResource", "DiscouragedApi")
inline fun Activity.getNavigationBarHeight(): Int {
    var navigationBarHeight = 0
    val resourceId: Int = resources.getIdentifier("navigation_bar_height", "dimen", "android")
    if (resourceId > 0) {
        navigationBarHeight = resources.getDimensionPixelSize(resourceId)
    }
    return navigationBarHeight
}

inline fun View.updatePadding(
    left: Int = -1, top: Int = -1, right: Int = -1, bottom: Int = -1
) {
    val updatedLeft = if (left > -1) left else paddingLeft
    val updatedTop = if (top > -1) top else paddingTop
    val updatedRight = if (right > -1) right else paddingRight
    val updatedBottom = if (bottom > -1) bottom else paddingBottom
    setPadding(updatedLeft, updatedTop, updatedRight, updatedBottom)
}

inline fun Int.toPx(context: Context) =
    (this * context.resources.displayMetrics.densityDpi) / DisplayMetrics.DENSITY_DEFAULT

inline fun Int.toPx(): Int = (this * Resources.getSystem().displayMetrics.density).toInt()

inline fun Context.forceRestart() {
    val pm = packageManager
    val intent = pm.getLaunchIntentForPackage(packageName)
    val mainIntent = Intent.makeRestartActivityTask(intent?.component)
    startActivity(mainIntent)
    Runtime.getRuntime().exit(0)
}

inline fun Activity.closeAppForcefully() {
    finishAffinity()
    Process.killProcess(Process.myPid())
    Runtime.getRuntime().exit(0)
}

fun Context.isScreenOffWithLockButton(): Boolean {
    val powerManager = getSystemService(POWER_SERVICE) as PowerManager
    return !powerManager.isInteractive
}

fun Context.startCountdown(
    waitInterval: Int? = null,
    onPreExecution: () -> Unit,
    onCountdownTick: ((Int) -> Unit)? = null,
    onWaitTimeComplete: () -> Unit
): Job? {
    return lifecycleOwner()?.lifecycleScope?.launch(Dispatchers.Main) {
        onPreExecution.invoke()
        for (secondsRemaining in (waitInterval ?: 30) downTo 0) {
            onCountdownTick?.invoke(secondsRemaining)
            delay(1000L)
        }
        onWaitTimeComplete()  // Called when countdown finishes
        cancel()
    }
}

fun Context.lifecycleOwner(): LifecycleOwner? {
    var curContext = this
    var maxDepth = 20
    while (maxDepth-- > 0 && curContext !is LifecycleOwner) {
        curContext = (curContext as ContextWrapper).baseContext
    }
    return if (curContext is LifecycleOwner) {
        curContext as LifecycleOwner
    } else {
        null
    }
}

fun LottieAnimationView.isImageAssetsFolderSet(): Boolean {
    return imageAssetsFolder.isNotNullOrEmpty()
}

fun Fragment.isFragmentAdded(): Boolean {
    return (activity != null && !isDetached && isAdded && childFragmentManager.isStateSaved.not())
}

fun FragmentActivity.isValidActivityState(): Boolean {
    return isFinishing.not() && isDestroyed.not() && supportFragmentManager.isStateSaved.not()
}

fun Context.hasValidResourceId(id: String): Int {
    val resourceId = resources?.getIdentifier(id, "id", packageName)
    return if (resourceId != null && resourceId != 0) {
        resourceId
    } else {
        -1
    }
}

fun Context?.findViewByName(viewName: String): View? {
    if (this == null) return null
    val resId = resources.getIdentifier(viewName, "id", packageName)
    if (resId == 0) return null
    return (this as? Activity)?.findViewById(resId)
}

fun hasValidResourceIdWithPackageName(id: String): Int {
    val resourceId = getResourceId(id)
    return if (resourceId != -1) {
        resourceId
    } else {
        -1
    }
}

fun View.hasValidResourceId(id: String): Int? {
    val resourceId = getResourceId(id)
    return if (resourceId != -1) {
        resourceId
    } else {
        null
    }
}

fun View.hasValidResourceId(): Int? {
    getViewIdName()?.let { viewIdName ->
        val resourceId = getResourceId(viewIdName)
        return if (resourceId != -1) {
            resourceId
        } else {
            null
        }
    }
    return null
}

fun View.getViewIdName(): String? {
    val viewId = id
    if (viewId != View.NO_ID) {
        try {
            val viewIdName = resources.getResourceEntryName(viewId)
            Log.d("ViewIdName", "The ID name of the view is: $viewIdName")
            return viewIdName
        } catch (e: Resources.NotFoundException) {
            Log.e("ViewIdName", "Resource name not found for this ID.")
            return null
        }
    } else {
        Log.e("ViewIdName", "This view does not have a valid ID.")
        return null
    }
}

fun Context.loadDrawableFromAssets(drawableName: String): Drawable? {
    val assetManager = assets
    val inputStream = assetManager.open("sessionlibassets/${drawableName}.png")
    val drawable = Drawable.createFromStream(inputStream, null)
    return drawable
}

fun Context.loadDrawableFromName(drawableName: String): Drawable? {
    // Get the drawable resource ID from the drawable name
    val drawableId = resources.getIdentifier(drawableName, "drawable", packageName)
    // Return the drawable using ContextCompat for backward compatibility
    return if (drawableId != 0) {
        ContextCompat.getDrawable(this, drawableId)
    } else {
        null
    }
}

fun Context.loadDrawableUsingReflection(drawableName: String): Drawable? {
    return try {
        // Get the drawable resource ID using reflection from R.drawable class
        val drawableResId = R.drawable::class.java.getField(drawableName).getInt(null)

        // Use ContextCompat for backward compatibility
        ContextCompat.getDrawable(this, drawableResId)
    } catch (e: NoSuchFieldException) {
        // Handle exception if drawable name does not exist
        e.printStackTrace()
        null
    } catch (e: IllegalAccessException) {
        // Handle any illegal access exception
        e.printStackTrace()
        null
    }
}

fun TextView.makeColor(links: MutableList<String>) {
    val spannableString = SpannableString(this.text)
    var startIndexOfLink = -1
    val linkColor = linkTextColors?.defaultColor ?: ContextCompat.getColor(
        context,
        R.color.sessionLibTextColorPrimaryInverse
    )
    links.forEach {
        startIndexOfLink = this.text.toString().indexOf(it, startIndexOfLink + 1)
        if (startIndexOfLink == -1) return@forEach
        spannableString.setSpan(
            ForegroundColorSpan(linkColor),
            startIndexOfLink,
            startIndexOfLink + it.length,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
    }
    this.movementMethod = LinkMovementMethod.getInstance()
    this.post {
        this.setText(spannableString, TextView.BufferType.SPANNABLE)
    }
}

fun RecyclerView.removeItemAnimator() {
    itemAnimator?.changeDuration = 0
    itemAnimator = null
}

fun Context.isNetworkAvailable(): Boolean {
    val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val activeNetwork: NetworkInfo? = connectivityManager.activeNetworkInfo
    return activeNetwork?.isConnected == true
}


fun Context.checkNetworkConnectivity(onNetworkAvailable: (Boolean) -> Unit) {
    if (isNetworkAvailable()) {
        return onNetworkAvailable.invoke(true)
    } else {
        showAlertDialog(
            titleRes = R.string.session_lib_error,
            messageRes = R.string.session_lib_error_network,
            positiveRes = R.string.session_lib_ok
        )
        return onNetworkAvailable.invoke(false)
    }
}

fun Context.getResourceFromAttribute(attributeId: Int): Int {
    val typedValue = TypedValue()
    val success = theme.resolveAttribute(attributeId, typedValue, true)
    if (success) {
        val imageResId = typedValue.resourceId
        return imageResId
    }
    return 0
}

fun Context.getDrawableFromAttrRes(attrRes: Int): Drawable? {
    val a: TypedArray = obtainStyledAttributes(intArrayOf(attrRes))
    return try {
        a.getDrawable(0)
    } finally {
        a.recycle()
    }
}

fun Context.getDimensionFromAttrRes(attrRes: Int): Float {
    val a: TypedArray = obtainStyledAttributes(intArrayOf(attrRes))
    return try {
        a.getDimension(0, 1f)
    } finally {
        a.recycle()
    }
}

fun TextView.setColoredTextFromHtml(value: String, hasBold: Boolean = false) {
    val linkColor = linkTextColors?.defaultColor ?: ContextCompat.getColor(
        context,
        R.color.sessionLibTextColorPrimaryInverse
    )
    val spannable = SpannableStringBuilder()

    var currentIndex = 0
    val regex = Regex("<b>(.*?)</b>")
    val matches = regex.findAll(value)

    for (match in matches) {
        val start = match.range.first
        val end = match.range.last + 1
        val before = value.substring(currentIndex, start)
        spannable.append(before)

        val boldText = match.groupValues[1]
        val spanStart = spannable.length
        spannable.append(boldText)
        val spanEnd = spannable.length

        // Apply color
        spannable.setSpan(
            ForegroundColorSpan(linkColor),
            spanStart,
            spanEnd,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        // Apply bold style
        if (hasBold) {
            spannable.setSpan(
                StyleSpan(Typeface.BOLD),
                spanStart,
                spanEnd,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        currentIndex = end
    }

    if (currentIndex < value.length) {
        spannable.append(value.substring(currentIndex))
    }
    text = spannable
}

fun Context.isAppInForeground(): Boolean {
    val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val appProcesses = activityManager.runningAppProcesses ?: return false

    val packageName = packageName
    for (appProcess in appProcesses) {
        if (appProcess.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND &&
            appProcess.processName == packageName
        ) {
            return true
        }
    }
    return false
}

fun Context.startSafeForegroundService(intent: Intent, retryCount: Int = 0) {
    try {
        if (SDK_INT >= Build.VERSION_CODES.O) {
            if (SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (isAppInForeground()) {
                    startForegroundService(intent)
                } else if (retryCount < 3) {
                    // Retry up to 3 times, then fallback
                    GlobalScope.launch {
                        delay(2000)
                        startSafeForegroundService(intent, retryCount + 1)
                    }
                } else {
                    Log.e("ServiceStart", "App still in background. Using WorkManager fallback.")
                    enqueueFallbackWorker(this)
                }
            } else {
                startForegroundService(intent)
            }
        } else {
            startService(intent)
        }
    } catch (e: Exception) {
        Log.e("ServiceStart", "Failed to start service: ${e.message}")
    }
}

fun enqueueFallbackWorker(context: Context) {
    val request = OneTimeWorkRequestBuilder<SessionLibOverlayWorker>()
        .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
        .build()
    WorkManager.getInstance(context).enqueue(request)
}

inline fun View.safeBind(onValidView: (View) -> Unit) {
    try {
        if (this.tag != null) {
            onValidView.invoke(this)
        } else {
            Log.e("Binding", "Fallback to normal layout inflate due to missing tag")
        }
    } catch (e: RuntimeException) {
        Log.e("Binding", "Fallback to normal layout inflate due to missing tag")
    }
}

fun Context.getThemedContext(): Context {
    return ContextThemeWrapper(this, R.style.Session_Lib_Theme)
}

inline fun Fragment.reAttachedFragment() {
    if (!isAdded || this is DialogFragment) return

    // 1️⃣ Detach fragment
    parentFragmentManager.beginTransaction()
        .detach(this)
        .commitNowAllowingStateLoss()

    // 2️⃣ Attach fragment (re-inflates the view with updated resources)
    parentFragmentManager.beginTransaction()
        .attach(this)
        .commitNowAllowingStateLoss()
}

internal fun String.setColoredTextFromHtml(
    color: Int = R.color.sessionLibTextColorPrimary,
    colorAlt: Int = R.color.sessionLibColorTertiary,
    typeface: Typeface? = null
): SpannableStringBuilder {

    val regexMap = mapOf(
        "pattern1" to Regex("<b>(.*?)</b>"),
        "pattern2" to Regex("<c>(.*?)</c>")
    )

    val allMatches = mutableListOf<Pair<String, MatchResult>>()

// collect matches with their keys
    for ((key, regex) in regexMap) {
        regex.findAll(this).forEach { match ->
            allMatches += key to match
        }
    }

// sort by start index so text builds in correct order
    val sortedMatches = allMatches.sortedBy { it.second.range.first }

    val spannable = SpannableStringBuilder()
    var currentIndex = 0

    for ((key, match) in sortedMatches) {
        val start = match.range.first
        val end = match.range.last + 1

        // text before match
        if (currentIndex < start) {
            spannable.append(this.substring(currentIndex, start))
        }

        // captured group if present, otherwise full match
        val matchText = if (match.groupValues.size > 1) {
            match.groupValues[1]
        } else {
            match.value
        }

        val spanStart = spannable.length
        spannable.append(matchText)
        val spanEnd = spannable.length

        // style based on which regex key matched
        when (key) {
            "pattern1" -> { // e.g. bold
                color.let {
                    spannable.setSpan(
                        ForegroundColorSpan(it),
                        spanStart,
                        spanEnd,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                }
            }

            "pattern2" -> { // e.g. color
                colorAlt.let {
                    spannable.setSpan(
                        ForegroundColorSpan(it),
                        spanStart,
                        spanEnd,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                }
            }
        }

        typeface?.let {
            spannable.setSpan(
                SessionLibCustomTypefaceSpan("", it),
                spanStart,
                spanEnd,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        currentIndex = end
    }

// append the rest of the text
    if (currentIndex < this.length) {
        spannable.append(this.substring(currentIndex))
    }
    return spannable
}

@ColorInt
fun Context.getColorFromAttr(@AttrRes attrColor: Int): Int {
    val typedValue = TypedValue()
    val theme = theme
    theme.resolveAttribute(attrColor, typedValue, true)
    return if (typedValue.resourceId != 0) {
        getColor(typedValue.resourceId) // API 23+
    } else {
        typedValue.data
    }
}

fun Context.getFontFromAttr(@AttrRes attr: Int): Typeface? {
    val typedArray = theme.obtainStyledAttributes(intArrayOf(attr))
    return try {
        @FontRes val fontId = typedArray.getResourceId(0, -1)
        if (fontId != -1) {
            ResourcesCompat.getFont(this, fontId)
        } else {
            null
        }
    } finally {
        typedArray.recycle()
    }
}

fun getTimeZoneId(): String {
    return if (SDK_INT >= Build.VERSION_CODES.O) {
        ZoneId.systemDefault().id
    } else {
        TimeZone.getDefault().id
    }
}

fun String.formatCamelCase(): String {
    return this
        .replace(Regex("([a-z])([A-Z])"), "$1 $2") // add space before capital
        .split(" ")
        .joinToString(" ") { word ->
            word.replaceFirstChar { it.uppercase() }
        }
}

fun TextView.resizeDrawable(sizeDp: Int) {
    val drawables = compoundDrawablesRelative
    val sizePx = (sizeDp * context.resources.displayMetrics.density).toInt()

    fun resize(drawable: Drawable?): Drawable? {
        drawable ?: return null

        val width = drawable.intrinsicWidth
        val height = drawable.intrinsicHeight

        if (width <= 0 || height <= 0) {
            drawable.setBounds(0, 0, sizePx, sizePx)
            return drawable
        }

        val ratio = width.toFloat() / height.toFloat()

        val newWidth: Int
        val newHeight: Int

        if (width > height) {
            newWidth = sizePx
            newHeight = (sizePx / ratio).toInt()
        } else {
            newHeight = sizePx
            newWidth = (sizePx * ratio).toInt()
        }

        drawable.setBounds(0, 0, newWidth, newHeight)
        return drawable
    }

    setCompoundDrawablesRelative(
        resize(drawables[0]),
        resize(drawables[1]),
        resize(drawables[2]),
        resize(drawables[3])
    )
}
