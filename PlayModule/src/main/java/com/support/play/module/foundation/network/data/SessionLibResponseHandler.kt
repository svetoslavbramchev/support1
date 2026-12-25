package com.support.play.module.foundation.network.data

import android.accounts.NetworkErrorException
import android.util.MalformedJsonException
import com.support.play.module.R
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.foundation.network.SessionLibApiEndpoints.ERROR_CODE_CRITICAL_SECURITY_VIOLATION
import com.support.play.module.foundation.network.SessionLibApiEndpoints.ERROR_CODE_DEV_MODE
import com.google.gson.JsonSyntaxException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLHandshakeException

internal object SessionLibResponseHandler {

    fun handleErrorResponse(error: Throwable): String {
        return SessionLibManager.getSessionLibBaseInstance()?.foregroundActivity?.get()
            ?.let { context ->
                when (error) {
                    is SocketTimeoutException -> context.getString(R.string.session_lib_error_socket_timeout)
                    is HttpException -> {
                        when (error.code()) {
                            HttpsURLConnection.HTTP_UNAUTHORIZED -> context.getString(R.string.session_lib_error_unauthorised_user)
                            HttpsURLConnection.HTTP_FORBIDDEN -> context.getString(R.string.session_lib_error_forbidden)
                            HttpsURLConnection.HTTP_INTERNAL_ERROR -> context.getString(R.string.session_lib_error_internal_error)
                            HttpsURLConnection.HTTP_BAD_REQUEST -> context.getString(R.string.session_lib_error_bad_request)
                            HttpsURLConnection.HTTP_UNAVAILABLE -> context.getString(R.string.session_lib_error_unavailable)
                            ERROR_CODE_DEV_MODE -> context.getString(R.string.session_lib_error_debug_mode_enabled_message)
                            ERROR_CODE_CRITICAL_SECURITY_VIOLATION -> context.getString(R.string.session_lib_error_app_rooted_message)
                            else -> error.getLocalizedMessage()
                        }
                    }

                    is JsonSyntaxException, is MalformedJsonException -> context.getString(R.string.session_lib_error_unavailable)
                    is SSLHandshakeException -> context.getString(R.string.session_lib_error_ssl)
                    is NetworkErrorException, is IOException -> context.getString(R.string.session_lib_error_network)
                    else -> error.message.toString()
                }
            } ?: error.message.toString()
    }

    fun getErrorMessage(code: Int): String {
        return SessionLibManager.getSessionLibBaseInstance()?.foregroundActivity?.get()
            ?.let { context ->
                when (code) {
                    HttpsURLConnection.HTTP_UNAUTHORIZED -> context.getString(R.string.session_lib_error_unauthorised_user)
                    HttpsURLConnection.HTTP_FORBIDDEN -> context.getString(R.string.session_lib_error_forbidden)
                    HttpsURLConnection.HTTP_INTERNAL_ERROR -> context.getString(R.string.session_lib_error_internal_error)
                    HttpsURLConnection.HTTP_BAD_REQUEST -> context.getString(R.string.session_lib_error_bad_request)
                    HttpsURLConnection.HTTP_UNAVAILABLE -> context.getString(R.string.session_lib_error_unavailable)
                    ERROR_CODE_DEV_MODE -> context.getString(R.string.session_lib_error_debug_mode_enabled_message)
                    ERROR_CODE_CRITICAL_SECURITY_VIOLATION -> context.getString(R.string.session_lib_error_app_rooted_message)
                    else -> context.getString(R.string.session_lib_error_something_went_wrong)
                }
            } ?: "Something went wrong, please check after sometime."
    }
}