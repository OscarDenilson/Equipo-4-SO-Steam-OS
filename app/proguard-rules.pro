# Reglas de optimización y ofuscación de ProGuard / R8
# Para más detalles consulta: https://developer.android.com/studio/build/shrink-code

# Mantén los componentes requeridos por Android
-keepattributes *Annotation*
-keepclassmembers class * {
    @org.jetbrains.annotations.* <fields>;
    @org.jetbrains.annotations.* <methods>;
}
