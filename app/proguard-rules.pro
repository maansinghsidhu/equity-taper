# EquityTaper R8 Full-Mode Keep Rules

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.equitytaper.**$$serializer { *; }
-keepclassmembers class com.northfield.equitytaper.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.equitytaper.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.api.**

# Firebase AI Logic & Firestore
-keepattributes Signature
-keepclassmembers class com.google.firebase.ai.** { *; }
-dontwarn com.google.firebase.ai.**

# Jetpack Glance AppWidget
-keep class androidx.glance.** { *; }
-keep class com.northfield.equitytaper.widget.** { *; }
