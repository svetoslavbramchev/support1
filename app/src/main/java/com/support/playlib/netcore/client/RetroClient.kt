package com.support.playlib.netcore.client


import android.util.Log
import com.support.playlib.BuildConfig
import com.support.playlib.persistentcache.LocaleHelper
import com.support.playlib.netcore.ApiEndpoints
import com.support.playlib.netcore.domain.GeneralApiService
import com.support.playlib.netcore.security.EncryptionInterceptor
import okhttp3.ConnectionSpec
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit


class RetroClient {
    private lateinit var retrofit: Retrofit
    private val requestLogInterceptor: Interceptor
        get() {
            val logging = HttpLoggingInterceptor { }
            logging.setLevel(HttpLoggingInterceptor.Level.BODY.takeIf { BuildConfig.DEBUG }
                ?: HttpLoggingInterceptor.Level.NONE)
            return logging
        }

    private val headerLogInterceptor: Interceptor
        get() {
            val logging = HttpLoggingInterceptor { message -> Log.e("API", message) }
            logging.setLevel(HttpLoggingInterceptor.Level.BODY.takeIf { BuildConfig.DEBUG }
                ?: HttpLoggingInterceptor.Level.NONE)
            return logging
        }

    private val builder = OkHttpClient.Builder()
        .connectionSpecs(listOf(ConnectionSpec.CLEARTEXT, ConnectionSpec.MODERN_TLS))
        .connectTimeout(80, TimeUnit.SECONDS).writeTimeout(80, TimeUnit.SECONDS)
        .readTimeout(80, TimeUnit.SECONDS)

    private val headerInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
        request.addHeader(ApiEndpoints.HEADER_CURRENCY, "USD")
        request.addHeader(ApiEndpoints.HEADER_CONNECTION, "close")
        request.addHeader(ApiEndpoints.HEADER_VERSION, BuildConfig.VERSION_NAME)
        request.addHeader(ApiEndpoints.HEADER_LANGUAGE, LocaleHelper.getLanguage().name)
        request.addHeader(ApiEndpoints.HEADER_VERSION_CODE, BuildConfig.VERSION_CODE.toString())
        request.addHeader(ApiEndpoints.HEADER_PACKAGE_NAME, BuildConfig.APPLICATION_ID)
        chain.proceed(request.build())
    }

    private val forbiddenInterceptor = Interceptor { chain ->
        val request = chain.request()
        val response = chain.proceed(request)
        response
    }
    private val encryptInterceptor by lazy {
        EncryptionInterceptor()
    }


    private val client = builder.addNetworkInterceptor(headerLogInterceptor)
        .addInterceptor(requestLogInterceptor)
        .addInterceptor(headerInterceptor)
        .addInterceptor(encryptInterceptor)
        .addInterceptor(forbiddenInterceptor).build()


    val retrofitInstance: Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.SERVER_URL).client(client)
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(GsonConverterFactory.create()).build()


    val GENERAL_API_SERVICE: GeneralApiService =
        retrofitInstance.create(GeneralApiService::class.java)

}