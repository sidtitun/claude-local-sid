# Anthropic SDK + Jackson rely on reflection for JSON (de)serialization
-keep class com.anthropic.** { *; }
-keep class com.fasterxml.jackson.** { *; }
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-dontwarn java.beans.**
-dontwarn org.w3c.dom.bootstrap.**
