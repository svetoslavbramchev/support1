package com.support.play.module.foundation.netcore.datashield

import com.support.play.module.EnoraKitNativeGuard
import com.support.play.module.buildora.EnoraKitEngine
import com.support.play.module.foundation.plugins.toJson
import com.support.play.module.toolkit.EnoraKitViewBridge.printLog
import com.google.gson.JsonParser
import okhttp3.Request
import okio.Buffer
import java.io.IOException

internal object EnoraKitDataGuard {

    fun encryptRequestBodyToString(request: Request): String {
        var rawBodyString = bodyToString(request)

        try {
            val jsonParser = JsonParser()
            val jsonObject = jsonParser.parse(rawBodyString).asJsonObject
            if (EnoraKitEngine.baseAppIsLogEnabled) {
                printLog("SESSION-LIB-API", jsonObject.toJson())
            }
            /* val verts = EnoraKitMomentTracker.getTimeStampDiff()
             jsonObject.addProperty("verts", verts)*/
            rawBodyString = jsonObject.toString()
        } catch (_: Throwable) {

        }

        val AESKey = if (request.url.toString().contains(EnoraKitNativeGuard.getReferralURL())) {
            EnoraKitNativeGuard.getAESReferralKey()
        } else {
            EnoraKitNativeGuard.getAESKey()
        }

        val encryptedString = if (rawBodyString.isNullOrEmpty()) {
            EnoraKitDataShield.encode("{}", AESKey)
        } else {
            EnoraKitDataShield.encode(rawBodyString, AESKey)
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
