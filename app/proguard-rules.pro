# EquityTaper R8 Full-Mode Keep Rules

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses, EnclosingMethod, Signature
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep @kotlinx.serialization.Serializable class com.northfield.equitytaper.** { *; }
-keep,includedescriptorclasses class com.northfield.equitytaper.**$$serializer { *; }
-keepclassmembers class com.northfield.equitytaper.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.equitytaper.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}
-keep class com.northfield.equitytaper.data.local.*_Impl { *; }
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.api.**

# Firebase AI Logic, Firestore & Credential Manager
-keep class com.google.firebase.ai.** { *; }
-keepclassmembers class com.google.firebase.ai.** { *; }
-dontwarn com.google.firebase.ai.**
-dontwarn com.google.firebase.firestore.**
-dontwarn androidx.credentials.**

# Jetpack Glance AppWidget
-keep class androidx.glance.** { *; }
-keep class com.northfield.equitytaper.widget.** { *; }
