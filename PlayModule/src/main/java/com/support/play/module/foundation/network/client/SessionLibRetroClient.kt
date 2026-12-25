package com.support.play.module.foundation.network.client

import com.support.play.module.BuildConfig
import com.support.play.module.SessionLibNativeSecrets
import com.support.play.module.buildora.SessionLibManager
import com.support.play.module.foundation.network.SessionLibApiEndpoints
import com.support.play.module.foundation.network.domain.SessionLibGeneralApiService
import com.support.play.module.foundation.network.security.SessionLibEncryptionInterceptor
import com.support.play.module.presentation.giveaway.repository.SessionLibGiveAwayApiService
import com.support.play.module.toolkit.SessionLibViewUtil.printLog
import com.monetizationlib.data.SystemUtils
import okhttp3.ConnectionSpec
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit

internal object SessionLibRetroClient {



    private lateinit var retrofitSessionUrl: Retrofit
    private lateinit var retrofitGeneralUrl: Retrofit
    private lateinit var retrofitReferralUrl: Retrofit

    private val requestLogInterceptor: Interceptor
        get() {
            val logging = HttpLoggingInterceptor { }
            logging.setLevel(HttpLoggingInterceptor.Level.BODY.takeIf { SessionLibManager.baseAppIsLogEnabled }
                ?: HttpLoggingInterceptor.Level.NONE)
            return logging
        }

    private val headerLogInterceptor: Interceptor
        get() {
            val logging = HttpLoggingInterceptor { message -> printLog("SESSION-LIB-API", message) }
            logging.setLevel(HttpLoggingInterceptor.Level.BODY.takeIf { SessionLibManager.baseAppIsLogEnabled }
                ?: HttpLoggingInterceptor.Level.NONE)
            return logging
        }

    private val builder = OkHttpClient.Builder()
        .connectionSpecs(listOf(ConnectionSpec.CLEARTEXT, ConnectionSpec.MODERN_TLS))
        .connectTimeout(80, TimeUnit.SECONDS).writeTimeout(80, TimeUnit.SECONDS)
        .readTimeout(80, TimeUnit.SECONDS)

    private val headerInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
        val lang = SessionLibManager.baseAppLanguageName
        request.addHeader("Connection", "close")
        request.addHeader(SessionLibApiEndpoints.HEADER_CURRENCY, "USD")
        request.addHeader(SessionLibApiEndpoints.HEADER_LANGUAGE, lang)
        request.addHeader(SessionLibApiEndpoints.HEADER_SESSION_VERSION_NAME,BuildConfig.LIB_VERSION_NAME)
        request.addHeader(SessionLibApiEndpoints.HEADER_VERSION,SessionLibManager.baseAppVersionName)
        request.addHeader(SessionLibApiEndpoints.HEADER_VERSION_CODE,SessionLibManager.baseAppVersionCode)
        request.addHeader(SessionLibApiEndpoints.HEADER_PACKAGE_NAME,SessionLibManager.baseAppPackageName)
        request.addHeader(SessionLibApiEndpoints.HEADER_EMULATOR, SystemUtils.isDeviceEmulator().toString() )
        chain.proceed(request.build())
    }

    private val forbiddenInterceptor = Interceptor { chain ->
        val request = chain.request()
        val response = chain.proceed(request)
        response
    }

    private val encryptInterceptor by lazy {
        SessionLibEncryptionInterceptor()
    }

    private val client =
        builder.addNetworkInterceptor(headerLogInterceptor)
            .addInterceptor(requestLogInterceptor)
            .addInterceptor(headerInterceptor)
            .addInterceptor(encryptInterceptor)
            .addInterceptor(forbiddenInterceptor).build()

    private val retrofitInstance: Retrofit
        get() {
            if (SessionLibRetroClient::retrofitSessionUrl.isInitialized.not()) retrofitSessionUrl =
                Retrofit.Builder().baseUrl(SessionLibNativeSecrets.getServerURL()).client(client)
                    .addConverterFactory(ScalarsConverterFactory.create())
                    .addConverterFactory(GsonConverterFactory.create()).build()
            return retrofitSessionUrl
        }

    private val retrofitGeneralUrlInstance: Retrofit
        get() {
            if (SessionLibRetroClient::retrofitGeneralUrl.isInitialized.not()) retrofitGeneralUrl =
                Retrofit.Builder().baseUrl(SessionLibNativeSecrets.getGeneralURL()).client(client)
                    .addConverterFactory(ScalarsConverterFactory.create())
                    .addConverterFactory(GsonConverterFactory.create()).build()
            return retrofitGeneralUrl
        }

    private val retrofitReferralUrlInstance: Retrofit
        get() {
            if (SessionLibRetroClient::retrofitReferralUrl.isInitialized.not()) retrofitReferralUrl =
                Retrofit.Builder().baseUrl(SessionLibNativeSecrets.getReferralURL()).client(client)
                    .addConverterFactory(ScalarsConverterFactory.create())
                    .addConverterFactory(GsonConverterFactory.create()).build()
            return retrofitReferralUrl
        }

    val SESSION_API_SERVICE: SessionLibGeneralApiService =
        retrofitInstance.create(SessionLibGeneralApiService::class.java)

    val GENERAL_API_SERVICE: SessionLibGeneralApiService =
        retrofitGeneralUrlInstance.create(SessionLibGeneralApiService::class.java)

    val REFERRAL_API_SERVICE: SessionLibGiveAwayApiService =
        retrofitReferralUrlInstance.create(SessionLibGiveAwayApiService::class.java)

}