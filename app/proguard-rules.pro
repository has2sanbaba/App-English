# Tight R8 keep rules for PetalSpeak Kids (per Android r8-analyzer skill)
# Keep kotlinx.serialization generated serializers for content models
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class app.petalspeak.kids.data.model.** {
    *** Companion;
}
-keepclasseswithmembers class app.petalspeak.kids.data.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Remove verbose debug logs in Release builds
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
    public static int i(...);
}
