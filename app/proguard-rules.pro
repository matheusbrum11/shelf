-keepattributes *Annotation*, InnerClasses, Signature, Exceptions
-keep,includedescriptorclasses class com.mns.shelf.**$$serializer { *; }
-keepclassmembers class com.mns.shelf.** {
    *** Companion;
}
-keepclasseswithmembers class com.mns.shelf.** {
    kotlinx.serialization.KSerializer serializer(...);
}
