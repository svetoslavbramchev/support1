package com.support.play.module.foundation.network.data

import com.support.play.module.foundation.network.SessionLibApiEndpoints
import com.google.gson.annotations.SerializedName
import java.net.HttpURLConnection.HTTP_PROXY_AUTH

open class SessionLibBaseModel internal constructor(
    @SerializedName("statusCode") var code: Int = 0,
    @SerializedName("statusDesc") var errorType: String = "",
    @SerializedName("statusText") var message: String = ""
) {
    @SerializedName("status")
    val success: Boolean = false
    val token: String = ""

    fun isSecurityException(): Boolean {
        return code == SessionLibApiEndpoints.ERROR_CODE_SSL
                || code == SessionLibApiEndpoints.ERROR_CODE_DEV_MODE
                || code == SessionLibApiEndpoints.ERROR_CODE_CRITICAL_SECURITY_VIOLATION
                || code == HTTP_PROXY_AUTH
    }
}