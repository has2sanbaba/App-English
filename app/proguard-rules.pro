# Keep Kotlinx Serialization models & generated serializers (Curriculum + Network DTOs)
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keep,includedescriptorclasses class app.zabanino.kids.data.model.** { *; }
-keep,includedescriptorclasses class app.zabanino.kids.core.network.** { *; }

-keepclassmembers class app.zabanino.kids.data.model.** {
    *** Companion;
}
-keepclassmembers class app.zabanino.kids.core.network.** {
    *** Companion;
}
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}
-keepclasseswithmembers class app.zabanino.kids.data.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclasseswithmembers class app.zabanino.kids.core.network.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database & Entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Strip verbose Log.d / Log.v in release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
