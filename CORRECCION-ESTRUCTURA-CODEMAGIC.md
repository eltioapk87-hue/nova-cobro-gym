# NOVA COBRO GYM — corrección de estructura para Codemagic

## Diagnóstico
El repositorio GitHub inspeccionado tenía `settings.gradle.kts` con `include(":app")`, pero su `build.gradle.kts` de la raíz aplicaba directamente `com.android.application` y los archivos Android aparecían en la raíz (por ejemplo, `AndroidManifest.xml` y `MainActivity.kt`). No estaba presente el directorio `app/` que Codemagic esperaba en `/Users/builder/clone/app`.

El ZIP entregado por el usuario sí contiene el módulo Android completo en `app/`, con `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, fuentes Kotlin, recursos y pruebas. Se conservó esa estructura.

## Correcciones incluidas
1. Se conserva el `settings.gradle.kts` que declara `include(":app")`.
2. Se conserva el `build.gradle.kts` raíz como archivo de configuración de plugins (`apply false`), separado del módulo Android.
3. Se conserva íntegro el módulo `app/` del ZIP recibido: Gradle del módulo, manifiesto, código, recursos, imágenes, pruebas y `google-services.json`.
4. Se conserva el paquete `applicationId = "com.aistudio.cobranzas.kxmp"`, alias `upload` y las variables `KEYSTORE_PATH`, `STORE_PASSWORD` y `KEY_PASSWORD`.
5. Se incluye `codemagic.yaml` basado en el archivo existente del repositorio. La única modificación funcional es ejecutar el task explícito `:app:bundleRelease`, para que Codemagic compile el módulo correcto.
6. Se conservan el wrapper Gradle 9.3.1 y los demás archivos del ZIP.

## Firma
No se incluyó ni modificó ningún keystore ni contraseña. Codemagic sigue usando el grupo `nova_cobro_keystore` y el alias `upload`. Mantén el keystore y sus contraseñas únicamente en Codemagic.

## Estructura clave esperada
- `settings.gradle.kts`
- `build.gradle.kts` (raíz; plugins `apply false`)
- `app/build.gradle.kts` (módulo Android)
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/example/MainActivity.kt`
- `gradlew`
- `gradle/wrapper/gradle-wrapper.properties`
- `codemagic.yaml`

## Límite de verificación
Se comprobó la estructura y los archivos de configuración. Se intentó ejecutar `./gradlew --no-daemon bundleRelease`, pero el entorno de esta sesión no pudo descargar Gradle 9.3.1 por falta de conexión DNS a `services.gradle.org`; tampoco dispone del Android SDK ni de las credenciales privadas de Codemagic. Por eso no se afirma que se haya generado o verificado un AAB firmado. La verificación final debe ocurrir en Codemagic después de subir esta estructura.
