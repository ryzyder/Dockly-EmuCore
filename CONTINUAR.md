# Continuar el trabajo en otro PC

Guía para retomar **Dockly Launcher** y **Dockly EmuCore** desde cero en otra máquina (Windows).
Estado a 2026-12-16.

## 1. Estado actual

| Pieza | Versión | Dónde |
|---|---|---|
| Dockly Launcher | 1.2.0 (publicada) | https://github.com/ryzyder/Dockly-Launcher — commit `0a8fda2`, release `v1.2.0` |
| Dockly EmuCore | 0.0.2 (publicada) | https://github.com/ryzyder/Dockly-EmuCore — release `v0.0.2` |

Hecho: EmuCore sin icono de lanzador (solo Dockly lo abre), 32 y 64 bits, núcleos incluidos
(fceumm, snes9x, gambatte, mgba, genesis_plus_gx), shader Zadark HD con Select+R2 (5 estados),
Select+Start con confirmación y vuelta a Juegos, icono propio, idiomas es/en/pt-BR.
Dockly: idiomas es/en/pt-BR, botón «Instalar EmuCore» en Juegos (verificado en BlueStacks).

## 2. Pendiente (en este orden)

1. **Probar en la caja Android 8 de 32 bits**: instalar EmuCore 0.0.2 (o la 0.0.3), abrir un juego,
   comprobar que arranca con el shader desactivado (en equipos débiles empieza sin shader), Select+R2, Select+Start.
2. **EmuCore 0.0.3**: permiso de firma `com.dockly.emucore.permission.LAUNCH` (`protectionLevel="signature"`)
   declarado en `AndroidManifest.xml` y exigido con `android:permission` en la actividad y su alias.
   Dockly 1.2.0 ya lo declara con `uses-permission`. Prueba: `adb shell am start` sobre EmuCore debe dar
   «Permission Denial» y Dockly debe seguir abriendo juegos. Opcional: ocultar el menú de RetroArch,
   probar NES/GB/GBC/Mega Drive, revisar un `SIGABRT` visto una vez al salir en BlueStacks.
3. **Dockly 1.2.1**: borrar las 2 líneas marcadas «TEMPORAL» en `StoreActivity.catalogUrl()` (clave de pruebas del autor).
4. Textos menores: la descripción del catálogo demo en portugués mezcla español; solapamiento visual
   título de categoría/descripción en la Biblioteca demo.

## 3. Qué NO está en GitHub (hay que llevarlo a mano)

- **Llave de firma** (`dockly.keystore`) y **`keystore.properties`** (claves `storeFile`, `storePassword`, `keyAlias`, `keyPassword`).
  Dockly y EmuCore se firman con la misma llave (SHA-256 del certificado `86cc69263324ccb5bcc452ab6aec569bd63a63b75274dcb7f9a5dbbc29774aac`):
  es lo que permite el permiso de firma y que las actualizaciones se instalen encima. **Si se pierde, no se puede actualizar
  ninguna instalación existente.** Copiarla por USB o en un contenedor cifrado; nunca a GitHub ni por chat.
  `keystore.properties` está en `.gitignore` en ambos repos.
- **Núcleos libretro** (`pkg/android/phoenix/emucore-libs/<abi>/lib<núcleo>_libretro_android.so`, 10 archivos, ~35 MB sin comprimir).
  No se versionan en el repo (licencias; snes9x y genesis_plus_gx son «no comercial»). Están en la release `cores-1`
  (marcada como prerelease para que no sea la «última» que descarga Dockly):
  https://github.com/ryzyder/Dockly-EmuCore/releases/tag/cores-1 → `Dockly-EmuCore-cores.zip`
  (SHA-256 `d0c73907573c9bd583f1b4f1a20ef4000d891afe0be8aa676a958e26dfe4ea3f`).
  Descomprimir dentro de `pkg/android/phoenix/emucore-libs` para que queden `arm64-v8a/` y `armeabi-v7a/`.
  Si cambia algún núcleo, crear `cores-2` y actualizar esta línea.
- **Herramientas** (no se versionan): ver sección 4.

## 4. Preparar el PC

Instalar:
- **JDK 17**.
- **Gradle 9.x** (el wrapper de Dockly sirve; EmuCore se compiló con Gradle 9.9.4).
- **Android SDK**: plataforma 36 (Dockly usa también la 37 para compilar), build-tools recientes, platform-tools (adb).
- **NDK `29.0.14206865`** (necesario solo para EmuCore).

Clonar:

```
git clone https://github.com/ryzyder/Dockly-Launcher
git clone https://github.com/ryzyder/Dockly-EmuCore EmuCore-RA
```

**Saltos de línea (importante).** Los repos guardan LF. Con `core.autocrlf=true` de Windows el árbol aparece con miles de archivos
«modificados» solo por CRLF (EmuCore tiene ~8.400, es ruido). Reglas:
- Nunca `git add -A` ni `git add .`; añadir **archivos por nombre**.
- Convertir a LF los archivos que se toquen (`sed -i 's/\r$//' archivo`) y usar `git -c core.autocrlf=false add archivo`.
- Antes de cada commit, `git -c core.autocrlf=false diff --stat` debe mostrar solo los cambios reales.
- Si se prefiere, clonar con `git clone -c core.autocrlf=false ...` y evitar el ruido desde el principio.

Colocar los núcleos y la llave (sección 3), y crear:
- `pkg/android/phoenix/local.properties` con `sdk.dir=<ruta del SDK>`.
- `Dockly-Launcher/local.properties` con `sdk.dir=<ruta del SDK>` y `Dockly-Launcher/keystore.properties` (hay un `.example`).

## 5. Compilar

**Dockly** (≈30 s), desde la raíz del repo, con `JAVA_HOME` y `ANDROID_HOME` definidos:

```
gradle assembleDirectaRelease
```
Resultado: `app/build/outputs/apk/directa/release/app-directa-release.apk`. Para publicar hay que renombrarlo
**`Dockly-v<versión>.apk`**: el actualizador interno busca ese nombre en la release `v<versión>`.
Subir `appVersion` en `app/build.gradle` antes de compilar (1.2.0 → 1.2.1).

**EmuCore** (≈7 a 17 min por el código nativo), en `pkg/android/phoenix`:

```
gradle assembleEmucoreRelease
```
con la firma por variables de entorno `ORG_GRADLE_PROJECT_RELEASE_STORE_FILE`, `..._RELEASE_STORE_PASSWORD`,
`..._RELEASE_KEY_ALIAS`, `..._RELEASE_KEY_PASSWORD` (cargadas desde `keystore.properties`, sin imprimir los valores).
Resultado: `build/outputs/apk/emucore/release/phoenix-emucore-release.apk`. Para publicar, nombrarlo
`Dockly-EmuCore-v<versión>.apk`. Subir `versionCode`/`versionName` del sabor `emucore` en `build.gradle`.

Comprobar siempre antes de publicar: `aapt2 dump badging` (paquete y versión) y `apksigner verify --print-certs`
(el SHA-256 de la sección 3 debe coincidir).

## 6. Publicar

Dockly: commit (archivos por nombre) → `git push` → `gh release create v<versión> Dockly-v<versión>.apk`.
EmuCore: igual con `Dockly-EmuCore-v<versión>.apk`.
Con la CLI de GitHub (`gh auth login` en el PC nuevo). Convención de commits: mensaje corto, sin contraseñas ni datos personales.

## 7. Probar

- **Sin mando físico**: simular combinaciones con ADB, p. ej.
  `adb shell input gamepad keycombination -t 300 KEYCODE_BUTTON_SELECT KEYCODE_BUTTON_R2` (shader) y
  `... KEYCODE_BUTTON_SELECT KEYCODE_BUTTON_START` (salir).
- **BlueStacks**: ADB suele estar en `127.0.0.1:<puerto>` (`adb connect`). Pantalla de inicio de Dockly → tile morado del mando = Juegos.
  El instalador del sistema puede quedar tapado por la franja de juegos de BlueStacks y no aceptar toques; en una caja real no pasa.
- **Idioma de la app** sin tocar el del sistema: `adb shell cmd locale set-app-locales com.dockly.launcher --locales en-US`
  y reiniciar la app (`am force-stop`); para volver, `--locales ''`.
- **Equipos débiles**: EmuCore arranca con el shader en modo 0 (desactivado) si no hay Vulkan o no es de 64 bits;
  usa el driver `gl` en ese caso. Es la ruta a verificar en la caja de 32 bits.
- Verificar siempre con capturas de pantalla antes de encadenar pulsaciones a ciegas.

## 8. Cómo está montado (resumen)

- Dockly lanza EmuCore con un intent explícito a `com.dockly.emucore/com.retroarch.browser.retroactivity.RetroActivityFuture`,
  con los extras `ROM` (URI `content://com.dockly.launcher.games/...`), `LIBRETRO` (ruta del núcleo) y `DOCKLY_RETURN`
  (PendingIntent para volver a Juegos). EmuCore copia el ROM a su caché con `RomResolver`.
- Traducción de Dockly: `Tr.t("texto en español")` con una tabla es/en/pt-BR en `Tr.java`; cualquier otro idioma cae en inglés.
  Los nombres de pestañas y columnas de la hoja de cálculo se mantienen en español a propósito (el código los busca así).
- EmuCore: `ShaderInstaller` copia los shaders de `emucore-assets/dockly/shaders` a la carpeta de datos, escribe `global.slangp`
  y parchea `retroarch.cfg` (hotkeys Select=109, R2=105, Start=108, `confirm_quit=false`). `DocklyQuit` muestra la confirmación
  nativa; el código nativo la invoca por JNI (`DOCKLY_EMUCORE` en `platform_unix.c`, `retroarch.c` y `runloop.c`).
- Detalles del fork y licencias: `README.md`, `DOCKLY-EMUCORE.md`, `THIRD-PARTY-NOTICES.md`.

## 9. Licencias a respetar

RetroArch GPLv3; núcleos: fceumm GPL-2.0+, gambatte GPL-2.0, mgba MPL-2.0, **snes9x y genesis_plus_gx no comercial**
(EmuCore debe seguir siendo gratuito); shader Zadark HD MIT (xBR © Hyllian, CAS © AMD, ambos MIT).

> Nota: quien quiera usar EmuCore con otro launcher debe cambiar el permiso de firma
> (`com.dockly.emucore.permission.LAUNCH`) y firmar ambas apps con la misma llave; ver DOCKLY-EMUCORE.md.
