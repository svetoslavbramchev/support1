plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.parcelize)
    alias(libs.plugins.fyber.fairbid.sdk)
}

val libVersionName: String = "1.0.0"

android {
    namespace = "com.support.play.module"
    compileSdk = 36

    defaultConfig {
        minSdk = 24
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")

        buildConfigField("String", "LIB_VERSION_NAME", "\"$libVersionName\"")

        buildConfigField(
            "String",
            "SERVER_URL",
            "\"https://session-lib-backend-abad56400496.herokuapp.com/\""
        )
        buildConfigField(
            "String",
            "GENERAL_SERVER_URL",
            "\"https://givvy-general-config.herokuapp.com/\""
        )
        buildConfigField(
            "String",
            "REFERRAL_SERVER_URL",
            "\"https://givvy-general-referrals.herokuapp.com\""
        )
        buildConfigField("String", "AES_KEY", "\"xdrCFTKey\"")
        buildConfigField("String", "AES_REFERRAL_KEY", "\"weTrustInNDK\"")
    }

    buildTypes {
        getByName("debug") {
            isMinifyEnabled = false
        }
        create("staging") {
            isMinifyEnabled = false
        }
        getByName("release") {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        dataBinding = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = JavaVersion.VERSION_17.toString()
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.fragment)

    implementation(libs.gson)
    implementation(libs.retrofit)
    implementation(libs.retrofit.scalar)
    implementation(libs.gson.convertor)
    implementation(libs.logging.interceptor)

    implementation(libs.sdp.dimens)
    implementation(libs.ssp.dimens)

    implementation(libs.lottie)
    implementation(libs.glide)

    implementation(libs.applovin.sdk)
    implementation(libs.revenue.lib)
    implementation(libs.anythink.core)
    implementation(libs.ad.player.lite)

    implementation(libs.facebook.sdk)
    implementation(libs.facebook.audience.sdk)
    implementation(libs.facebook.infer.annotation)

    implementation(libs.lifecycle.livedata)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.lifecycle.service)

    implementation(libs.inmobi.ads.kotlin)
    implementation(libs.inmobicmp)
    implementation(libs.iabgpp.encoder)
    implementation(libs.androidx.paging.runtime.ktx)
}