# Compilar JARVIS 17.24
No contiene APK. Se requiere JDK 17, Gradle 8.9, Android SDK 35 y acceso a repositorios de dependencias.
En Android Studio: abrir esta carpeta como proyecto, sincronizar Gradle, Build > Build APK(s).
Alternativa: subir el contenido de esta carpeta a un repositorio privado de GitHub, activar Actions y ejecutar Android build. Descargar jarvis-debug del resultado exitoso.
En terminal con herramientas instaladas: `bash test-core.sh && gradle :app:assembleDebug`.
APK esperado: app/build/outputs/apk/debug/app-debug.apk.
Pruebas en teléfono: iniciar, conversar, copiar, cancelar, permiso de micrófono, notificaciones autorizadas, memoria, modo privado y configuración de proveedor gratuito. No introducir datos privados durante pruebas remotas.
