# Glassboard release hardening rules (R8 full mode with AGP 9).
# Keep only what Android / the framework instantiates by name; obfuscate and repackage everything else.

# Entry points created by the framework from AndroidManifest.xml / XML.
-keep class com.aaryaninvincible.glassboard.GlassboardApp { *; }
-keep class com.aaryaninvincible.glassboard.MainActivity { *; }
-keep class com.aaryaninvincible.glassboard.ime.GlassboardImeService { *; }
-keepclassmembers class * extends android.app.Application { <init>(); }
-keepclassmembers class * extends android.app.Activity { <init>(); }
-keepclassmembers class * extends android.inputmethodservice.InputMethodService { <init>(); }

# Enum valueOf / values are called reflectively by the Kotlin compiler and Compose runtime.
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Attributes needed by Compose runtime / Parcelable / saved state.
-keepattributes InnerClasses,EnclosingMethod,Signature,*Annotation*
-renamesourcefileattribute SourceFile

# Aggressive shrinking + obfuscation of app code; strip debug/verbose log calls from release.
-repackageclasses ''
-allowaccessmodification
-optimizationpasses 5
-dontusemixedcaseclassnames
-assumenosideeffects class android.util.Log {
    public static *** v(...);
    public static *** d(...);
}

# Compose / lifecycle / coroutines ship their own consumer rules; silence optional debug-only refs.
-dontwarn kotlinx.coroutines.debug.**
-dontwarn org.jetbrains.annotations.**
