package com.support.play.module.foundation.network.security

import com.support.play.module.foundation.network.SessionLibApiEndpoints
import okhttp3.Interceptor
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody
import okhttp3.ResponseBody.Companion.toResponseBody
import org.json.JSONObject
import java.io.IOException

internal class SessionLibEncryptionInterceptor : Interceptor {

    @Throws(IOException::class)
    override fun intercept(chain: Interceptor.Chain): Response {
        var request = chain.request()
        val rawBody = request.body
        var encryptedBody = rawBody.toString()
        val mediaType = "application/json".toMediaTypeOrNull()

        if (request.url.toString().contains(SessionLibApiEndpoints.SEND_YOUTUBE_PLAYBACK_LOGS).not()) {
            try {
                encryptedBody = SessionLibCryptoUtil.encryptRequestBodyToString(request)
                val json = JSONObject()
                json.put("verificationCode", encryptedBody)
                encryptedBody = "{\n \"verificationCode\":\"$encryptedBody\"\n}"
            } catch (e: Exception) {
                e.printStackTrace()
            }
            val toString = JSONObject(encryptedBody).toString()

            val bodyData = toString.toRequestBody(mediaType)

            //build new request
            request = request.newBuilder()
                .method(request.method, bodyData)
                .headers(request.headers)
                .build()
        }

        val response = chain.proceed(request)

        var responseString = response.body.string()

        if (responseString.contains("randomGenerationId")) {
            val jsonObject = JSONObject(responseString)
            responseString = try {
                SessionLibAES.decrypt(jsonObject.getString("randomGenerationId"),request.url.toString())
            } catch (throwable: Throwable) {
                ""
            }
        } else if (request.url.toString().equals("loginEstablished", ignoreCase = true)) {
            responseString = "{\n" +
                    "“statusCode”: 400,\n" +
                    "“statusDesc”: “missingId”,\n" +
                    "“statusText”: “missingId” ,\n" +
                    "“result”: {\n" +
                    "}\n" +
                    "}"
        }

        val contentType: MediaType? = response.body.contentType()
        val body: ResponseBody = responseString.toResponseBody(contentType)
        return response.newBuilder().body(body).build()
    }
}