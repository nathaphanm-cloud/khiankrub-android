# JNA native bridge rules (required by UniFFI Kotlin under R8 full mode)
-dontwarn java.awt.**
-dontwarn javax.swing.**
-dontwarn com.sun.jna.**
-dontwarn sun.misc.**

-keep class com.sun.jna.** { *; }
-keep interface com.sun.jna.** { *; }
-keep class * implements com.sun.jna.Library { *; }
-keep interface * extends com.sun.jna.Library { *; }
-keep class * implements com.sun.jna.Callback { *; }
-keep interface * extends com.sun.jna.Callback { *; }
-keep class * extends com.sun.jna.Structure { *; }
-keepclassmembers class * extends com.sun.jna.Structure {
    public <fields>;
    public <init>(...);
}
-keepclassmembers class * extends com.sun.jna.Structure$ByValue { *; }
-keepclassmembers class * extends com.sun.jna.Structure$ByReference { *; }

# UniFFI generated bindings, FFI structs, callbacks, and exceptions
-keep class uniffi.** { *; }
-keep interface uniffi.** { *; }

# Preserve JNA @FieldOrder, generic signatures, and stack trace line numbers
-keepattributes *Annotation*,EnclosingMethod,Signature,InnerClasses,Exceptions,SourceFile,LineNumberTable

# Keep Android entry point & ViewModel constructors
-keep class app.khiankrub.android.MainActivity { *; }
-keep class * extends androidx.lifecycle.ViewModel {
    public <init>(...);
}
