# Keep reflection & annotation metadata needed for Moshi, Retrofit, Firestore, Room, and Firebase AI Logic
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,AnnotationDefault

# Data models & API interfaces (Moshi KotlinJsonAdapterFactory & Retrofit)
-keep class com.example.data.model.** { *; }
-keep class com.example.data.remote.** { *; }
-keep class com.example.data.repository.** { *; }
-keep class com.example.ui.viewmodel.** { *; }
-keep class com.example.data.local.** { *; }

# Keep @Keep annotated classes (Firebase / AndroidX)
-keepclassmembers class * {
    @androidx.annotation.Keep <fields>;
    @androidx.annotation.Keep <methods>;
}
-keep @androidx.annotation.Keep class * { *; }

# Retrofit & OkHttp
-dontwarn okhttp3.**
-dontwarn retrofit2.**
-dontwarn okio.**
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# Moshi
-keepclassmembers class * {
    @com.squareup.moshi.* <fields>;
    @com.squareup.moshi.* <methods>;
}
-keep @com.squareup.moshi.JsonClass class * { *; }

# Firebase & Google Credential Manager
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-dontwarn androidx.credentials.**
-keep class com.google.firebase.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-keep class androidx.credentials.** { *; }

# Media3 / ExoPlayer
-dontwarn androidx.media3.**
-keep class androidx.media3.** { *; }

# WebView JS bridge & persistent YouTube host
-keep class com.example.ui.components.KorakaYouTubeBridge** { *; }
-keep class com.example.ui.components.KorakaPersistentYouTubeHost* { *; }
-keep class com.example.ui.components.KeepAliveWebView* { *; }
-keep class com.example.ui.components.YouTubePlayerCard* { *; }
-keep class com.example.ui.island.** { *; }
-keepclassmembers class com.example.ui.components.** {
    @android.webkit.JavascriptInterface <methods>;
}
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
