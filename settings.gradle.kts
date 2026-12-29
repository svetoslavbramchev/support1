pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
        maven(url = "https://jitpack.io") {
            val authToken: String by settings
            credentials { username = authToken }
        }
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
//        // Local coreBridge AAR (testing only). Remove once it is released on JitPack.
//        exclusiveContent {
//            forRepository { maven { url = rootDir.resolve("local-maven").toURI() } }
//            filter { includeModule("com.github.Givvy-new", "helper-lib") }
//        }
        google()
        mavenCentral()
        maven(url = "https://jitpack.io") {
            val authToken: String by settings
            credentials { username = authToken }
        }

        maven(url = "https://jcenter.bintray.com")
        maven(url = "https://artifactory.appodeal.com/appodeal")
        maven(url = "https://artifacts.applovin.com/android")
        maven(url = "https://android-sdk.is.com/")
        maven(url = "https://dl-maven-android.mintegral.com/repository/mbridge_android_sdk_oversea")
        maven(url = "https://mvnrepository.com/artifact/com.inmobi.monetization/inmobi-ads")
        maven(url = "https://hyprmx.jfrog.io/artifactory/hyprmx")
        maven(url = "https://artifact.bytedance.com/repository/pangle")
        maven(url = "https://maven.google.com/")
        maven(url = "https://artifactory.bidmachine.io/bidmachine")
        maven(url = "https://cboost.jfrog.io/artifactory/chartboost-ads/")


        maven(url = "https://imobile-maio.github.io/maven")
        maven(url = "https://dl.appnext.com/")
        maven(url = "https://developer.huawei.com/repo/")
        maven(url = "https://aa-sdk.s3-eu-west-1.amazonaws.com/android_repo")
        maven(url = "https://cboost.jfrog.io/artifactory/chartboost-mediation")
        maven(url = "https://bitbucket.org/sdkcenter/sdkcenter/raw/release")
        maven(url = "https://ysonetwork.s3.eu-west-3.amazonaws.com/sdk/android")
        maven(url = "https://jfrog.anythinktech.com/artifactory/overseas_sdk")
        maven(url = "https://jfrog.anythinktech.com/artifactory/debugger")
        maven(url = "https://us-central1-maven.pkg.dev/mobile-sdk-fd2e4/adservr-maven")
        maven(url = "https://dl.geemee.ai/geemee/")
        maven(url = "https://verve.jfrog.io/artifactory/verve-gradle-release")
        maven(url = "https://maven.ogury.co")
    }
}

rootProject.name = "PlayLib"
include(":app")
include(":PlayModule")
