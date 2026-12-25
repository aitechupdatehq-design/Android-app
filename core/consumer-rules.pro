# kotlinx.serialization: keep generated serializers for the shared feed models.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers @kotlinx.serialization.Serializable class com.aitechupdate.app.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.aitechupdate.app.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}
