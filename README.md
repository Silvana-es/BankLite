# BankLite

App bancaria de práctica (Kotlin + Jetpack Compose, arquitectura MVVM) para la
actividad AVS.03.07.01 Depuración y Seguridad.

## Qué corrige
- Cierre inesperado al iniciar sesión con caracteres especiales.
- Datos de sesión guardados sin cifrar.

## Seguridad
- Contraseña: PBKDF2WithHmacSHA256, sal aleatoria de 16 bytes y 120,000 iteraciones.
- Sesión: AES-256-GCM con llave en Android Keystore.
- Sin permisos innecesarios, `allowBackup=false` y `FLAG_SECURE`.
- Bloqueo de 30 segundos tras 5 intentos fallidos.

## Usuario de demostración (solo práctica)
- Usuario: `cliente`
- Contraseña: `Ban$k#2026!(*)`

## Cómo ejecutarla
1. Abrir la carpeta en Android Studio y sincronizar Gradle.
2. Ejecutar en un dispositivo o emulador con Android 8.0 (API 26) o superior.
3. Pruebas unitarias: `./gradlew testDebugUnitTest`

## Estructura
- `data/`: modelo, seguridad, almacenamiento y repositorio
- `ui/`: pantallas y ViewModel
- `util/`: validación
- `di/`: dependencias
