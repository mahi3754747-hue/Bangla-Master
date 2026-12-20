# Preserve Firestore data models and Kotlin metadata used by reflection
-keep class com.example.data.** { *; }
-keepclassmembers class com.example.data.** {
    public <init>();
    *;
}
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
    @com.google.firebase.firestore.PropertyName *;
    @com.google.firebase.firestore.DocumentId *;
    @com.google.firebase.firestore.ServerTimestamp *;
}
-keepattributes Signature,RuntimeVisibleAnnotations,AnnotationDefault,InnerClasses,EnclosingMethod

# Preserve Firebase & Credential Manager reflection entry points
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**
-keep class androidx.credentials.** { *; }
-dontwarn androidx.credentials.**
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn com.google.android.libraries.identity.googleid.**
-keep class com.google.android.recaptcha.** { *; }
-dontwarn com.google.android.recaptcha.**
-keep class io.grpc.** { *; }
-dontwarn io.grpc.**
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.Metadata
-keep class androidx.datastore.** { *; }
-dontwarn androidx.datastore.**
-keep class com.google.protobuf.** { *; }
-dontwarn com.google.protobuf.**
-keep class * implements com.google.firebase.components.ComponentRegistrar { *; }
-dontwarn java.lang.instrument.**
-dontwarn javax.annotation.**

# Preserve NotificationListenerService entry point
-keep class com.example.service.** { *; }
