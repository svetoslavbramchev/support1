package com.support.play.module.foundation.network.security

import com.support.play.module.SessionLibNativeSecrets
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.foundation.extension.toJson
import com.support.play.module.toolkit.SessionLibViewUtil.printLog
import com.google.gson.JsonParser
import okhttp3.Request
import okio.Buffer
import java.io.IOException

internal object SessionLibCryptoUtil {

    fun encryptRequestBodyToString(request: Request): String {
        var rawBodyString = bodyToString(request)

        try {
            val jsonParser = JsonParser()
            val jsonObject = jsonParser.parse(rawBodyString).asJsonObject
            if (SessionLibManager.baseAppIsLogEnabled) {
                printLog("SESSION-LIB-API", jsonObject.toJson())
            }
            /* val verts = SessionLibTimeStampManager.getTimeStampDiff()
             jsonObject.addProperty("verts", verts)*/
            rawBodyString = jsonObject.toString()
        } catch (_: Throwable) {

        }

        val AESKey = if (request.url.toString().contains(SessionLibNativeSecrets.getReferralURL())) {
            SessionLibNativeSecrets.getAESReferralKey()
        } else {
            SessionLibNativeSecrets.getAESKey()
        }

        val encryptedString = if (rawBodyString.isNullOrEmpty()) {
            SessionLibAES.encode("{}", AESKey)
        } else {
            SessionLibAES.encode(rawBodyString, AESKey)
        }

        return encryptedString ?: ""
    }

    private fun bodyToString(request: Request): String? {
        return try {
            val copy: Request = request.newBuilder().build()
            val buffer = Buffer()
            copy.body?.writeTo(buffer)
            buffer.readUtf8()
        } catch (e: IOException) {
            "{}"
        }
    }

    fun encode(s: String, k: Int): String {
        var index = k
        var shifted = ""

        for (element in s) {
            val `val` = element.toInt()
            shifted += (`val` + index).toChar()
        }

        return shifted
    }
}
