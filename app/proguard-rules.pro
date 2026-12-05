# SpeakReady R8 / ProGuard Configuration
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Kotlinx Serialization (Navigation routes, AI JSON, Roleplay models)
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.example.models.**$$serializer { *; }
-keep,includedescriptorclasses class com.example.navigation.**$$serializer { *; }
-keepclassmembers class com.example.models.** { *** Companion; }
-keepclassmembers class com.example.navigation.** { *** Companion; }

# Room Database Entities & DAOs
-keep class com.example.database.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }

# ViewModel & Lifecycle
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# Google Mobile Ads Next-Gen SDK & UMP
-keep class com.google.android.libraries.ads.mobile.sdk.** { *; }
-keep class com.google.android.ump.** { *; }
-dontwarn com.google.android.libraries.ads.mobile.sdk.**

# Firebase AI Logic & App Check
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.appcheck.** { *; }

# Google ML Kit (On-device Translation, Language ID, Digital Ink)
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.gms.**

