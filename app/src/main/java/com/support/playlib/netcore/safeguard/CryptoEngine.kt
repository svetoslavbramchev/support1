package com.support.playlib.netcore.safeguard

import android.util.Log
import com.support.playlib.toolkit.toJson
import com.google.gson.JsonParser
import okhttp3.Request
import okio.Buffer
import java.io.IOException

object CryptoEngine {

    fun encryptRequestBodyToString(request: Request): String {
        var rawBodyString = bodyToString(request)

        try {
            val jsonParser = JsonParser()
            val jsonObject = jsonParser.parse(rawBodyString).asJsonObject
            Log.e("API Param", jsonObject.toJson())
            val verts = TimeProvider.getTimeStampDiff()
            jsonObject.addProperty("verts", verts)
            rawBodyString = jsonObject.toString()
        } catch (_: Throwable) {

        }

        val encryptedString = if (rawBodyString.isNullOrEmpty()) {
            AESCipher.encode("{}", "xdrCFTKey"/*"appWorldKey"*/)
        } else {
            AESCipher.encode(rawBodyString, "xdrCFTKey"/*"appWorldKey"*/)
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
