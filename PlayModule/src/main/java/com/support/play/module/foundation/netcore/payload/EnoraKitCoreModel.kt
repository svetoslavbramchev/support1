package com.support.play.module.foundation.netcore.payload

import com.support.play.module.foundation.netcore.EnoraKitWebEndpoints
import com.google.gson.annotations.SerializedName
import java.net.HttpURLConnection.HTTP_PROXY_AUTH

open class EnoraKitCoreModel internal constructor(
    @SerializedName("statusCode") var code: Int = 0,
    @SerializedName("statusDesc") var errorType: String = "",
    @SerializedName("statusText") var message: String = ""
) {
    @SerializedName("status")
    val success: Boolean = false
    val token: String = ""

    fun isSecurityException(): Boolean {
        return code == EnoraKitWebEndpoints.ERROR_CODE_SSL
                || code == EnoraKitWebEndpoints.ERROR_CODE_DEV_MODE
                || code == EnoraKitWebEndpoints.ERROR_CODE_CRITICAL_SECURITY_VIOLATION
                || code == HTTP_PROXY_AUTH
    }
}