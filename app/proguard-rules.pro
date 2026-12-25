# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# ======================
# BASIC CONFIGURATION
# ======================
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-allowaccessmodification
-optimizations !code/simplification/arithmetic
-repackageclasses 'abcde.known.unknown.who'

# ======================
# GSON SUPPORT
# ======================
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer
-keep class * extends com.google.gson.TypeAdapter
-keep,allowobfuscation,allowshrinking class com.google.gson.reflect.TypeToken
-keep,allowobfuscation,allowshrinking class * extends com.google.gson.reflect.TypeToken
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keepattributes Signature, *Annotation*, EnclosingMethod

# ======================
# RETROFIT SUPPORT
# ======================
-dontnote retrofit2.Platform
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations, Exceptions

# ======================
# ANDROID + KOTLIN COROUTINES
# ======================
-dontwarn kotlinx.coroutines.debug.**
-keep class kotlinx.coroutines.** { *; }
-keepclassmembernames class kotlinx.** { volatile <fields>; }

# For lifecycle observers and Jetpack libraries
-keep class * implements androidx.lifecycle.GeneratedAdapter { <init>(...); }
-keepclassmembers class ** { @androidx.lifecycle.OnLifecycleEvent *; }
-keep class androidx.lifecycle.ReportFragment$LifecycleCallbacks { *; }

# Datastore
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite { <fields>; }

# Compose & ViewModel
-keep class androidx.startup.AppInitializer
-keep class * extends androidx.startup.Initializer { <init>(); }
-keepnames class * extends androidx.startup.Initializer

# ======================
# FIREBASE + PLAY SERVICES
# ======================
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**

# Firebase Analytics & Auth
-keepnames @com.google.android.gms.common.annotation.KeepName class *
-keepclassmembernames class * {
    @com.google.android.gms.common.annotation.KeepName *;
}
-keepnames class * implements android.os.Parcelable {
    public static final ** CREATOR;
}
-keepnames class * extends java.io.Serializable

# ======================
# OKHTTP3 + OKIO
# ======================
-dontwarn com.squareup.okhttp3.**
-keep class com.squareup.okhttp3.** { *; }
-dontwarn okio.**

# ======================
# JAVASCRIPT INTERFACE
# ======================
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# ======================
# LOGGING REMOVAL
# ======================
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
    public static *** w(...);
    public static *** e(...);
}

# ======================
# IMAGE / MEDIA LIBS
# ======================
# Glide
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule { <init>(...); }
-keep class com.bumptech.glide.load.data.ParcelFileDescriptorRewinder$InternalRewinder { *** rewind(); }
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
  **[] $VALUES;
  public *;
}

# Lottie
-dontwarn com.airbnb.lottie.**
-keep class com.airbnb.lottie.** { *; }

# MPAndroidChart
-keep class com.github.mikephil.charting.** { *; }

# ======================
# THIRD-PARTY SDKs
# ======================
# Facebook
-keepnames class com.facebook.FacebookActivity
-keepnames class com.facebook.CustomTabActivity
-keep class com.facebook.login.Login

# Google Sign-In
-keep class com.google.googlesignin.** { *; }

# Ad SDKs (Adjust, Tapjoy, Moat, MBridge, Pangle, etc.)
-keep class com.adjust.sdk.** { *; }
-keep class com.tapjoy.** { *; }
-keep class com.moat.** { *; }
-keep class com.mbridge.** { *; }
-keep class com.bytedance.sdk.** { *; }
-keep class com.pgl.sys.ces.* { *; }

# Pollfish
-keep class com.pollfish.** { *; }

# Ayet
-keep class com.ayetstudios.publishersdk.** { *; }

# TheoremReach
-keep class theoremreach.com.** { *; }

# TapResearch
-keep class com.tapr.** { *; }

# RapidoReach
-keep class rapidoreach.com.** { *; }

# Adscend
-keep class com.adscendmedia.sdk.** { *; }

# Others
-keep class org.jsoup.** { *; }
-keep class org.sqlite.** { *; }

# ======================
# OTHER WARNINGS TO SUPPRESS
# ======================
-dontwarn javax.management.**
-dontwarn org.apache.**
-dontwarn org.slf4j.**
-dontwarn sun.misc.**
-dontwarn java.beans.**
-dontwarn java.lang.management.**
-dontwarn okhttp3.internal.platform.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn kotlin.reflect.**


-keep class com.github.saiakhil90.** { *; }

# JNI / Native methods
-keepclasseswithmembernames class * {
    native <methods>;
}
