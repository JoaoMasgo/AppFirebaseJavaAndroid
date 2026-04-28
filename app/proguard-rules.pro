# =========================================================
# 1) BORRAR LOGS EN RELEASE (no quedan dentro del APK)
# =========================================================
-assumenosideeffects class android.util.Log {
    public static *** v(...);
    public static *** d(...);
    public static *** i(...);
    public static *** w(...);
    public static *** e(...);
}

# =========================================================
# 2) Firebase / Google Play Services (evita warnings)
#    (Con BoM moderno suele andar sin keep extras)
# =========================================================
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# =========================================================
# 3) Firestore annotations (por si usás @PropertyName)
# =========================================================
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <methods>;
}

# =========================================================
# 4) (Opcional) Mantener Activities/Views sin problemas
#    (normalmente no hace falta, pero no molesta)
# =========================================================
-keep class * extends android.app.Activity
-keep class * extends androidx.appcompat.app.AppCompatActivity
-keep class * extends android.view.View { *; }
