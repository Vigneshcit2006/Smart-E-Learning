# Firebase / Firestore model classes
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.l2m.elearning.data.model.** { *; }
-keep class com.l2m.elearning.data.remote.dto.** { *; }

# Gson
-keepclassmembers,allowobfuscation class * {
  @com.google.gson.annotations.SerializedName <fields>;
}

# Retrofit
-keepattributes Exceptions
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }

# Media3 / ExoPlayer
-dontwarn com.google.android.exoplayer2.**
