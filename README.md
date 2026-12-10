# Herramienta Administrativa de Eliminación de Cuentas — NOVA COBRO GYM

Este directorio contiene el procedimiento y script del lado servidor (`firebase-admin`) para atender solicitudes externas recibidas en `eltioapk87@gmail.com` desde `delete-account.html` (`com.aistudio.cobranzas.kxmp`).

> **Importante:** Nunca incluyas archivos de credenciales de cuenta de servicio (`service-account.json`) en este repositorio ni dentro del APK Android (`app/`).

## Flujo de verificación y borrado

1. **Verificación de titularidad:** Confirmar que el correo recibido en `eltioapk87@gmail.com` proviene exactamente de la misma dirección de correo de Google registrada en NOVA COBRO GYM (o que el solicitante respondió desde esa dirección confirmando la eliminación). Nunca solicitar contraseñas ni códigos OTP.
2. **Instalación de dependencias administrativas (en entorno administrativo seguro):**
   ```bash
   cd admin-tools
   npm install
   ```
3. **Configurar credencial administrativa mediante variable de entorno:**
   ```bash
   export GOOGLE_APPLICATION_CREDENTIALS="/ruta/segura/service-account.json"
   ```
4. **Inspección previa (`--dry-run`):**
   ```bash
   node delete-user-account.mjs \
     --email usuario@gmail.com \
     --verified-sender-email usuario@gmail.com \
     --dry-run
   ```
5. **Ejecución permanente y verificación automática (`--confirm-execute`):**
   ```bash
   node delete-user-account.mjs \
     --email usuario@gmail.com \
     --verified-sender-email usuario@gmail.com \
     --confirm-execute
   ```
   El script:
   - Resuelve el `uid` en Firebase Authentication por correo (`getUserByEmail`).
   - Ejecuta `firestore.recursiveDelete` sobre `/users/{uid}` en la base `ai-studio-android-novacobr-de1dd1a5-32ae-4add-89ab-da8a5dac263b` (`clients`, `payments`, `measurements`, `backups`, `settings` y documento raíz).
   - Elimina la cuenta en Firebase Authentication (`deleteUser(uid)`).
   - Verifica que queden `0` documentos en Firestore y que `getUser(uid)` devuelva `auth/user-not-found`.
6. **Sin retención innecesaria:** Confirmar la eliminación al solicitante y no conservar copias ni exportaciones personales tras finalizar el proceso.
