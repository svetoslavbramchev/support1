import com.android.build.gradle.internal.api.BaseVariantOutputImpl
import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.parcelize)
    alias(libs.plugins.fyber.fairbid.sdk)
    alias(libs.plugins.navigation.safeargs)
}

// Load keystore
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties()
keystoreProperties.load(FileInputStream(keystorePropertiesFile))

android {
    namespace = "com.support.playlib"
    compileSdk = 36
    signingConfigs {
        create("release") {
            storeFile = file(keystoreProperties["storeFile"] as String)
            storePassword = keystoreProperties["storePassword"] as String
            keyAlias = keystoreProperties["keyAlias"] as String
            keyPassword = keystoreProperties["keyPassword"] as String
        }
    }

    defaultConfig {
        /*applicationId = "com.app.development.panda.empire"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String","APP_PREFIX","\"pandaEmpire\"")
        buildConfigField("String","SERVER_URL","\"https://panda-empire-app-355a67148646.herokuapp.com/\"")*/

    /*    applicationId = "com.app.throne.gold.rush.quest"
        minSdk = 24
        targetSdk = 35
        versionCode = 2
        versionName = "1.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String","APP_PREFIX","\"goldRush\"")
        buildConfigField("String","SERVER_URL","\"https://gold-rush-app-31aa3a41ae83.herokuapp.com/\"")
*/
       /* applicationId = "com.app.midnight.vampires.adventure"
        minSdk = 24
        targetSdk = 35
        versionCode = 3
        versionName = "1.2"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String","APP_PREFIX","\"midnightVampires\"")
        buildConfigField("String","SERVER_URL","\"https://midnight-vampires-app-218da9a04fb9.herokuapp.com/\"")*/
       /* applicationId = "com.app.development.treasure.hunt"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String","APP_PREFIX","\"treasureHunt\"")
        buildConfigField("String","SERVER_URL","\"https://treasure-hunt-app-65ef0e5ceb91.herokuapp.com/\"")*/

        /*applicationId = "com.app.development.vault.heist"
        minSdk = 24
        targetSdk = 36
        versionCode = 2
        versionName = "1.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String","APP_PREFIX","\"vaultHeist\"")
        buildConfigField("String","SERVER_URL","\"https://vault-heist-app-e91f05f8c17e.herokuapp.com/\"")*/

        //applicationId = "com.app.desperado.adventure"
       /* applicationId = "com.app.development.desperado"
        minSdk = 24
        targetSdk = 36
        versionCode = 3
        versionName = "1.2"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String","APP_PREFIX","\"desperado\"")
        buildConfigField("String","SERVER_URL","\"https://desperado-app-c23f1170a8ee.herokuapp.com/\"")*/

        /*applicationId = "com.your.fantastic.pet"*/
        /*minSdk = 24*/
        /*targetSdk = 36*/
        /*versionCode = 47*/
        /*versionName = "5.4"*/
        /*testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"*/
        /*buildConfigField("String","APP_PREFIX","\"yourFantasticPet\"")*/
        /*buildConfigField("String","SERVER_URL","\"https://your-fantastic-pet-8b6761eb4738.herokuapp.com/\"")*/

        /*applicationId = "com.app.development.wild.aviator.adventure"
        minSdk = 24
        targetSdk = 36
        versionCode = 2
        versionName = "1.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String","APP_PREFIX","\"wildAviator\"")
        buildConfigField("String","SERVER_URL","\"https://wild-aviator-app-69a33e916e78.herokuapp.com/\"")*/

        applicationId = "com.app.burger.legend.adventure"
        minSdk = 24
        targetSdk = 36
        versionCode = 2
        versionName = "1.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String","APP_PREFIX","\"burgerLegendNew\"")
        buildConfigField("String","SERVER_URL","\"https://burger-legend-new-app-557f4e1a4f2c.herokuapp.com/\"")
    }

    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("debug")
            manifestPlaceholders["enableCrashReporting"] = false
        }
        create("staging") {
            signingConfig = signingConfigs.getByName("release")
            isDebuggable = true
            isMinifyEnabled = false
        }
        getByName("release") {
            signingConfig = signingConfigs.getByName("release")
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android.txt"), "proguard-rules.pro")
        }
        applicationVariants.all {
            val variant = this
            variant.outputs.map { it as BaseVariantOutputImpl }.forEach { output ->
                val outputFileName =
                    "Play Lib-${variant.name}-v${variant.versionName}-rc0.apk"
                output.outputFileName = outputFileName
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = JavaVersion.VERSION_17.toString()
    }

    buildFeatures {
        viewBinding = true
        dataBinding = true
        buildConfig = true
    }
}

dependencies {
    implementation(project(path = ":PlayModule"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    implementation(libs.gson)
    implementation(libs.retrofit)
    implementation(libs.retrofit.scalar)
    implementation(libs.gson.convertor)
    implementation(libs.logging.interceptor)

    implementation(libs.lottie)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}