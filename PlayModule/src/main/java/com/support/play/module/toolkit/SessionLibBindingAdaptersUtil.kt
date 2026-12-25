package com.support.play.module.toolkit

import android.graphics.drawable.Drawable
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.databinding.BindingAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import com.support.play.module.R
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.foundation.extension.resizeDrawable
import com.support.play.module.foundation.extension.setColoredTextFromHtml
import com.support.play.module.foundation.extension.toPx
import com.support.play.module.foundation.views.SubTitleMaterialButton
import com.support.play.module.presentation.giveaway.model.SessionLibReferralUser
import com.monetizationlib.data.base.extensions.fromHtml
import java.io.File

object SessionLibBindingAdaptersUtil {
    @JvmStatic
    @BindingAdapter(value = ["sessionLib:setHtmlTextWithHighlightedColor"], requireAll = false)
    fun setHtmlTextWithHighlightedColor(textView: AppCompatTextView, value: String) {
        textView.setColoredTextFromHtml(value = value, hasBold = false)
    }

    @JvmStatic
    @BindingAdapter(value = ["sessionLib:setHtmlTextWithHighlightedBold"], requireAll = false)
    fun setHtmlTextWithHighlightedBold(textView: AppCompatTextView, value: String) {
        textView.setColoredTextFromHtml(value = value, hasBold = true)
    }


    @JvmStatic
    @BindingAdapter(value = ["sessionLib:setValue", "sessionLib:setSubTitle"], requireAll = false)
    fun setValue(view: View, value: String?, subTitle: String?) {
        if (value != null) {
            when (view) {
                is SubTitleMaterialButton -> {
                    view.text = value
                    view.subtitleText = subTitle
                }

                is TextView -> {
                    view.text = value.fromHtml()
                }
            }
        } else {
            when (view) {
                is TextView -> {
                    view.text = "".fromHtml()
                }
            }
        }
    }

    @JvmStatic
    @BindingAdapter(value = ["sessionLib:setReferralStatus"], requireAll = false)
    internal fun setReferralStatus(view: View, user: SessionLibReferralUser) {
        val context = view.context
        val ivStatus = view.findViewById<AppCompatImageView>(R.id.ivStatus)
        val txtStatus = view.findViewById<AppCompatTextView>(R.id.txtStatus)
        when (user.rewardCreditStats) {
            SessionLibReferralUser.CreditStatus.CREDITED -> {
                ivStatus.setImageResource(R.drawable.session_lib_user_verified)
                txtStatus.text = context.getString(R.string.session_lib_verified)
            }

            else -> {
                ivStatus.setImageResource(R.drawable.session_lib_user_pending)
                txtStatus.text = context.getString(R.string.session_lib_unverified)
            }
        }
    }

    @JvmStatic
    @BindingAdapter(value = ["sessionLib:resizeDrawable"], requireAll = false)
    fun resizeDrawable(view: TextView, sizeDp: Int) {
        view.resizeDrawable(sizeDp.toPx(view.context))
    }

    @JvmStatic
    @BindingAdapter(value = ["sessionLib:imageResource"], requireAll = false)
    fun setImageResource(imageView: ImageView, icon: Int?) {
        icon?.let { imageView.setImageResource(it) }
    }

    @JvmStatic
    @BindingAdapter(
        value = ["sessionLib:imageUrl", "sessionLib:placeHolder", "sessionLib:imageSize"],
        requireAll = false
    )
    fun imageUrl(imageView: ImageView, url: Any?, placeHolder: Drawable?, imageSize: Int = 0) {
        if (url != null) {
            when (url) {
                is String -> {
                    loadMedia(url, placeHolder, imageView, imageSize)
                }

                is File -> {
                    loadMedia(url, placeHolder, imageView, imageSize)
                }

                else -> {
                    loadMedia(url, placeHolder, imageView, imageSize)
                }
            }
        } else {
            imageView.setImageDrawable(placeHolder)
        }
    }


    private fun loadMedia(url: Any?, placeHolder: Drawable?, imageView: ImageView, imageSize: Int) {
        val context = SessionLibManager.getSessionLibBaseInstance()?.contextReference?.get()
        getRequestOption(placeHolder, imageSize).let {
            Glide.with(context ?: imageView.context)
                .load(url).diskCacheStrategy(DiskCacheStrategy.ALL).apply(it).into(imageView)
        }
    }

    private fun getRequestOption(resId: Drawable?, imageSize: Int): RequestOptions {
        return if (imageSize != 0) {
            RequestOptions().placeholder(resId).error(resId).fallback(resId).override(imageSize)
                .dontAnimate().diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
        } else {
            RequestOptions().placeholder(resId).error(resId).fallback(resId).dontAnimate()
                .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
        }
    }

    @JvmStatic
    @BindingAdapter(value = ["sessionLib:setBouncingEffect"], requireAll = false)
    internal fun setBouncingEffect(view: View, startEffect: Boolean) {
        if (startEffect) view.startAnimation(
            AnimationUtils.loadAnimation(
                view.context, R.anim.session_lib_bouncing_effect
            )
        )
    }
}