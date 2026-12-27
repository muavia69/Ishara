# Keep Ishara services, receivers, and data models
-keep class com.ishara.app.service.** { *; }
-keep class com.ishara.app.data.** { *; }

# Keep MediaSessionCompat / VolumeProviderCompat reflection hooks
-keep class android.support.v4.media.** { *; }
-keep class androidx.media.** { *; }

# Keep DataStore Preferences protobuf classes
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}
-dontwarn androidx.datastore.preferences.protobuf.**
-dontwarn javax.annotation.**
