package com.support.play.module.foundation.netcore.client

import com.support.play.module.BuildConfig
import com.support.play.module.EnoraKitNativeGuard
import com.support.play.module.buildora.EnoraKitEngine
import com.support.play.module.buildora.EnoraKitEngine.isDeviceEmulator
import com.support.play.module.foundation.netcore.EnoraKitWebEndpoints
import com.support.play.module.foundation.netcore.foundation.EnoraKitCommonWebService
import com.support.play.module.foundation.netcore.datashield.EnoraKitDataShieldInterceptor
import com.support.play.module.presentation.rewardcenter.repository.EnoraKitRewardCenterWebService
import com.support.play.module.toolkit.EnoraKitViewBridge.printLog
import okhttp3.ConnectionSpec
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit

internal object EnoraKitRetroClient {



    private lateinit var retrofitSessionUrl: Retrofit
    private lateinit var retrofitGeneralUrl: Retrofit
    private lateinit var retrofitReferralUrl: Retrofit

    private val requestLogInterceptor: Interceptor
        get() {
            val logging = HttpLoggingInterceptor { }
            logging.setLevel(HttpLoggingInterceptor.Level.BODY.takeIf { EnoraKitEngine.baseAppIsLogEnabled }
                ?: HttpLoggingInterceptor.Level.NONE)
            return logging
        }

    private val headerLogInterceptor: Interceptor
        get() {
            val logging = HttpLoggingInterceptor { message -> printLog("SESSION-LIB-API", message) }
            logging.setLevel(HttpLoggingInterceptor.Level.BODY.takeIf { EnoraKitEngine.baseAppIsLogEnabled }
                ?: HttpLoggingInterceptor.Level.NONE)
            return logging
        }

    private val builder = OkHttpClient.Builder()
        .connectionSpecs(listOf(ConnectionSpec.CLEARTEXT, ConnectionSpec.MODERN_TLS))
        .connectTimeout(80, TimeUnit.SECONDS).writeTimeout(80, TimeUnit.SECONDS)
        .readTimeout(80, TimeUnit.SECONDS)

    private val headerInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
        val lang = EnoraKitEngine.baseAppLanguageName
        request.addHeader("Connection", "close")
        request.addHeader(EnoraKitWebEndpoints.HEADER_CURRENCY, "USD")
        request.addHeader(EnoraKitWebEndpoints.HEADER_LANGUAGE, lang)
        request.addHeader(EnoraKitWebEndpoints.HEADER_SESSION_VERSION_NAME,BuildConfig.LIB_VERSION_NAME)
        request.addHeader(EnoraKitWebEndpoints.HEADER_VERSION,EnoraKitEngine.baseAppVersionName)
        request.addHeader(EnoraKitWebEndpoints.HEADER_VERSION_CODE,EnoraKitEngine.baseAppVersionCode)
        request.addHeader(EnoraKitWebEndpoints.HEADER_PACKAGE_NAME,EnoraKitEngine.baseAppPackageName)
        request.addHeader(EnoraKitWebEndpoints.HEADER_EMULATOR, isDeviceEmulator().toString() )
        chain.proceed(request.build())
    }

    private val forbiddenInterceptor = Interceptor { chain ->
        val request = chain.request()
        val response = chain.proceed(request)
        response
    }

    private val encryptInterceptor by lazy {
        EnoraKitDataShieldInterceptor()
    }

    private val client =
        builder.addNetworkInterceptor(headerLogInterceptor)
            .addInterceptor(requestLogInterceptor)
            .addInterceptor(headerInterceptor)
            .addInterceptor(encryptInterceptor)
            .addInterceptor(forbiddenInterceptor).build()

    private val retrofitInstance: Retrofit
        get() {
            if (EnoraKitRetroClient::retrofitSessionUrl.isInitialized.not()) retrofitSessionUrl =
                Retrofit.Builder().baseUrl(EnoraKitNativeGuard.getServerURL()).client(client)
                    .addConverterFactory(ScalarsConverterFactory.create())
                    .addConverterFactory(GsonConverterFactory.create()).build()
            return retrofitSessionUrl
        }

    private val retrofitGeneralUrlInstance: Retrofit
        get() {
            if (EnoraKitRetroClient::retrofitGeneralUrl.isInitialized.not()) retrofitGeneralUrl =
                Retrofit.Builder().baseUrl(EnoraKitNativeGuard.getGeneralURL()).client(client)
                    .addConverterFactory(ScalarsConverterFactory.create())
                    .addConverterFactory(GsonConverterFactory.create()).build()
            return retrofitGeneralUrl
        }

    private val retrofitReferralUrlInstance: Retrofit
        get() {
            if (EnoraKitRetroClient::retrofitReferralUrl.isInitialized.not()) retrofitReferralUrl =
                Retrofit.Builder().baseUrl(EnoraKitNativeGuard.getReferralURL()).client(client)
                    .addConverterFactory(ScalarsConverterFactory.create())
                    .addConverterFactory(GsonConverterFactory.create()).build()
            return retrofitReferralUrl
        }

    val SESSION_API_SERVICE: EnoraKitCommonWebService =
        retrofitInstance.create(EnoraKitCommonWebService::class.java)

    val GENERAL_API_SERVICE: EnoraKitCommonWebService =
        retrofitGeneralUrlInstance.create(EnoraKitCommonWebService::class.java)

    val REFERRAL_API_SERVICE: EnoraKitRewardCenterWebService =
        retrofitReferralUrlInstance.create(EnoraKitRewardCenterWebService::class.java)

}