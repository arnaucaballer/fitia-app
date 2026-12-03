# Fitimeter

App Android de entreno y alimentación. El chat consulta y modifica los mismos datos que el resto de la interfaz. Todo queda en el teléfono: no hay cuentas ni sincronización.

`applicationId`: `app.fitimeter`. Es una app distinta de cualquier instalación anterior.

## Requisitos

- JDK 17
- Android SDK, compileSdk 35
- Android 8.0 o superior (API 26)

## Compilar

```bash
export JAVA_HOME=/ruta/a/jdk-17
export ANDROID_HOME=/ruta/a/Android/Sdk
printf 'sdk.dir=%s\n' "$ANDROID_HOME" > local.properties
./gradlew :app:assembleDebug
```

El APK queda en `apk/fitimeter-<versionName>.apk` (ahora `apk/fitimeter-0.1.63.apk`). Esa carpeta no se sube al repositorio. Al cambiar `versionName` se genera un archivo nuevo y el anterior se queda en local.

## Clave de IA

En la app: **Chat → Ajustes → Clave de API**. El proveedor por defecto es OpenRouter y el modelo inicial es `google/gemini-2.5-flash`.

La clave se guarda cifrada solo en el teléfono. No va en el código, ni en git, ni en las copias de seguridad de Android.

## Firma de release

`keystore.properties` y los archivos `.jks` están fuera de git. Copia `keystore.properties.example`, crea el almacén fuera del repositorio y rellena la ruta y las contraseñas en local. Sin ese archivo, `assembleRelease` genera un APK sin firmar.

## Licencia

MIT. Ver [LICENSE](LICENSE).
