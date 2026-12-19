# Dockly EmuCore

Fork de [RetroArch](https://github.com/libretro/RetroArch) que sirve de complemento de emulación a [Dockly Launcher](https://github.com/ryzyder/Dockly-Launcher). Licencia GPLv3, igual que RetroArch (ver `COPYING`).

- **Base:** RetroArch `8bf77ba4078efac52d5245f6f6fe54ea28d6a1e9` (2026-12-16). El historial anterior no se incluye; está en el repositorio original.
- **Paquete:** `com.dockly.emucore`, versión `0.0.1`, minSdk 26 (Android TV 8 en adelante y Google TV), `arm64-v8a` y `armeabi-v7a`.

## Cambios sobre RetroArch (todo en `pkg/android/phoenix`)
- Sabor `emucore` en `build.gradle` (paquete, versión, arquitecturas y carpeta de núcleos `emucore-libs`).
- `AndroidManifest.xml`: meta-data `dockly.emucore.cores` y `dockly.emucore.api`, que Dockly lee para saber qué núcleos trae.
- `RomResolver.java` (nuevo) y `RetroActivityFuture.java`: si el extra `ROM` llega como `content://`, el juego se copia a la caché de EmuCore y se usa esa ruta. Así no hace falta permiso de almacenamiento (Android 11 o superior).

Pendiente: quitar funciones de RetroArch para aligerarlo, menú oculto, confirmación de salida con Select+Start, shader con Select+R2 y permiso de firma para que solo Dockly pueda abrirlo.

## Núcleos
No se incluyen en el repositorio. Se colocan en `pkg/android/phoenix/emucore-libs/<abi>/lib<núcleo>_libretro_android.so` antes de compilar: `fceumm`, `snes9x`, `gambatte`, `mgba` y `genesis_plus_gx` (compilaciones de `buildbot.libretro.com`, `nightly/android/latest/<abi>`). Cada núcleo tiene su propia licencia.

## Compilar
JDK 17, Gradle 9.x, Android SDK con plataforma 36 y NDK `29.0.14206865`; en `pkg/android/phoenix` crear `local.properties` con `sdk.dir`.

```
gradle assembleEmucoreDebug      # firma de depuración
gradle assembleEmucoreRelease    # con -PRELEASE_STORE_FILE, -PRELEASE_STORE_PASSWORD, -PRELEASE_KEY_ALIAS, -PRELEASE_KEY_PASSWORD
```

Dockly lanza el juego con un intent explícito a `com.dockly.emucore/com.retroarch.browser.retroactivity.RetroActivityFuture`, con los extras `ROM`, `LIBRETRO` (ruta del núcleo en `nativeLibraryDir`) y `CONFIGFILE`, y el juego como `data` con `FLAG_GRANT_READ_URI_PERMISSION`.

## Usar EmuCore con otro launcher (permiso de firma)

EmuCore solo acepta ser abierto por apps firmadas con la misma llave que él, mediante el permiso
`com.dockly.emucore.permission.LAUNCH` (`protectionLevel="signature"`, exigido con `android:permission`
en la actividad y su alias). Si quieres usar EmuCore con tu propio launcher, **debes cambiar ese permiso**:
renómbralo (y el paquete, si vas a publicar tu propia variante) en `AndroidManifest.xml`, declara el mismo
`uses-permission` en tu launcher y firma ambas apps con la misma llave. Con la llave de Dockly, otro launcher
no podrá abrirlo.
