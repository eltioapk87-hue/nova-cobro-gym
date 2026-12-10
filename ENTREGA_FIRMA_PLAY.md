# NOVA COBRO GYM — Guía de Preparación Técnica, Firma Release y Entrega para Google Play

Este documento acompaña al proyecto exportado de **NOVA COBRO GYM** para que pueda continuar la generación de la clave de subida privada, la firma definitiva y la compilación del APK y AAB Release sin modificar la lógica de la aplicación ni exponer credenciales dentro del repositorio.

---

## 1. Identidad y Configuración Verificada del Proyecto

| Campo | Valor verificado |
|---|---|
| **Nombre visible** | `NOVA COBRO GYM` |
| **applicationId / Paquete** | `com.aistudio.cobranzas.kxmp` |
| **versionCode** | `2` |
| **versionName** | `2.2` |
| **minSdkVersion** | `24` (Android 7.0) |
| **targetSdkVersion** | `36` (Android 16) |
| **compileSdkVersion** | `36.1` |
| **Gradle Wrapper** | Incluido (`gradlew`, `gradle/wrapper/gradle-wrapper.jar`, Gradle `9.3.1`) |
| **Privacidad y Eliminación (Ajustes)** | `https://bespoke-kelpie-57af18.netlify.app/` y `https://bespoke-kelpie-57af18.netlify.app/delete-account.html` |

### Componentes conservados sin cambios
- Base de datos local **Room** (v9 con migraciones seguras), copias de seguridad locales JSON (`android:allowBackup="false"`), clientes, cuotas, pagos manuales, cálculos de fechas (`America/Santo_Domingo`), recibos, recordatorios/agradecimientos manuales por WhatsApp, 12 mediciones corporales y rutinas semanales.
- Anuncios **AdMob** (`ca-app-pub-5283717855896593~4044181583`) y **Start.io** (`208137837`).
- Archivos y configuraciones existentes en el repositorio.
- Funcionamiento 100 % independiente sin login obligatorio con Google ni sincronización en la nube.

---

## 2. Configuración de Firma Release (`app/build.gradle.kts`)

El módulo `app` ya tiene configurada la firma `release` (`signingConfigs.release`) **sin contraseñas en el código fuente**:

- **Ruta del almacén de claves (`storeFile`):** lee `KEYSTORE_PATH` desde variables de entorno; si no se define, busca `${rootDir}/my-upload-key.jks`.
- **Alias esperado (`keyAlias`):** `upload`
- **Contraseña del almacén (`storePassword`):** variable de entorno `STORE_PASSWORD`
- **Contraseña de la clave (`keyPassword`):** variable de entorno `KEY_PASSWORD`
- **Protección Git (`.gitignore`):** excluye `*.jks`, `*.keystore`, `*.p12`, `*.pfx` y `.env` para evitar filtraciones accidentales a GitHub o ZIPs compartidos.
- **Nota sobre `debug.keystore`:** `debug.keystore` en la raíz se utiliza únicamente para compilaciones de depuración (`debugConfig`) y **nunca** debe usarse para publicar en Google Play.

---

## 3. Cómo Crear `nova-cobro-upload.jks` y `upload_certificate.pem` de Forma Segura

Ejecuta estos comandos **en tu computadora** (fuera de carpetas públicas o repositorios Git) para introducir tus contraseñas de forma oculta y conservar el archivo bajo tu control exclusivo:

```bash
# 1. Generar clave de subida (RSA 2048 bits, alias upload, validez 10.000 días ≈ 27,4 años)
keytool -genkeypair -v \
  -keystore nova-cobro-upload.jks \
  -alias upload \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000

# 2. Exportar el certificado público para Google Play App Signing
keytool -export -rfc \
  -keystore nova-cobro-upload.jks \
  -alias upload \
  -file upload_certificate.pem

# 3. Verificar apertura del JKS, alias 'upload' y huella SHA-256
keytool -list -v -keystore nova-cobro-upload.jks -alias upload
```

> **Resguardo de credenciales:** Guarda `nova-cobro-upload.jks`, el alias `upload`, `STORE_PASSWORD` y `KEY_PASSWORD` en al menos dos respaldos privados fuera del proyecto (por ejemplo, un gestor de contraseñas y una unidad USB cifrada). No es posible extraer la contraseña de un archivo `.jks` si se olvida; si ocurriera, deberá solicitarse un restablecimiento de clave de subida en **Google Play Console → Configuración → Integridad de la app → Firma de aplicaciones de Play** enviando un nuevo `upload_certificate.pem`.

---

## 4. Cómo Compilar y Verificar el APK y AAB Release

Con el proyecto exportado en tu computadora (o entorno local de compilación) y las variables apuntando a tu archivo JKS privado:

```bash
# Compilar APK y AAB Release firmados con nova-cobro-upload.jks
KEYSTORE_PATH=/ruta/privada/nova-cobro-upload.jks \
STORE_PASSWORD="TU_STORE_PASSWORD" \
KEY_PASSWORD="TU_KEY_PASSWORD" \
./gradlew assembleRelease bundleRelease
```

### Salidas esperadas
- **AAB para Google Play Console:** `app/build/outputs/bundle/release/app-release.aab`
- **APK Release para instalación y prueba:** `app/build/outputs/apk/release/app-release.apk`

### Verificación obligatoria antes de subir a Google Play
```bash
# Verificar firma del APK y certificados
apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk

# Verificar firma del AAB
jarsigner -verify app/build/outputs/bundle/release/app-release.aab

# Confirmar applicationId, versionCode, versionName y targetSdkVersion
aapt2 dump badging app/build/outputs/apk/release/app-release.apk | head -n 10
```

> **Nota para Google Play Console:** Si la app ya tuvo una publicación previa en Play Console con `versionCode >= 2`, incrementa `versionCode` en `app/build.gradle.kts` antes de ejecutar `bundleRelease`.

---

## 5. Informe de Verificaciones Realizadas en el Proyecto

- **Compilación Debug/Applet:** `compile_applet` exitoso.
- **Pruebas unitarias (`./gradlew :app:testDebugUnitTest`):** **26 / 26 aprobadas** (incluye migraciones Room, respaldos locales JSON sin conexión, cálculos de fechas en `America/Santo_Domingo`, recordatorios WhatsApp, enlaces de privacidad/eliminación en Ajustes e IDs de AdMob/Start.io).
- **Empaquetado Release (`assembleRelease`, `bundleRelease`, `lintVitalRelease`):** verificado mediante prueba de compilación con clave efímera en `/tmp` (eliminada tras la prueba junto con los binarios temporales), confirmando `com.aistudio.cobranzas.kxmp`, `versionCode = 2`, `versionName = 2.2`, `minSdkVersion = 24`, `targetSdkVersion = 36`, `android:debuggable` desactivado y verificación de firmas con `apksigner` y `jarsigner`.
- **Manifiesto Release fusionado (para declaración de Seguridad de los datos en Play Console):**
  - Declarados por la app: `INTERNET`, `ACCESS_NETWORK_STATE`.
  - Fusionados por SDKs de anuncios / Jetpack: `com.google.android.gms.permission.AD_ID`, `ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, `ACCESS_ADSERVICES_TOPICS`, `ACCESS_WIFI_STATE`, `BIND_GET_INSTALL_REFERRER_SERVICE`, `WAKE_LOCK`, `FOREGROUND_SERVICE`.
  - Sin permisos de almacenamiento amplio, ubicación, cámara, contactos ni SMS.
