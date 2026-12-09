# Preserve SDUI polymorphic contracts, implementations, and kotlinx.serialization serializers
-keepattributes *Annotation*, InnerClasses
-keep class * implements com.govi.androidbedrock.core.sdui.model.SduiNode { *; }
-keep class * implements com.govi.androidbedrock.core.sdui.model.SduiAction { *; }
-keepclasseswithmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}
