# Regras R8 / ProGuard - ControlerGameAndroid
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

# Preserva modelos serializáveis com kotlinx.serialization
-keepclassmembers class br.com.lleonardo553.controlergameandroid.data.model.** {
    *** Companion;
}
-keepclasseswithmembers class br.com.lleonardo553.controlergameandroid.data.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Preserva serviço de acessibilidade
-keep class br.com.lleonardo553.controlergameandroid.service.GamepadAdapterAccessibilityService { *; }
