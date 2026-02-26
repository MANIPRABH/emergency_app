# Retrofit 2 rules
-keepattributes Signature, InnerClasses, AnnotationDefault
-keepattributes *Annotation*
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keep interface retrofit2.** { *; }

# OkHttp rules
-keepattributes Signature
-keepattributes *Annotation*
-keep class okhttp3.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**

# GSON rules
-keep class com.google.gson.** { *; }
-keep class com.example.emergencyapp.** { *; }
-keepattributes EnclosingMethod
-keepattributes Signature
-keepattributes *Annotation*