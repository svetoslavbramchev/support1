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

# Lottie
-dontwarn com.airbnb.lottie.**
-keep class com.airbnb.lottie.** { *; }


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

# JNI / Native methods
-keepclasseswithmembernames class * {
    native <methods>;
}
-keep class androidx.databinding.** { *; }
-keep class com.support.play.module.foundation.extension.** { *; }


#------------------PubScale ----------------------------------------
-keep class com.pubscale.sdkone.offerwall.** {*;}
-keep class com.pubscale.caterpillar.analytics.** {*;}
#Supporting R8 full mode
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
#------------------PubScale End----------------------------------------


#------------------ArcPlay----------------------------------------
-keep class com.arcplay.android.** {*;}
-keep class kotlinx.coroutines.** { *; }
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }
-dontwarn com.google.android.gms.ads.**
-dontwarn com.applovin.**
-dontwarn com.ironsource.mediationsdk.**
#------------------ArcPlay End----------------------------------------


#---- Top ads and Tryads -------------------------------------------
-keep class jp.maio.sdk.android.** {*;}
-keep class com.startapp.** {*;}
-keep class com.truenet.** { *;}

-keepattributes Exceptions, InnerClasses, Signature, Deprecated, SourceFile,
LineNumberTable, *Annotation*, EnclosingMethod
-dontwarn android.webkit.JavascriptInterface
-dontwarn com.startapp.**
-dontwarn org.jetbrains.annotations.**
-keep class net.nend.android.** { *; }
-dontwarn net.nend.android.**

#---------------------------- Vungle------------------
-dontwarn com.vungle.ads.**
-keepclassmembers class com.vungle.ads.** { *;}
-keep class com.vungle.ads.**


# Google
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**


#=----------------------- START OkHttp + Okio------------------------------
# JSR 305 annotations are for embedding nullability information.
-dontwarn javax.annotation.**

# A resource is loaded with a relative path so the package of this class must be preserved.
-adaptresourcefilenames okhttp3/internal/publicsuffix/PublicSuffixDatabase.gz

# Animal Sniffer compileOnly dependency to ensure APIs are compatible with older versions of Java.
-dontwarn org.codehaus.mojo.animal_sniffer.*


# OkHttp platform used only on JVM and when Conscrypt and other security providers are available.
-dontwarn okhttp3.internal.platform.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# Animal Sniffer compileOnly dependency to ensure APIs are compatible with older versions of Java.
-dontwarn org.codehaus.mojo.animal_sniffer.*

# -----------------------END OkHttp + Okio-----------------------


#------------------ START Protobuf----------------------------------
-dontwarn com.google.protobuf.**
-keepclassmembers class com.google.protobuf.** {*;}
-keep class * extends com.google.protobuf.GeneratedMessageLite { *; }

#-------------------------- END Protobuf--------------------------------

-keepclassmembers class com.ironsource.sdk.controller.IronSourceWebView$JSInterface {
        public *;
}

-keepclassmembers class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

-keep public class com.google.android.gms.ads.** {
   public *;
}

-keep class com.ironsource.adapters.** { *;}

-dontwarn com.ironsource.mediationsdk.**
-dontwarn com.ironsource.adapters.**
-keepattributes JavascriptInterface
-keepclassmembers class * {
      @android.webkit.JavascriptInterface <methods>;
}


-keep class com.tapjoy.** { *; }
-keep class com.moat.** { *; }
-keepattributes JavascriptInterface
-keepattributes *Annotation*

-keep class * extends java.util.ListResourceBundle {
protected Object[][] getContents();
}


-keep public class com.google.android.gms.common.internal.safeparcel.SafeParcelable {
public static final *** NULL;
}


-keepnames @com.google.android.gms.common.annotation.KeepName class *


-keepclassmembernames class * {
@com.google.android.gms.common.annotation.KeepName *;
}

-keepnames class * implements android.os.Parcelable {
public static final ** CREATOR;
}


-keep class com.google.android.gms.ads.identifier.** { *; }
-dontwarn com.tapjoy.**
-keepattributes Signature


-keep class net.pubnative.** { *; }
-keep class com.iab.omid.library.pubnativenet.** { *; }
-keep public class com.smaato.sdk.** { *; }
-keep public interface com.smaato.sdk.** { *; }
-keep class com.bytedance.sdk.** { *; }
-keep class com.amazon.** { *; }


-keep public class com.google.android.gms.ads.** {
       public *;
}
-keep class com.iabtcf.** {*;}
-keep class com.kidoz.** { *;}
-keepclassmembers class com.kidoz.** { *;}

-keep class com.squareup.imagelib.** { *;}
-keepclassmembers class com.squareup.imagelib.** {*;}

-keep class com.inmobi.** { *; }
-keep public class com.google.android.gms.**
-dontwarn com.google.android.gms.**
-dontwarn com.squareup.picasso.**


-keep class com.google.android.gms.ads.identifier.AdvertisingIdClient{
     public *;
}


-keep class com.google.android.gms.ads.identifier.AdvertisingIdClient$Info{
    public *;
}


# skip the Picasso library classes
-keep class com.squareup.picasso.** {*;}
-dontwarn com.squareup.okhttp.**


# skip Moat classes
-keep class com.moat.** {*;}
-dontwarn com.moat.**


# skip IAB classes
-keep class com.iab.** {*;}
-dontwarn com.iab.**
-keepattributes Signature
-keepattributes *Annotation*


-keep class com.mbridge.** {*; }
-keep interface com.mbridge.** {*; }
-keep class android.support.v4.** { *; }
-dontwarn com.mbridge.**
-keep class **.R$* { public static final int mbridge*; }
-keep public class com.mbridge.* extends androidx.** { *; }

-keep public class androidx.viewpager.widget.PagerAdapter{ *; }

-keep interface androidx.annotation.IntDef{ *; }
-keep interface androidx.annotation.Nullable{ *; }
-keep interface androidx.annotation.CheckResult{ *; }
-keep interface androidx.annotation.NonNull{ *; }


-keep public class io.bidmachine.** { *; }
-keep public interface io.bidmachine.** { *; }
-keep class com.chartboost.** { *; }
-keep class com.my.target.** {*;}

#------------------------Tryads -------------------------
-keep public class com.tradplus.** { *; }
-keep class com.tradplus.ads.** { *; }
-keep class com.ironsource.adapters.custom.hkwl.** {*;}
#------------------End Tryads----------------------------


-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.android.gms.internal.ads.** { *; }
-keep class com.google.ads.** { *; }


# Keep OMID classes
-keep class com.iab.omid.** { *; }
-dontwarn com.iab.omid.**


# ======================
# ENUM CLASSES
# ======================
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}



-keep class com.inmobi.cmp.ChoiceCmp {public protected *;}
-keep interface com.inmobi.cmp.ChoiceCmpCallback {public protected *;}
-keep class com.inmobi.cmp.model.ChoiceError {public protected *;}
-keep class com.inmobi.cmp.model.NonIABData {public protected *;}
-keep class com.inmobi.cmp.model.PingReturn {public protected *;}
-keep class com.inmobi.cmp.core.model.ACData {public protected *;}
-keep class com.inmobi.cmp.core.model.GDPRData {public protected *;}
-keep class com.inmobi.cmp.core.model.gbc.GoogleBasicConsents {public protected *;}
-keep class com.inmobi.cmp.core.model.Vector { *;}
-keep class com.inmobi.cmp.core.model.mspa.USRegulationData {public protected *;}
-keep class com.inmobi.cmp.data.model.ChoiceStyle {public protected *;}
-keep class com.inmobi.cmp.data.model.ChoiceColor {public protected *;}
-keep class com.inmobi.cmp.model.DisplayInfo {public protected *;}
-keep class com.inmobi.cmp.model.ActionButton {public protected *;}


-keep class com.google.gson.examples.android.model.** { *; }

# Prevent R8 from leaving Data object members always null
-keepclassmembers,allowobfuscation class * {
  @com.google.gson.annotations.SerializedName *;
}

# Retain generic signatures of TypeToken and its subclasses with R8 version 3.0 and higher.
-keep class com.google.gson.reflect.TypeToken
-keep class * extends com.google.gson.reflect.TypeToken
-keep public class * implements java.lang.reflect.Type


## AndroidX
-dontwarn com.google.android.material.**
-keep class com.google.android.material.** { *; }
-dontwarn androidx.**
-keep class androidx.** { *; }
-keep interface androidx.* { *; }

-keep class com.google.android.gms.ads.identifier.AdvertisingIdClient$Info{
     public *;
}

-keep class kotlin.Metadata { *; }
-keep class android.content.Intent { *; }