-keepattributes *Annotation*
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}
-keep,includedescriptorclasses class com.simpwave.app.data.remote.** { *; }
-keep,includedescriptorclasses class com.simpwave.app.model.** { *; }
