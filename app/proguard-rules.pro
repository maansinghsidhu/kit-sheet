# KitSheet ProGuard / R8 Full-Mode Keep Rules

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.kitsheet.**$$serializer { *; }
-keepclassmembers class com.northfield.kitsheet.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.kitsheet.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database & Entities
-keep class * extends androidx.room.RoomDatabase
-keep class com.northfield.kitsheet.data.local.** { <init>(...); }
-keepclassmembers class * extends androidx.room.RoomDatabase {
    void <init>(...);
}

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }

# Firebase Auth, Firestore & AI Logic
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }

# Glance AppWidget
-keep class com.northfield.kitsheet.widget.** { *; }

# CameraX
-keep class androidx.camera.** { *; }
