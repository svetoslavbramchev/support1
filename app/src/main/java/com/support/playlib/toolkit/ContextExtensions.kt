package com.support.playlib.toolkit

import android.animation.AnimatorInflater
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Build
import android.os.Build.VERSION.SDK_INT
import android.text.Html
import android.text.SpannableString
import android.text.Spanned
import android.util.Log
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.AnimatorRes
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes
import androidx.annotation.DimenRes
import androidx.annotation.DrawableRes
import androidx.annotation.IntegerRes
import androidx.annotation.LayoutRes
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.annotation.StyleRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.res.use
import androidx.core.os.LocaleListCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.support.playlib.R
import com.support.playlib.databinding.DialogGeneralBinding
import com.google.android.material.color.MaterialColors
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.shape.CornerFamily
import com.google.android.material.shape.RelativeCornerSize
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.Locale

fun Context.getDimen(@DimenRes dimenRes: Int) = resources.getDimension(dimenRes)
fun Context.getDimenPx(@DimenRes dimenRes: Int) = getDimen(dimenRes).toInt()
fun Context.getInteger(@IntegerRes res: Int) = resources.getInteger(res)
fun Context.getAnimator(@AnimatorRes res: Int) = AnimatorInflater.loadAnimator(this, res)!!

@ColorInt
fun Context.getColorCompat(@ColorRes res: Int) = ContextCompat.getColor(this, res)
fun Context.getColorListCompat(@ColorRes res: Int) = ContextCompat.getColorStateList(this, res)
fun Context.getDrawableCompat(@DrawableRes res: Int) = ContextCompat.getDrawable(this, res)!!

@ColorInt
fun Context.getThemeColor(@AttrRes res: Int) = MaterialColors.getColor(this, res, "")

fun Context.getQuantityString(@PluralsRes res: Int, quantity: Int = 0, vararg args: Any) =
    resources.getQuantityString(res, quantity, *args)

fun Context.getThemeAttrColorStateList(@AttrRes attr: Int, @StyleRes style: Int): ColorStateList? {
    val attrs = intArrayOf(attr)
    return obtainStyledAttributes(style, attrs).use { a ->
        a.getColorStateList(0)
    }
}

fun Context.dpToPx(dp: Int): Int {
    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP, dp.toFloat(), resources.displayMetrics
    ).toInt()
}

fun Context.spToPx(sp: Int): Int {
    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_SP, sp.toFloat(), resources.displayMetrics
    ).toInt()
}

enum class DialogIconShape {
    Default, Rounded, Circle, ;
}

enum class DialogButtonStyle {
    Default, Green, ;
}

enum class DialogLayoutStyle {
    Vertical, Horizontal, ;
}

const val UNDEFINED_RES = 0

@Suppress("LongParameterList")
fun Context.createAlertDialog(
    @StringRes titleRes: Int = UNDEFINED_RES,
    @StringRes subtitleRes: Int = UNDEFINED_RES,
    @StringRes messageRes: Int = UNDEFINED_RES,
    title: String? = null,
    subtitle: String? = null,
    earning: String? = null,
    message: String? = null,
    @StringRes positiveRes: Int = R.string.ok,
    positiveClick: ((itf: DialogInterface) -> Unit)? = null,
    @StringRes negativeRes: Int = UNDEFINED_RES,
    negativeClick: ((itf: DialogInterface) -> Unit)? = null,
    cancelable: Boolean = true,
    showClose: Boolean = false,
    onCancel: (() -> Unit)? = null,
    @DrawableRes imageRes: Int = UNDEFINED_RES,
    @DrawableRes imageShadowRes: Int = UNDEFINED_RES,
    imageUrl: String? = null,
    customView: View? = null,
    iconShape: DialogIconShape = DialogIconShape.Default,
    buttonLayoutStyle: DialogLayoutStyle = DialogLayoutStyle.Horizontal,
    onDismiss: (() -> Unit)? = null,
    titleClick: ((String) -> Unit)? = null,
): AlertDialog {
    val activity = this as AppCompatActivity
    val binding = DialogGeneralBinding.inflate(LayoutInflater.from(this))
    val dialog = MaterialAlertDialogBuilder(this).setView(customView ?: binding.root)
        .setCancelable(cancelable).setOnCancelListener {
            it.dismiss()
            onCancel?.invoke()
        }.setOnDismissListener {
            onDismiss?.invoke()
        }.create()
//    binding.layoutContent.show()
    dialog.window?.attributes?.windowAnimations =
        com.support.play.module.R.style.Enora_Kit_Dialog_Animation
    dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
    dialog.window?.setLayout(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )

    /*activity.let { act ->
        if (ViewUtil.isLowMemory(act)) {
            dialog.window?.setDimAmount(0.75f)
        } else {
            val blurView = BlurView(activity)
            blurView.layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            )
            binding.layoutContent.addView(blurView, 0)
            ViewUtil.setBlurView(act, blurView, 35)
            dialog.window?.setDimAmount(0.0f)
        }
    }*/

    dialog.window?.setDimAmount(0.0f)
    /* binding.blurView.updateMargin(
         top = -(Controller.statusBarHeight),
         bottom = -(Controller.navigationBarHeight)
     )*/
    if (customView == null) {
        with(binding) {
            when {
                imageUrl != null -> {
                    /* imageViewIcon.isVisible = imageUrl.isNotNullOrEmpty()
                     imageViewIcon.load(imageUrl, placeHolderRes = R.drawable.app_logo)*/
                }

                imageRes != UNDEFINED_RES -> {
                    imageViewIcon.isVisible = true
                    imageViewIcon.setImageResource(imageRes)
                }

                else -> imageViewIcon.isVisible = false
            }

            val shapeAppearanceModel = imageViewIcon.shapeAppearanceModel.toBuilder()
            when (iconShape) {
                DialogIconShape.Rounded -> {
                    shapeAppearanceModel.setAllCorners(
                        CornerFamily.ROUNDED, resources.getDimension(com.intuit.sdp.R.dimen._18sdp)
                    )
                    val params = imageViewIcon.layoutParams
                    params.height = dpToPx(141)
                    params.width = dpToPx(106)
                    imageViewIcon.layoutParams = params
                    imageViewIcon.scaleType = ImageView.ScaleType.CENTER_CROP
                }

                DialogIconShape.Circle -> {
                    shapeAppearanceModel.setAllCornerSizes(RelativeCornerSize(0.5f))
                }

                DialogIconShape.Default -> {
                    // ignore
                }
            }
            imageViewIcon.shapeAppearanceModel = shapeAppearanceModel.build()

            val titleResult = when {
                title != null -> title
                titleRes != UNDEFINED_RES -> getString(titleRes).fromHtml()
                else -> ""
            }
            layoutToolbar.appTitle = titleResult.toString()

            val subtitleResult = when {
                subtitle != null -> subtitle
                subtitleRes != UNDEFINED_RES -> getString(subtitleRes).fromHtml()
                else -> null
            }
            txtSubTitle.setTextOrGone(subtitleResult)

            val earningResult = when {
                earning != null -> earning
                else -> null
            }
            txtEarning.setTextOrGone(earningResult)

            val messageResult = when {
                message != null -> message
                messageRes != UNDEFINED_RES -> getString(messageRes)
                else -> null
            }
            txtMessage.setTextOrGone(messageResult)

            layoutToolbar.showClose = showClose
            layoutToolbar.btnClose.setSafeOnClickListener {
                onCancel?.invoke()
                dialog.dismiss()
            }

            buttonPositive.setTextResOrGone(positiveRes)
            buttonPositive.setSafeOnClickListener {
                dialog.dismiss()
                positiveClick?.invoke(dialog)
            }

            buttonNegative.setTextResOrGone(negativeRes)
            buttonNegative.setSafeOnClickListener {
                dialog.dismiss()
                negativeClick?.invoke(dialog)
            }
        }
    }
    return dialog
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

fun String?.fromHtml(): Spanned {
    return if (this == null) SpannableString("")
    else if (SDK_INT >= Build.VERSION_CODES.N) {
        return Html.fromHtml(this.trim(), Html.FROM_HTML_MODE_LEGACY);
    } else {
        return Html.fromHtml(this.trim())
    }
}

fun View.setSafeOnClickListener(onSafeClick: (View) -> Unit) {
    val safeClickListener = DebouncedClickListener {
        it.hapticFeedbackEnabled()
        onSafeClick(it)
    }
    setOnClickListener(safeClickListener)
}

fun Context.forceRestart() {
    val pm = packageManager
    val intent = pm.getLaunchIntentForPackage(packageName)
    val mainIntent = Intent.makeRestartActivityTask(intent?.component)
    startActivity(mainIntent)
    Runtime.getRuntime().exit(0)
}

@Suppress("LongParameterList")
fun Context.showAlertDialog(
    @StringRes titleRes: Int = UNDEFINED_RES,
    @StringRes subtitleRes: Int = UNDEFINED_RES,
    @StringRes messageRes: Int = UNDEFINED_RES,
    title: String? = null,
    subtitle: String? = null,
    earning: String? = null,
    message: String? = null,
    @StringRes positiveRes: Int = R.string.ok,
    positiveClick: ((itf: DialogInterface) -> Unit)? = null,
    @StringRes negativeRes: Int = UNDEFINED_RES,
    negativeClick: ((itf: DialogInterface) -> Unit)? = null,
    cancelable: Boolean = true,
    showClose: Boolean = false,
    onCancel: (() -> Unit)? = null,
    @DrawableRes imageRes: Int = R.drawable.app_logo,
    @DrawableRes imageShadowRes: Int = UNDEFINED_RES,
    imageUrl: String? = null,
    customView: View? = null,
    iconShape: DialogIconShape = DialogIconShape.Default,
    positiveButtonStyle: DialogButtonStyle = DialogButtonStyle.Default,
    buttonLayoutStyle: DialogLayoutStyle = DialogLayoutStyle.Horizontal,
    onDismiss: (() -> Unit)? = null,
    titleClick: ((String) -> Unit)? = null,
): AlertDialog {
    return createAlertDialog(
        titleRes = titleRes,
        subtitleRes = subtitleRes,
        messageRes = messageRes,
        title = title,
        subtitle = subtitle,
        earning = earning,
        message = message,
        positiveRes = positiveRes,
        positiveClick = positiveClick,
        negativeRes = negativeRes,
        negativeClick = negativeClick,
        cancelable = cancelable,
        showClose = showClose,
        onCancel = onCancel,
        imageRes = imageRes,
        imageShadowRes = imageShadowRes,
        imageUrl = imageUrl,
        customView = customView,
        iconShape = iconShape,
        buttonLayoutStyle = buttonLayoutStyle,
        onDismiss = onDismiss,
        titleClick = titleClick
    ).apply {
        MainScope().launch {
            show()
        }
    }
}

/**
 * System dialog for edge cases
 */
@Suppress("LongParameterList")
fun Context.showSystemAlertDialog(
    @StringRes titleRes: Int = -1,
    @StringRes messageRes: Int = -1,
    title: String? = null,
    message: String? = null,
    @StringRes positiveRes: Int = R.string.ok,
    positiveClick: ((itf: DialogInterface) -> Unit)? = null,
    @StringRes negativeRes: Int = -1,
    negativeClick: ((itf: DialogInterface) -> Unit)? = null,
    cancelable: Boolean = true,
    onCancel: (() -> Unit)? = null,
    customView: View? = null,
    @LayoutRes customViewRes: Int = -1,
): AlertDialog {
    val titleResult = if (titleRes != -1) getString(titleRes) else title
    val messageResult = if (messageRes != -1) getString(messageRes) else message
    val builder = MaterialAlertDialogBuilder(this).setTitle(titleResult).setMessage(messageResult)
        .setCancelable(cancelable)

    if (positiveRes != -1) {
        builder.setPositiveButton(positiveRes) { itf, _ -> positiveClick?.invoke(itf) }
    }
    if (negativeRes != -1) {
        builder.setNegativeButton(negativeRes) { itf, _ -> negativeClick?.invoke(itf) }
    }
    if (onCancel != null) {
        builder.setOnCancelListener { onCancel() }
    }
    if (customView != null) {
        builder.setView(customView)
    } else if (customViewRes != -1) {
        builder.setView(customViewRes)
    }
    Log.d(TAG, "createAlertDialog: title=[$titleResult] message=[$messageResult]")
    return builder.create()
}

@Deprecated("Wrong value cause of manual locale management", ReplaceWith("Account::countryCode"))
fun Context.getLocalUserCountryCode(): String {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        resources.configuration.locales[0].country
    } else {
        resources.configuration.locale.country
    }
}

val gson: Gson = GsonBuilder().disableHtmlEscaping().create()
fun Any?.toJSONObject(): JSONObject {
    return JSONObject(this.toJson())
}

fun Any?.toJson(): String = gson.toJson(this)

/*
* Execute block into try...catch
* */
inline fun <T> justTry(tryBlock: () -> T) = try {
    tryBlock()
} catch (e: Exception) {
    e.printStackTrace()
}

fun Fragment.toast(msg: String) {
    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
}

fun List<String>.toLocalListCompat(): LocaleListCompat {
    val locales = mapNotNull { Locale(it) }.toTypedArray()
    return LocaleListCompat.create(*locales)
}


const val TAG = "ContextExt"
