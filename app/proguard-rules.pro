# Smart Home Manager Production ProGuard / R8 Rules
-keepattributes Signature
-keepattributes *Annotation*

# Domain & Room Models
-keep class com.smarthomemanager.app.domain.model.** { *; }
-keep class com.smarthomemanager.app.data.local.entity.** { *; }

# MPAndroidChart
-keep class com.github.mikephil.charting.** { *; }

# Glide
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule { <init>(...); }

# Strip verbose debug logs in release builds
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
    public static int i(...);
}
