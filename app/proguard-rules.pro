# Keep Kotlin Serialization generated serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.dayline.postpole.data.model.**$$serializer { *; }
-keepclassmembers class com.dayline.postpole.data.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.dayline.postpole.data.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
